package org.example.project.ui.components.edit

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.example.project.model.Priority
import org.example.project.model.Task
import org.example.project.model.TaskState
import org.example.project.ui.theme.TasklyyTheme

/**
 * Dialog for editing an existing task
 */
@Composable
fun TaskEditDialog(
    task: Task,
    onDismissRequest: () -> Unit,
    onSave: (Task) -> Unit
) {
    var title by remember { mutableStateOf(task.title) }
    var description by remember { mutableStateOf(task.description) }
    var isImportant by remember { mutableStateOf(task.important) }
    var isUrgent by remember { mutableStateOf(task.urgent) }
    var priority by remember { mutableStateOf(task.priority) }
    var delegate by remember { mutableStateOf(task.delegate) }
    var state by remember { mutableStateOf(task.state) }
    var tagsInput by remember { mutableStateOf(task.tags.joinToString(",")) }
    
    // Use MaterialTheme for consistent styling
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                // Dialog Title
                Text(
                    text = "Edit Task",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Title Field
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Task State Dropdown
                var stateExpanded by remember { mutableStateOf(false) }
                Column {
                    Text("Status", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Box {
                        OutlinedTextField(
                            value = state.displayName,
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { Text("▼") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { stateExpanded = true }
                        )
                        
                        DropdownMenu(
                            expanded = stateExpanded,
                            onDismissRequest = { stateExpanded = false }
                        ) {
                            TaskState.values().forEach { taskState ->
                                DropdownMenuItem(
                                    text = { Text(taskState.displayName) },
                                    onClick = {
                                        state = taskState
                                        stateExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Importance and Urgency
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Important checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Checkbox(
                            checked = isImportant,
                            onCheckedChange = { isImportant = it }
                        )
                        Text("Important")
                    }
                    
                    // Urgent checkbox
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Checkbox(
                            checked = isUrgent,
                            onCheckedChange = { isUrgent = it }
                        )
                        Text("Urgent")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Priority selector
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Priority: ")
                    Spacer(Modifier.width(8.dp))
                    
                    Row {
                        PriorityRadioButton(
                            text = "Low",
                            selected = priority == Priority.LOW,
                            onClick = { priority = Priority.LOW }
                        )
                        PriorityRadioButton(
                            text = "Medium",
                            selected = priority == Priority.MEDIUM,
                            onClick = { priority = Priority.MEDIUM }
                        )
                        PriorityRadioButton(
                            text = "High",
                            selected = priority == Priority.HIGH,
                            onClick = { priority = Priority.HIGH }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Delegate field with reset button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = delegate,
                        onValueChange = { delegate = it },
                        label = { Text("Delegate") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(Modifier.width(8.dp))
                    
                    TextButton(
                        onClick = { delegate = "Unassigned" }
                    ) {
                        Text("Reset")
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tags field
                OutlinedTextField(
                    value = tagsInput,
                    onValueChange = { tagsInput = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            // Parse tags from comma-separated string
                            val tags = tagsInput.split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }
                            
                            // Create updated task with the same ID and creation date
                            val updatedTask = task.copy(
                                title = title,
                                description = description,
                                state = state,
                                important = isImportant,
                                urgent = isUrgent,
                                priority = priority,
                                delegate = delegate,
                                delegated = delegate != "Unassigned",
                                tags = tags
                            )
                            
                            onSave(updatedTask)
                            onDismissRequest()
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

/**
 * Custom radio button for priority selection
 */
@Composable
private fun PriorityRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 8.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Text(text = text)
    }
}