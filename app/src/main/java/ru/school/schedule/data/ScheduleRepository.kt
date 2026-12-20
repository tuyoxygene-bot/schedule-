package ru.school.schedule.data

import kotlinx.coroutines.flow.Flow

/** Урок вместе со временем звонка — нужен виджету. */
data class UpcomingLesson(
    val lesson: LessonEntity,
    val bellTime: BellTimeEntity
)

/**
 * Единая точка доступа к данным расписания.
 * ViewModel общается только с репозиторием, а не с DAO напрямую.
 */
class ScheduleRepository(database: AppDatabase) {

    private val lessonDao = database.lessonDao()
    private val bellTimeDao = database.bellTimeDao()

    val allLessons: Flow<List<LessonEntity>> = lessonDao.observeAll()

    val allBellTimes: Flow<List<BellTimeEntity>> = bellTimeDao.observeAll()

    /** При первом запуске заполнить базу примерами (только если таблицы пусты). */
    suspend fun ensureSeeded() {
        if (lessonDao.count() == 0 && bellTimeDao.count() == 0) {
            SeedData.bellTimes.forEach { bellTimeDao.upsert(it) }
            SeedData.lessons.forEach { lessonDao.insert(it) }
        }
    }

    // ---------- Уроки ----------

    suspend fun addLesson(
        dayOfWeek: Int,
        lessonNumber: Int,
        subject: String,
        classroom: String,
        teacher: String?
    ) {
        lessonDao.insert(
            LessonEntity(
                dayOfWeek = dayOfWeek,
                lessonNumber = lessonNumber,
                subject = subject,
                classroom = classroom,
                teacher = teacher
            )
        )
    }

    suspend fun updateLesson(lesson: LessonEntity) {
        lessonDao.update(lesson)
    }

    suspend fun deleteLesson(lesson: LessonEntity) {
        lessonDao.delete(lesson)
    }

    // ---------- Время звонков ----------

    suspend fun saveBellTime(lessonNumber: Int, startMinutes: Int, endMinutes: Int) {
        bellTimeDao.upsert(BellTimeEntity(lessonNumber, startMinutes, endMinutes))
    }

    suspend fun deleteBellTime(lessonNumber: Int) {
        // @Delete удаляет по первичному ключу, остальные поля можно передать любые
        bellTimeDao.delete(BellTimeEntity(lessonNumber, startMinutes = 0, endMinutes = 0))
    }

    // ---------- Данные для виджета ----------

    /**
     * Ближайшие уроки дня: те, которые ещё не закончились,
     * отсортированные по времени начала.
     */
    suspend fun getUpcomingLessons(
        dayOfWeek: Int,
        nowMinutes: Int,
        limit: Int
    ): List<UpcomingLesson> {
        val bellByNumber = bellTimeDao.getAll().associateBy { it.lessonNumber }
        return lessonDao.getByDay(dayOfWeek)
            .mapNotNull { lesson ->
                bellByNumber[lesson.lessonNumber]?.let { UpcomingLesson(lesson, it) }
            }
            .filter { it.bellTime.endMinutes > nowMinutes }
            .sortedBy { it.bellTime.startMinutes }
            .take(limit)
    }
}
