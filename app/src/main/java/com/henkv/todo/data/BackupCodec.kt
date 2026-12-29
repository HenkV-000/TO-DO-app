package com.henkv.todo.data

import org.json.JSONArray
import org.json.JSONObject

data class BackupData(
    val categories: List<CategoryEntity>,
    val todos: List<TodoEntity>
)

object BackupCodec {

    fun encode(categories: List<CategoryEntity>, todos: List<TodoEntity>): String {
        val root = JSONObject()
        root.put("version", 2)

        val categoryArray = JSONArray()
        categories.forEach { category ->
            categoryArray.put(
                JSONObject()
                    .put("id", category.id)
                    .put("name", category.name)
                    .put("sortOrder", category.sortOrder)
            )
        }
        root.put("categories", categoryArray)

        val todoArray = JSONArray()
        todos.forEach { todo ->
            todoArray.put(
                JSONObject()
                    .put("id", todo.id)
                    .put("categoryId", todo.categoryId)
                    .put("title", todo.title)
                    .put("details", todo.details)
                    .put("isDone", todo.isDone)
                    .put("sortOrder", todo.sortOrder)
                    .put("createdAt", todo.createdAt)
            )
        }
        root.put("todos", todoArray)

        return root.toString(2)
    }

    fun decode(json: String): BackupData {
        val root = JSONObject(json)

        val categoryArray = root.optJSONArray("categories") ?: JSONArray()
        val categories = (0 until categoryArray.length()).map { index ->
            val item = categoryArray.getJSONObject(index)
            CategoryEntity(
                id = item.getLong("id"),
                name = item.getString("name"),
                sortOrder = item.optInt("sortOrder")
            )
        }

        val todoArray = root.optJSONArray("todos") ?: JSONArray()
        val todos = (0 until todoArray.length()).map { index ->
            val item = todoArray.getJSONObject(index)
            TodoEntity(
                id = item.getLong("id"),
                categoryId = item.getLong("categoryId"),
                title = item.getString("title"),
                details = item.optString("details", ""),
                isDone = item.optBoolean("isDone"),
                sortOrder = item.optInt("sortOrder"),
                createdAt = item.optLong("createdAt")
            )
        }.filter { todo -> categories.any { it.id == todo.categoryId } }

        return BackupData(categories = categories, todos = todos)
    }
}
