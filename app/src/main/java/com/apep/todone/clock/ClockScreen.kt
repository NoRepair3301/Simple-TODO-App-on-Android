package com.apep.todone.clock

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.BrightnessMedium
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apep.todone.R
import com.apep.todone.ui.theme.DigitalFontFamily
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors
import java.time.ZonedDateTime

private val StartGreen = Color(0xFF1DB954)
private val PauseBlue = Color(0xFF16337A)
private val ResetRed = Color(0xFF4A1A1A)
private val Amber = Color(0xFF3A3A0A)
private val WarningYellow = Color(0xFFFFD60A)

/** Stateful entry point of the Clock screen, hosting the clock and the stopwatch. */
@Composable
fun ClockScreen(
    viewModel: ClockViewModel,
    stopwatchViewModel: StopwatchViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stopwatch by stopwatchViewModel.uiState.collectAsStateWithLifecycle()
    DimEffect(state.isDimmed)
    ClockContent(
        state = state,
        stopwatch = stopwatch,
        actions = ClockActions(
            onSelectMode = viewModel::selectMode,
            onCycleAccent = viewModel::cycleAccent,
            onToggleDim = viewModel::toggleDim,
            onToggleFullScreen = viewModel::toggleFullScreen,
            onDismissAlert = viewModel::dismissTimeZoneAlert,
            onStart = stopwatchViewModel::start,
            onPause = stopwatchViewModel::pause,
            onReset = stopwatchViewModel::reset,
        ),
        modifier = modifier,
    )
}

/** Callbacks of the Clock screen. */
data class ClockActions(
    val onSelectMode: (ClockMode) -> Unit = {},
    val onCycleAccent: () -> Unit = {},
    val onToggleDim: () -> Unit = {},
    val onToggleFullScreen: () -> Unit = {},
    val onDismissAlert: () -> Unit = {},
    val onStart: () -> Unit = {},
    val onPause: () -> Unit = {},
    val onReset: () -> Unit = {},
)

/** Stateless Clock screen. Lays out in two columns when the window is wider than it is tall. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClockContent(
    state: ClockUiState,
    stopwatch: StopwatchUiState,
    actions: ClockActions,
    modifier: Modifier = Modifier,
) {
    val accent = state.accent.toColor()
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = {},
                onLongClick = actions.onToggleFullScreen,
            ),
    ) {
        val landscape = maxWidth > maxHeight
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            TopBar(state, accent, showMiniClock = state.mode == ClockMode.STOPWATCH && !landscape, actions)
            if (state.showTimeZoneAlert) {
                Text(
                    text = stringResource(R.string.clock_timezone_alert),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp)
                        .background(Amber, RoundedCornerShape(6.dp))
                        .clickable(onClick = actions.onDismissAlert)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            if (landscape) {
                Row(Modifier.weight(1f).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Readout(state, stopwatch, accent, actions, digitScale = 0.8f)
                    }
                    ModeSelector(state.mode, actions.onSelectMode, vertical = true)
                }
            } else {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Readout(state, stopwatch, accent, actions, digitScale = 1f)
                }
                ModeSelector(state.mode, actions.onSelectMode, vertical = false)
                if (state.mode == ClockMode.STOPWATCH) StopwatchButtons(stopwatch, actions)
            }
            Text(
                text = stringResource(R.string.clock_fullscreen_hint),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.todoneColors.subtleText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun TopBar(state: ClockUiState, accent: Color, showMiniClock: Boolean, actions: ClockActions) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = actions.onToggleDim) {
            Icon(
                Icons.Outlined.BrightnessMedium,
                contentDescription = stringResource(R.string.clock_dim),
                tint = if (state.isDimmed) accent else Color.White,
            )
        }
        if (state.timeZoneMismatch) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Public, contentDescription = null, tint = Color.White)
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = stringResource(R.string.clock_timezone_warning),
                    tint = WarningYellow,
                    modifier = Modifier.size(16.dp).align(Alignment.BottomEnd),
                )
            }
        }
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
            if (showMiniClock) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val display = state.display
                    DigitalText("${display.time} ${display.period}", 24.sp, accent)
                    DigitalText(display.date, 9.sp, accent)
                }
            }
        }
        IconButton(onClick = actions.onCycleAccent) {
            Icon(
                Icons.Outlined.Palette,
                contentDescription = stringResource(R.string.clock_palette),
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun Readout(
    state: ClockUiState,
    stopwatch: StopwatchUiState,
    accent: Color,
    actions: ClockActions,
    digitScale: Float,
) {
    when (state.mode) {
        ClockMode.CLOCK -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val display = state.display
            Row(verticalAlignment = Alignment.Bottom) {
                DigitalText(display.time, (64 * digitScale).sp, accent)
                DigitalText(display.period, (24 * digitScale).sp, accent, Modifier.padding(start = 4.dp, bottom = 8.dp))
            }
            DigitalText(display.date, (26 * digitScale).sp, accent, Modifier.padding(top = 20.dp))
            Text(
                text = display.zone,
                style = MaterialTheme.typography.bodyLarge,
                color = accent,
                modifier = Modifier.padding(top = 20.dp),
            )
        }
        ClockMode.STOPWATCH -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.Bottom) {
                DigitalText(stopwatch.timeText, (72 * digitScale).sp, accent)
                DigitalText(
                    text = ".%02d".format(stopwatch.centiseconds),
                    size = (26 * digitScale).sp,
                    color = accent,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            if (digitScale < 1f) {
                Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StopwatchButtons(stopwatch, actions, compact = true)
                }
            }
        }
    }
}

@Composable
private fun StopwatchButtons(stopwatch: StopwatchUiState, actions: ClockActions, compact: Boolean = false) {
    val running = stopwatch.status == StopwatchStatus.RUNNING
    if (compact) {
        // One row of three buttons, used in landscape.
        PillButton(stringResource(R.string.stopwatch_pause), PauseBlue, running, actions.onPause, Modifier.width(120.dp))
        PillButton(stringResource(R.string.stopwatch_start), StartGreen, !running, actions.onStart, Modifier.width(120.dp))
        PillButton(stringResource(R.string.stopwatch_reset), ResetRed, stopwatch.canReset, actions.onReset, Modifier.width(120.dp))
        return
    }
    Column(Modifier.fillMaxWidth().padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
            PillButton(stringResource(R.string.stopwatch_pause), PauseBlue, running, actions.onPause, Modifier.weight(1f))
            PillButton(stringResource(R.string.stopwatch_start), StartGreen, !running, actions.onStart, Modifier.weight(1f))
        }
        PillButton(stringResource(R.string.stopwatch_reset), ResetRed, stopwatch.canReset, actions.onReset, Modifier.fillMaxWidth())
    }
}

@Composable
private fun PillButton(
    text: String,
    color: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(57.dp),
        shape = MaterialTheme.shapes.extraLarge,
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = Color.White,
            disabledContainerColor = color.copy(alpha = 0.55f),
            disabledContentColor = Color.White.copy(alpha = 0.4f),
        ),
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun ModeSelector(selected: ClockMode, onSelect: (ClockMode) -> Unit, vertical: Boolean) {
    val items = listOf(
        Triple(ClockMode.CLOCK, Icons.Outlined.AccessTime, R.string.clock_mode_clock),
        Triple(ClockMode.STOPWATCH, Icons.Outlined.Timer, R.string.clock_mode_stopwatch),
    )
    val content: @Composable () -> Unit = {
        items.forEach { (mode, icon, label) ->
            ModeIcon(icon, stringResource(label), mode == selected) { onSelect(mode) }
        }
    }
    if (vertical) {
        Column(verticalArrangement = Arrangement.spacedBy(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            content()
        }
    } else {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(48.dp, Alignment.CenterHorizontally),
        ) { content() }
    }
}

@Composable
private fun ModeIcon(icon: ImageVector, description: String, selected: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = if (selected) MaterialTheme.todoneColors.timerIcon else MaterialTheme.todoneColors.indicatorInactive,
            modifier = Modifier.size(44.dp),
        )
    }
}

@Composable
private fun DigitalText(
    text: String,
    size: TextUnit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = TextStyle(fontFamily = DigitalFontFamily, fontWeight = FontWeight.Bold, fontSize = size, color = color),
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun ClockAccent.toColor(): Color = when (this) {
    ClockAccent.BLUE -> MaterialTheme.todoneColors.clockDigits
    ClockAccent.GREEN -> StartGreen
    ClockAccent.ORANGE -> Color(0xFFFF9500)
    ClockAccent.PINK -> Color(0xFFFF4D8D)
    ClockAccent.WHITE -> Color.White
}

/** Turns the window brightness down while [dimmed], restoring the system value afterwards. */
@Composable
private fun DimEffect(dimmed: Boolean) {
    val window = LocalContext.current.findActivity()?.window ?: return
    DisposableEffect(window, dimmed) {
        val attrs = window.attributes
        attrs.screenBrightness = if (dimmed) DIM_BRIGHTNESS else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        window.attributes = attrs
        onDispose {
            val reset = window.attributes
            reset.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = reset
        }
    }
}

private const val DIM_BRIGHTNESS = 0.05f

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private val PreviewNow: ZonedDateTime = ZonedDateTime.parse("2026-08-17T06:05:56+05:30[Asia/Kolkata]")

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 800)
@Composable
private fun ClockPreview() {
    ToDoneTheme(darkTheme = true) {
        ClockContent(
            state = ClockUiState(now = PreviewNow, timeZoneMismatch = true),
            stopwatch = StopwatchUiState(),
            actions = ClockActions(),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 800)
@Composable
private fun StopwatchPreview() {
    ToDoneTheme(darkTheme = true) {
        ClockContent(
            state = ClockUiState(mode = ClockMode.STOPWATCH, now = PreviewNow),
            stopwatch = StopwatchUiState(StopwatchStatus.PAUSED, 83_450),
            actions = ClockActions(),
        )
    }
}
