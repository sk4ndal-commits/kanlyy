package org.example.project.utils

import org.example.project.model.Priority
import org.example.project.model.Task
import org.example.project.model.TaskState
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Utility class for importing and exporting tasks to/from CSV format
 */
object ImportExportUtil {
    // CSV operations
    /**
     * Export tasks to a CSV file
     */
    fun exportToCsv(tasks: List<Task>, file: File): Boolean {
        return try {
            val header = "ID,Title,Description,State,Important,Urgent,Priority,Delegate,CreatedAt,DueDate,Delegated,Tags"
            val rows = tasks.map { task ->
                listOf(
                    task.id,
                    escapeCSV(task.title),
                    escapeCSV(task.description),
                    task.state.name,
                    task.important.toString(),
                    task.urgent.toString(),
                    task.priority.name,
                    escapeCSV(task.delegate),
                    task.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    task.dueDate?.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) ?: "",
                    task.delegated.toString(),
                    escapeCSV(task.tags.joinToString(";"))
                ).joinToString(",")
            }
            
            val csvContent = listOf(header) + rows
            file.writeText(csvContent.joinToString("\n"))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Import tasks from a CSV file
     */
    fun importFromCsv(file: File): List<Task>? {
        return try {
            val lines = file.readLines()
            if (lines.isEmpty()) return emptyList()
            
            // Skip header
            lines.drop(1).mapNotNull { line ->
                val values = parseCSVLine(line)
                if (values.size < 12) return@mapNotNull null
                
                try {
                    Task(
                        id = values[0],
                        title = values[1],
                        description = values[2],
                        state = TaskState.valueOf(values[3]),
                        important = values[4].toBoolean(),
                        urgent = values[5].toBoolean(),
                        priority = Priority.valueOf(values[6]),
                        delegate = values[7],
                        createdAt = if (values[8].isNotEmpty()) LocalDateTime.parse(values[8], DateTimeFormatter.ISO_LOCAL_DATE_TIME) else LocalDateTime.now(),
                        dueDate = if (values[9].isNotEmpty()) LocalDateTime.parse(values[9], DateTimeFormatter.ISO_LOCAL_DATE_TIME) else null,
                        delegated = values[10].toBoolean(),
                        tags = if (values[11].isNotEmpty()) values[11].split(";") else emptyList()
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Helper methods for CSV parsing and formatting
    private fun escapeCSV(text: String): String {
        val needsQuotes = text.contains(",") || text.contains("\"") || text.contains("\n")
        return if (needsQuotes) {
            "\"${text.replace("\"", "\"\"")}\""
        } else {
            text
        }
    }

    private fun parseCSVLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false
        
        for (i in line.indices) {
            val c = line[i]
            when {
                c == '\"' && inQuotes && i < line.length - 1 && line[i + 1] == '\"' -> {
                    current.append('\"')
                    i.inc() // Skip the next quote
                }
                c == '\"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> current.append(c)
            }
        }
        
        result.add(current.toString())
        return result
    }
}