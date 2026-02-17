package com.kanvatask.app.data.repository

import com.kanvatask.app.data.local.LocalTaskDataSource
import com.kanvatask.app.data.mapper.toDomain
import com.kanvatask.app.data.mapper.toDto
import com.kanvatask.app.domain.model.Task
import com.kanvatask.app.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepositoryImpl(
    private val localDataSource: LocalTaskDataSource
) : TaskRepository {

    override suspend fun getAllTasks(): List<Task> = withContext(Dispatchers.IO) {
        localDataSource.loadAll().map { it.toDomain() }
    }

    override suspend fun getTaskById(id: String): Task? = withContext(Dispatchers.IO) {
        localDataSource.loadAll().find { it.id == id }?.toDomain()
    }

    override suspend fun saveTask(task: Task) = withContext(Dispatchers.IO) {
        localDataSource.save(task.toDto())
    }

    override suspend fun deleteTask(id: String) = withContext(Dispatchers.IO) {
        localDataSource.delete(id)
    }
}
