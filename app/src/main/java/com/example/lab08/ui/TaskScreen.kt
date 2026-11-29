package com.example.lab08.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab08.data.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(state: TaskUiState, onEvent: (TaskEvent) -> Unit) {
    var confirmDeleteAll by rememberSaveable { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var completedExpanded by rememberSaveable { mutableStateOf(true) }

    val filteredTasks = remember(state.tasks, state.filter) {
        when (state.filter) {
            TaskFilter.ALL -> state.tasks
            TaskFilter.PENDING -> state.tasks.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> state.tasks.filter { it.isCompleted }
        }
    }

    val pendingTasks = remember(filteredTasks, state.filter) {
        if (state.filter == TaskFilter.ALL) filteredTasks.filter { !it.isCompleted } else filteredTasks
    }
    val completedTasks = remember(filteredTasks, state.filter) {
        if (state.filter == TaskFilter.ALL) filteredTasks.filter { it.isCompleted } else emptyList()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.TaskAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                "Google Tasks",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                "Organiza tus pendientes",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Eliminar todas las tareas") },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null) },
                            onClick = {
                                showMenu = false
                                confirmDeleteAll = true
                            },
                            enabled = state.tasks.isNotEmpty()
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar tarea")
            }
        }
    ) { insets ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(insets)
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Filter Chips Bar (Google Tasks style tab filter)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = state.filter == TaskFilter.ALL,
                        onClick = { onEvent(TaskEvent.FilterChanged(TaskFilter.ALL)) },
                        label = { Text("Todas (${state.tasks.size})") }
                    )
                    FilterChip(
                        selected = state.filter == TaskFilter.PENDING,
                        onClick = { onEvent(TaskEvent.FilterChanged(TaskFilter.PENDING)) },
                        label = { Text("Pendientes (${state.tasks.count { !it.isCompleted }})") }
                    )
                    FilterChip(
                        selected = state.filter == TaskFilter.COMPLETED,
                        onClick = { onEvent(TaskEvent.FilterChanged(TaskFilter.COMPLETED)) },
                        label = { Text("Completadas (${state.tasks.count { it.isCompleted }})") }
                    )
                }
            }

            // Inline quick creation textfield
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = state.draft,
                            onValueChange = { onEvent(TaskEvent.DraftChanged(it)) },
                            placeholder = { Text("Agregar una tarea...") },
                            enabled = !state.busy,
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        )
                        IconButton(
                            onClick = { onEvent(TaskEvent.Add) },
                            enabled = !state.busy && !state.loading && state.draft.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Agregar",
                                tint = if (state.draft.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }

            // Error / Loading indicator
            state.message?.let { message ->
                item { Text(message, color = MaterialTheme.colorScheme.error) }
            }

            if (state.loading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            } else if (filteredTasks.isEmpty() && state.message == null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No hay tareas en esta categoría.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Pending Tasks or Filtered Items
            items(pendingTasks, key = { it.id }) { task ->
                TaskItemCard(
                    task = task,
                    busy = state.busy,
                    onToggle = { onEvent(TaskEvent.Toggle(task.id)) },
                    onEdit = { taskToEdit = task },
                    onDelete = { taskToDelete = task }
                )
            }

            // Completed Tasks Section (Google Tasks style expandable category)
            if (state.filter == TaskFilter.ALL && completedTasks.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { completedExpanded = !completedExpanded }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completadas (${completedTasks.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (completedExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Desplegar",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (completedExpanded) {
                    items(completedTasks, key = { it.id }) { task ->
                        TaskItemCard(
                            task = task,
                            busy = state.busy,
                            onToggle = { onEvent(TaskEvent.Toggle(task.id)) },
                            onEdit = { taskToEdit = task },
                            onDelete = { taskToDelete = task }
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog: Add Task
    if (showAddDialog) {
        var newDescription by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nueva tarea") },
            text = {
                OutlinedTextField(
                    value = newDescription,
                    onValueChange = { newDescription = it },
                    label = { Text("Detalles de la tarea") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newDescription.isNotBlank()) {
                            onEvent(TaskEvent.DraftChanged(newDescription))
                            onEvent(TaskEvent.Add)
                            showAddDialog = false
                        }
                    },
                    enabled = newDescription.isNotBlank()
                ) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Modal Dialog: Edit Task (Feature 1: Editar Tareas)
    taskToEdit?.let { task ->
        var editDescription by remember { mutableStateOf(task.description) }
        AlertDialog(
            onDismissRequest = { taskToEdit = null },
            title = { Text("Editar tarea") },
            text = {
                OutlinedTextField(
                    value = editDescription,
                    onValueChange = { editDescription = it },
                    label = { Text("Nombre / Descripción") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editDescription.isNotBlank()) {
                            onEvent(TaskEvent.Edit(task.id, editDescription))
                            taskToEdit = null
                        }
                    },
                    enabled = editDescription.isNotBlank()
                ) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { taskToEdit = null }) { Text("Cancelar") }
            }
        )
    }

    // Modal Dialog: Delete Individual Task (Feature 2: Eliminar Tareas)
    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Eliminar tarea") },
            text = { Text("¿Deseas eliminar la tarea \"${task.description}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEvent(TaskEvent.Delete(task.id))
                        taskToDelete = null
                    }
                ) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { taskToDelete = null }) { Text("Cancelar") }
            }
        )
    }

    // Modal Dialog: Delete All Tasks
    if (confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = { confirmDeleteAll = false },
            title = { Text("Eliminar todas las tareas") },
            text = { Text("Se borrarán todas las tareas guardadas.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDeleteAll = false
                        onEvent(TaskEvent.DeleteAll)
                    }
                ) { Text("Eliminar todas", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteAll = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun TaskItemCard(
    task: Task,
    busy: Boolean,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted)
                MaterialTheme.colorScheme.surfaceContainerLowest
            else
                MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (task.isCompleted) 0.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Google Tasks style circular checkbox icon
            IconButton(
                onClick = onToggle,
                enabled = !busy
            ) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (task.isCompleted) "Marcar como pendiente" else "Marcar como completada",
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Task text
            Text(
                text = task.description,
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = !busy) { onToggle() },
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (task.isCompleted)
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                else
                    MaterialTheme.colorScheme.onSurface
            )

            // Feature 1: Edit button
            IconButton(
                onClick = onEdit,
                enabled = !busy
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Editar tarea",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Feature 2: Delete individual button
            IconButton(
                onClick = onDelete,
                enabled = !busy
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar tarea",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}
