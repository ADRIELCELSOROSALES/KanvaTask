package com.kanvatask.app.presentation.ui.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.kanvatask.app.presentation.state.CanvasToolbarState
import com.kanvatask.app.presentation.state.DrawPointUi
import com.kanvatask.app.presentation.state.DrawStrokeUi

@Composable
fun DrawingCanvas(
    strokes: List<DrawStrokeUi>,
    toolbarState: CanvasToolbarState,
    onStrokeAdded: (DrawStrokeUi) -> Unit,
    onStrokeErased: (Int) -> Unit,
    isInteractive: Boolean,
    modifier: Modifier = Modifier
) {
    var currentPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val inputModifier = if (isInteractive) {
        Modifier.pointerInput(toolbarState) {
            detectDragGestures(
                onDragStart = { offset ->
                    if (toolbarState.isErasing) {
                        val hitIndex = findStrokeAtPoint(strokes, offset)
                        if (hitIndex >= 0) onStrokeErased(hitIndex)
                    } else {
                        currentPoints = listOf(offset)
                    }
                },
                onDrag = { change, _ ->
                    change.consume()
                    if (toolbarState.isErasing) {
                        val hitIndex = findStrokeAtPoint(strokes, change.position)
                        if (hitIndex >= 0) onStrokeErased(hitIndex)
                    } else {
                        currentPoints = currentPoints + change.position
                    }
                },
                onDragEnd = {
                    if (!toolbarState.isErasing && currentPoints.size >= 2) {
                        onStrokeAdded(
                            DrawStrokeUi(
                                points = currentPoints.map { DrawPointUi(it.x, it.y) },
                                color = toolbarState.selectedColor,
                                strokeWidth = toolbarState.strokeWidth
                            )
                        )
                    }
                    currentPoints = emptyList()
                }
            )
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .then(inputModifier)
    ) {
        strokes.forEach { stroke ->
            if (stroke.points.size >= 2) {
                val path = Path().apply {
                    moveTo(stroke.points[0].x, stroke.points[0].y)
                    for (i in 1 until stroke.points.size) {
                        lineTo(stroke.points[i].x, stroke.points[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = Color(stroke.color),
                    style = Stroke(
                        width = stroke.strokeWidth,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        if (currentPoints.size >= 2) {
            val path = Path().apply {
                moveTo(currentPoints[0].x, currentPoints[0].y)
                for (i in 1 until currentPoints.size) {
                    lineTo(currentPoints[i].x, currentPoints[i].y)
                }
            }
            drawPath(
                path = path,
                color = Color(toolbarState.selectedColor),
                style = Stroke(
                    width = toolbarState.strokeWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

private fun findStrokeAtPoint(strokes: List<DrawStrokeUi>, point: Offset): Int {
    val threshold = 12f
    for (i in strokes.indices.reversed()) {
        for (p in strokes[i].points) {
            val dx = p.x - point.x
            val dy = p.y - point.y
            if (dx * dx + dy * dy <= threshold * threshold) {
                return i
            }
        }
    }
    return -1
}
