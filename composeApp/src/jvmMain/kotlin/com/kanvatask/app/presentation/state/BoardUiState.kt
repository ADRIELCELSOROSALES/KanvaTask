package com.kanvatask.app.presentation.state

import com.kanvatask.app.domain.model.TaskStatus

data class BoardUiState(
    val pendingTasks: List<TaskUi> = emptyList(),
    val inProgressTasks: List<TaskUi> = emptyList(),
    val doneTasks: List<TaskUi> = emptyList(),
    val selectedTask: TaskDetailUi? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showCreateDialog: Boolean = false
)

enum class NoteMode { WRITE, DRAW }

data class TaskUi(
    val id: String,
    val title: String,
    val status: TaskStatus,
    val subtaskCount: Int,
    val completedSubtaskCount: Int,
    val textContent: String = "",
    val drawingStrokes: List<DrawStrokeUi> = emptyList()
)

data class TaskDetailUi(
    val id: String,
    val title: String,
    val status: TaskStatus,
    val textContent: String,
    val subtasks: List<SubtaskUi>,
    val drawingStrokes: List<DrawStrokeUi>
)

data class SubtaskUi(
    val id: String,
    val text: String,
    val isChecked: Boolean
)

data class DrawStrokeUi(
    val points: List<DrawPointUi>,
    val color: Long,
    val strokeWidth: Float
)

data class DrawPointUi(
    val x: Float,
    val y: Float
)

data class CanvasToolbarState(
    val selectedColor: Long = 0xFF000000,
    val strokeWidth: Float = 3f,
    val isErasing: Boolean = false,
    val noteMode: NoteMode = NoteMode.WRITE
)
