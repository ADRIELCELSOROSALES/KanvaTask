package com.kanvatask.app.domain.model

data class Task(
    val id: String,
    val title: String,
    val status: TaskStatus,
    val textContent: String,
    val subtasks: List<Subtask>,
    val drawingStrokes: List<DrawStroke>,
    val createdAt: Long,
    val updatedAt: Long
)
