package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {

    // --- Weights ---
    @Query("SELECT * FROM workout_weights")
    fun getAllWeights(): Flow<List<WorkoutWeight>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(workoutWeight: WorkoutWeight)

    // --- Set Statuses ---
    @Query("SELECT * FROM workout_set_status WHERE date = :date")
    fun getSetStatusesForDate(date: String): Flow<List<WorkoutSetStatus>>

    @Query("SELECT * FROM workout_set_status")
    fun getAllSetStatuses(): Flow<List<WorkoutSetStatus>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetStatus(status: WorkoutSetStatus)

    @Query("DELETE FROM workout_set_status WHERE date = :date AND itemId = :itemId AND setIndex = :setIndex")
    suspend fun deleteSetStatus(date: String, itemId: String, setIndex: Int)

    // --- Day Notes ---
    @Query("SELECT * FROM workout_notes WHERE date = :date LIMIT 1")
    fun getDayNoteForDate(date: String): Flow<WorkoutDayNote?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDayNote(note: WorkoutDayNote)
}
