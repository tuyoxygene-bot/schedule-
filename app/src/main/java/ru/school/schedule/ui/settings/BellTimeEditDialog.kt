@file:OptIn(ExperimentalMaterial3Api::class)

package ru.school.schedule.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.school.schedule.R
import ru.school.schedule.data.BellTimeEntity
import ru.school.schedule.ui.ScheduleViewModel
import ru.school.schedule.ui.formatMinutes

/**
 * Диалог задания времени урока: номер, начало и конец.
 * Время выбирается системным TimePicker в формате 24 часа.
 */
@Composable
fun BellTimeEditDialog(
    viewModel: ScheduleViewModel,
    existing: BellTimeEntity?,
    onDismiss: () -> Unit
) {
    var numberText by remember {
        mutableStateOf(existing?.lessonNumber?.toString().orEmpty())
    }
    var startMinutes by remember { mutableStateOf(existing?.startMinutes ?: (8 * 60 + 30)) }
    var endMinutes by remember { mutableStateOf(existing?.endMinutes ?: (9 * 60 + 15)) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val errorNumber = stringResource(R.string.error_number)
    val errorTimeOrder = stringResource(R.string.error_time_order)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (existing == null) R.string.add_bell_time else R.string.edit_bell_time
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = numberText,
                    // Номер нового урока можно задать, у существующего — менять нельзя
                    enabled = existing == null,
                    onValueChange = { numberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.field_lesson_number)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TimeField(
                    label = stringResource(R.string.start_time),
                    value = formatMinutes(startMinutes),
                    onClick = { showStartPicker = true }
                )
                TimeField(
                    label = stringResource(R.string.end_time),
                    value = formatMinutes(endMinutes),
                    onClick = { showEndPicker = true }
                )
                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val number = numberText.toIntOrNull()
                when {
                    number == null || number < 1 -> error = errorNumber
                    startMinutes >= endMinutes -> error = errorTimeOrder
                    else -> {
                        viewModel.saveBellTime(number, startMinutes, endMinutes)
                        onDismiss()
                    }
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    if (showStartPicker) {
        TimePickerDialogBox(
            initialMinutes = startMinutes,
            onDismiss = { showStartPicker = false },
            onConfirm = {
                startMinutes = it
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        TimePickerDialogBox(
            initialMinutes = endMinutes,
            onDismiss = { showEndPicker = false },
            onConfirm = {
                endMinutes = it
                showEndPicker = false
            }
        )
    }
}

/** Кнопка-поле с выбранным временем: по тапу открывает TimePicker. */
@Composable
private fun TimeField(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("$label: $value")
    }
}

/** Диалог с системным выбором времени. */
@Composable
private fun TimePickerDialogBox(
    initialMinutes: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val state = rememberTimePickerState(
        initialHour = initialMinutes / 60,
        initialMinute = initialMinutes % 60,
        is24Hour = true
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pick_time)) },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
