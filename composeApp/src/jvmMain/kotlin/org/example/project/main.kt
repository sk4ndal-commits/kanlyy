package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.project.database.Database
import org.example.project.database.SQLiteDatabase

fun main() = application {
    // Initialize the database when the application starts
    SQLiteDatabase.initialize()
    
    Window(
        onCloseRequest = {
            // Close the database connection before exiting
            Database.close()
            exitApplication()
        },
        title = "Tasklyy",
    ) {
        App()
    }
}