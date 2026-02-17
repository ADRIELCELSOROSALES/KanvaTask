package com.kanvatask.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.kanvatask.app.di.AppModule
import com.kanvatask.app.presentation.ui.board.BoardScreen
import com.kanvatask.app.presentation.ui.board.CreateTaskDialog
import com.kanvatask.app.presentation.ui.detail.TaskDetailPanel
import com.kanvatask.app.presentation.ui.theme.KanvaTaskTheme

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KanvaTask",
        state = WindowState(size = DpSize(1200.dp, 800.dp))
    ) {
        val viewModel = remember { AppModule.provideBoardViewModel() }
        val uiState by viewModel.uiState.collectAsState()

        KanvaTaskTheme {
            Box(Modifier.fillMaxSize()) {
                BoardScreen(
                    state = uiState,
                    onTaskClicked = viewModel::onTaskCardClicked,
                    onCreateTaskClicked = viewModel::onCreateTaskRequested
                )

                if (uiState.showCreateDialog) {
                    CreateTaskDialog(
                        onConfirm = viewModel::onCreateTask,
                        onDismiss = viewModel::onCreateDialogDismissed
                    )
                }

                uiState.selectedTask?.let { detail ->
                    TaskDetailPanel(
                        detail = detail,
                        onTitleChanged = viewModel::onTitleChanged,
                        onTextContentChanged = viewModel::onTextContentChanged,
                        onStatusChanged = viewModel::onStatusChanged,
                        onSubtaskAdded = viewModel::onSubtaskAdded,
                        onSubtaskToggled = viewModel::onSubtaskToggled,
                        onSubtaskDeleted = viewModel::onSubtaskDeleted,
                        onStrokeAdded = viewModel::onStrokeAdded,
                        onStrokeErased = viewModel::onStrokeErased,
                        onCanvasCleared = viewModel::onCanvasCleared,
                        onDeleteTask = { viewModel.onDeleteTask(detail.id) },
                        onDismiss = viewModel::onDetailDismissed
                    )
                }
            }
        }
    }
}
