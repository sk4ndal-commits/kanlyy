package org.example.project.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.model.Task
import org.example.project.model.TaskState
import org.example.project.service.TaskService
import org.example.project.ui.components.edit.TaskEditDialog
import org.example.project.ui.components.kanban.KanbanBoard
import org.example.project.ui.components.search.GlobalSearch
import org.example.project.ui.components.table.TaskTable
import org.example.project.ui.components.quickadd.QuickAddTask
import org.example.project.ui.components.tabs.DelegateTabs
import org.example.project.ui.theme.AppTheme
import org.example.project.ui.theme.FontScaleSelector
import org.example.project.ui.theme.ThemePreferences
import org.example.project.ui.theme.ThemeSelector
import org.example.project.ui.theme.ThemeType

/**
 * Main layout component that organizes the entire application UI
 */
@Composable
fun MainLayout() {
    // Task service for data operations
    val taskService = remember { TaskService() }
    
    // State management
    var searchQuery by remember { mutableStateOf("") }
    var selectedDelegate by remember { mutableStateOf<String?>(null) }
    var selectedTask by remember { mutableStateOf<Task?>(null) }
    // activeView removed as we now show both views simultaneously
    var selectedTasks by remember { mutableStateOf(setOf<String>()) }
    var showEditDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<Task?>(null) }
    
    // Theme preferences
    var fontScale by remember { mutableFloatStateOf(ThemePreferences.fontScale) }
    var themeType by remember { mutableStateOf(ThemePreferences.themeType) }
    
    // Track when refresh is needed
    var refreshTrigger by remember { mutableIntStateOf(0) }
    
    // Filtered tasks based on search and delegate selection
    val tasks by remember(refreshTrigger, searchQuery, selectedDelegate) {
        derivedStateOf {
            val baseList = if (searchQuery.isNotBlank()) {
                taskService.searchTasks(searchQuery)
            } else if (selectedDelegate != null) {
                taskService.getTasksByDelegate(selectedDelegate!!)
            } else {
                taskService.getAllTasks()
            }
            baseList
        }
    }
    
    // Tasks organized by state with proper sorting
    val tasksByState by remember(tasks) {
        derivedStateOf {
            TaskState.values().associateWith { state ->
                taskService.getTasksByState(state)
            }
        }
    }
    
    // Available delegates for tabs
    val delegates by remember(refreshTrigger) {
        derivedStateOf {
            taskService.getAllDelegates()
        }
    }
    
    // Refresh function to update data after changes
    val refreshData = {
        refreshTrigger += 1
    }
    
    // Apply theme
    AppTheme(themeType = themeType, fontScale = fontScale) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top app bar with settings
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Title
                        Text(
                            text = "Tasklyy",
                            style = MaterialTheme.typography.titleLarge
                        )
                        
                        // Theme settings dialog
                        var showThemeSettings by remember { mutableStateOf(false) }
                        
                        Button(
                            onClick = { showThemeSettings = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        ) {
                            Text("⚙️ Settings")
                        }
                        
                        if (showThemeSettings) {
                            AlertDialog(
                                onDismissRequest = { showThemeSettings = false },
                                title = { Text("Theme Settings") },
                                text = {
                                    Column {
                                        ThemeSelector(
                                            initialThemeType = themeType,
                                            onThemeTypeChanged = { 
                                                themeType = it 
                                                ThemePreferences.themeType = it
                                            }
                                        )
                                        
                                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                                        
                                        FontScaleSelector(
                                            initialFontScale = fontScale,
                                            onFontScaleChanged = { 
                                                fontScale = it 
                                                ThemePreferences.fontScale = it
                                            }
                                        )
                                    }
                                },
                                confirmButton = {
                                    Button(onClick = { showThemeSettings = false }) {
                                        Text("Close")
                                    }
                                }
                            )
                        }
                    }
                }
                
                // Search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Global search
                    GlobalSearch(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        modifier = Modifier.weight(1f)
                    )
                    
                    Spacer(modifier = Modifier.width(16.dp))
                }
                
                // Note: View type selector removed as we're showing both views
                
                // Quick add task
                QuickAddTask(
                    onTaskAdded = { newTask ->
                        taskService.createTask(newTask)
                        refreshData()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
                
                // Delegate tabs
                DelegateTabs(
                    delegates = delegates,
                    selectedDelegate = selectedDelegate,
                    onDelegateSelected = { delegate ->
                        selectedDelegate = if (selectedDelegate == delegate) null else delegate
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Main content area - now showing both views
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                ) {
                    // Kanban view on top - taking 60% of the available space
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.6f)
                            .padding(bottom = 8.dp)
                    ) {
                        // For Kanban view, properly sort the tasks by state
                        val sortedTasks = if (searchQuery.isNotBlank() || selectedDelegate != null) {
                            // For filtered tasks, manually sort them by state and the required criteria
                            tasks.map { task ->
                                // Get task state and then sort properly by importance, urgency, and priority
                                val state = task.state
                                val sortedTasksForState = taskService.getTasksByState(state)
                                // Find the task in the sorted list to preserve its sorted position
                                val sortedIndex = sortedTasksForState.indexOfFirst { it.id == task.id }
                                // Return the task with its sorted index (or -1 if not found)
                                Pair(task, sortedIndex)
                            }.sortedWith(
                                // First by state ordinal
                                compareBy<Pair<Task, Int>> { it.first.state.ordinal }
                                // Then by the sorted index within that state (if found)
                                .thenBy { if (it.second >= 0) it.second else Int.MAX_VALUE }
                            ).map { it.first }
                        } else {
                            // If no filtering, get all tasks properly sorted by state
                            TaskState.values().flatMap { state ->
                                taskService.getTasksByState(state)
                            }
                        }
                        
                        KanbanBoard(
                            tasks = sortedTasks,
                            onTaskMoved = { taskId, newState ->
                                taskService.changeTaskState(taskId, newState)
                                refreshData()
                            },
                            onTaskSelected = { task ->
                                // Set selectedTasks to contain only this task's ID
                                selectedTasks = setOf(task.id)
                            },
                            onTaskDeleted = { taskId ->
                                taskService.deleteTask(taskId)
                                refreshData()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    // Table view at the bottom - taking 40% of the available space
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.4f)
                    ) {
                        // For table view, sort all tasks by importance, urgency, and priority
                        val tableSortedTasks = tasks.sortedWith(
                            compareByDescending<Task> { it.important }
                            .thenByDescending { it.urgent }
                            .thenBy { it.priority } // Changed to thenBy to correctly sort HIGH before MEDIUM before LOW
                        )
                        
                        TaskTable(
                            tasks = tableSortedTasks,
                            selectedTasks = selectedTasks,
                            onTaskSelected = { task, selected ->
                                selectedTasks = if (selected) {
                                    selectedTasks + task.id
                                } else {
                                    selectedTasks - task.id
                                }
                                selectedTask = if (selected) task else null
                            },
                            onViewHistory = { task ->
                                // TODO: Show task history dialog
                            },
                            onDeleteSelected = { taskIds ->
                                taskIds.forEach { taskService.deleteTask(it) }
                                selectedTasks = emptySet()
                                refreshData()
                            },
                            onEditSelected = { task ->
                                // Set the task to edit and show the dialog
                                taskToEdit = task
                                showEditDialog = true
                            },
                            onDelegateSelected = { taskIds, delegate ->
                                taskIds.forEach { taskService.delegateTask(it, delegate) }
                                refreshData()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            
            // Task Edit Dialog
            if (showEditDialog && taskToEdit != null) {
                TaskEditDialog(
                    task = taskToEdit!!,
                    onDismissRequest = { showEditDialog = false },
                    onSave = { updatedTask ->
                        taskService.updateTask(updatedTask)
                        refreshData()
                        showEditDialog = false
                        taskToEdit = null
                    }
                )
            }
        }
    }
}

// ViewType enum and SegmentedButton removed as we now show both views simultaneously