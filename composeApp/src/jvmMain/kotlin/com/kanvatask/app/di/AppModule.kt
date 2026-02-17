package com.kanvatask.app.di

import com.kanvatask.app.data.local.LocalTaskDataSource
import com.kanvatask.app.data.repository.TaskRepositoryImpl
import com.kanvatask.app.domain.repository.TaskRepository
import com.kanvatask.app.domain.usecase.CreateTaskUseCase
import com.kanvatask.app.domain.usecase.DeleteTaskUseCase
import com.kanvatask.app.domain.usecase.GetTasksUseCase
import com.kanvatask.app.domain.usecase.UpdateTaskUseCase
import com.kanvatask.app.presentation.viewmodel.BoardViewModel

object AppModule {

    private val localDataSource: LocalTaskDataSource by lazy { LocalTaskDataSource() }

    private val taskRepository: TaskRepository by lazy { TaskRepositoryImpl(localDataSource) }

    private val getTasksUseCase: GetTasksUseCase by lazy { GetTasksUseCase(taskRepository) }
    private val createTaskUseCase: CreateTaskUseCase by lazy { CreateTaskUseCase(taskRepository) }
    private val updateTaskUseCase: UpdateTaskUseCase by lazy { UpdateTaskUseCase(taskRepository) }
    private val deleteTaskUseCase: DeleteTaskUseCase by lazy { DeleteTaskUseCase(taskRepository) }

    fun provideBoardViewModel(): BoardViewModel = BoardViewModel(
        getTasksUseCase = getTasksUseCase,
        createTaskUseCase = createTaskUseCase,
        updateTaskUseCase = updateTaskUseCase,
        deleteTaskUseCase = deleteTaskUseCase
    )
}
