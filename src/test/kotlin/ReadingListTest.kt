package org.example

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
}
