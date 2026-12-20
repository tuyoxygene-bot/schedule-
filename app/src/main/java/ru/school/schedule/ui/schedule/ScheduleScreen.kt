package ru.school.schedule.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.school.schedule.R
import ru.school.schedule.ui.LessonUi
import ru.school.schedule.ui.ScheduleUiState

/** Дни недели, доступные в расписании: 1 (пн) … 6 (сб). */
val weekDays = listOf(1, 2, 3, 4, 5, 6)

/** Короткое название дня недели для вкладок и таблицы. */
@Composable
fun dayShortName(day: Int): String = when (day) {
    1 -> stringResource(R.string.day_1_short)
    2 -> stringResource(R.string.day_2_short)
    3 -> stringResource(R.string.day_3_short)
    4 -> stringResource(R.string.day_4_short)
    5 -> stringResource(R.string.day_5_short)
    else -> stringResource(R.string.day_6_short)
}

/**
 * Главный экран: вкладки дней недели + свайп между днями (HorizontalPager).
 * Вкладка и свайп синхронизированы с ViewModel в обе стороны.
 */
@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    onSelectDay: (Int) -> Unit,
    onEditLesson: (LessonUi) -> Unit,
    onDeleteLesson: (LessonUi) -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = (uiState.selectedDay - 1).coerceIn(0, weekDays.lastIndex),
        pageCount = { weekDays.size }
    )
    val coroutineScope = rememberCoroutineScope()

    // Свайп листает страницы -> обновляем выбранный день в ViewModel
    LaunchedEffect(pagerState.currentPage) {
        val day = pagerState.currentPage + 1
        if (day != uiState.selectedDay) onSelectDay(day)
    }

    // Выбор дня в ViewModel (в т.ч. сегодняшний день при запуске) -> листаем pager
    LaunchedEffect(uiState.selectedDay) {
        val page = uiState.selectedDay - 1
        if (page in 0 until weekDays.size && page != pagerState.currentPage) {
            coroutineScope.launch { pagerState.animateScrollToPage(page) }
        }
    }

    Column(Modifier.fillMaxSize()) {
        ScrollableTabRow(selectedTabIndex = pagerState.currentPage) {
            weekDays.forEach { day ->
                Tab(
                    selected = pagerState.currentPage == day - 1,
                    onClick = {
                        coroutineScope.launch { pagerState.animateScrollToPage(day - 1) }
                    },
                    text = {
                        Text(text = dayShortName(day), maxLines = 1)
                    }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val day = page + 1
            DayLessonsList(
                lessons = uiState.lessonsByDay[day].orEmpty(),
                isToday = day == uiState.today,
                currentLessonId = uiState.currentLessonId,
                nextLessonId = uiState.nextLessonId,
                remainingMinutes = uiState.remainingMinutes,
                onEditLesson = onEditLesson,
                onDeleteLesson = onDeleteLesson
            )
        }
    }
}

/** Список карточек уроков одного дня. */
@Composable
private fun DayLessonsList(
    lessons: List<LessonUi>,
    isToday: Boolean,
    currentLessonId: Long?,
    nextLessonId: Long?,
    remainingMinutes: Int?,
    onEditLesson: (LessonUi) -> Unit,
    onDeleteLesson: (LessonUi) -> Unit
) {
    if (lessons.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.no_lessons),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.no_lessons_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isToday) {
            item {
                Text(
                    text = stringResource(R.string.today),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
        items(lessons, key = { it.id }) { lesson ->
            LessonCard(
                lesson = lesson,
                isCurrent = lesson.id == currentLessonId,
                isNext = lesson.id == nextLessonId,
                remainingMinutes = remainingMinutes,
                onEdit = { onEditLesson(lesson) },
                onDelete = { onDeleteLesson(lesson) }
            )
        }
    }
}
