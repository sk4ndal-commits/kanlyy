package org.example.project

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.example.project.ui.components.MainLayout
import org.example.project.ui.theme.AppTheme
import org.example.project.ui.theme.ThemeType
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    // Set default theme to light mode with slightly larger font for better readability
    AppTheme(themeType = ThemeType.LIGHT, fontScale = 1.1f) {
        MainLayout()
    }
}