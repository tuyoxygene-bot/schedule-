package ru.school.schedule.ui.week

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.school.schedule.R
import ru.school.schedule.ui.LessonUi
import ru.school.schedule.ui.ScheduleUiState
import ru.school.schedule.ui.formatMinutes
import ru.school.schedule.ui.schedule.dayShortName
import ru.school.schedule.ui.schedule.weekDays
import ru.school.schedule.ui.theme.subjectColor

private val numberColumnWidth = 64.dp
private val dayColumnWidth = 112.dp

/**
 * Экран «Вся неделя»: компактная таблица «номер урока × день недели».
 * Клик по ячейке открывает редактирование урока, а по пустой ячейке — добавление.
 * Таблица прокручивается и по вертикали, и по горизонтали.
 */
@Composable
fun WeekScreen(
    uiState: ScheduleUiState,
    onCellClick: (day: Int, number: Int, lesson: LessonUi?) -> Unit
) {
    val bellByNumber = uiState.bellTimes.associateBy { it.lessonNumber }
    val maxNumber = maxOf(
        uiState.bellTimes.maxOfOrNull { it.lessonNumber } ?: 0,
        uiState.lessonsByDay.values.flatten().maxOfOrNull { it.number } ?: 0
    )

    if (maxNumber == 0) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.week_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .horizontalScroll(rememberScrollState())
            .padding(8.dp)
    ) {
        // Заголовок таблицы: пустая ячейка над колонкой номеров и дни недели
        Row {
            Box(Modifier.width(numberColumnWidth))
            weekDays.forEach { day ->
                Text(
                    text = dayShortName(day),
                    modifier = Modifier
                        .width(dayColumnWidth)
                        .padding(4.dp),
                    fontWeight = FontWeight.Bold,
                    color = if (day == uiState.today) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }

        // Строки таблицы: одна на номер урока
        for (number in 1..maxNumber) {
            val bell = bellByNumber[number]
            Row {
                // Колонка номеров: номер урока и время звонка
                Column(Modifier.width(numberColumnWidth).padding(4.dp)) {
                    Text(
                        text = number.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = bell?.let { formatMinutes(it.startMinutes) } ?: "--:--",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                weekDays.forEach { day ->
                    val lesson = uiState.lessonsByDay[day].orEmpty()
                        .firstOrNull { it.number == number }
                    WeekCell(
                        lesson = lesson,
                        onClick = { onCellClick(day, number, lesson) }
                    )
                }
            }
        }
    }
}

/** Ячейка таблицы: предмет с цветом или пустая ячейка с «+». */
@Composable
private fun WeekCell(
    lesson: LessonUi?,
    onClick: () -> Unit
) {
    val accent = lesson?.let { subjectColor(it.subject) }
    Surface(
        modifier = Modifier
            .width(dayColumnWidth)
            .height(64.dp)
            .padding(2.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = if (lesson != null && accent != null) {
            accent.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        }
    ) {
        if (lesson != null) {
            Column(Modifier.padding(horizontal = 6.dp, vertical = 4.dp)) {
                Text(
                    text = lesson.subject,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accent ?: MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = lesson.classroom,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "+",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
