package com.kanvatask.app.domain.usecase

import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.repository.TaskRepository

class GetTasksUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(): List<Task> = repository.getAllTasks()
}
