package com.example.lab08.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TaskScreen(state: TaskUiState, onEvent: (TaskEvent) -> Unit) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    Scaffold { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets).imePadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("Mis tareas", style = MaterialTheme.typography.headlineMedium) }
            item {
                OutlinedTextField(
                    value = state.draft,
                    onValueChange = { onEvent(TaskEvent.DraftChanged(it)) },
                    label = { Text("Nueva tarea") },
                    enabled = !state.busy,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = { onEvent(TaskEvent.Add) },
                    enabled = !state.busy && !state.loading && state.draft.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Agregar tarea") }
            }
            state.message?.let { message ->
                item { Text(message, color = MaterialTheme.colorScheme.error) }
            }
            if (state.loading) {
                item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            } else if (state.tasks.isEmpty() && state.message == null) {
                item { Text("Aún no hay tareas.") }
            }
            items(state.tasks, key = { it.id }) { task ->
                Card(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(task.description, modifier = Modifier.weight(1f))
                        OutlinedButton(
                            enabled = !state.busy,
                            onClick = { onEvent(TaskEvent.Toggle(task.id)) }
                        ) { Text(if (task.isCompleted) "Completada" else "Pendiente") }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    enabled = !state.busy && state.tasks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Eliminar todas las tareas") }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Eliminar todas las tareas") },
            text = { Text("Se borrarán las tareas pendientes y completadas.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onEvent(TaskEvent.DeleteAll)
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") }
            }
        )
    }
}
