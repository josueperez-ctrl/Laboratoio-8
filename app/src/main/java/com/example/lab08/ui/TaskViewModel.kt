package com.example.lab08.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.lab08.data.Task
import com.example.lab08.data.TaskDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter {
    ALL, PENDING, COMPLETED
}

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val draft: String = "",
    val busy: Boolean = false,
    val loading: Boolean = true,
    val message: String? = null,
    val filter: TaskFilter = TaskFilter.ALL
)

sealed interface TaskEvent {
    data class DraftChanged(val text: String) : TaskEvent
    data class Toggle(val id: Int) : TaskEvent
    data class Edit(val id: Int, val newDescription: String) : TaskEvent
    data class Delete(val id: Int) : TaskEvent
    data object Add : TaskEvent
    data object DeleteAll : TaskEvent
    data class FilterChanged(val filter: TaskFilter) : TaskEvent
}

class TaskViewModel(private val dao: TaskDao) : ViewModel() {
    private val form = MutableStateFlow(TaskUiState())
    private val tasks = dao.observeTasks().catch {
        form.value = form.value.copy(message = "No se pudo leer la lista.")
        emit(emptyList())
    }

    val uiState: StateFlow<TaskUiState> = combine(tasks, form) { records, state ->
        state.copy(tasks = records, loading = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskUiState())

    fun onEvent(event: TaskEvent) {
        if (form.value.busy) return
        when (event) {
            is TaskEvent.DraftChanged -> form.value = form.value.copy(draft = event.text)
            is TaskEvent.FilterChanged -> form.value = form.value.copy(filter = event.filter)
            TaskEvent.Add -> {
                val description = form.value.draft.trim()
                if (description.isEmpty()) return
                write("No se pudo agregar la tarea.") {
                    dao.insertTask(Task(description = description))
                    form.value = form.value.copy(draft = "")
                }
            }
            is TaskEvent.Toggle -> write("No se pudo cambiar el estado.") {
                dao.toggleCompletion(event.id)
            }
            is TaskEvent.Edit -> {
                val description = event.newDescription.trim()
                if (description.isEmpty()) return
                write("No se pudo editar la tarea.") {
                    dao.updateTask(event.id, description)
                }
            }
            is TaskEvent.Delete -> write("No se pudo eliminar la tarea.") {
                dao.deleteTask(event.id)
            }
            TaskEvent.DeleteAll -> write("No se pudieron eliminar las tareas.") {
                dao.deleteAllTasks()
            }
        }
    }

    private fun write(error: String, action: suspend () -> Unit) {
        form.value = form.value.copy(busy = true, message = null)
        viewModelScope.launch {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                form.value = form.value.copy(message = error)
            } finally {
                form.value = form.value.copy(busy = false)
            }
        }
    }

    companion object {
        fun factory(dao: TaskDao) = viewModelFactory {
            initializer { TaskViewModel(dao) }
        }
    }
}
