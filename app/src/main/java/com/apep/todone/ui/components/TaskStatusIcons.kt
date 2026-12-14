package com.apep.todone.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.apep.todone.R
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors

/**
 * The three status icons of a task: important star, recurring timer and auto-delete.
 * Inactive icons are drawn dimmed.
 */
@Composable
fun TaskStatusIcons(
    isImportant: Boolean,
    isRecurring: Boolean,
    autoDelete: Boolean,
    modifier: Modifier = Modifier,
    iconSize: Dp = 18.dp,
) {
    val colors = MaterialTheme.todoneColors
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatusIcon(Icons.Filled.Star, stringResource(R.string.task_icon_important), colors.star, isImportant, iconSize)
        StatusIcon(Icons.Outlined.Timer, stringResource(R.string.task_icon_recurring), colors.timerIcon, isRecurring, iconSize)
        StatusIcon(
            Icons.Outlined.AutoDelete, stringResource(R.string.task_icon_auto_delete), colors.autoDelete, autoDelete, iconSize,
        )
    }
}

@Composable
private fun StatusIcon(
    icon: ImageVector,
    description: String,
    color: Color,
    active: Boolean,
    size: Dp,
) {
    Icon(
        imageVector = icon,
        contentDescription = description,
        tint = color.copy(alpha = if (active) 1f else INACTIVE_ALPHA),
        modifier = Modifier.size(size),
    )
}

private const val INACTIVE_ALPHA = 0.3f

@Preview
@Composable
private fun TaskStatusIconsPreview() {
    ToDoneTheme(darkTheme = true) {
        TaskStatusIcons(isImportant = true, isRecurring = false, autoDelete = true)
    }
}
