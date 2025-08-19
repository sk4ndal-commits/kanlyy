package org.example.project.ui.components.tabs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

/**
 * Component that displays tabs for each delegate for quick filtering
 */
@Composable
fun DelegateTabs(
    delegates: Set<String>,
    selectedDelegate: String?,
    onDelegateSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (delegates.isEmpty()) {
        return
    }
    
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(delegates.toList().sorted()) { delegate ->
                if (delegate != "Unassigned") {  // Don't show "Unassigned" in tabs
                    DelegateTab(
                        name = delegate,
                        isSelected = delegate == selectedDelegate,
                        onClick = { onDelegateSelected(delegate) }
                    )
                }
            }
        }
    }
}

/**
 * Individual tab for a delegate
 */
@Composable
private fun DelegateTab(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}