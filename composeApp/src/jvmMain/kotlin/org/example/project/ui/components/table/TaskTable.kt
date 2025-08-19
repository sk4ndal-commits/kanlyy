package org.example.project.ui.components.table

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.example.project.model.Task
import org.example.project.ui.theme.priorityHigh
import org.example.project.ui.theme.priorityLow
import org.example.project.ui.theme.priorityMedium
import java.time.format.DateTimeFormatter

/**
 * Table view of tasks with action panel
 */
@Composable
fun TaskTable(
    tasks: List<Task>,
    selectedTasks: Set<String>,
    onTaskSelected: (Task, Boolean) -> Unit,
    onViewHistory: (Task) -> Unit,
    onDeleteSelected: (Set<String>) -> Unit,
    onEditSelected: (Task) -> Unit,
    onDelegateSelected: (Set<String>, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDelegateDialog by remember { mutableStateOf(false) }
    var delegateName by remember { mutableStateOf("") }
    
    // Handle delegate dialog
    if (showDelegateDialog) {
        AlertDialog(
            onDismissRequest = { showDelegateDialog = false },
            title = { Text("Delegate Tasks") },
            text = {
                Column {
                    Text("Enter delegate name:")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = delegateName,
                        onValueChange = { delegateName = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Leave empty for 'Unassigned'",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val assignee = if (delegateName.isBlank()) "Unassigned" else delegateName
                        onDelegateSelected(selectedTasks, assignee)
                        showDelegateDialog = false
                        delegateName = ""
                    }
                ) {
                    Text("Delegate")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showDelegateDialog = false
                        delegateName = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    
    // Delete confirmation dialog
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Confirm Delete") },
            text = { 
                Text("Are you sure you want to delete ${selectedTasks.size} task(s)?") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSelected(selectedTasks)
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    
    Row(modifier = modifier) {
        // Task table
        Box(
            modifier = Modifier
                .weight(0.8f)
                .fillMaxHeight()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Table header
                TableHeader()
                
                // Table content
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(tasks) { index, task ->
                        TaskRow(
                            task = task,
                            isSelected = selectedTasks.contains(task.id),
                            isEvenRow = index % 2 == 0,
                            onSelect = { selected -> 
                                onTaskSelected(task, selected) 
                            },
                            onDoubleClick = { onViewHistory(task) }
                        )
                    }
                }
            }
        }
        
        // Action panel
        Box(
            modifier = Modifier
                .width(200.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Selected count
                Text(
                    text = "${selectedTasks.size} task(s) selected",
                    style = MaterialTheme.typography.bodySmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Action buttons
                Button(
                    onClick = {
                        // Can only edit if exactly one task is selected
                        if (selectedTasks.size == 1) {
                            val taskId = selectedTasks.first()
                            val task = tasks.find { it.id == taskId }
                            if (task != null) {
                                onEditSelected(task)
                            }
                        }
                    },
                    enabled = selectedTasks.size == 1,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Edit Selected")
                }
                
                Button(
                    onClick = { showDeleteConfirmation = true },
                    enabled = selectedTasks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete Selected")
                }
                
                Button(
                    onClick = { 
                        if (selectedTasks.isNotEmpty()) {
                            showDelegateDialog = true
                        }
                    },
                    enabled = selectedTasks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delegate...")
                }
            }
        }
    }
}

/**
 * Table header row
 */
@Composable
private fun TableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox column
        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Select",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        // Title column
        Box(
            modifier = Modifier.weight(2f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Title",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        // State column
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "State",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        // Priority column
        Box(
            modifier = Modifier.weight(0.7f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Priority",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
        // Delegate column
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "Delegate",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        
    }
}

/**
 * Individual task row in the table
 */
@Composable
private fun TaskRow(
    task: Task,
    isSelected: Boolean,
    isEvenRow: Boolean,
    onSelect: (Boolean) -> Unit,
    onDoubleClick: () -> Unit
) {
    val backgroundColor = if (isEvenRow) {
        MaterialTheme.colorScheme.surface
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    }
    
    val priorityColor = when (task.priority) {
        org.example.project.model.Priority.HIGH -> priorityHigh
        org.example.project.model.Priority.MEDIUM -> priorityMedium
        org.example.project.model.Priority.LOW -> priorityLow
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Checkbox column
        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = onSelect
            )
        }
        
        // Title column
        Box(
            modifier = Modifier.weight(2f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = if (task.delegated) FontStyle.Italic else FontStyle.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        // State column
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = task.state.displayName,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        
        // Priority column with color indicator
        Box(
            modifier = Modifier.weight(0.7f),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(priorityColor)
                )
                
                Text(
                    text = task.priority.displayName,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        
        // Delegate column
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = if (task.delegate == "Unassigned") "me" else task.delegate,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}