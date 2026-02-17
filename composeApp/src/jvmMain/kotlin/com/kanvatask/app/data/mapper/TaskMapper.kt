package com.kanvatask.app.data.mapper

import com.kanvatask.app.data.dto.DrawPointDto
import com.kanvatask.app.data.dto.DrawStrokeDto
import com.kanvatask.app.data.dto.SubtaskDto
import com.kanvatask.app.data.dto.TaskDto
import com.kanvatask.app.domain.model.DrawPoint
import com.kanvatask.app.domain.model.DrawStroke
import com.kanvatask.app.domain.model.Subtask
import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.model.TaskStatus

fun TaskDto.toDomain(): Task = Task(
    id = id,
    title = title,
    status = try {
        TaskStatus.valueOf(status)
    } catch (_: IllegalArgumentException) {
        TaskStatus.PENDING
    },
    textContent = textContent,
    subtasks = subtasks.map { it.toDomain() },
    drawingStrokes = drawingStrokes.map { it.toDomain() },
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Task.toDto(): TaskDto = TaskDto(
    id = id,
    title = title,
    status = status.name,
    textContent = textContent,
    subtasks = subtasks.map { it.toDto() },
    drawingStrokes = drawingStrokes.map { it.toDto() },
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun SubtaskDto.toDomain(): Subtask = Subtask(
    id = id,
    text = text,
    isChecked = isChecked
)

private fun Subtask.toDto(): SubtaskDto = SubtaskDto(
    id = id,
    text = text,
    isChecked = isChecked
)

private fun DrawStrokeDto.toDomain(): DrawStroke = DrawStroke(
    points = points.map { DrawPoint(it.x, it.y) },
    color = color,
    strokeWidth = strokeWidth
)

private fun DrawStroke.toDto(): DrawStrokeDto = DrawStrokeDto(
    points = points.map { DrawPointDto(it.x, it.y) },
    color = color,
    strokeWidth = strokeWidth
)
