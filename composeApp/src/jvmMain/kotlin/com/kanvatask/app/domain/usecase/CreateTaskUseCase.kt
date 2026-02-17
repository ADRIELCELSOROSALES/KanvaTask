package com.kanvatask.app.domain.usecase

import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.model.TaskStatus
import com.kanvatask.app.domain.repository.TaskRepository
import java.util.UUID

class CreateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(title: String): Task {
        val now = System.currentTimeMillis()
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title,
            status = TaskStatus.PENDING,
            textContent = "",
            subtasks = emptyList(),
            drawingStrokes = emptyList(),
            createdAt = now,
            updatedAt = now
        )
        repository.saveTask(task)
        return task
    }
}
