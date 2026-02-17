package com.kanvatask.app.data.local

import com.kanvatask.app.data.dto.TaskDto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths

class LocalTaskDataSource(
    private val baseDir: Path = Paths.get(System.getProperty("user.home"), ".kanvatask", "tasks")
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    init {
        Files.createDirectories(baseDir)
    }

    fun loadAll(): List<TaskDto> {
        if (!Files.exists(baseDir)) return emptyList()

        return Files.list(baseDir)
            .filter { it.toString().endsWith(".json") }
            .map { path ->
                try {
                    val content = Files.readString(path)
                    json.decodeFromString<TaskDto>(content)
                } catch (e: Exception) {
                    System.err.println("Failed to read task file ${path.fileName}: ${e.message}")
                    null
                }
            }
            .filter { it != null }
            .map { it!! }
            .toList()
    }

    fun save(task: TaskDto) {
        val filePath = baseDir.resolve("${task.id}.json")
        Files.writeString(filePath, json.encodeToString(task))
    }

    fun delete(taskId: String) {
        val filePath = baseDir.resolve("$taskId.json")
        Files.deleteIfExists(filePath)
    }
}
