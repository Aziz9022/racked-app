package com.example.data.model

data class ExerciseItem(
    val id: String,
    val name: String,
    val sets: Int,
    val reps: String?,
    val restSec: Int,
    val restLabel: String,
    val weighted: Boolean,
    val note: String = "",
    val customReps: List<Int>? = null
)

data class ChecklistItem(
    val id: String,
    val name: String,
    val target: String = ""
)

data class CircuitItem(
    val id: String,
    val name: String,
    val target: String
)

sealed interface WorkoutBlock {
    data class ExerciseGroup(val title: String, val items: List<ExerciseItem>) : WorkoutBlock
    data class ChecklistGroup(val id: String, val title: String, val items: List<ChecklistItem>) : WorkoutBlock
    data class CardioBlock(val id: String, val title: String, val desc: String) : WorkoutBlock
    data class CircuitBlock(val id: String, val title: String, val rounds: Int, val items: List<CircuitItem>) : WorkoutBlock
    data class NoteBlock(val text: String) : WorkoutBlock
}

data class WorkoutDay(
    val label: String,
    val sub: String,
    val warmup: Boolean,
    val rest: Boolean = false,
    val blocks: List<WorkoutBlock>
)

object WorkoutSchedule {
    val GENERAL_WARMUP = WorkoutBlock.ChecklistGroup(
        id = "general-warmup",
        title = "Warm-up (8–10 min)",
        items = listOf(
            ChecklistItem("wu-jacks", "Jumping jacks", "50 reps"),
            ChecklistItem("wu-knees", "High knees", "30 sec"),
            ChecklistItem("wu-arms", "Arm circles", "20 each direction"),
            ChecklistItem("wu-squat", "Bodyweight squats", "20 reps"),
            ChecklistItem("wu-band1", "Band pull-apart", "20 reps"),
            ChecklistItem("wu-band2", "Band external rotation", "15 each side"),
            ChecklistItem("wu-hip", "Hip circles", "10 each side"),
            ChecklistItem("wu-deepsquat", "Deep squat hold", "30 sec"),
            ChecklistItem("wu-catcow", "Cat-cow", "10 reps")
        )
    )

    val DAYS = mapOf(
        1 to WorkoutDay( // Monday
            label = "Upper Strength",
            sub = "Build strong pushing + pulling",
            warmup = true,
            blocks = listOf(
                WorkoutBlock.ExerciseGroup(
                    title = "Strength",
                    items = listOf(
                        ExerciseItem("mon-bench", "Bench Press", 4, "5", 120, "2 min", true, "Build slowly from 20–25 kg"),
                        ExerciseItem("mon-pullup", "Pull-ups", 4, null, 90, "90 sec", false, "Don't go to failure every set", listOf(10, 8, 7, 6)),
                        ExerciseItem("mon-row", "Cable Row", 3, "8–10", 90, "90 sec", true),
                        ExerciseItem("mon-ohp", "Overhead Shoulder Press", 3, "6–8", 90, "90 sec", true),
                        ExerciseItem("mon-facepull", "Cable Face Pull", 3, "15", 60, "60 sec", true, "Posture & shoulder health")
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "mon-finisher",
                    title = "Finisher",
                    items = listOf(
                        ChecklistItem("mon-pushup", "Push-ups", "2 sets, comfortable effort")
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "mon-cooldown",
                    title = "Cooldown",
                    items = listOf(
                        ChecklistItem("mon-cd1", "Chest stretch", "30 sec"),
                        ChecklistItem("mon-cd2", "Lat stretch", "30 sec"),
                        ChecklistItem("mon-cd3", "Shoulder stretch", "")
                    )
                )
            )
        ),
        2 to WorkoutDay( // Tuesday
            label = "Lower Strength",
            sub = "Strong legs without destroying yourself",
            warmup = true,
            blocks = listOf(
                WorkoutBlock.ExerciseGroup(
                    title = "Strength",
                    items = listOf(
                        ExerciseItem("tue-squat", "Squat", 4, "5", 120, "2 min", true, "30–40 kg — progress slowly"),
                        ExerciseItem("tue-deadlift", "Deadlift", 3, "3", 150, "2–3 min", true, "Don't max — train around 70–80 kg"),
                        ExerciseItem("tue-legpress", "Leg Press", 3, "8", 90, "90 sec", true),
                        ExerciseItem("tue-rdl", "Romanian Deadlift", 3, "8", 90, "90 sec", true),
                        ExerciseItem("tue-calf", "Calf Raise", 3, "12", 60, "60 sec", true)
                    )
                ),
                WorkoutBlock.ExerciseGroup(
                    title = "Core",
                    items = listOf(
                        ExerciseItem("tue-plank", "Plank", 3, "45 sec hold", 60, "60 sec", false)
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "tue-cooldown",
                    title = "Cooldown",
                    items = listOf(
                        ChecklistItem("tue-cd1", "Hamstring stretch", ""),
                        ChecklistItem("tue-cd2", "Hip flexor stretch", ""),
                        ChecklistItem("tue-cd3", "Quad stretch", "")
                    )
                )
            )
        ),
        3 to WorkoutDay( // Wednesday
            label = "Fitness Day",
            sub = "Should feel refreshing, not exhausting",
            warmup = false,
            blocks = listOf(
                WorkoutBlock.CardioBlock("wed-jog", "Jog / Walk Intervals", "20 min total — 2 min jog / 1 min walk, repeat"),
                WorkoutBlock.CircuitBlock(
                    id = "wed-circuit",
                    title = "Bodyweight Circuit",
                    rounds = 3,
                    items = listOf(
                        CircuitItem("wed-pullup", "Pull-ups", "5"),
                        CircuitItem("wed-pushup", "Push-ups", "15"),
                        CircuitItem("wed-squat", "Squats", "20"),
                        CircuitItem("wed-mtnclimb", "Mountain climbers", "30")
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "wed-mobility",
                    title = "Mobility",
                    items = listOf(
                        ChecklistItem("wed-mob", "Mobility work", "10 minutes")
                    )
                )
            )
        ),
        4 to WorkoutDay( // Thursday
            label = "Upper Muscle + Posture",
            sub = "Build balanced upper body",
            warmup = true,
            blocks = listOf(
                WorkoutBlock.ExerciseGroup(
                    title = "Hypertrophy",
                    items = listOf(
                        ExerciseItem("thu-incline", "Incline Dumbbell Press", 4, "8–10", 90, "90 sec", true),
                        ExerciseItem("thu-latpull", "Lat Pulldown", 4, "8–12", 90, "90 sec", true),
                        ExerciseItem("thu-fly", "Cable Chest Fly", 3, "12", 60, "60 sec", true),
                        ExerciseItem("thu-seatedrow", "Seated Cable Row", 3, "10", 90, "90 sec", true),
                        ExerciseItem("thu-lateral", "Lateral Raises", 3, "12–15", 60, "60 sec", true),
                        ExerciseItem("thu-curl", "Biceps Cable Curl", 3, "10", 60, "60 sec", true),
                        ExerciseItem("thu-pushdown", "Triceps Rope Pushdown", 3, "10", 60, "60 sec", true)
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "thu-cooldown",
                    title = "Cooldown",
                    items = listOf(
                        ChecklistItem("thu-cd1", "Chest stretch", ""),
                        ChecklistItem("thu-cd2", "Shoulder stretch", "")
                    )
                )
            )
        ),
        5 to WorkoutDay( // Friday
            label = "Lower Hypertrophy + Athletic",
            sub = "Build legs & direct calf/hamstring focus",
            warmup = true,
            blocks = listOf(
                WorkoutBlock.ExerciseGroup(
                    title = "Hypertrophy",
                    items = listOf(
                        ExerciseItem("fri-legpress", "Leg Press", 4, "10", 90, "90 sec", true),
                        ExerciseItem("fri-squat", "Squat (lighter)", 3, "8", 90, "90 sec", true, "Lighter than Tuesday"),
                        ExerciseItem("fri-lunge", "Walking Lunges", 3, "12 each leg", 60, "60 sec", true),
                        ExerciseItem("fri-hamcurl", "Hamstring Curl", 3, "12", 60, "60 sec", true),
                        ExerciseItem("fri-calf", "Calf Raise", 4, "15", 45, "45 sec", true)
                    )
                ),
                WorkoutBlock.ChecklistGroup(
                    id = "fri-finish",
                    title = "Finish",
                    items = listOf(
                        ChecklistItem("fri-farmer", "Farmer carry x 3 rounds (or 10 min walk outside)", "")
                    )
                )
            )
        ),
        6 to WorkoutDay( // Saturday
            label = "Active Recovery",
            sub = "Don't sit the whole day",
            warmup = false,
            blocks = listOf(
                WorkoutBlock.CardioBlock("sat-walk", "Walking Pad / Park Walk", "30–45 minutes @ 3–4 km/h"),
                WorkoutBlock.ChecklistGroup(
                    id = "sat-stretch",
                    title = "Stretch Routine",
                    items = listOf(
                        ChecklistItem("sat-catcow", "Cat-cow", "15 reps"),
                        ChecklistItem("sat-9090", "90/90 stretch", "1 min each side"),
                        ChecklistItem("sat-ham", "Hamstring stretch", "1 min"),
                        ChecklistItem("sat-chest", "Chest opener", "1 min"),
                        ChecklistItem("sat-shoulder", "Shoulder mobility", "5 minutes")
                    )
                )
            )
        ),
        0 to WorkoutDay( // Sunday
            label = "Full Rest",
            sub = "No hard training",
            warmup = false,
            rest = true,
            blocks = emptyList()
        )
    )
}
