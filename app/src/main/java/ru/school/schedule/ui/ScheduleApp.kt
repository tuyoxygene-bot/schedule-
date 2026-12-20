package ru.school.schedule.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.school.schedule.R
import ru.school.schedule.ui.schedule.LessonEditDialog
import ru.school.schedule.ui.schedule.ScheduleScreen
import ru.school.schedule.ui.settings.SettingsScreen
import ru.school.schedule.ui.week.WeekScreen

/** Экраны приложения. */
private enum class AppScreen { Schedule, Week, Settings }

/** Параметры открытого диалога урока. */
data class LessonDialogState(
    val dayOfWeek: Int,
    val existing: LessonUi? = null, // null — добавление нового урока
    val presetNumber: Int? = null   // стартовый номер для новой ячейки недели
)

/**
 * Корневой composable: верхняя панель, переключение между расписанием,
 * недельной таблицей и настройками, а также общий диалог урока.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleApp(viewModel: ScheduleViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var screen by remember { mutableStateOf(AppScreen.Schedule) }
    var lessonDialog by remember { mutableStateOf<LessonDialogState?>(null) }

    // Системная кнопка «назад» возвращает на главный экран
    BackHandler(enabled = screen != AppScreen.Schedule) {
        screen = AppScreen.Schedule
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            when (screen) {
                                AppScreen.Schedule -> R.string.app_name
                                AppScreen.Week -> R.string.week_title
                                AppScreen.Settings -> R.string.settings_title
                            }
                        )
                    )
                },
                navigationIcon = {
                    if (screen != AppScreen.Schedule) {
                        IconButton(onClick = { screen = AppScreen.Schedule }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = {
                    if (screen != AppScreen.Week) {
                        IconButton(onClick = { screen = AppScreen.Week }) {
                            Icon(
                                imageVector = Icons.Filled.CalendarMonth,
                                contentDescription = stringResource(R.string.week_title)
                            )
                        }
                    }
                    if (screen != AppScreen.Settings) {
                        IconButton(onClick = { screen = AppScreen.Settings }) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.settings_title)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            // Кнопка «+» добавляет урок в выбранный день — только на главном экране
            if (screen == AppScreen.Schedule) {
                FloatingActionButton(onClick = {
                    lessonDialog = LessonDialogState(dayOfWeek = uiState.selectedDay)
                }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.add_lesson)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (screen) {
                AppScreen.Schedule -> ScheduleScreen(
                    uiState = uiState,
                    onSelectDay = viewModel::selectDay,
                    onEditLesson = { lesson ->
                        lessonDialog = LessonDialogState(
                            dayOfWeek = lesson.dayOfWeek,
                            existing = lesson
                        )
                    },
                    onDeleteLesson = { lesson ->
                        viewModel.deleteLesson(lesson.toEntity())
                    }
                )

                AppScreen.Week -> WeekScreen(
                    uiState = uiState,
                    onCellClick = { day, number, lesson ->
                        lessonDialog = if (lesson != null) {
                            LessonDialogState(dayOfWeek = day, existing = lesson)
                        } else {
                            LessonDialogState(dayOfWeek = day, presetNumber = number)
                        }
                    }
                )

                AppScreen.Settings -> SettingsScreen(
                    viewModel = viewModel,
                    bellTimes = uiState.bellTimes
                )
            }
        }
    }

    // Общий диалог добавления/редактирования урока
    lessonDialog?.let { state ->
        LessonEditDialog(
            viewModel = viewModel,
            dayOfWeek = state.dayOfWeek,
            existing = state.existing,
            presetNumber = state.presetNumber,
            bellTimes = uiState.bellTimes,
            onDismiss = { lessonDialog = null }
        )
    }
}
