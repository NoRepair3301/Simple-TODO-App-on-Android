package com.apep.todone.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.apep.todone.R
import com.apep.todone.domain.model.Task
import com.apep.todone.domain.model.Time
import com.apep.todone.ui.components.NumberWheel
import com.apep.todone.ui.components.TaskStatusIcons
import com.apep.todone.ui.components.ToDoneButton
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.components.ToDoneDialog
import com.apep.todone.ui.theme.todoneColors

private val PresetPurple = Color(0xFF8A1FE0)

/** Step 1 dialog: tick pending tasks or type a new one, then proceed. */
@Composable
fun AddTasksDialog(
    availableTasks: List<Task>,
    sessionTasks: List<Task>,
    selectedTaskIds: Set<Long>,
    onToggleTask: (Long) -> Unit,
    onAddNewTask: (String) -> Unit,
    onProceed: () -> Unit,
) {
    var label by rememberSaveable { mutableStateOf("") }
    // Tasks created in this dialog are not "pending" yet when first listed, so show ticked session tasks too.
    val listed = (availableTasks + sessionTasks.filter { task -> availableTasks.none { it.taskId == task.taskId } })
        .filterNot { it.isDone && it.taskId !in selectedTaskIds }
    ToDoneDialog(onDismissRequest = onProceed) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.focus_add_tasks_title), style = MaterialTheme.typography.titleLarge)
            Column(
                Modifier.heightIn(max = 240.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (listed.isEmpty()) {
                    Text(
                        stringResource(R.string.focus_no_pending_tasks),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.todoneColors.subtleText,
                    )
                }
                listed.forEach { task ->
                    val id = task.taskId ?: return@forEach
                    Row(
                        Modifier.fillMaxWidth().clickable { onToggleTask(id) }.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ToDoneCheckbox(checked = id in selectedTaskIds, onCheckedChange = { onToggleTask(id) })
                        Text(
                            task.label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                        )
                        TaskStatusIcons(task.isImportant, task.isRecurring, task.autoDeleteEnabled, iconSize = 16.dp)
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.todoneColors.subtleText.copy(alpha = 0.4f))
            Text(stringResource(R.string.focus_new_task_title), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(
                    value = label,
                    onValueChange = { label = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        Box(
                            Modifier
                                .height(40.dp)
                                .border(1.dp, MaterialTheme.todoneColors.subtleText, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (label.isEmpty()) {
                                Text(
                                    stringResource(R.string.focus_new_task_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.todoneColors.subtleText,
                                )
                            }
                            inner()
                        }
                    },
                )
                ToDoneButton(
                    text = stringResource(R.string.focus_new_task_add),
                    enabled = label.isNotBlank(),
                    onClick = {
                        onAddNewTask(label)
                        label = ""
                    },
                    modifier = Modifier.height(40.dp),
                )
            }
            ToDoneButton(
                text = stringResource(R.string.focus_proceed),
                onClick = onProceed,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Step 3 dialog for the classic timer: hours, minutes and seconds wheels. */
@Composable
fun ClassicTimerDialog(
    time: Time,
    onTimeChange: (Time) -> Unit,
    onSet: () -> Unit,
    onSavePreset: () -> Unit,
    onDismiss: () -> Unit,
) {
    ToDoneDialog(onDismissRequest = onDismiss) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.focus_edit_classic_timer), style = MaterialTheme.typography.titleLarge)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UnitWheel(time.hr, 0..MAX_HOURS, R.string.focus_hrs) { onTimeChange(time.copy(hr = it)) }
                UnitWheel(time.min, 0..59, R.string.focus_min) { onTimeChange(time.copy(min = it)) }
                UnitWheel(time.sec, 0..59, R.string.focus_sec) { onTimeChange(time.copy(sec = it)) }
            }
            ToDoneButton(
                text = stringResource(R.string.focus_set_timer),
                onClick = onSet,
                enabled = !time.isZero,
                modifier = Modifier.fillMaxWidth(),
            )
            ToDoneButton(
                text = stringResource(R.string.focus_save_preset),
                onClick = onSavePreset,
                enabled = !time.isZero,
                containerColor = PresetPurple,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun UnitWheel(value: Int, range: IntRange, label: Int, onChange: (Int) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NumberWheel(value = value, range = range, onValueChange = onChange, description = stringResource(label), modifier = Modifier.size(width = 72.dp, height = 120.dp))
        Text(stringResource(label), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.todoneColors.subtleText)
    }
}

/**
 * Step 3 dialog for the pomodoro: five questions, one per page, with a progress strip at the top.
 * The wheels read and write minutes (or a plain count for sessions and sets).
 */
@Composable
fun PomodoroWizardDialog(
    step: Int,
    draft: PomodoroDraft,
    onDraftChange: ((PomodoroDraft) -> PomodoroDraft) -> Unit,
    onProceed: () -> Unit,
    onBack: () -> Unit,
    onSet: () -> Unit,
    onSavePreset: () -> Unit,
) {
    val last = step == POMODORO_STEPS
    ToDoneDialog(onDismissRequest = onBack) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (n in 1..POMODORO_STEPS) {
                    Text(
                        text = n.toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (n <= step) MaterialTheme.colorScheme.onBackground else MaterialTheme.todoneColors.subtleText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(22.dp)
                            .border(1.dp, if (n <= step) MaterialTheme.colorScheme.onBackground else MaterialTheme.todoneColors.subtleText, RoundedCornerShape(50))
                            .padding(top = 3.dp),
                    )
                    if (n < POMODORO_STEPS) HorizontalDivider(Modifier.size(width = 10.dp, height = 1.dp))
                }
            }
            Text(stringResource(R.string.focus_wizard_step, step), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(wizardPrompt(step)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.todoneColors.subtleText,
            )
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                when (step) {
                    1 -> NumberWheel(draft.workMinutes, 1..MAX_WORK_MINUTES, { v -> onDraftChange { it.copy(workMinutes = v) } }, description = stringResource(R.string.focus_min), modifier = Modifier.size(width = 96.dp, height = 120.dp))
                    2 -> NumberWheel(draft.shortBreakMinutes, 0..MAX_BREAK_MINUTES, { v -> onDraftChange { it.copy(shortBreakMinutes = v) } }, description = stringResource(R.string.focus_min), modifier = Modifier.size(width = 96.dp, height = 120.dp))
                    3 -> NumberWheel(draft.longBreakMinutes, 0..MAX_BREAK_MINUTES, { v -> onDraftChange { it.copy(longBreakMinutes = v) } }, description = stringResource(R.string.focus_min), modifier = Modifier.size(width = 96.dp, height = 120.dp))
                    4 -> NumberWheel(draft.sessionsPerSet, 1..MAX_COUNT, { v -> onDraftChange { it.copy(sessionsPerSet = v) } }, description = stringResource(R.string.focus_per_set), modifier = Modifier.size(width = 96.dp, height = 120.dp))
                    else -> NumberWheel(draft.sets, 1..MAX_COUNT, { v -> onDraftChange { it.copy(sets = v) } }, description = stringResource(R.string.focus_sets), modifier = Modifier.size(width = 96.dp, height = 120.dp))
                }
            }
            if (last) {
                ToDoneButton(
                    text = stringResource(R.string.focus_set_pomodoro),
                    onClick = onSet,
                    enabled = draft.isValid,
                    modifier = Modifier.fillMaxWidth(),
                )
                ToDoneButton(
                    text = stringResource(R.string.focus_save_preset),
                    onClick = onSavePreset,
                    enabled = draft.isValid,
                    containerColor = PresetPurple,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                ToDoneButton(
                    text = stringResource(R.string.focus_proceed),
                    onClick = onProceed,
                    enabled = step != 1 || draft.workMinutes > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ToDoneButton(
                text = stringResource(R.string.focus_back),
                onClick = onBack,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun wizardPrompt(step: Int): Int = when (step) {
    1 -> R.string.focus_wizard_work
    2 -> R.string.focus_wizard_short_break
    3 -> R.string.focus_wizard_long_break
    4 -> R.string.focus_wizard_sessions
    else -> R.string.focus_wizard_sets
}

private const val MAX_HOURS = 23
private const val MAX_WORK_MINUTES = 180
private const val MAX_BREAK_MINUTES = 60
private const val MAX_COUNT = 12
