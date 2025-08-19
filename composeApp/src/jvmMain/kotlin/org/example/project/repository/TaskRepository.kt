package org.example.project.repository

import org.example.project.database.Database
import org.example.project.model.Task
import org.example.project.model.TaskHistory
import org.example.project.model.TaskState
import java.time.LocalDateTime

/**
 * Repository class that provides an interface between the database and the service layer.
 * Handles all data access operations and abstracts the underlying data source.
 */
class TaskRepository {
    /**
     * Get all tasks from the database
     */
    fun getAllTasks(): List<Task> {
        return Database.getAllTasks()
    }

    /**
     * Get a task by its ID
     */
    fun getTaskById(id: String): Task? {
        return Database.getTaskById(id)
    }

    /**
     * Create a new task
     */
    fun createTask(task: Task): Task {
        val savedTask = Database.saveTask(task)
        
        // Record creation history
        Database.saveTaskHistory(
            TaskHistory(
                taskId = task.id,
                field = "creation",
                oldValue = "",
                newValue = "Task created"
            )
        )
        
        return savedTask
    }

    /**
     * Update an existing task
     */
    fun updateTask(task: Task): Task {
        val existingTask = Database.getTaskById(task.id)
        if (existingTask != null) {
            // Record changes in history
            recordTaskChanges(existingTask, task)
        }
        
        return Database.saveTask(task)
    }

    /**
     * Delete a task by its ID
     */
    fun deleteTask(id: String) {
        Database.deleteTask(id)
    }

    /**
     * Get the history of changes for a task
     */
    fun getTaskHistory(taskId: String): List<TaskHistory> {
        return Database.getTaskHistory(taskId)
    }

    /**
     * Import tasks from a list
     */
    fun importTasks(tasks: List<Task>) {
        Database.saveTasks(tasks)
    }

    /**
     * Delete all tasks (useful for import operations)
     */
    fun deleteAllTasks() {
        Database.deleteAllTasks()
    }

    /**
     * Record the differences between an old task and a new task in the task history
     */
    private fun recordTaskChanges(oldTask: Task, newTask: Task) {
        // Compare and record changes for each field
        if (oldTask.title != newTask.title) {
            recordFieldChange(newTask.id, "title", oldTask.title, newTask.title)
        }
        
        if (oldTask.description != newTask.description) {
            recordFieldChange(newTask.id, "description", oldTask.description, newTask.description)
        }
        
        if (oldTask.state != newTask.state) {
            recordFieldChange(newTask.id, "state", oldTask.state.displayName, newTask.state.displayName)
        }
        
        if (oldTask.important != newTask.important) {
            recordFieldChange(newTask.id, "important", oldTask.important.toString(), newTask.important.toString())
        }
        
        if (oldTask.urgent != newTask.urgent) {
            recordFieldChange(newTask.id, "urgent", oldTask.urgent.toString(), newTask.urgent.toString())
        }
        
        if (oldTask.priority != newTask.priority) {
            recordFieldChange(newTask.id, "priority", oldTask.priority.displayName, newTask.priority.displayName)
        }
        
        if (oldTask.delegate != newTask.delegate) {
            recordFieldChange(newTask.id, "delegate", oldTask.delegate, newTask.delegate)
        }
        
        if (oldTask.dueDate != newTask.dueDate) {
            recordFieldChange(
                newTask.id, 
                "dueDate", 
                oldTask.dueDate?.toString() ?: "None", 
                newTask.dueDate?.toString() ?: "None"
            )
        }
        
        if (oldTask.delegated != newTask.delegated) {
            recordFieldChange(newTask.id, "delegated", oldTask.delegated.toString(), newTask.delegated.toString())
        }
        
        if (oldTask.tags != newTask.tags) {
            recordFieldChange(
                newTask.id, 
                "tags", 
                oldTask.tags.joinToString(","), 
                newTask.tags.joinToString(",")
            )
        }
    }

    /**
     * Record a change to a single field in the task history
     */
    private fun recordFieldChange(taskId: String, field: String, oldValue: String, newValue: String) {
        val history = TaskHistory(
            taskId = taskId,
            timestamp = LocalDateTime.now(),
            field = field,
            oldValue = oldValue,
            newValue = newValue
        )
        Database.saveTaskHistory(history)
    }
}