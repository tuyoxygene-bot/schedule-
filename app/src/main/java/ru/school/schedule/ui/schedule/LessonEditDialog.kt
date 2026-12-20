package ru.school.schedule.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import ru.school.schedule.R
import ru.school.schedule.data.BellTimeEntity
import ru.school.schedule.ui.LessonUi
import ru.school.schedule.ui.ScheduleViewModel
import ru.school.schedule.ui.formatMinutes

/**
 * Диалог добавления или редактирования урока.
 * Время урока отдельно не спрашиваем: оно подставляется из расписания звонков
 * по номеру урока (строка под полем номера).
 */
@Composable
fun LessonEditDialog(
    viewModel: ScheduleViewModel,
    dayOfWeek: Int,
    existing: LessonUi?,
    presetNumber: Int?,
    bellTimes: List<BellTimeEntity>,
    onDismiss: () -> Unit
) {
    var numberText by remember {
        mutableStateOf(existing?.number?.toString() ?: presetNumber?.toString().orEmpty())
    }
    var subject by remember { mutableStateOf(existing?.subject.orEmpty()) }
    var classroom by remember { mutableStateOf(existing?.classroom.orEmpty()) }
    var teacher by remember { mutableStateOf(existing?.teacher.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    // Строки заранее, чтобы не вызывать stringResource внутри обработчиков
    val errorNumber = stringResource(R.string.error_number)
    val errorSubject = stringResource(R.string.error_subject_blank)
    val bellByNumber = remember(bellTimes) { bellTimes.associateBy { it.lessonNumber } }
    val selectedNumber = numberText.toIntOrNull()
    val bell = selectedNumber?.let { bellByNumber[it] }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(
                    if (existing == null) R.string.add_lesson else R.string.edit_lesson
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { numberText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(stringResource(R.string.field_lesson_number)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Подпись с временем урока из расписания звонков
                if (bell != null) {
                    Text(
                        text = stringResource(
                            R.string.time_range,
                            formatMinutes(bell.startMinutes),
                            formatMinutes(bell.endMinutes)
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else if (selectedNumber != null) {
                    Text(
                        text = stringResource(R.string.no_bell_time),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = {
                        subject = it
                        error = null
                    },
                    label = { Text(stringResource(R.string.field_subject)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = classroom,
                    onValueChange = { classroom = it },
                    label = { Text(stringResource(R.string.field_classroom)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text(stringResource(R.string.field_teacher)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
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
                val number = selectedNumber
                when {
                    number == null || number < 1 -> error = errorNumber
                    subject.isBlank() -> error = errorSubject
                    else -> {
                        val subjectText = subject.trim()
                        val classroomText = classroom.trim().ifEmpty { "—" }
                        val teacherText = teacher.trim().ifEmpty { null }
                        if (existing == null) {
                            viewModel.addLesson(
                                dayOfWeek = dayOfWeek,
                                lessonNumber = number,
                                subject = subjectText,
                                classroom = classroomText,
                                teacher = teacherText
                            )
                        } else {
                            viewModel.updateLesson(
                                existing.toEntity().copy(
                                    lessonNumber = number,
                                    subject = subjectText,
                                    classroom = classroomText,
                                    teacher = teacherText
                                )
                            )
                        }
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
}
