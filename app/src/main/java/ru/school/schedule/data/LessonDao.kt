package ru.school.schedule.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {

    /** Все уроки потоком — для реактивного обновления интерфейса. */
    @Query("SELECT * FROM lessons ORDER BY dayOfWeek ASC, lessonNumber ASC")
    fun observeAll(): Flow<List<LessonEntity>>

    /** Уроки одного дня потоком, отсортированные по номеру. */
    @Query("SELECT * FROM lessons WHERE dayOfWeek = :day ORDER BY lessonNumber ASC")
    fun observeByDay(day: Int): Flow<List<LessonEntity>>

    /** Разовое чтение уроков одного дня (например, для виджета). */
    @Query("SELECT * FROM lessons WHERE dayOfWeek = :day ORDER BY lessonNumber ASC")
    suspend fun getByDay(day: Int): List<LessonEntity>

    @Insert
    suspend fun insert(lesson: LessonEntity): Long

    @Update
    suspend fun update(lesson: LessonEntity)

    @Delete
    suspend fun delete(lesson: LessonEntity)

    @Query("SELECT COUNT(*) FROM lessons")
    suspend fun count(): Int
}
