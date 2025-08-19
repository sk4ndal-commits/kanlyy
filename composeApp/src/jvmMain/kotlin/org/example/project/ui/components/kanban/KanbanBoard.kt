package org.example.project.ui.components.kanban

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.example.project.model.Priority
import org.example.project.model.Task
import org.example.project.model.TaskState
import org.example.project.ui.theme.*

/**
 * Kanban board component that displays tasks in columns by state
 */
@Composable
fun KanbanBoard(
    tasks: List<Task>,
    onTaskMoved: (String, TaskState) -> Unit,
    onTaskSelected: (Task) -> Unit,
    onTaskDeleted: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var draggedTaskId by remember { mutableStateOf<String?>(null) }
    var targetState by remember { mutableStateOf<TaskState?>(null) }
    
    // Get tasks grouped by state - use the groupBy method to organize them
    val tasksByState = remember(tasks) {
        // First, organize tasks by state
        val taskMap = tasks.groupBy { it.state }
        
        // For each state, use the organized tasks but don't sort here - 
        // we'll rely on the TaskService.getTasksByState method being called earlier
        TaskState.values().associateWith { state ->
            taskMap[state] ?: emptyList()
        }
    }
    
    // Show confirmation dialog for deletion
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var taskToDelete by remember { mutableStateOf<Task?>(null) }
    
    // Handle deletion confirmation
    if (showDeleteConfirmation && taskToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
                taskToDelete = null
            },
            title = { Text("Confirm Delete") },
            text = { 
                Text("Are you sure you want to delete '${taskToDelete?.title}'?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        taskToDelete?.id?.let { onTaskDeleted(it) }
                        showDeleteConfirmation = false
                        taskToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        taskToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Handle closing task confirmation
    var showCloseConfirmation by remember { mutableStateOf(false) }
    var taskToClose by remember { mutableStateOf<Task?>(null) }
    
    if (showCloseConfirmation && taskToClose != null) {
        AlertDialog(
            onDismissRequest = {
                showCloseConfirmation = false
                taskToClose = null
            },
            title = { Text("Task Completed") },
            text = { 
                Text("This task is now completed. Would you like to delete it instead of keeping it as closed?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        taskToClose?.id?.let { onTaskDeleted(it) }
                        showCloseConfirmation = false
                        taskToClose = null
                    }
                ) {
                    Text("Delete Task")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        taskToClose?.id?.let { onTaskMoved(it, TaskState.CLOSED) }
                        showCloseConfirmation = false
                        taskToClose = null
                    }
                ) {
                    Text("Keep as Closed")
                }
            }
        )
    }
    
    Row(
        modifier = modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Create a column for each task state
        TaskState.values().forEach { state ->
            KanbanColumn(
                state = state,
                tasks = tasksByState[state] ?: emptyList(),
                onTaskSelected = onTaskSelected,
                onTaskDragged = { taskId -> draggedTaskId = taskId },
                onStateDropped = { targetState = it },
                onTaskMoved = { taskId, newState ->
                    if (newState == TaskState.CLOSED) {
                        // Special handling for moving to CLOSED
                        val task = tasks.find { it.id == taskId }
                        if (task != null) {
                            taskToClose = task
                            showCloseConfirmation = true
                        }
                    } else {
                        onTaskMoved(taskId, newState)
                    }
                },
                onTaskDeleted = { task ->
                    taskToDelete = task
                    showDeleteConfirmation = true
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
    
    // Handle dropped task
    LaunchedEffect(draggedTaskId, targetState) {
        if (draggedTaskId != null && targetState != null) {
            val task = tasks.find { it.id == draggedTaskId }
            if (task != null && task.state != targetState) {
                if (targetState == TaskState.CLOSED) {
                    taskToClose = task
                    showCloseConfirmation = true
                } else {
                    onTaskMoved(draggedTaskId!!, targetState!!)
                }
            }
            draggedTaskId = null
            targetState = null
        }
    }
}

/**
 * Individual column in the Kanban board
 */
@Composable
private fun KanbanColumn(
    state: TaskState,
    tasks: List<Task>,
    onTaskSelected: (Task) -> Unit,
    onTaskDragged: (String) -> Unit,
    onStateDropped: (TaskState) -> Unit,
    onTaskMoved: (String, TaskState) -> Unit,
    onTaskDeleted: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when (state) {
        TaskState.COMMITTED -> stateCommitted.copy(alpha = 0.1f)
        TaskState.TESTING -> stateTesting.copy(alpha = 0.1f)
        TaskState.PR_OPEN -> statePrOpen.copy(alpha = 0.1f)
        TaskState.PR_REVIEW -> statePrReview.copy(alpha = 0.1f)
        TaskState.PR_CHANGES_RESOLVED -> statePrChangesResolved.copy(alpha = 0.1f)
        TaskState.CLOSED -> stateClosed.copy(alpha = 0.1f)
    }
    
    val borderColor = when (state) {
        TaskState.COMMITTED -> stateCommitted
        TaskState.TESTING -> stateTesting
        TaskState.PR_OPEN -> statePrOpen
        TaskState.PR_REVIEW -> statePrReview
        TaskState.PR_CHANGES_RESOLVED -> statePrChangesResolved
        TaskState.CLOSED -> stateClosed
    }
    
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectDragGestures { _, _ ->
                    onStateDropped(state)
                }
            }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Column header
        Text(
            text = state.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = borderColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Task count
        Text(
            text = "${tasks.size} task${if (tasks.size != 1) "s" else ""}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Tasks in this column
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks) { task ->
                KanbanCard(
                    task = task,
                    onClick = { onTaskSelected(task) },
                    onDragStart = { onTaskDragged(task.id) },
                    onStateMove = { newState -> onTaskMoved(task.id, newState) },
                    onDelete = { onTaskDeleted(task) }
                )
            }
        }
    }
}

/**
 * Individual task card in the Kanban board
 */
@Composable
private fun KanbanCard(
    task: Task,
    onClick: () -> Unit,
    onDragStart: () -> Unit,
    onStateMove: (TaskState) -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    
    // Priority color
    val priorityColor = when (task.priority) {
        Priority.HIGH -> priorityHigh
        Priority.MEDIUM -> priorityMedium
        Priority.LOW -> priorityLow
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(8.dp))
            .clickable { onClick() }  // Make entire card clickable
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { onDragStart() }
                ) { _, _ -> }
            },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp,
            pressedElevation = 8.dp,
            focusedElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            // Title row with options menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Delegated prefix and title
                Box(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (task.delegated) "→ ${task.title}" else task.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontStyle = if (task.delegated) FontStyle.Italic else FontStyle.Normal,
                        color = if (task.delegated) 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) 
                        else 
                            MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                // Menu button
                Box {
                    TextButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text("⋮")
                    }
                    
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        // Move actions
                        Text(
                            text = "Move to:",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        
                        TaskState.values().forEach { state ->
                            if (state != task.state) {
                                DropdownMenuItem(
                                    text = { Text(state.displayName) },
                                    onClick = {
                                        onStateMove(state)
                                        showMenu = false
                                    }
                                )
                            }
                        }
                        
                        Divider()
                        
                        // Delete action
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    text = "Delete",
                                    color = MaterialTheme.colorScheme.error
                                ) 
                            },
                            onClick = {
                                onDelete()
                                showMenu = false
                            }
                        )
                    }
                }
            }
            
            // Description (if any)
            if (task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Tags
            if (task.tags.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    task.tags.take(3).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    if (task.tags.size > 3) {
                        Text(
                            text = "+${task.tags.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
            }
            
            // Bottom row: Priority, Important/Urgent, Delegate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Priority indicator
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(priorityColor)
                )
                
                // Important/Urgent indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (task.important) {
                        Text(
                            text = "!",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .size(16.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(8.dp)
                                )
                        )
                    }
                    
                    if (task.urgent) {
                        Text(
                            text = "⏰",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                
                // Always show who is responsible for the task
                Text(
                    text = if (task.delegate == "Unassigned") "me" else task.delegate,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // Add explicit move buttons for better state transitions
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                // Find next and previous states
                val states = TaskState.values()
                val currentIndex = states.indexOf(task.state)
                val prevState = if (currentIndex > 0) states[currentIndex - 1] else null
                val nextState = if (currentIndex < states.size - 1) states[currentIndex + 1] else null
                
                // Previous state button
                if (prevState != null) {
                    TextButton(
                        onClick = { onStateMove(prevState) },
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "◀ ${prevState.displayName}",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                
                // Next state button
                if (nextState != null) {
                    TextButton(
                        onClick = { onStateMove(nextState) },
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(28.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${nextState.displayName} ▶",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}