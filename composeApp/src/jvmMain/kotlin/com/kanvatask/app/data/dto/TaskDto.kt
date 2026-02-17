package com.kanvatask.app.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val status: String,
    val textContent: String,
    val subtasks: List<SubtaskDto>,
    val drawingStrokes: List<DrawStrokeDto>,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class SubtaskDto(
    val id: String,
    val text: String,
    val isChecked: Boolean
)

@Serializable
data class DrawStrokeDto(
    val points: List<DrawPointDto>,
    val color: Long,
    val strokeWidth: Float
)

@Serializable
data class DrawPointDto(
    val x: Float,
    val y: Float
)
