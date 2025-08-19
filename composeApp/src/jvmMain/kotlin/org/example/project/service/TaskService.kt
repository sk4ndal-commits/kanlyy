package org.example.project.service

import org.example.project.model.Task
import org.example.project.model.TaskHistory
import org.example.project.model.TaskState
import org.example.project.repository.TaskRepository
import java.time.LocalDateTime
import java.util.*

/**
 * Service class that implements business logic for task management.
 * It uses the repository layer for data access and provides higher-level operations.
 */
class TaskService {
    private val repository = TaskRepository()

    // Task retrieval operations
    /**
     * Get all tasks sorted by creation date (newest first)
     */
    fun getAllTasks(): List<Task> {
        return repository.getAllTasks().sortedByDescending { it.createdAt }
    }

    /**
     * Get tasks for a specific delegate
     */
    fun getTasksByDelegate(delegate: String): List<Task> {
        return repository.getAllTasks()
            .filter { it.delegate == delegate }
            .sortedByDescending { it.createdAt }
    }

    /**
     * Get tasks in a specific state
     * Sorted by importance (yes/no), urgency (yes/no), then priority (high/medium/low)
     */
    fun getTasksByState(state: TaskState): List<Task> {
        return repository.getAllTasks()
            .filter { it.state == state }
            .sortedWith(
                compareByDescending<Task> { it.important }
                .thenByDescending { it.urgent }
                .thenBy { it.priority } // Changed to thenBy to correctly sort HIGH before MEDIUM before LOW
            )
    }

    /**
     * Get all delegates that have been assigned tasks
     */
    fun getAllDelegates(): Set<String> {
        return repository.getAllTasks()
            .map { it.delegate }
            .toSet()
    }

    /**
     * Search tasks by a substring (case-insensitive)
     */
    fun searchTasks(query: String): List<Task> {
        if (query.isBlank()) return getAllTasks()
        
        val searchTerm = query.lowercase()
        return repository.getAllTasks().filter { task ->
            task.title.lowercase().contains(searchTerm) ||
            task.description.lowercase().contains(searchTerm) ||
            task.delegate.lowercase().contains(searchTerm) ||
            task.tags.any { it.lowercase().contains(searchTerm) } ||
            task.state.displayName.lowercase().contains(searchTerm) ||
            task.priority.displayName.lowercase().contains(searchTerm)
        }
    }

    // Task mutation operations
    /**
     * Create a new task
     */
    fun createTask(task: Task): Task {
        return repository.createTask(task)
    }

    /**
     * Update an existing task
     */
    fun updateTask(task: Task): Task {
        return repository.updateTask(task)
    }

    /**
     * Delete a task
     */
    fun deleteTask(id: String) {
        repository.deleteTask(id)
    }

    /**
     * Get task by ID
     */
    fun getTaskById(id: String): Task? {
        return repository.getTaskById(id)
    }

    /**
     * Change the state of a task
     */
    fun changeTaskState(taskId: String, newState: TaskState): Task? {
        val task = repository.getTaskById(taskId) ?: return null
        val updatedTask = task.copy(state = newState)
        return repository.updateTask(updatedTask)
    }

    /**
     * Delegate a task to someone
     */
    fun delegateTask(taskId: String, delegate: String): Task? {
        val task = repository.getTaskById(taskId) ?: return null
        val updatedTask = task.copy(
            delegate = delegate,
            delegated = delegate != "Unassigned"
        )
        return repository.updateTask(updatedTask)
    }

    /**
     * Quick add a task with parsed values
     */
    fun quickAddTask(title: String, description: String = "", 
                     important: Boolean = false, urgent: Boolean = false,
                     priority: String = "Medium", delegate: String = "Unassigned",
                     tagsString: String = ""): Task {
        
        // Parse tags from comma-separated string
        val tags = tagsString.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = title,
            description = description,
            important = important,
            urgent = urgent,
            priority = org.example.project.model.Priority.fromString(priority),
            delegate = delegate,
            delegated = delegate != "Unassigned",
            tags = tags,
            createdAt = LocalDateTime.now()
        )
        
        return repository.createTask(task)
    }

    /**
     * Get task history
     */
    fun getTaskHistory(taskId: String): List<TaskHistory> {
        return repository.getTaskHistory(taskId)
            .sortedByDescending { it.timestamp }
    }

    // Import/Export operations
    /**
     * Import tasks from a list, optionally clearing existing tasks
     */
    fun importTasks(tasks: List<Task>, clearExisting: Boolean = false) {
        if (clearExisting) {
            repository.deleteAllTasks()
        }
        repository.importTasks(tasks)
    }

    /**
     * Get all tasks for export
     */
    fun getTasksForExport(): List<Task> {
        return repository.getAllTasks()
    }
}