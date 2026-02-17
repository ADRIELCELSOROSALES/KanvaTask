package com.kanvatask.app.presentation.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanvatask.app.domain.model.TaskStatus
import com.kanvatask.app.presentation.state.CanvasToolbarState
import com.kanvatask.app.presentation.state.DrawStrokeUi
import com.kanvatask.app.presentation.state.NoteMode
import com.kanvatask.app.presentation.state.TaskDetailUi
import com.kanvatask.app.presentation.ui.theme.ErrorRed
import com.kanvatask.app.presentation.ui.theme.PrimaryBlue
import com.kanvatask.app.presentation.ui.theme.SecondaryTeal
import com.kanvatask.app.presentation.ui.theme.StickyNoteBackground
import com.kanvatask.app.presentation.ui.theme.SuccessGreen

@Composable
fun TaskDetailPanel(
    detail: TaskDetailUi,
    onTitleChanged: (String) -> Unit,
    onTextContentChanged: (String) -> Unit,
    onStatusChanged: (TaskStatus) -> Unit,
    onSubtaskAdded: (String) -> Unit,
    onSubtaskToggled: (String) -> Unit,
    onSubtaskDeleted: (String) -> Unit,
    onStrokeAdded: (DrawStrokeUi) -> Unit,
    onStrokeErased: (Int) -> Unit,
    onCanvasCleared: () -> Unit,
    onDeleteTask: () -> Unit,
    onDismiss: () -> Unit
) {
    var canvasToolbar by remember { mutableStateOf(CanvasToolbarState()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.7f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth(0.9f)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = detail.title,
                    onValueChange = onTitleChanged,
                    label = { Text("Titulo") },
                    textStyle = MaterialTheme.typography.titleLarge,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Status chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip("Pendiente", TaskStatus.PENDING, detail.status, PrimaryBlue, onStatusChanged)
                    StatusChip("En Proceso", TaskStatus.IN_PROGRESS, detail.status, SecondaryTeal, onStatusChanged)
                    StatusChip("Finalizada", TaskStatus.DONE, detail.status, SuccessGreen, onStatusChanged)
                }

                // Toolbar with write/draw toggle
                CanvasToolbar(
                    state = canvasToolbar,
                    onColorSelected = { color ->
                        canvasToolbar = canvasToolbar.copy(selectedColor = color, isErasing = false)
                    },
                    onStrokeWidthSelected = { width ->
                        canvasToolbar = canvasToolbar.copy(strokeWidth = width)
                    },
                    onEraserToggled = {
                        canvasToolbar = canvasToolbar.copy(isErasing = !canvasToolbar.isErasing)
                    },
                    onClearAll = onCanvasCleared,
                    onNoteModeToggled = {
                        val newMode = if (canvasToolbar.noteMode == NoteMode.WRITE) NoteMode.DRAW else NoteMode.WRITE
                        canvasToolbar = canvasToolbar.copy(noteMode = newMode, isErasing = false)
                    }
                )

                // Sticky note surface — text + drawing layered
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 300.dp)
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .background(StickyNoteBackground, RoundedCornerShape(8.dp))
                ) {
                    // Layer 1: Text
                    BasicTextField(
                        value = detail.textContent,
                        onValueChange = onTextContentChanged,
                        enabled = canvasToolbar.noteMode == NoteMode.WRITE,
                        textStyle = TextStyle(
                            color = Color(0xFF333333),
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        ),
                        cursorBrush = SolidColor(Color(0xFF333333)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 300.dp)
                            .padding(16.dp),
                        decorationBox = { innerTextField ->
                            Box {
                                if (detail.textContent.isEmpty() && canvasToolbar.noteMode == NoteMode.WRITE) {
                                    Text(
                                        text = "Escribe tus notas aqui...",
                                        color = Color(0xFF999999),
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    // Layer 2: Drawing canvas (transparent overlay)
                    DrawingCanvas(
                        strokes = detail.drawingStrokes,
                        toolbarState = canvasToolbar,
                        onStrokeAdded = onStrokeAdded,
                        onStrokeErased = onStrokeErased,
                        isInteractive = canvasToolbar.noteMode == NoteMode.DRAW,
                        modifier = Modifier
                            .matchParentSize()
                    )
                }

                // Subtasks
                SubtaskList(
                    subtasks = detail.subtasks,
                    onSubtaskAdded = onSubtaskAdded,
                    onSubtaskToggled = onSubtaskToggled,
                    onSubtaskDeleted = onSubtaskDeleted
                )

                Spacer(Modifier.height(8.dp))

                // Delete button
                Button(
                    onClick = onDeleteTask,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Eliminar tarea")
                }
            }
        }
    }
}

@Composable
private fun StatusChip(
    label: String,
    status: TaskStatus,
    currentStatus: TaskStatus,
    activeColor: Color,
    onStatusChanged: (TaskStatus) -> Unit
) {
    FilterChip(
        selected = currentStatus == status,
        onClick = { onStatusChanged(status) },
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = activeColor.copy(alpha = 0.2f),
            selectedLabelColor = activeColor
        )
    )
}
