package org.example.project.model

enum class Priority(val displayName: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    companion object {
        fun fromString(value: String): Priority {
            return values().find { it.displayName.equals(value, ignoreCase = true) } ?: MEDIUM
        }
    }
}