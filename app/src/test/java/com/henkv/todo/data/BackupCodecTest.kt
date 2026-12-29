package com.henkv.todo.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {

    @Test
    fun roundTrip_behoudtAlleDataInclusiefDetails() {
        val categories = listOf(
            CategoryEntity(id = 1, name = "Werk", sortOrder = 0),
            CategoryEntity(id = 2, name = "Privé", sortOrder = 1)
        )
        val todos = listOf(
            TodoEntity(
                id = 10,
                categoryId = 1,
                title = "Rapport schrijven",
                details = "Eerste regel\nTweede regel",
                isDone = false,
                sortOrder = 0,
                createdAt = 1000L
            ),
            TodoEntity(
                id = 11,
                categoryId = 1,
                title = "Mailen",
                details = "Bel na 17 uur",
                isDone = true,
                sortOrder = 1,
                createdAt = 2000L
            ),
            TodoEntity(id = 12, categoryId = 2, title = "Boodschappen", sortOrder = 0, createdAt = 3000L)
        )

        val decoded = BackupCodec.decode(BackupCodec.encode(categories, todos))

        assertEquals(categories, decoded.categories)
        assertEquals(todos, decoded.todos)
    }

    @Test
    fun decode_oudBackupZonderDetailsGeeftLegeDetails() {
        val json = """
            {
              "version": 1,
              "categories": [{"id": 1, "name": "Werk", "sortOrder": 0}],
              "todos": [
                {"id": 10, "categoryId": 1, "title": "Bestaande actie", "isDone": false, "sortOrder": 0, "createdAt": 1000}
              ]
            }
        """.trimIndent()

        val decoded = BackupCodec.decode(json)

        assertEquals(1, decoded.todos.size)
        assertEquals("", decoded.todos[0].details)
    }

    @Test
    fun decode_filtertTakenZonderBestaandeCategorie() {
        val json = """
            {
              "version": 1,
              "categories": [{"id": 1, "name": "Werk", "sortOrder": 0}],
              "todos": [
                {"id": 10, "categoryId": 1, "title": "OK", "isDone": false, "sortOrder": 0, "createdAt": 1000},
                {"id": 11, "categoryId": 99, "title": "Wees", "isDone": false, "sortOrder": 0, "createdAt": 1000}
              ]
            }
        """.trimIndent()

        val decoded = BackupCodec.decode(json)

        assertEquals(1, decoded.categories.size)
        assertEquals(1, decoded.todos.size)
        assertEquals("OK", decoded.todos[0].title)
    }

    @Test
    fun decode_bestandZonderDataGeeftLegeLijsten() {
        val decoded = BackupCodec.decode("""{"version": 1}""")

        assertTrue(decoded.categories.isEmpty())
        assertTrue(decoded.todos.isEmpty())
    }
}
