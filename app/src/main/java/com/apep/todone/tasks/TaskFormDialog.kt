package com.apep.todone.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.apep.todone.R
import com.apep.todone.domain.model.RecurringPeriod
import com.apep.todone.ui.components.TaskStatusIcons
import com.apep.todone.ui.components.ToDoneButton
import com.apep.todone.ui.components.ToDoneDialog
import com.apep.todone.ui.theme.ToDoneTheme
import com.apep.todone.ui.theme.todoneColors

private val Orange = Color(0xFFFF9500)
private val SaveGreen = Color(0xFF0E5A34)
private val ChipOff = Color(0xFF1B2250)

/** Callbacks of the task dialog, so the dialog itself stays stateless. */
data class TaskFormActions(
    val onLabelChange: (String) -> Unit = {},
    val onDescriptionChange: (String) -> Unit = {},
    val onToggleImportant: () -> Unit = {},
    val onToggleRecurring: () -> Unit = {},
    val onCycleRecurringPeriod: () -> Unit = {},
    val onToggleAutoDelete: () -> Unit = {},
    val onStartEditing: () -> Unit = {},
    val onToggleDone: () -> Unit = {},
    val onFocusTask: () -> Unit = {},
    val onDelete: () -> Unit = {},
    val onSave: () -> Unit = {},
    val onClose: () -> Unit = {},
    val onKeepEditing: () -> Unit = {},
    val onDiscard: () -> Unit = {},
)

/** "Add Task" dialog backed by [viewModel]. [onDismiss] is called once the dialog has finished. */
@Composable
fun NewTaskDialog(viewModel: NewTaskViewModel, onDismiss: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isFinished) { if (state.isFinished) onDismiss() }
    TaskFormDialog(
        state = state,
        isNew = true,
        actions = TaskFormActions(
            onLabelChange = viewModel::onLabelChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onToggleImportant = viewModel::toggleImportant,
            onToggleRecurring = viewModel::toggleRecurring,
            onCycleRecurringPeriod = viewModel::cycleRecurringPeriod,
            onToggleAutoDelete = viewModel::toggleAutoDelete,
            onSave = viewModel::save,
            onClose = viewModel::requestClose,
            onKeepEditing = viewModel::dismissDiscardConfirmation,
            onDiscard = viewModel::confirmDiscard,
        ),
    )
}

/**
 * "Edit Task" dialog backed by [viewModel]. [onFocusTask] and [onDelete] are handed to the caller
 * because they leave this dialog (navigate to Focus, ask for delete confirmation).
 */
@Composable
fun EditTaskDialog(
    viewModel: EditTaskViewModel,
    onFocusTask: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isFinished) { if (state.isFinished) onDismiss() }
    if (state.isLoading) return
    TaskFormDialog(
        state = state,
        isNew = false,
        actions = TaskFormActions(
            onLabelChange = viewModel::onLabelChange,
            onDescriptionChange = viewModel::onDescriptionChange,
            onToggleImportant = viewModel::toggleImportant,
            onToggleRecurring = viewModel::toggleRecurring,
            onCycleRecurringPeriod = viewModel::cycleRecurringPeriod,
            onToggleAutoDelete = viewModel::toggleAutoDelete,
            onStartEditing = viewModel::startEditing,
            onToggleDone = viewModel::toggleDone,
            onFocusTask = onFocusTask,
            onDelete = onDelete,
            onSave = viewModel::save,
            onClose = viewModel::requestClose,
            onKeepEditing = viewModel::dismissDiscardConfirmation,
            onDiscard = viewModel::confirmDiscard,
        ),
    )
}

/** Stateless task dialog shared by the add and edit flows. */
@Composable
fun TaskFormDialog(
    state: TaskFormState,
    isNew: Boolean,
    actions: TaskFormActions,
    modifier: Modifier = Modifier,
) {
    val draft = state.draft
    ToDoneDialog(onDismissRequest = actions.onClose, modifier = modifier) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    FormTextField(
                        value = draft.label,
                        onValueChange = actions.onLabelChange,
                        hint = stringResource(R.string.task_dialog_label_hint),
                        editable = state.isEditing,
                        style = MaterialTheme.typography.titleMedium,
                        singleLine = true,
                    )
                }
                TaskStatusIcons(draft.isImportant, draft.isRecurring, draft.autoDeleteEnabled)
                IconButton(onClick = actions.onClose, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.task_dialog_close))
                }
            }
            HorizontalDivider(color = MaterialTheme.todoneColors.subtleText.copy(alpha = 0.5f))

            if (state.isEditing || draft.description.isNotEmpty()) {
                FormTextField(
                    value = draft.description,
                    onValueChange = actions.onDescriptionChange,
                    hint = stringResource(R.string.task_dialog_description_hint),
                    editable = state.isEditing,
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    singleLine = false,
                )
            }

            if (!isNew && !state.isEditing) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clickable(onClick = actions.onStartEditing),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(stringResource(R.string.task_dialog_edit), style = MaterialTheme.typography.bodyMedium)
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }

            if (!isNew) {
                ToDoneButton(
                    text = stringResource(R.string.task_dialog_focus),
                    onClick = actions.onFocusTask,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionChip(
                    text = stringResource(recurringLabel(draft)),
                    active = draft.isRecurring,
                    onClick = actions.onToggleRecurring,
                    onLongClick = actions.onCycleRecurringPeriod,
                    modifier = Modifier.weight(1f),
                )
                OptionChip(
                    text = stringResource(
                        if (draft.autoDeleteEnabled) R.string.task_dialog_auto_delete_on else R.string.task_dialog_auto_delete_off,
                    ),
                    active = draft.autoDeleteEnabled,
                    enabled = !draft.isRecurring,
                    onClick = actions.onToggleAutoDelete,
                    modifier = Modifier.weight(1f),
                )
            }

            ToDoneButton(
                text = "",
                onClick = actions.onToggleImportant,
                modifier = Modifier.fillMaxWidth(),
                content = {
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(R.string.task_dialog_mark_prefix))
                            withStyle(SpanStyle(color = Orange, fontWeight = FontWeight.Bold)) {
                                append(
                                    stringResource(
                                        if (draft.isImportant) R.string.task_dialog_unimportant else R.string.task_dialog_important,
                                    ),
                                )
                            }
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                },
            )

            if (!isNew) {
                ToDoneButton(
                    text = stringResource(if (draft.isDone) R.string.task_dialog_mark_not_done else R.string.task_dialog_mark_done),
                    onClick = actions.onToggleDone,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (isNew || state.hasChanges) {
                ToDoneButton(
                    text = stringResource(if (isNew) R.string.task_dialog_add else R.string.task_dialog_save),
                    onClick = actions.onSave,
                    enabled = draft.canSave,
                    containerColor = SaveGreen,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (!isNew) {
                ToDoneButton(
                    text = stringResource(R.string.task_dialog_delete),
                    onClick = actions.onDelete,
                    containerColor = ErrorTint,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text(
                text = stringResource(R.string.task_dialog_footnote_recurring),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = MaterialTheme.todoneColors.subtleText,
            )
            Text(
                text = stringResource(R.string.task_dialog_footnote_auto_delete),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = MaterialTheme.todoneColors.subtleText,
            )
        }
    }

    if (state.showDiscardConfirmation) {
        ConfirmDialog(
            title = stringResource(R.string.task_discard_title),
            returnLabel = stringResource(R.string.task_discard_return),
            confirmLabel = stringResource(R.string.task_discard_confirm),
            onReturn = actions.onKeepEditing,
            onConfirm = actions.onDiscard,
        )
    }
}

/** The design's two-button confirmation card: a blue "return" button above a red confirm button. */
@Composable
fun ConfirmDialog(
    title: String,
    returnLabel: String,
    confirmLabel: String,
    onReturn: () -> Unit,
    onConfirm: () -> Unit,
) {
    ToDoneDialog(onDismissRequest = onReturn) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp),
            )
            ToDoneButton(text = returnLabel, onClick = onReturn, modifier = Modifier.fillMaxWidth())
            ToDoneButton(
                text = confirmLabel,
                onClick = onConfirm,
                containerColor = ErrorTint,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Confirmation shown before deleting [count] tasks. */
@Composable
fun DeleteConfirmationDialog(count: Int, onReturn: () -> Unit, onConfirm: () -> Unit) {
    ConfirmDialog(
        title = pluralStringResource(R.plurals.task_delete_title, count, count),
        returnLabel = stringResource(R.string.task_discard_return),
        confirmLabel = stringResource(R.string.task_delete_confirm),
        onReturn = onReturn,
        onConfirm = onConfirm,
    )
}

private val ErrorTint = Color(0xFFE04C4C)

private fun recurringLabel(draft: TaskDraft): Int = when {
    !draft.isRecurring -> R.string.task_dialog_non_recurring
    draft.recurringPeriod == RecurringPeriod.DAILY -> R.string.task_dialog_recurring_daily
    draft.recurringPeriod == RecurringPeriod.WEEKLY -> R.string.task_dialog_recurring_weekly
    else -> R.string.task_dialog_recurring_monthly
}

@Composable
private fun OptionChip(
    text: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(MaterialTheme.shapes.large)
            .background(if (active) MaterialTheme.colorScheme.primary else ChipOff)
            .combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = if (active) Color.White else Color.White.copy(alpha = if (enabled) 0.6f else 0.3f),
        )
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    editable: Boolean,
    style: TextStyle,
    singleLine: Boolean,
) {
    val color = MaterialTheme.colorScheme.onBackground
    if (!editable) {
        Text(text = value, style = style, color = color)
        return
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = style.copy(color = color),
        singleLine = singleLine,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        modifier = Modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) {
                    Text(text = hint, style = style, color = MaterialTheme.todoneColors.subtleText)
                }
                inner()
            }
        },
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun TaskFormDialogPreview() {
    ToDoneTheme(darkTheme = true) {
        TaskFormDialog(
            state = TaskFormState(draft = TaskDraft(label = "Do math hw", description = "Complete lecture 1, 2 and 3.", isImportant = true)),
            isNew = true,
            actions = TaskFormActions(),
        )
    }
}
