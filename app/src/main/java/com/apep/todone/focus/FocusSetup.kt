package com.apep.todone.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apep.todone.R
import com.apep.todone.domain.model.Pomodoro
import com.apep.todone.domain.model.Task
import com.apep.todone.domain.model.Time
import com.apep.todone.domain.model.Timer
import com.apep.todone.ui.components.TaskStatusIcons
import com.apep.todone.ui.components.ToDoneButton
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors

internal val PomodoroMagenta = Color(0xFFC400C4)
internal val GoGreen = Color(0xFF2BD92B)
private val PresetColors = listOf(Color(0xFF1E78D6), Color(0xFF2ECC71), Color(0xFFA855F7), Color(0xFFE5E02A))

/** Callbacks of the three-step setup screen. */
data class FocusSetupActions(
    val onAddTasks: () -> Unit = {},
    val onSelectKind: (TimerKind) -> Unit = {},
    val onEditTimer: () -> Unit = {},
    val onSelectTimerPreset: (Timer) -> Unit = {},
    val onSelectPomodoroPreset: (Pomodoro) -> Unit = {},
    val onRemoveTimerPreset: (Timer) -> Unit = {},
    val onRemovePomodoroPreset: (Pomodoro) -> Unit = {},
    val onGo: () -> Unit = {},
)

/** Step 1 (tasks), step 2 (timer type) and step 3 (adjust and go). Later steps stay dim until unlocked. */
@Composable
fun FocusSetupContent(
    state: FocusUiState,
    actions: FocusSetupActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(horizontal = 26.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StepHeader(R.string.focus_step1_title, R.string.focus_step1_body, active = true)
        state.sessionTasks.forEach { SessionTaskRow(it) }
        ToDoneButton(
            text = stringResource(if (state.selectedTaskIds.isEmpty()) R.string.focus_add_task else R.string.focus_edit_tasks),
            onClick = actions.onAddTasks,
            modifier = Modifier.fillMaxWidth(),
        )
        StepDivider()

        StepHeader(R.string.focus_step2_title, R.string.focus_step2_body, active = state.canChooseKind)
        KindButton(R.string.focus_classic_timer, MaterialTheme.colorScheme.primary, TimerKind.CLASSIC, state, actions)
        KindButton(R.string.focus_pomodoro_timer, PomodoroMagenta, TimerKind.POMODORO, state, actions)
        StepDivider()

        StepHeader(R.string.focus_step3_title, R.string.focus_step3_body, active = state.canEditTimer)
        if (state.canEditTimer) PresetsAndSummary(state, actions)
        ToDoneButton(
            text = stringResource(
                when (state.timerKind) {
                    TimerKind.CLASSIC -> R.string.focus_edit_classic_timer
                    TimerKind.POMODORO -> R.string.focus_edit_pomodoro_timer
                    null -> R.string.focus_edit_timer
                },
            ),
            onClick = actions.onEditTimer,
            enabled = state.canEditTimer,
            containerColor = if (state.timerKind == TimerKind.POMODORO) PomodoroMagenta else MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.canGo) {
            ToDoneButton(
                text = stringResource(R.string.focus_go),
                onClick = actions.onGo,
                containerColor = GoGreen,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StepHeader(title: Int, body: Int, active: Boolean) {
    Column(Modifier.alpha(if (active) 1f else 0.4f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(title), style = MaterialTheme.typography.bodyLarge)
        Text(
            stringResource(body),
            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = MaterialTheme.todoneColors.subtleText,
        )
    }
}

@Composable
private fun StepDivider() {
    HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.todoneColors.indicatorInactive)
}

@Composable
private fun KindButton(label: Int, color: Color, kind: TimerKind, state: FocusUiState, actions: FocusSetupActions) {
    val dimmed = state.timerKind != null && state.timerKind != kind
    ToDoneButton(
        text = stringResource(label),
        onClick = { actions.onSelectKind(kind) },
        enabled = state.canChooseKind,
        containerColor = if (dimmed) color.copy(alpha = 0.3f) else color,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun SessionTaskRow(task: Task) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        ToDoneCheckbox(checked = true, onCheckedChange = null)
        Text(
            task.label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
        )
        TaskStatusIcons(task.isImportant, task.isRecurring, task.autoDeleteEnabled, iconSize = 16.dp)
    }
}

@Composable
private fun PresetsAndSummary(state: FocusUiState, actions: FocusSetupActions) {
    val classic = state.timerKind == TimerKind.CLASSIC
    val chosen = if (classic) state.timer.time != null else state.pomodoro != null
    if (chosen) {
        ChosenTimerCard(classic, state)
    }
    val hasPresets = if (classic) state.timerPresets.isNotEmpty() else state.pomodoroPresets.isNotEmpty()
    if (hasPresets) {
        Text(stringResource(R.string.focus_my_presets), style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (classic) {
                state.timerPresets.forEachIndexed { index, preset ->
                    PresetCard(
                        color = PresetColors[index % PresetColors.size],
                        onClick = { actions.onSelectTimerPreset(preset) },
                        onLongClick = { actions.onRemoveTimerPreset(preset) },
                    ) { TimeLines(preset.time ?: Time.ZERO) }
                }
            } else {
                state.pomodoroPresets.forEachIndexed { index, preset ->
                    PresetCard(
                        color = PresetColors[index % PresetColors.size],
                        onClick = { actions.onSelectPomodoroPreset(preset) },
                        onLongClick = { actions.onRemovePomodoroPreset(preset) },
                    ) { PomodoroLines(preset) }
                }
            }
        }
    }
}

/** The currently chosen timer, shown as a highlighted card above the presets. */
@Composable
private fun ChosenTimerCard(classic: Boolean, state: FocusUiState) {
    Box(
        Modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        if (classic) TimeLines(state.timer.time ?: Time.ZERO) else state.pomodoro?.let { PomodoroLines(it) }
    }
}

@Composable
private fun PresetCard(color: Color, onClick: () -> Unit, onLongClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .background(color.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) { content() }
}

@Composable
private fun TimeLines(time: Time) {
    Column(horizontalAlignment = Alignment.End) {
        UnitLine(time.hr, R.string.focus_hrs)
        UnitLine(time.min, R.string.focus_min)
        UnitLine(time.sec, R.string.focus_sec)
    }
}

@Composable
private fun PomodoroLines(pomodoro: Pomodoro) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        listOf(pomodoro.workDuration, pomodoro.shortBreakDuration, pomodoro.longBreakDuration).forEach { TimeLines(it) }
        Column {
            Text("${pomodoro.workSessionPerSet}${stringResource(R.string.focus_per_set)}", style = MaterialTheme.typography.bodyMedium)
            Text("${pomodoro.sets} ${stringResource(R.string.focus_sets)}", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun UnitLine(value: Int, unit: Int) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text("%02d".format(value), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.todoneColors.timerIcon)
        Text(
            stringResource(unit),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
            color = MaterialTheme.todoneColors.subtleText,
            modifier = Modifier.padding(start = 2.dp, bottom = 3.dp),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 900)
@Composable
private fun FocusSetupPreview() {
    ToDoneTheme(darkTheme = true) {
        FocusSetupContent(
            state = FocusUiState(
                selectedTaskIds = setOf(1),
                sessionTasks = listOf(Task("Take the dog for a walk", isImportant = true, taskId = 1)),
                timerKind = TimerKind.CLASSIC,
                timer = Timer(Time(0, 45, 0)),
                timerPresets = listOf(Timer(Time(0, 45, 0), isPreset = true, isFocusPreset = true)),
            ),
            actions = FocusSetupActions(),
        )
    }
}
