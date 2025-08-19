package org.example.project.database

import org.example.project.model.Priority
import org.example.project.model.Task
import org.example.project.model.TaskHistory
import org.example.project.model.TaskState
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * SQLite database implementation for persistent storage.
 * Handles database connection, schema creation, and data operations.
 */
object SQLiteDatabase {
    private const val DB_NAME = "tasklyy.db"
    private const val DB_PATH = "./"
    private var connection: Connection? = null
    
    // SQL statements for creating tables
    private const val CREATE_TASKS_TABLE = """
        CREATE TABLE IF NOT EXISTS tasks (
            id TEXT PRIMARY KEY,
            title TEXT NOT NULL,
            description TEXT,
            state TEXT NOT NULL,
            important INTEGER NOT NULL,
            urgent INTEGER NOT NULL,
            priority TEXT NOT NULL,
            delegate TEXT NOT NULL,
            created_at TEXT NOT NULL,
            due_date TEXT,
            delegated INTEGER NOT NULL,
            tags TEXT
        )
    """
    
    private const val CREATE_TASK_HISTORY_TABLE = """
        CREATE TABLE IF NOT EXISTS task_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            task_id TEXT NOT NULL,
            timestamp TEXT NOT NULL,
            field TEXT NOT NULL,
            old_value TEXT,
            new_value TEXT,
            FOREIGN KEY (task_id) REFERENCES tasks(id) ON DELETE CASCADE
        )
    """
    
    private const val CREATE_SETTINGS_TABLE = """
        CREATE TABLE IF NOT EXISTS settings (
            key TEXT PRIMARY KEY,
            value TEXT NOT NULL
        )
    """
    
    /**
     * Initialize the database connection and create tables if they don't exist
     */
    fun initialize() {
        if (connection == null) {
            try {
                // Ensure the database directory exists
                val dbDir = File(DB_PATH)
                if (!dbDir.exists()) {
                    dbDir.mkdirs()
                }
                
                // Connect to the database
                val dbFile = File(dbDir, DB_NAME)
                val dbUrl = "jdbc:sqlite:${dbFile.absolutePath}"
                
                // Load the SQLite JDBC driver
                Class.forName("org.sqlite.JDBC")
                
                // Create the connection
                connection = DriverManager.getConnection(dbUrl)
                
                // Create tables if they don't exist
                val statement = connection!!.createStatement()
                statement.execute(CREATE_TASKS_TABLE)
                statement.execute(CREATE_TASK_HISTORY_TABLE)
                statement.execute(CREATE_SETTINGS_TABLE)
                statement.close()
                
                println("Database initialized successfully")
            } catch (e: Exception) {
                println("Error initializing database: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Close the database connection
     */
    fun close() {
        try {
            connection?.close()
            connection = null
        } catch (e: SQLException) {
            println("Error closing database connection: ${e.message}")
        }
    }
    
    // Task operations
    
    /**
     * Save a list of tasks to the database
     */
    fun saveTasks(taskList: List<Task>) {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            conn.autoCommit = false
            try {
                val statement = conn.prepareStatement("""
                    INSERT OR REPLACE INTO tasks (
                        id, title, description, state, important, urgent, priority,
                        delegate, created_at, due_date, delegated, tags
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)
                
                for (task in taskList) {
                    setTaskParameters(statement, task)
                    statement.addBatch()
                }
                
                statement.executeBatch()
                conn.commit()
                statement.close()
            } catch (e: SQLException) {
                conn.rollback()
                println("Error saving tasks: ${e.message}")
                e.printStackTrace()
            } finally {
                conn.autoCommit = true
            }
        }
    }
    
    /**
     * Save a single task to the database
     */
    fun saveTask(task: Task): Task {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("""
                    INSERT OR REPLACE INTO tasks (
                        id, title, description, state, important, urgent, priority,
                        delegate, created_at, due_date, delegated, tags
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """)
                
                setTaskParameters(statement, task)
                statement.executeUpdate()
                statement.close()
            } catch (e: SQLException) {
                println("Error saving task: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return task
    }
    
    /**
     * Set parameters for a prepared statement from a task object
     */
    private fun setTaskParameters(statement: PreparedStatement, task: Task) {
        statement.setString(1, task.id)
        statement.setString(2, task.title)
        statement.setString(3, task.description)
        statement.setString(4, task.state.name)
        statement.setInt(5, if (task.important) 1 else 0)
        statement.setInt(6, if (task.urgent) 1 else 0)
        statement.setString(7, task.priority.name)
        statement.setString(8, task.delegate)
        statement.setString(9, task.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
        statement.setString(10, task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
        statement.setInt(11, if (task.delegated) 1 else 0)
        statement.setString(12, task.tags.joinToString(","))
    }
    
    /**
     * Get all tasks from the database
     */
    fun getAllTasks(): List<Task> {
        if (connection == null) initialize()
        val tasks = mutableListOf<Task>()
        
        connection?.let { conn ->
            try {
                val statement = conn.createStatement()
                val resultSet = statement.executeQuery("SELECT * FROM tasks")
                
                while (resultSet.next()) {
                    tasks.add(resultSetToTask(resultSet))
                }
                
                resultSet.close()
                statement.close()
            } catch (e: SQLException) {
                println("Error getting all tasks: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return tasks
    }
    
    /**
     * Get a task by its ID
     */
    fun getTaskById(id: String): Task? {
        if (connection == null) initialize()
        var task: Task? = null
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("SELECT * FROM tasks WHERE id = ?")
                statement.setString(1, id)
                val resultSet = statement.executeQuery()
                
                if (resultSet.next()) {
                    task = resultSetToTask(resultSet)
                }
                
                resultSet.close()
                statement.close()
            } catch (e: SQLException) {
                println("Error getting task by ID: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return task
    }
    
    /**
     * Convert a result set row to a Task object
     */
    private fun resultSetToTask(resultSet: ResultSet): Task {
        val id = resultSet.getString("id")
        val title = resultSet.getString("title")
        val description = resultSet.getString("description") ?: ""
        val state = TaskState.valueOf(resultSet.getString("state"))
        val important = resultSet.getInt("important") == 1
        val urgent = resultSet.getInt("urgent") == 1
        val priority = Priority.valueOf(resultSet.getString("priority"))
        val delegate = resultSet.getString("delegate")
        val createdAt = LocalDateTime.parse(resultSet.getString("created_at"), DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val dueDateStr = resultSet.getString("due_date")
        val dueDate = if (dueDateStr != null) LocalDateTime.parse(dueDateStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME) else null
        val delegated = resultSet.getInt("delegated") == 1
        val tagsStr = resultSet.getString("tags") ?: ""
        val tags = if (tagsStr.isEmpty()) emptyList() else tagsStr.split(",")
        
        return Task(
            id = id,
            title = title,
            description = description,
            state = state,
            important = important,
            urgent = urgent,
            priority = priority,
            delegate = delegate,
            createdAt = createdAt,
            dueDate = dueDate,
            delegated = delegated,
            tags = tags
        )
    }
    
    /**
     * Delete a task by its ID
     */
    fun deleteTask(id: String) {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            try {
                // First delete from task_history due to foreign key constraint
                var statement = conn.prepareStatement("DELETE FROM task_history WHERE task_id = ?")
                statement.setString(1, id)
                statement.executeUpdate()
                statement.close()
                
                // Then delete the task
                statement = conn.prepareStatement("DELETE FROM tasks WHERE id = ?")
                statement.setString(1, id)
                statement.executeUpdate()
                statement.close()
            } catch (e: SQLException) {
                println("Error deleting task: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Delete all tasks
     */
    fun deleteAllTasks() {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            try {
                // First delete all task history due to foreign key constraint
                var statement = conn.createStatement()
                statement.executeUpdate("DELETE FROM task_history")
                statement.close()
                
                // Then delete all tasks
                statement = conn.createStatement()
                statement.executeUpdate("DELETE FROM tasks")
                statement.close()
            } catch (e: SQLException) {
                println("Error deleting all tasks: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    // Task history operations
    
    /**
     * Save a task history entry
     */
    fun saveTaskHistory(history: TaskHistory) {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("""
                    INSERT INTO task_history (task_id, timestamp, field, old_value, new_value)
                    VALUES (?, ?, ?, ?, ?)
                """)
                
                statement.setString(1, history.taskId)
                statement.setString(2, history.timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                statement.setString(3, history.field)
                statement.setString(4, history.oldValue)
                statement.setString(5, history.newValue)
                
                statement.executeUpdate()
                statement.close()
            } catch (e: SQLException) {
                println("Error saving task history: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Get history entries for a task
     */
    fun getTaskHistory(taskId: String): List<TaskHistory> {
        if (connection == null) initialize()
        val historyEntries = mutableListOf<TaskHistory>()
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("""
                    SELECT * FROM task_history WHERE task_id = ? ORDER BY timestamp DESC
                """)
                statement.setString(1, taskId)
                val resultSet = statement.executeQuery()
                
                while (resultSet.next()) {
                    historyEntries.add(resultSetToTaskHistory(resultSet))
                }
                
                resultSet.close()
                statement.close()
            } catch (e: SQLException) {
                println("Error getting task history: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return historyEntries
    }
    
    /**
     * Convert a result set row to a TaskHistory object
     */
    private fun resultSetToTaskHistory(resultSet: ResultSet): TaskHistory {
        val taskId = resultSet.getString("task_id")
        val timestamp = LocalDateTime.parse(resultSet.getString("timestamp"), DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val field = resultSet.getString("field")
        val oldValue = resultSet.getString("old_value") ?: ""
        val newValue = resultSet.getString("new_value") ?: ""
        
        return TaskHistory(
            taskId = taskId,
            timestamp = timestamp,
            field = field,
            oldValue = oldValue,
            newValue = newValue
        )
    }
    
    // Settings operations
    
    /**
     * Save a setting
     */
    fun saveSetting(key: String, value: String) {
        if (connection == null) initialize()
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("""
                    INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)
                """)
                
                statement.setString(1, key)
                statement.setString(2, value)
                
                statement.executeUpdate()
                statement.close()
            } catch (e: SQLException) {
                println("Error saving setting: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Get a setting value
     */
    fun getSetting(key: String): String? {
        if (connection == null) initialize()
        var value: String? = null
        
        connection?.let { conn ->
            try {
                val statement = conn.prepareStatement("SELECT value FROM settings WHERE key = ?")
                statement.setString(1, key)
                val resultSet = statement.executeQuery()
                
                if (resultSet.next()) {
                    value = resultSet.getString("value")
                }
                
                resultSet.close()
                statement.close()
            } catch (e: SQLException) {
                println("Error getting setting: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return value
    }
    
    /**
     * Get all settings
     */
    fun getAllSettings(): Map<String, String> {
        if (connection == null) initialize()
        val settings = mutableMapOf<String, String>()
        
        connection?.let { conn ->
            try {
                val statement = conn.createStatement()
                val resultSet = statement.executeQuery("SELECT key, value FROM settings")
                
                while (resultSet.next()) {
                    val key = resultSet.getString("key")
                    val value = resultSet.getString("value")
                    settings[key] = value
                }
                
                resultSet.close()
                statement.close()
            } catch (e: SQLException) {
                println("Error getting all settings: ${e.message}")
                e.printStackTrace()
            }
        }
        
        return settings
    }
}