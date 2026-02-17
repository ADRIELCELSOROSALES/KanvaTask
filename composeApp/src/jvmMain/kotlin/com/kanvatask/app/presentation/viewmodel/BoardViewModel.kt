package com.kanvatask.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kanvatask.app.domain.model.DrawPoint
import com.kanvatask.app.domain.model.DrawStroke
import com.kanvatask.app.domain.model.Subtask
import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.model.TaskStatus
import com.kanvatask.app.domain.usecase.CreateTaskUseCase
import com.kanvatask.app.domain.usecase.DeleteTaskUseCase
import com.kanvatask.app.domain.usecase.GetTasksUseCase
import com.kanvatask.app.domain.usecase.UpdateTaskUseCase
import com.kanvatask.app.presentation.state.BoardUiState
import com.kanvatask.app.presentation.state.DrawPointUi
import com.kanvatask.app.presentation.state.DrawStrokeUi
import com.kanvatask.app.presentation.state.SubtaskUi
import com.kanvatask.app.presentation.state.TaskDetailUi
import com.kanvatask.app.presentation.state.TaskUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class BoardViewModel(
    private val getTasksUseCase: GetTasksUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(BoardUiState())
    val uiState: StateFlow<BoardUiState> = _uiState.asStateFlow()

    private var allTasks: List<Task> = emptyList()

    init {
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                allTasks = getTasksUseCase()
                refreshBoard()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onCreateTaskRequested() {
        _uiState.update { it.copy(showCreateDialog = true) }
    }

    fun onCreateDialogDismissed() {
        _uiState.update { it.copy(showCreateDialog = false) }
    }

    fun onCreateTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            try {
                val task = createTaskUseCase(title.trim())
                allTasks = allTasks + task
                refreshBoard()
                _uiState.update { it.copy(showCreateDialog = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun onTaskCardClicked(taskId: String) {
        val task = allTasks.find { it.id == taskId } ?: return
        _uiState.update { it.copy(selectedTask = task.toDetailUi()) }
    }

    fun onDetailDismissed() {
        val selected = _uiState.value.selectedTask ?: return
        saveCurrentDetail(selected)
        _uiState.update { it.copy(selectedTask = null) }
    }

    fun onStatusChanged(newStatus: TaskStatus) {
        val selected = _uiState.value.selectedTask ?: return
        val updated = selected.copy(status = newStatus)
        _uiState.update { it.copy(selectedTask = updated) }
        saveCurrentDetail(updated)
    }

    fun onTitleChanged(newTitle: String) {
        val selected = _uiState.value.selectedTask ?: return
        _uiState.update { it.copy(selectedTask = selected.copy(title = newTitle)) }
    }

    fun onTextContentChanged(newText: String) {
        val selected = _uiState.value.selectedTask ?: return
        _uiState.update { it.copy(selectedTask = selected.copy(textContent = newText)) }
    }

    fun onSubtaskAdded(text: String) {
        if (text.isBlank()) return
        val selected = _uiState.value.selectedTask ?: return
        val newSubtask = SubtaskUi(
            id = UUID.randomUUID().toString(),
            text = text.trim(),
            isChecked = false
        )
        _uiState.update {
            it.copy(selectedTask = selected.copy(subtasks = selected.subtasks + newSubtask))
        }
    }

    fun onSubtaskToggled(subtaskId: String) {
        val selected = _uiState.value.selectedTask ?: return
        val updatedSubtasks = selected.subtasks.map {
            if (it.id == subtaskId) it.copy(isChecked = !it.isChecked) else it
        }
        _uiState.update { it.copy(selectedTask = selected.copy(subtasks = updatedSubtasks)) }
    }

    fun onSubtaskDeleted(subtaskId: String) {
        val selected = _uiState.value.selectedTask ?: return
        val updatedSubtasks = selected.subtasks.filter { it.id != subtaskId }
        _uiState.update { it.copy(selectedTask = selected.copy(subtasks = updatedSubtasks)) }
    }

    fun onStrokeAdded(stroke: DrawStrokeUi) {
        val selected = _uiState.value.selectedTask ?: return
        _uiState.update {
            it.copy(selectedTask = selected.copy(drawingStrokes = selected.drawingStrokes + stroke))
        }
    }

    fun onStrokeErased(index: Int) {
        val selected = _uiState.value.selectedTask ?: return
        val updatedStrokes = selected.drawingStrokes.toMutableList().apply { removeAt(index) }
        _uiState.update { it.copy(selectedTask = selected.copy(drawingStrokes = updatedStrokes)) }
    }

    fun onCanvasCleared() {
        val selected = _uiState.value.selectedTask ?: return
        _uiState.update { it.copy(selectedTask = selected.copy(drawingStrokes = emptyList())) }
    }

    fun onDeleteTask(taskId: String) {
        viewModelScope.launch {
            try {
                deleteTaskUseCase(taskId)
                allTasks = allTasks.filter { it.id != taskId }
                _uiState.update { it.copy(selectedTask = null) }
                refreshBoard()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun saveCurrentDetail(detail: TaskDetailUi) {
        val existingTask = allTasks.find { it.id == detail.id } ?: return
        val updatedTask = existingTask.copy(
            title = detail.title,
            status = detail.status,
            textContent = detail.textContent,
            subtasks = detail.subtasks.map { Subtask(it.id, it.text, it.isChecked) },
            drawingStrokes = detail.drawingStrokes.map { stroke ->
                DrawStroke(
                    points = stroke.points.map { DrawPoint(it.x, it.y) },
                    color = stroke.color,
                    strokeWidth = stroke.strokeWidth
                )
            }
        )
        allTasks = allTasks.map { if (it.id == updatedTask.id) updatedTask else it }
        refreshBoard()
        viewModelScope.launch {
            try {
                updateTaskUseCase(updatedTask)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun refreshBoard() {
        _uiState.update { state ->
            state.copy(
                pendingTasks = allTasks.filter { it.status == TaskStatus.PENDING }.map { it.toCardUi() },
                inProgressTasks = allTasks.filter { it.status == TaskStatus.IN_PROGRESS }.map { it.toCardUi() },
                doneTasks = allTasks.filter { it.status == TaskStatus.DONE }.map { it.toCardUi() },
                isLoading = false
            )
        }
    }

    private fun Task.toCardUi(): TaskUi = TaskUi(
        id = id,
        title = title,
        status = status,
        subtaskCount = subtasks.size,
        completedSubtaskCount = subtasks.count { it.isChecked },
        textContent = textContent,
        drawingStrokes = drawingStrokes.map { stroke ->
            DrawStrokeUi(
                points = stroke.points.map { DrawPointUi(it.x, it.y) },
                color = stroke.color,
                strokeWidth = stroke.strokeWidth
            )
        }
    )

    private fun Task.toDetailUi(): TaskDetailUi = TaskDetailUi(
        id = id,
        title = title,
        status = status,
        textContent = textContent,
        subtasks = subtasks.map { SubtaskUi(it.id, it.text, it.isChecked) },
        drawingStrokes = drawingStrokes.map { stroke ->
            DrawStrokeUi(
                points = stroke.points.map { DrawPointUi(it.x, it.y) },
                color = stroke.color,
                strokeWidth = stroke.strokeWidth
            )
        }
    )
}
