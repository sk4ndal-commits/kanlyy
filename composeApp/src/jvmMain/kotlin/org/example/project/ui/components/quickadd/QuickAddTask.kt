package org.example.project.ui.components.quickadd

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.model.Priority
import org.example.project.model.Task
import java.time.LocalDateTime

/**
 * Quick add component to create tasks inline
 */
@Composable
fun QuickAddTask(
    onTaskAdded: (Task) -> Unit,
    modifier: Modifier = Modifier
)
{
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isImportant by remember { mutableStateOf(false) }
    var isUrgent by remember { mutableStateOf(false) }
    var priority by remember { mutableStateOf(Priority.MEDIUM) }
    var delegate by remember { mutableStateOf("Unassigned") }
    var tagsInput by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Quick add task...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (title.isNotBlank())
                        {
                            val tags = tagsInput.split(",")
                                .map { it.trim() }
                                .filter { it.isNotEmpty() }

                            val newTask = Task(
                                title = title,
                                description = description,
                                important = isImportant,
                                urgent = isUrgent,
                                priority = priority,
                                delegate = delegate,
                                delegated = delegate != "Unassigned",
                                tags = tags,
                                createdAt = LocalDateTime.now()
                            )

                            onTaskAdded(newTask)
                            title = ""
                            description = ""
                            isImportant = false
                            isUrgent = false
                            priority = Priority.MEDIUM
                            delegate = "Unassigned"
                            tagsInput = ""
                            expanded = false
                        }
                    },
                    enabled = title.isNotBlank()
                ) {
                    Text("Add")
                }

                Spacer(Modifier.width(8.dp))

                TextButton(
                    onClick = { expanded = !expanded }
                ) {
                    Text(if (expanded) "Less" else "More")
                }
            }

            if (expanded)
            {
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )

                Spacer(Modifier.height(8.dp))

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

                Spacer(Modifier.height(8.dp))

                // Priority selector
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Priority: ")
                    Spacer(Modifier.width(8.dp))

                    Row {
                        PriorityRadioButton(
                            text = "High",
                            selected = priority == Priority.HIGH,
                            onClick = { priority = Priority.HIGH }
                        )
                        PriorityRadioButton(
                            text = "Medium",
                            selected = priority == Priority.MEDIUM,
                            onClick = { priority = Priority.MEDIUM }
                        )
                        PriorityRadioButton(
                            text = "Low",
                            selected = priority == Priority.LOW,
                            onClick = { priority = Priority.LOW }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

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

                Spacer(Modifier.height(8.dp))

                // Tags field
                OutlinedTextField(
                    value = tagsInput,
                    onValueChange = { tagsInput = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PriorityRadioButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
)
{
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 8.dp)
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Text(text)
    }
}