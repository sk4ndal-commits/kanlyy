package org.example.project.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Tasklyy theme constants and dimensions for consistent UI across the application.
 * Use these constants instead of hardcoded values throughout the UI components.
 */
object TasklyyTheme {
    // Spacing
    object Spacing {
        val xxs: Dp = 2.dp
        val xs: Dp = 4.dp
        val small: Dp = 8.dp
        val medium: Dp = 16.dp
        val large: Dp = 24.dp
        val xl: Dp = 32.dp
        val xxl: Dp = 48.dp
        
        // Content padding values
        val contentPaddingSmall = PaddingValues(small)
        val contentPaddingMedium = PaddingValues(medium)
        val contentPaddingLarge = PaddingValues(large)
        
        // Specific component spacing
        val cardPadding = PaddingValues(horizontal = medium, vertical = small)
        val buttonPadding = PaddingValues(horizontal = medium, vertical = small)
        val inputFieldPadding = PaddingValues(horizontal = small, vertical = xs)
    }
    
    // Elevation
    object Elevation {
        val none: Dp = 0.dp
        val small: Dp = 1.dp
        val medium: Dp = 2.dp
        val large: Dp = 4.dp
        val xl: Dp = 8.dp
    }
    
    // Border
    object Border {
        val thin = BorderStroke(1.dp, Color.Unspecified)
        val medium = BorderStroke(2.dp, Color.Unspecified)
        val thick = BorderStroke(3.dp, Color.Unspecified)
        
        @Composable
        fun defaultBorder() = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        
        @Composable
        fun accentBorder() = BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
    }
    
    // Shape
    object Shape {
        val smallCornerRadius = 4.dp
        val mediumCornerRadius = 8.dp
        val largeCornerRadius = 16.dp
    }
    
    // Text Sizes (scaled by the font scale factor)
    object TextSize {
        @Composable
        fun tiny() = (10.sp * LocalFontScale.current)
        
        @Composable
        fun small() = (12.sp * LocalFontScale.current)
        
        @Composable
        fun medium() = (14.sp * LocalFontScale.current)
        
        @Composable
        fun large() = (16.sp * LocalFontScale.current)
        
        @Composable
        fun xl() = (20.sp * LocalFontScale.current)
        
        @Composable
        fun xxl() = (24.sp * LocalFontScale.current)
    }
    
    // Priority colors with context-aware variants
    object PriorityColors {
        @Composable
        fun highColor() = priorityHigh
        
        @Composable
        fun mediumColor() = priorityMedium
        
        @Composable
        fun lowColor() = priorityLow
        
        @Composable
        fun getColorForPriority(priority: org.example.project.model.Priority): Color {
            return when (priority) {
                org.example.project.model.Priority.HIGH -> highColor()
                org.example.project.model.Priority.MEDIUM -> mediumColor()
                org.example.project.model.Priority.LOW -> lowColor()
            }
        }
    }
    
    // Task state colors with context-aware variants
    object StateColors {
        @Composable
        fun committedColor() = stateCommitted
        
        @Composable
        fun testingColor() = stateTesting
        
        @Composable
        fun prOpenColor() = statePrOpen
        
        @Composable
        fun prReviewColor() = statePrReview
        
        @Composable
        fun prChangesResolvedColor() = statePrChangesResolved
        
        @Composable
        fun closedColor() = stateClosed
        
        @Composable
        fun getColorForState(state: org.example.project.model.TaskState): Color {
            return when (state) {
                org.example.project.model.TaskState.COMMITTED -> committedColor()
                org.example.project.model.TaskState.TESTING -> testingColor()
                org.example.project.model.TaskState.PR_OPEN -> prOpenColor()
                org.example.project.model.TaskState.PR_REVIEW -> prReviewColor()
                org.example.project.model.TaskState.PR_CHANGES_RESOLVED -> prChangesResolvedColor()
                org.example.project.model.TaskState.CLOSED -> closedColor()
            }
        }
    }
}