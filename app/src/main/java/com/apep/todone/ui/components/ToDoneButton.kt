package com.apep.todone.ui.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.apep.todone.ui.theme.Dimens
import com.apep.todone.ui.theme.ToDoneTheme

/**
 * Pill-shaped call-to-action button (48dp tall, fully rounded) used across the app.
 *
 * @param containerColor Background; defaults to the primary blue.
 */
@Composable
fun ToDoneButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .widthIn(max = Dimens.ButtonMaxWidth)
            .height(Dimens.ButtonHeight),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Preview
@Composable
private fun ToDoneButtonPreview() {
    ToDoneTheme(darkTheme = true) { ToDoneButton(text = "Get Started", onClick = {}) }
}
