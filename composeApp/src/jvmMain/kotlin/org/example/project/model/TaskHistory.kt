package org.example.project.model

import java.time.LocalDateTime
import java.util.UUID

data class TaskHistory(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val field: String,
    val oldValue: String,
    val newValue: String,
    val changedBy: String = "System"
)