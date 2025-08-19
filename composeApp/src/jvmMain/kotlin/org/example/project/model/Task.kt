package org.example.project.model

import java.time.LocalDateTime
import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val state: TaskState = TaskState.COMMITTED,
    val important: Boolean = false,
    val urgent: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val delegate: String = "Unassigned",
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val dueDate: LocalDateTime? = null,
    val delegated: Boolean = false,
    val tags: List<String> = emptyList()
)