package ru.school.schedule.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Урок в расписании.
 *
 * dayOfWeek — день недели по ISO: 1 (понедельник) … 6 (суббота).
 * Время урока здесь не хранится: оно берётся из таблицы bell_times по номеру урока,
 * поэтому время звонков достаточно задать один раз для всех дней.
 */
@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayOfWeek: Int,
    val lessonNumber: Int,
    val subject: String,
    val classroom: String,
    val teacher: String? = null
)
