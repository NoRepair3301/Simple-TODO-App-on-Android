package com.apep.todone.focus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.apep.todone.R
import com.apep.todone.domain.model.Task
import com.apep.todone.domain.model.Time
import com.apep.todone.ui.components.ToDoneButton
import com.apep.todone.ui.components.ToDoneCheckbox
import com.apep.todone.ui.theme.DigitalFontFamily
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors

/** `MM:SS`, or `HH:MM:SS` once the time reaches an hour. */
fun Time.toRunText(): String = if (hr > 0) toClockString() else toClockString().substring(HOURS_PREFIX_LENGTH)

private const val HOURS_PREFIX_LENGTH = 3

/**
 * What the run screen shows; the same layout serves the classic timer and the pomodoro.
 *
 * @property setText `Set: 1/2`, or `null` for the classic timer.
 * @property positionText `Session: 1/3` / `Break: 1/3`, or `null` for the classic timer.
 * @property totalText The length of the current block, e.g. `00:45:00`.
 * @property timeText The time left, e.g. `12:30`.
 * @property label `FOCUS`, `WORK`, `RELAX`, `PAUSED` or `TIME UP`.
 */
data class RunDisplay(
    val setText: String?,
    val positionText: String?,
    val totalText: String,
    val timeText: String,
    val progress: Float,
    val label: String,
    val isRelax: Boolean,
    val phase: RunPhase,
)

/** Callbacks of the run screen. */
data class RunActions(
    val onPause: () -> Unit = {},
    val onResume: () -> Unit = {},
    val onStop: () -> Unit = {},
    val onDone: () -> Unit = {},
    val onTaskCheckedChange: (Task, Boolean) -> Unit = { _, _ -> },
)

/** The running timer: block counters, big countdown, progress, state label, tasks and controls. */
@Composable
fun FocusRunContent(
    display: RunDisplay,
    tasks: List<Task>,
    actions: RunActions,
    modifier: Modifier = Modifier,
) {
    val accent = if (display.isRelax) MaterialTheme.todoneColors.relax else MaterialTheme.todoneColors.clockDigits
    val progressDescription = stringResource(R.string.focus_run_progress)
    Column(modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (display.setText != null && display.positionText != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.focus_run_set, display.setText), style = MaterialTheme.typography.bodyLarge, color = accent)
                Text(display.positionText, style = MaterialTheme.typography.bodyLarge, color = accent)
            }
        }
        Text(
            display.totalText,
            style = TextStyle(fontFamily = DigitalFontFamily, fontSize = 18.sp, color = accent.copy(alpha = 0.5f)),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        )
        Text(
            display.timeText,
            style = TextStyle(fontFamily = DigitalFontFamily, fontWeight = FontWeight.Bold, fontSize = 72.sp, color = accent),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth(),
        )
        LinearProgressIndicator(
            progress = { display.progress },
            color = accent,
            trackColor = MaterialTheme.todoneColors.indicatorInactive,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = progressDescription },
        )
        Text(
            display.label,
            style = MaterialTheme.typography.headlineLarge,
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )
        RunControls(display.phase, actions)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.weight(1f)) {
            items(tasks, key = { it.taskId ?: it.label }) { task ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ToDoneCheckbox(checked = task.isDone, onCheckedChange = { actions.onTaskCheckedChange(task, it) })
                    Text(
                        task.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (task.isDone) MaterialTheme.todoneColors.doneText else MaterialTheme.colorScheme.onBackground,
                        textDecoration = if (task.isDone) TextDecoration.LineThrough else null,
                        modifier = Modifier.padding(start = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RunControls(phase: RunPhase, actions: RunActions) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        when (phase) {
            RunPhase.RUN -> {
                ToDoneButton(stringResource(R.string.focus_run_pause), actions.onPause, Modifier.weight(1f))
                ToDoneButton(stringResource(R.string.focus_run_stop), actions.onStop, Modifier.weight(1f), containerColor = STOP_RED)
            }
            RunPhase.PAUSE -> {
                ToDoneButton(stringResource(R.string.focus_run_resume), actions.onResume, Modifier.weight(1f), containerColor = GoGreen, contentColor = Color.White)
                ToDoneButton(stringResource(R.string.focus_run_stop), actions.onStop, Modifier.weight(1f), containerColor = STOP_RED)
            }
            RunPhase.TIME_UP, RunPhase.STOP ->
                ToDoneButton(stringResource(R.string.focus_run_done), actions.onDone, Modifier.weight(1f))
            RunPhase.ADD, RunPhase.END -> Unit
        }
    }
}

private val STOP_RED = Color(0xFFE04C4C)

@Preview(showBackground = true, backgroundColor = 0xFF000000, widthDp = 412, heightDp = 800)
@Composable
private fun FocusRunPreview() {
    ToDoneTheme(darkTheme = true) {
        FocusRunContent(
            display = RunDisplay("1/2", "Break: 1/3", "00:05:00", Time(0, 4, 12).toRunText(), 0.16f, "RELAX", true, RunPhase.RUN),
            tasks = listOf(Task("Finish physics homework", taskId = 1), Task("Finish chemistry homework", isDone = true, taskId = 2)),
            actions = RunActions(),
        )
    }
}
