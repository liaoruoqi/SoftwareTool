package org.example

import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ReadingListTest {
    private class MemoryRepository : Repository {
        var data = emptyList<Book>()

        override fun load() = data

        override fun save(books: List<Book>) {
            data = books
        }
    }

    @Test fun addsSearchesAndFinishesBooks() {
        val app = ReadingList(MemoryRepository())
        val book = app.add("Kotlin in Action", "Dmitry", setOf("kotlin", "programming"))
        assertEquals(1, app.search("ACTION").size)
        app.finish(book.id)
        assertEquals(Status.FINISHED, app.list().single().status)
        assertEquals(1, app.stats()[Status.FINISHED])
    }

    @Test fun rejectsBlankAndDuplicateBooks() {
        val app = ReadingList(MemoryRepository())
        assertFailsWith<IllegalArgumentException> { app.add(" ", "Author") }
        app.add("Book", "Author")
        assertFailsWith<IllegalArgumentException> { app.add("book", "author") }
    }

    @Test fun tagsAreUniqueAndSorted() {
        val book = ReadingList(MemoryRepository()).add("Book", "Author", setOf("z", "a", "a"))
        assertTrue(book.tags.toList() == listOf("a", "z"))
    }

    @Test fun removesBookAndRejectsUnknownId() {
        val repository = MemoryRepository()
        val app = ReadingList(repository)
        val book = app.add("Book", "Author")

        app.remove(book.id)

        assertTrue(app.list().isEmpty())
        assertTrue(repository.data.isEmpty())
        assertFailsWith<IllegalArgumentException> { app.remove(book.id) }
    }

    @Test fun filtersBooksByStatus() {
        val app = ReadingList(MemoryRepository())
        val finished = app.add("Finished", "Author")
        app.add("Unread", "Author")
        app.finish(finished.id)

        assertEquals(2, app.list().size)
        assertEquals(finished.id, app.list(Status.FINISHED).single().id)
        assertEquals(Status.WANT_TO_READ, app.list(Status.WANT_TO_READ).single().status)
        assertTrue(app.list(Status.READING).isEmpty())
    }

    @Test fun replacesTagsAndPersistsSortedUniqueValues() {
        val repository = MemoryRepository()
        val app = ReadingList(repository)
        val book = app.add("Book", "Author", setOf("old"))

        app.updateTags(book.id, setOf("z", " a ", "a", ""))

        val books = app.list()
        val updatedTags = books.single().tags.toList()
        assertEquals(listOf("a", "z"), updatedTags)
        assertEquals(app.list(), repository.data)
        assertFailsWith<IllegalStateException> { app.updateTags(99, setOf("tag")) }
    }

    @Test fun startsReadingAndUpdatesStatusCounts() {
        val repository = MemoryRepository()
        val app = ReadingList(repository)
        val book = app.add("Book", "Author")

        app.start(book.id)

        assertEquals(Status.READING, app.list().single().status)
        assertEquals(1, app.stats()[Status.READING])
        assertEquals(app.list(), repository.data)
        assertFailsWith<IllegalStateException> { app.start(99) }
    }

    @Test fun commandParserRunsCommandsAndRejectsInvalidInput() {
        val app = ReadingList(MemoryRepository())
        val add = executeCommand(arrayOf("add", "CLI Book", "Ada", "z,a"), app)
        assertEquals("Added #1", add)
        assertTrue(executeCommand(arrayOf("list"), app).contains("CLI Book"))
        assertTrue(executeCommand(arrayOf("search", "cli"), app).contains("CLI Book"))
        assertEquals("Tags updated.", executeCommand(arrayOf("tag", "1", "tools,kotlin"), app))
        assertEquals("Started reading.", executeCommand(arrayOf("start", "1"), app))
        assertTrue(executeCommand(arrayOf("list", "reading"), app).contains("CLI Book"))
        assertEquals("Finished.", executeCommand(arrayOf("finish", "1"), app))
        assertTrue(executeCommand(arrayOf("stats"), app).contains("FINISHED: 1"))
        assertEquals("Commands: add, list [status], search, tag, start, finish, remove, stats, help", executeCommand(arrayOf("help"), app))
        assertEquals("Removed.", executeCommand(arrayOf("remove", "1"), app))
        assertEquals("Reading list is empty.", executeCommand(arrayOf("list"), app))
        assertEquals("No matches.", executeCommand(arrayOf("search", "missing"), app))

        assertFailsWith<IllegalArgumentException> { executeCommand(emptyArray(), app) }
        assertFailsWith<IllegalArgumentException> { executeCommand(arrayOf("add", "only-title"), app) }
        assertFailsWith<IllegalStateException> { executeCommand(arrayOf("list", "invalid"), app) }
        assertFailsWith<IllegalStateException> { executeCommand(arrayOf("unknown"), app) }
    }

    @Test fun jsonRepositoryPersistsBooksBetweenInstances(
        @TempDir tempDir: Path,
    ) {
        val path = tempDir.resolve("reading-list.json")
        val firstRun = ReadingList(JsonRepository(path))
        firstRun.add("Persistent book", "Author", setOf("z", "a"))

        val nextRun = ReadingList(JsonRepository(path))
        val persistedBooks = nextRun.list()
        val persistedBook = persistedBooks.single()
        assertEquals("Persistent book", persistedBook.title)
        assertEquals(listOf("a", "z"), persistedBook.tags.toList())
        val secondBook = nextRun.add("Second book", "Author")
        assertEquals(2L, secondBook.id)
    }
}
