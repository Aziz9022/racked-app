package com.example.data.repository

import com.example.data.database.WorkoutDao
import com.example.data.database.WorkoutDayNote
import com.example.data.database.WorkoutSetStatus
import com.example.data.database.WorkoutWeight
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(private val workoutDao: WorkoutDao) {

    val allWeights: Flow<List<WorkoutWeight>> = workoutDao.getAllWeights()
    val allSetStatuses: Flow<List<WorkoutSetStatus>> = workoutDao.getAllSetStatuses()

    suspend fun saveWeight(exerciseId: String, weight: Double) {
        workoutDao.insertWeight(WorkoutWeight(exerciseId, weight))
    }

    fun getSetStatusesForDate(date: String): Flow<List<WorkoutSetStatus>> {
        return workoutDao.getSetStatusesForDate(date)
    }

    suspend fun saveSetStatus(date: String, itemId: String, setIndex: Int, isDone: Boolean) {
        workoutDao.insertSetStatus(WorkoutSetStatus(date, itemId, setIndex, isDone))
    }

    fun getDayNoteForDate(date: String): Flow<WorkoutDayNote?> {
        return workoutDao.getDayNoteForDate(date)
    }

    suspend fun saveDayNote(date: String, noteText: String) {
        workoutDao.insertDayNote(WorkoutDayNote(date, noteText))
    }
}
