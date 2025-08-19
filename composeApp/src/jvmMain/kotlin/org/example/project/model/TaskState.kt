package org.example.project.model

enum class TaskState(val displayName: String) {
    COMMITTED("Committed"),
    TESTING("Testing"),
    PR_OPEN("PR Open"),
    PR_REVIEW("PR Review"),
    PR_CHANGES_RESOLVED("PR Changes Resolved"),
    CLOSED("Closed");

    companion object {
        fun fromString(value: String): TaskState {
            return values().find { it.displayName.equals(value, ignoreCase = true) } ?: COMMITTED
        }
    }
}