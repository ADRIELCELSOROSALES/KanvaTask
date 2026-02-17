package com.kanvatask.app.presentation.ui.board

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kanvatask.app.presentation.state.BoardUiState
import com.kanvatask.app.presentation.ui.theme.PrimaryBlue
import com.kanvatask.app.presentation.ui.theme.SecondaryTeal
import com.kanvatask.app.presentation.ui.theme.SuccessGreen

@Composable
fun BoardScreen(
    state: BoardUiState,
    onTaskClicked: (String) -> Unit,
    onCreateTaskClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "KanvaTask",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = onCreateTaskClicked,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("+ Nueva tarea")
            }
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 0.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KanbanColumn(
                    title = "Pendiente",
                    accentColor = PrimaryBlue,
                    tasks = state.pendingTasks,
                    onTaskClicked = onTaskClicked,
                    modifier = Modifier.weight(1f)
                )
                KanbanColumn(
                    title = "En Proceso",
                    accentColor = SecondaryTeal,
                    tasks = state.inProgressTasks,
                    onTaskClicked = onTaskClicked,
                    modifier = Modifier.weight(1f)
                )
                KanbanColumn(
                    title = "Finalizada",
                    accentColor = SuccessGreen,
                    tasks = state.doneTasks,
                    onTaskClicked = onTaskClicked,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
