package ru.school.schedule.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BellTimeDao {

    /** Время всех уроков потоком, отсортированное по номеру. */
    @Query("SELECT * FROM bell_times ORDER BY lessonNumber ASC")
    fun observeAll(): Flow<List<BellTimeEntity>>

    /** Разовое чтение всех времён (например, для виджета). */
    @Query("SELECT * FROM bell_times ORDER BY lessonNumber ASC")
    suspend fun getAll(): List<BellTimeEntity>

    /** Добавить или перезаписать время урока с таким номером. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(time: BellTimeEntity)

    @Delete
    suspend fun delete(time: BellTimeEntity)

    @Query("SELECT COUNT(*) FROM bell_times")
    suspend fun count(): Int
}
