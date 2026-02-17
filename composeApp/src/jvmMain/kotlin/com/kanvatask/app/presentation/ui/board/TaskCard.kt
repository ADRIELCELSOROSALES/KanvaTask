package com.kanvatask.app.presentation.ui.board

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kanvatask.app.presentation.state.DrawStrokeUi
import com.kanvatask.app.presentation.state.TaskUi
import com.kanvatask.app.presentation.ui.theme.CardBackground
import com.kanvatask.app.presentation.ui.theme.CardHover
import com.kanvatask.app.presentation.ui.theme.OnSurfaceVariant
import com.kanvatask.app.presentation.ui.theme.StickyNoteBackground

private const val DETAIL_NOTE_WIDTH_PX = 672f
private const val DETAIL_NOTE_HEIGHT_PX = 300f

@Composable
fun TaskCard(
    task: TaskUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isHovered) CardHover else CardBackground)
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = task.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )

        if (task.textContent.isNotEmpty() || task.drawingStrokes.isNotEmpty()) {
            NotePreview(
                textContent = task.textContent,
                strokes = task.drawingStrokes,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        if (task.subtaskCount > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${task.completedSubtaskCount}/${task.subtaskCount}",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NotePreview(
    textContent: String,
    strokes: List<DrawStrokeUi>,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.background(StickyNoteBackground)) {
        if (textContent.isNotEmpty()) {
            Text(
                text = textContent,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 7.sp,
                    lineHeight = 9.sp,
                    color = Color(0xFF555555)
                ),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
        }

        if (strokes.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scaleX = size.width / DETAIL_NOTE_WIDTH_PX
                val scaleY = size.height / DETAIL_NOTE_HEIGHT_PX

                strokes.forEach { stroke ->
                    if (stroke.points.size >= 2) {
                        val path = Path().apply {
                            moveTo(
                                stroke.points[0].x * scaleX,
                                stroke.points[0].y * scaleY
                            )
                            for (i in 1 until stroke.points.size) {
                                lineTo(
                                    stroke.points[i].x * scaleX,
                                    stroke.points[i].y * scaleY
                                )
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(stroke.color),
                            style = Stroke(
                                width = (stroke.strokeWidth * scaleX).coerceAtLeast(0.5f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}
