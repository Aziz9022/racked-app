package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_weights")
data class WorkoutWeight(
    @PrimaryKey val exerciseId: String,
    val weight: Double
)

@Entity(
    tableName = "workout_set_status",
    primaryKeys = ["date", "itemId", "setIndex"]
)
data class WorkoutSetStatus(
    val date: String,    // "yyyy-MM-dd"
    val itemId: String,  // e.g., "mon-bench"
    val setIndex: Int,   // 0-indexed set position
    val isDone: Boolean
)

@Entity(tableName = "workout_notes")
data class WorkoutDayNote(
    @PrimaryKey val date: String,
    val noteText: String
)
