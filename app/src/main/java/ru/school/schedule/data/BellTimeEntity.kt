package ru.school.schedule.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Время одного урока по звонку.
 *
 * startMinutes и endMinutes — минуты от начала суток (00:00):
 * так удобно сравнивать с текущим временем и не парсить строки.
 */
@Entity(tableName = "bell_times")
data class BellTimeEntity(
    @PrimaryKey val lessonNumber: Int,
    val startMinutes: Int,
    val endMinutes: Int
)
