package com.apep.todone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.apep.todone.ui.theme.ToDoneTheme
import androidx.compose.material3.Text

private val DialogShape = RoundedCornerShape(28.dp)
private val DialogBackground = Brush.verticalGradient(listOf(Color(0xFF14143E), Color(0xFF0E0E2C)))
private val DialogBorder = Color(0x33FFFFFF)

/**
 * Modal card from the design: a deep-navy gradient panel with a hairline border, centred on a dimmed
 * scrim. [content] is laid out inside the card.
 */
@Composable
fun ToDoneDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth(0.85f)
                .widthIn(max = 360.dp)
                .background(DialogBackground, DialogShape)
                .border(1.dp, DialogBorder, DialogShape),
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun ToDoneDialogPreview() {
    ToDoneTheme(darkTheme = true) {
        ToDoneDialog(onDismissRequest = {}) { Text("Hello") }
    }
}
