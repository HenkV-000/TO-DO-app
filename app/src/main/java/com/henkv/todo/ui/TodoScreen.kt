package com.henkv.todo.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.henkv.todo.data.CategoryEntity
import com.henkv.todo.data.TodoEntity
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TodoRowHeight = 72.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoApp(viewModel: TodoViewModel = viewModel()) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    val selectedId by viewModel.selectedId.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var newTodoText by rememberSaveable { mutableStateOf("") }
    var showAddCategoryDialog by rememberSaveable { mutableStateOf(false) }
    var categoryPendingDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    var todoPendingEdit by remember { mutableStateOf<TodoEntity?>(null) }
    var todoPendingDetails by remember { mutableStateOf<TodoEntity?>(null) }
    var menuOpen by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = viewModel.buildBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    output.write(json.toByteArray(Charsets.UTF_8))
                } ?: throw IllegalStateException("Bestand kon niet worden geopend")
                snackbarHostState.showSnackbar("Backup opgeslagen")
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Backup mislukt: ${e.message}")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                } ?: throw IllegalStateException("Bestand kon niet worden gelezen")
                viewModel.restoreBackup(json)
                snackbarHostState.showSnackbar("Backup teruggezet")
            } catch (e: Exception) {
                snackbarHostState.showSnackbar("Herstellen mislukt: ${e.message}")
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("To-Do") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Algemeen menu")
                    }
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Backup maken") },
                            onClick = {
                                menuOpen = false
                                exportLauncher.launch("todo-backup.json")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Backup terugzetten") },
                            onClick = {
                                menuOpen = false
                                importLauncher.launch(
                                    arrayOf("application/json", "text/plain", "application/octet-stream")
                                )
                            }
                        )
                        if (selectedId != null) {
                            DropdownMenuItem(
                                text = { Text("Categorie verwijderen") },
                                onClick = {
                                    menuOpen = false
                                    categoryPendingDelete = selectedId
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (selectedId != null) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newTodoText,
                            onValueChange = { newTodoText = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Nieuwe actie") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newTodoText.isNotBlank()) {
                                        viewModel.addTodo(newTodoText)
                                        newTodoText = ""
                                    }
                                }
                            )
                        )
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                viewModel.addTodo(newTodoText)
                                newTodoText = ""
                            },
                            enabled = newTodoText.isNotBlank()
                        ) {
                            Text("Toevoegen")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            CategoryTabs(
                categories = categories,
                selectedId = selectedId,
                onSelect = { viewModel.selectCategory(it) },
                onAdd = { showAddCategoryDialog = true }
            )
            TodoList(
                todos = todos,
                onToggle = { viewModel.toggleTodo(it) },
                onEdit = { todoPendingEdit = it },
                onOpenDetails = { todoPendingDetails = it },
                onDelete = { viewModel.deleteTodo(it) },
                onMove = { from, to -> viewModel.moveTodo(from, to) }
            )
        }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { name -> viewModel.addCategory(name) }
        )
    }

    val pendingDelete = categoryPendingDelete
    if (pendingDelete != null) {
        val category = categories.firstOrNull { it.id == pendingDelete }
        ConfirmDeleteCategoryDialog(
            categoryName = category?.name ?: "",
            onDismiss = { categoryPendingDelete = null },
            onConfirm = {
                viewModel.deleteCategory(pendingDelete)
                categoryPendingDelete = null
            }
        )
    }

    val editingTodo = todoPendingEdit
    if (editingTodo != null) {
        EditTodoDialog(
            todo = editingTodo,
            onDismiss = { todoPendingEdit = null },
            onConfirm = { title -> viewModel.renameTodo(editingTodo.id, title) }
        )
    }

    val detailsTodo = todoPendingDetails
    if (detailsTodo != null) {
        TodoDetailsDialog(
            todo = detailsTodo,
            onDismiss = { todoPendingDetails = null },
            onConfirm = { details -> viewModel.updateTodoDetails(detailsTodo.id, details) }
        )
    }
}

@Composable
private fun CategoryTabs(
    categories: List<CategoryEntity>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onAdd: () -> Unit
) {
    if (categories.isEmpty()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Nog geen categorieen. Voeg er een toe met +",
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            )
            IconButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Categorie toevoegen")
            }
        }
        return
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        val selectedTabIndex = categories.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.weight(1f),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface,
            edgePadding = 8.dp,
            indicator = { tabPositions ->
                if (tabPositions.isNotEmpty()) {
                    val safeTabIndex = selectedTabIndex.coerceIn(0, tabPositions.lastIndex)
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[safeTabIndex])
                    )
                }
            }
        ) {
            categories.forEach { category ->
                Tab(
                    selected = category.id == selectedId,
                    onClick = { onSelect(category.id) },
                    text = { Text(category.name, maxLines = 1) }
                )
            }
        }
        IconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = "Categorie toevoegen")
        }
    }
}

@Composable
private fun TodoList(
    todos: List<TodoEntity>,
    onToggle: (TodoEntity) -> Unit,
    onEdit: (TodoEntity) -> Unit,
    onOpenDetails: (TodoEntity) -> Unit,
    onDelete: (TodoEntity) -> Unit,
    onMove: (Int, Int) -> Unit
) {
    val itemHeightPx = with(LocalDensity.current) { TodoRowHeight.toPx() }
    var draggedIndex by remember { mutableIntStateOf(-1) }
    var targetIndex by remember { mutableIntStateOf(-1) }
    var dragOffset by remember { mutableFloatStateOf(0f) }

    if (todos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Nog geen acties in deze categorie",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(items = todos, key = { _, todo -> todo.id }) { index, todo ->
            val offsetY = when {
                draggedIndex < 0 -> 0f
                index == draggedIndex -> dragOffset
                index > draggedIndex && index <= targetIndex -> -itemHeightPx
                index < draggedIndex && index >= targetIndex -> itemHeightPx
                else -> 0f
            }
            TodoRow(
                todo = todo,
                onToggle = { onToggle(todo) },
                onEdit = { onEdit(todo) },
                onOpenDetails = { onOpenDetails(todo) },
                onDelete = { onDelete(todo) },
                modifier = Modifier
                    .offset { IntOffset(0, offsetY.roundToInt()) }
                    .zIndex(if (index == draggedIndex) 1f else 0f)
                    .background(
                        if (index == draggedIndex) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            Color.Transparent
                        }
                    ),
                dragHandleModifier = Modifier.pointerInput(index, todos.size) {
                    detectDragGestures(
                        onDragStart = {
                            draggedIndex = index
                            targetIndex = index
                            dragOffset = 0f
                        },
                        onDrag = { _, delta ->
                            dragOffset += delta.y
                            targetIndex = (index + (dragOffset / itemHeightPx).roundToInt())
                                .coerceIn(0, todos.lastIndex)
                        },
                        onDragEnd = {
                            if (draggedIndex >= 0 && targetIndex != draggedIndex) {
                                onMove(draggedIndex, targetIndex)
                            }
                            draggedIndex = -1
                            targetIndex = -1
                            dragOffset = 0f
                        },
                        onDragCancel = {
                            draggedIndex = -1
                            targetIndex = -1
                            dragOffset = 0f
                        }
                    )
                }
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun TodoRow(
    todo: TodoEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onOpenDetails: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier = Modifier
) {
    var actionMenuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(TodoRowHeight)
            .clickable(onClick = onOpenDetails)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = todo.isDone, onCheckedChange = { onToggle() })
        Text(
            text = todo.title,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (todo.isDone) TextDecoration.LineThrough else TextDecoration.None,
            color = if (todo.isDone) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )
        if (todo.details.isNotBlank()) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = "Blad met details",
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(4.dp))
        }
        Box {
            IconButton(onClick = { actionMenuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Actiemenu")
            }
            DropdownMenu(
                expanded = actionMenuOpen,
                onDismissRequest = { actionMenuOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Omschrijving bewerken") },
                    onClick = {
                        actionMenuOpen = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Verwijderen") },
                    onClick = {
                        actionMenuOpen = false
                        onDelete()
                    }
                )
            }
        }
        Box(
            modifier = dragHandleModifier
                .fillMaxHeight()
                .width(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.DragHandle,
                contentDescription = "Versleep om te prioriteren",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nieuwe categorie") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Naam") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(name)
                    onDismiss()
                },
                enabled = name.isNotBlank()
            ) {
                Text("Toevoegen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}

@Composable
private fun EditTodoDialog(
    todo: TodoEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var title by remember(todo.id) { mutableStateOf(todo.title) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Omschrijving bewerken") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Omschrijving") },
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(title)
                    onDismiss()
                },
                enabled = title.isNotBlank()
            ) {
                Text("Opslaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}

@Composable
private fun TodoDetailsDialog(
    todo: TodoEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var details by remember(todo.id) { mutableStateOf(todo.details) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = todo.title,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            OutlinedTextField(
                value = details,
                onValueChange = { details = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Details") },
                placeholder = { Text("Bijvoorbeeld een notitie, adres of herinnering") },
                minLines = 4,
                maxLines = 8
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(details)
                    onDismiss()
                }
            ) {
                Text("Opslaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}

@Composable
private fun ConfirmDeleteCategoryDialog(
    categoryName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Categorie verwijderen") },
        text = {
            Text("Weet je zeker dat je '$categoryName' en alle bijbehorende acties wilt verwijderen?")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Verwijderen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuleren")
            }
        }
    )
}
