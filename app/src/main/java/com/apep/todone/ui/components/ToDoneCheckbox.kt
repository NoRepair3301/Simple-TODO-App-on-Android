package com.apep.todone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.ToDoneTheme

/**
 * Square checkbox from the design: an outlined box when unchecked, a solid blue box with a white
 * tick when checked. Pass `onCheckedChange = null` for a purely decorative checkbox.
 */
@Composable
fun ToDoneCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.CheckboxSize,
) {
    val shape = MaterialTheme.shapes.extraSmall
    val interaction = if (onCheckedChange != null) {
        Modifier.toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(size)
            .then(interaction)
            .then(
                if (checked) {
                    Modifier.background(MaterialTheme.colorScheme.primary, shape)
                } else {
                    Modifier.border(size / 10, MaterialTheme.colorScheme.outline, shape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(size * 0.75f),
            )
        }
    }
}

@Preview
@Composable
private fun ToDoneCheckboxPreview() {
    ToDoneTheme(darkTheme = true) {
        ToDoneCheckbox(checked = true, onCheckedChange = {})
    }
}
