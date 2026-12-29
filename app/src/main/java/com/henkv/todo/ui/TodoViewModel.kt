package com.henkv.todo.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.henkv.todo.data.AppDatabase
import com.henkv.todo.data.BackupCodec
import com.henkv.todo.data.CategoryEntity
import com.henkv.todo.data.TodoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TodoViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.get(application)
    private val dao = database.todoDao()

    val categories: StateFlow<List<CategoryEntity>> = dao.observeCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedId: StateFlow<Long?> = selectedCategoryId

    @OptIn(ExperimentalCoroutinesApi::class)
    val todos: StateFlow<List<TodoEntity>> = selectedCategoryId.flatMapLatest { categoryId ->
        if (categoryId == null) flowOf(emptyList()) else dao.observeTodos(categoryId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            if (dao.countCategories() == 0) {
                dao.insertCategory(CategoryEntity(name = "Algemeen", sortOrder = 0))
            }
        }
        viewModelScope.launch {
            categories.collect { list ->
                val current = selectedCategoryId.value
                selectedCategoryId.value = when {
                    list.isEmpty() -> null
                    list.none { it.id == current } -> list.first().id
                    else -> current
                }
            }
        }
    }

    fun selectCategory(id: Long) {
        selectedCategoryId.value = id
    }

    fun addCategory(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val id = dao.insertCategory(
                CategoryEntity(name = trimmed, sortOrder = dao.countCategories())
            )
            selectedCategoryId.value = id
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            dao.deleteCategory(id)
        }
    }

    fun addTodo(title: String) {
        val trimmed = title.trim()
        val categoryId = selectedCategoryId.value ?: return
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            val sortOrder = (dao.maxSortOrder(categoryId) ?: -1) + 1
            dao.insertTodo(
                TodoEntity(categoryId = categoryId, title = trimmed, sortOrder = sortOrder)
            )
        }
    }

    fun toggleTodo(todo: TodoEntity) {
        viewModelScope.launch {
            dao.updateTodo(todo.copy(isDone = !todo.isDone))
        }
    }

    fun renameTodo(id: Long, title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            dao.updateTitle(id, trimmed)
        }
    }

    fun updateTodoDetails(id: Long, details: String) {
        val trimmed = details.trim()
        viewModelScope.launch {
            dao.updateDetails(id, trimmed)
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            dao.deleteTodo(todo)
        }
    }

    fun moveTodo(from: Int, to: Int) {
        if (from == to) return
        val reordered = todos.value.toMutableList()
        if (from !in reordered.indices || to !in reordered.indices) return
        viewModelScope.launch {
            val moved = reordered.removeAt(from)
            reordered.add(to, moved)
            val updated = reordered.mapIndexed { index, todo -> todo.copy(sortOrder = index) }
            database.withTransaction {
                dao.updateTodos(updated)
            }
        }
    }

    suspend fun buildBackupJson(): String = withContext(Dispatchers.IO) {
        BackupCodec.encode(dao.getAllCategories(), dao.getAllTodos())
    }

    suspend fun restoreBackup(json: String) {
        val backup = BackupCodec.decode(json)
        withContext(Dispatchers.IO) {
            database.withTransaction {
                dao.deleteAllTodos()
                dao.deleteAllCategories()
                dao.insertCategories(backup.categories)
                dao.insertTodos(backup.todos)
            }
        }
    }
}
