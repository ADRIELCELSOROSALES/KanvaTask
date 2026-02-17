package com.kanvatask.app.domain.usecase

import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.repository.TaskRepository

class UpdateTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(task: Task) {
        repository.saveTask(task.copy(updatedAt = System.currentTimeMillis()))
    }
}
