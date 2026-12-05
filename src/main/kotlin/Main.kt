package org.example

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

@Serializable
enum class Status { WANT_TO_READ, READING, FINISHED }

@Serializable
data class Book(
    val id: Long,
    val title: String,
    val author: String,
    val tags: Set<String>,
    val status: Status,
    val added: String,
)

interface Repository {
    fun load(): List<Book>

    fun save(books: List<Book>)
}

class JsonRepository(
    private val path: Path,
) : Repository {
    private val json = Json { prettyPrint = true }

    override fun load(): List<Book> = if (Files.exists(path)) json.decodeFromString(Files.readString(path)) else emptyList()

    override fun save(books: List<Book>) {
        path.toAbsolutePath().parent?.let(Files::createDirectories)
        val temp = path.resolveSibling("${path.fileName}.tmp")
        Files.writeString(temp, json.encodeToString(books))
        try {
            Files.move(temp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE)
        } catch (
            _: java.nio.file.AtomicMoveNotSupportedException,
        ) {
            Files.move(temp, path, java.nio.file.StandardCopyOption.REPLACE_EXISTING)
        }
    }
}

class ReadingList(
    private val repository: Repository,
) {
    private val books = repository.load().associateByTo(sortedMapOf()) { it.id }
    private var nextId = (books.lastKeyOrNull() ?: 0L) + 1

    fun add(
        title: String,
        author: String,
        tags: Set<String> = emptySet(),
    ): Book {
        require(title.isNotBlank() && author.isNotBlank()) { "title and author are required" }
        require(
            books.values.none { it.title.equals(title.trim(), true) && it.author.equals(author.trim(), true) },
        ) { "book already exists" }
        val book =
            Book(
                nextId++,
                title.trim(),
                author.trim(),
                tags.map(String::trim).filter(String::isNotEmpty).toSortedSet(),
                Status.WANT_TO_READ,
                LocalDate.now().toString(),
            )
        books[book.id] = book
        persist()
        return book
    }

    fun list(status: Status? = null) = books.values.filter { status == null || it.status == status }

    fun search(query: String): List<Book> {
        require(query.isNotBlank()) { "query cannot be blank" }
        val q = query.trim().lowercase()
        return books.values.filter {
            it.title.lowercase().contains(q) ||
                it.author.lowercase().contains(q) ||
                it.tags.any { t -> t.lowercase().contains(q) }
        }
    }

    fun finish(id: Long) {
        val b = books[id] ?: error("unknown id $id")
        books[id] = b.copy(status = Status.FINISHED)
        persist()
    }

    fun start(id: Long) {
        val book = books[id] ?: error("unknown id $id")
        books[id] = book.copy(status = Status.READING)
        persist()
    }

    fun updateTags(
        id: Long,
        tags: Set<String>,
    ) {
        val book = books[id] ?: error("unknown id $id")
        books[id] = book.copy(tags = tags.map(String::trim).filter(String::isNotEmpty).toSortedSet())
        persist()
    }

    fun remove(id: Long) {
        require(books.remove(id) != null) { "unknown id $id" }
        persist()
    }

    fun stats() = Status.entries.associateWith { s -> books.values.count { it.status == s } }

    private fun persist() = repository.save(books.values.toList())

    private fun <K, V> Map<K, V>.lastKeyOrNull(): K? = if (isEmpty()) null else (this as? java.util.SortedMap<K, V>)?.lastKey()
}

fun main(args: Array<String>) {
    val app = ReadingList(JsonRepository(Path.of("reading-list.json")))
    try {
        println(executeCommand(args, app))
    } catch (e: Exception) {
        System.err.println("Error: ${e.message}")
        kotlin.system.exitProcess(2)
    }
}

internal fun executeCommand(
    args: Array<String>,
    app: ReadingList,
): String {
    require(args.isNotEmpty()) {
        "usage: add <title> <author> [tags] | list [status] | search <query> | tag <id> <tags> | start <id> | finish <id> | remove <id> | stats | help"
    }
    return when (args[0]) {
        "add" -> {
            require(args.size >= 3) { "add requires title and author" }
            val rawTags = args.getOrNull(3).orEmpty()
            val tags = if (rawTags.isBlank()) emptySet() else rawTags.split(',').toSet()
            val added = app.add(args[1], args[2], tags)
            "Added #${added.id}"
        }
        "list" ->
            app
                .list(args.getOrNull(1)?.let(::parseStatus))
                .joinToString("\n") {
                    "#${it.id} [${it.status}] ${it.title} - ${it.author} ${it.tags}"
                }.ifEmpty { "Reading list is empty." }
        "search" ->
            app
                .search(args.getOrNull(1) ?: error("search requires query"))
                .joinToString("\n") {
                    "#${it.id} ${it.title} - ${it.author}"
                }.ifEmpty { "No matches." }
        "finish" -> {
            app.finish(args.getOrNull(1)?.toLongOrNull() ?: error("finish requires numeric id"))
            "Finished."
        }
        "tag" -> {
            val id = args.getOrNull(1)?.toLongOrNull() ?: error("tag requires numeric id")
            val tags = args.getOrNull(2)?.split(',')?.toSet() ?: error("tag requires comma-separated tags")
            app.updateTags(id, tags)
            "Tags updated."
        }
        "start" -> {
            app.start(args.getOrNull(1)?.toLongOrNull() ?: error("start requires numeric id"))
            "Started reading."
        }
        "remove" -> {
            app.remove(args.getOrNull(1)?.toLongOrNull() ?: error("remove requires numeric id"))
            "Removed."
        }
        "stats" -> app.stats().entries.joinToString("\n") { "${it.key}: ${it.value}" }
        "help" -> "Commands: add, list [status], search, tag, start, finish, remove, stats, help"
        else -> error("unknown command ${args[0]}")
    }
}

private fun parseStatus(value: String): Status =
    when (value.lowercase().replace('-', '_')) {
        "want_to_read" -> Status.WANT_TO_READ
        "reading" -> Status.READING
        "finished" -> Status.FINISHED
        else -> error("unknown status $value; use want-to-read, reading, or finished")
    }
