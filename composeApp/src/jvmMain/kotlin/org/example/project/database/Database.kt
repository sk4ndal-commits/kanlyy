package org.example.project.database

import org.example.project.model.Task
import org.example.project.model.TaskHistory

/**
 * Database facade that delegates to the SQLite implementation.
 * Provides a consistent interface for data access throughout the application.
 */
object Database {
    // Initialize the database on first access
    init {
        SQLiteDatabase.initialize()
    }
    
    // Task operations
    fun saveTasks(taskList: List<Task>) {
        SQLiteDatabase.saveTasks(taskList)
    }

    fun saveTask(task: Task): Task {
        return SQLiteDatabase.saveTask(task)
    }

    fun getAllTasks(): List<Task> {
        return SQLiteDatabase.getAllTasks()
    }

    fun getTaskById(id: String): Task? {
        return SQLiteDatabase.getTaskById(id)
    }

    fun deleteTask(id: String) {
        SQLiteDatabase.deleteTask(id)
    }

    fun deleteAllTasks() {
        SQLiteDatabase.deleteAllTasks()
    }

    // Task history operations
    fun saveTaskHistory(history: TaskHistory) {
        SQLiteDatabase.saveTaskHistory(history)
    }

    fun getTaskHistory(taskId: String): List<TaskHistory> {
        return SQLiteDatabase.getTaskHistory(taskId)
    }
    
    // Settings operations
    fun saveSetting(key: String, value: String) {
        SQLiteDatabase.saveSetting(key, value)
    }
    
    fun getSetting(key: String): String? {
        return SQLiteDatabase.getSetting(key)
    }
    
    fun getAllSettings(): Map<String, String> {
        return SQLiteDatabase.getAllSettings()
    }
    
    // Close the database connection when the application exits
    fun close() {
        SQLiteDatabase.close()
    }
}