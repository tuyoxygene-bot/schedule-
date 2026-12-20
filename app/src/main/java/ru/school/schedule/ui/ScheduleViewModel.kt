package ru.school.schedule.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.school.schedule.data.AppDatabase
import ru.school.schedule.data.BellTimeEntity
import ru.school.schedule.data.LessonEntity
import ru.school.schedule.data.ScheduleRepository

/** Урок, подготовленный к показу на экране: с временем и подписями. */
data class LessonUi(
    val id: Long,
    val dayOfWeek: Int,
    val number: Int,
    val subject: String,
    val classroom: String,
    val teacher: String?,
    val startMinutes: Int?,
    val endMinutes: Int?,
    val startLabel: String,
    val endLabel: String
) {
    /** Вернуть исходную сущность Room (для обновления и удаления). */
    fun toEntity() = LessonEntity(
        id = id,
        dayOfWeek = dayOfWeek,
        lessonNumber = number,
        subject = subject,
        classroom = classroom,
        teacher = teacher
    )
}

/** Состояние эквивалентно всему, что нужно отрисовать пользователю. */
data class ScheduleUiState(
    val selectedDay: Int = 1,
    val today: Int = 1,
    val lessonsByDay: Map<Int, List<LessonUi>> = emptyMap(),
    val bellTimes: List<BellTimeEntity> = emptyList(),
    val currentLessonId: Long? = null,
    val nextLessonId: Long? = null,
    val remainingMinutes: Int? = null
)

/**
 * ViewModel приложения (MVVM). Данные приходят через StateFlow,
 * текущее время тикает раз в 30 секунд, чтобы метки «Идёт сейчас» и «Дальше»
 * не устаревали.
 */
class ScheduleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ScheduleRepository(AppDatabase.get(application))

    /** Выбранный день недели: 1 (пн) … 6 (сб). По умолчанию — сегодняшний день. */
    private val selectedDay = MutableStateFlow(defaultDay())

    /** Текущее время с тиком раз в 30 секунд. */
    private val now: StateFlow<LocalTime> = flow {
        while (true) {
            emit(LocalTime.now())
            delay(30_000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalTime.now())

    /** Итоговое состояние экрана, собираемое из базы, выбранного дня и времени. */
    val uiState: StateFlow<ScheduleUiState> = combine(
        repository.allLessons,
        repository.allBellTimes,
        selectedDay,
        now
    ) { lessons, bellTimes, day, currentTime ->
        buildState(lessons, bellTimes, day, currentTime)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ScheduleUiState())

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    private fun buildState(
        lessons: List<LessonEntity>,
        bellTimes: List<BellTimeEntity>,
        day: Int,
        currentTime: LocalTime
    ): ScheduleUiState {
        val bellByNumber = bellTimes.associateBy { it.lessonNumber }

        // Готовим уроки каждого дня с подписями времени из расписания звонков
        val grouped = lessons.groupBy { it.dayOfWeek }.mapValues { (_, dayLessons) ->
            dayLessons.sortedBy { it.lessonNumber }.map { lesson ->
                val bell = bellByNumber[lesson.lessonNumber]
                LessonUi(
                    id = lesson.id,
                    dayOfWeek = lesson.dayOfWeek,
                    number = lesson.lessonNumber,
                    subject = lesson.subject,
                    classroom = lesson.classroom,
                    teacher = lesson.teacher,
                    startMinutes = bell?.startMinutes,
                    endMinutes = bell?.endMinutes,
                    startLabel = bell?.let { formatMinutes(it.startMinutes) } ?: "--:--",
                    endLabel = bell?.let { formatMinutes(it.endMinutes) } ?: "--:--"
                )
            }
        }
        // Обязательно даём пустые списки для всех шести дней, чтобы UI не проверял null
        val lessonsByDay = (1..6).associateWith { grouped[it].orEmpty() }

        // Подсветка текущего и следующего урока — только если выбран сегодняшний день
        val actualToday = LocalDate.now().dayOfWeek.value // 1 (пн) … 7 (вс)
        val isSaturdayOrEarlier = actualToday <= 6
        val nowMinutes = currentTime.hour * 60 + currentTime.minute

        var currentLessonId: Long? = null
        var nextLessonId: Long? = null
        var remainingMinutes: Int? = null

        if (isSaturdayOrEarlier && day == actualToday) {
            val todayLessons = lessonsByDay[actualToday].orEmpty()
            val current = todayLessons.firstOrNull { lesson ->
                val start = lesson.startMinutes
                val end = lesson.endMinutes
                start != null && end != null && nowMinutes >= start && nowMinutes < end
            }
            if (current != null) {
                currentLessonId = current.id
                remainingMinutes = current.endMinutes!! - nowMinutes
                // Следующий урок — с большим номером и известным временем
                nextLessonId = todayLessons.firstOrNull {
                    it.number > current.number && it.startMinutes != null
                }?.id
            } else {
                // Текущего урока нет — подсвечиваем первый ещё не начавшийся
                nextLessonId = todayLessons.firstOrNull { lesson ->
                    val start = lesson.startMinutes
                    start != null && start > nowMinutes
                }?.id
            }
        }

        return ScheduleUiState(
            selectedDay = day,
            today = defaultDay(),
            lessonsByDay = lessonsByDay,
            bellTimes = bellTimes,
            currentLessonId = currentLessonId,
            nextLessonId = nextLessonId,
            remainingMinutes = remainingMinutes
        )
    }

    fun selectDay(day: Int) {
        selectedDay.value = day.coerceIn(1, 6)
    }

    fun addLesson(
        dayOfWeek: Int,
        lessonNumber: Int,
        subject: String,
        classroom: String,
        teacher: String?
    ) {
        viewModelScope.launch {
            repository.addLesson(
                dayOfWeek = dayOfWeek,
                lessonNumber = lessonNumber,
                subject = subject,
                classroom = classroom,
                teacher = teacher
            )
        }
    }

    fun updateLesson(lesson: LessonEntity) {
        viewModelScope.launch { repository.updateLesson(lesson) }
    }

    fun deleteLesson(lesson: LessonEntity) {
        viewModelScope.launch { repository.deleteLesson(lesson) }
    }

    fun saveBellTime(lessonNumber: Int, startMinutes: Int, endMinutes: Int) {
        viewModelScope.launch {
            repository.saveBellTime(lessonNumber, startMinutes, endMinutes)
        }
    }

    fun deleteBellTime(lessonNumber: Int) {
        viewModelScope.launch { repository.deleteBellTime(lessonNumber) }
    }

    companion object {
        /** Сегодняшний день недели; по воскресеньям открываем понедельник. */
        private fun defaultDay(): Int {
            val value = LocalDate.now().dayOfWeek.value
            return if (value == 7) 1 else value
        }
    }
}
