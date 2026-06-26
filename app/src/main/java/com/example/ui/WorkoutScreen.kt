package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.database.WorkoutSetStatus
import com.example.data.model.ChecklistItem
import com.example.data.model.CircuitItem
import com.example.data.model.ExerciseItem
import com.example.data.model.WorkoutBlock
import com.example.data.model.WorkoutDay
import com.example.data.model.WorkoutSchedule
import com.example.ui.theme.RackedAccent
import com.example.ui.theme.RackedAccentDim
import com.example.ui.theme.RackedBg
import com.example.ui.theme.RackedDone
import com.example.ui.theme.RackedDoneDim
import com.example.ui.theme.RackedLine
import com.example.ui.theme.RackedSurface
import com.example.ui.theme.RackedSurface2
import com.example.ui.theme.RackedText
import com.example.ui.theme.RackedTextDim
import com.example.ui.theme.RackedWarn
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    modifier: Modifier = Modifier
) {
    val currentDate by viewModel.currentDate.collectAsState()
    val dateKey by viewModel.dateKey.collectAsState()
    val currentDay by viewModel.currentWorkoutDay.collectAsState()
    val setStatuses by viewModel.currentSetStatuses.collectAsState()
    val weights by viewModel.weights.collectAsState()
    val dayNote by viewModel.currentDayNote.collectAsState()
    val completedSetsByDate by viewModel.completedSetsByDate.collectAsState()

    // Timer States
    val timerSeconds by viewModel.timerSeconds.collectAsState()
    val timerMaxSeconds by viewModel.timerMaxSeconds.collectAsState()
    val timerExerciseName by viewModel.timerExerciseName.collectAsState()
    val isTimerRunning by viewModel.isTimerRunning.collectAsState()

    // Modals
    var showInfoDialog by remember { mutableStateOf(false) }
    var showProgressDashboard by remember { mutableStateOf(false) }

    // Format current date nicely
    val sdfDate = SimpleDateFormat("EEE, MMM d", Locale.US)
    val dateLabel = sdfDate.format(currentDate.time)
    val isToday = isSameDayCalendar(currentDate, Calendar.getInstance())

    // Calculate completions for current day
    val totalSetsCount = remember(currentDay) { calculateTotalSets(currentDay) }
    val doneSetsCount = remember(setStatuses) { setStatuses.filter { it.isDone }.size }
    val progressFraction = if (totalSetsCount > 0) doneSetsCount.toFloat() / totalSetsCount else 0f

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = RackedBg,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main content
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header Block
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RackedBg)
                        .border(width = 1.dp, color = RackedLine, shape = RoundedCornerShape(0.dp))
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
                ) {
                    // Title and Info Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(RackedAccent)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RACKED",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp,
                                color = RackedAccent
                            )
                        }

                        Row {
                            // History Dashboard Toggle
                            IconButton(
                                onClick = { showProgressDashboard = !showProgressDashboard },
                                modifier = Modifier.testTag("history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "View Progress Analytics",
                                    tint = if (showProgressDashboard) RackedAccent else RackedTextDim
                                )
                            }
                            // Info Button
                            IconButton(
                                onClick = { showInfoDialog = true },
                                modifier = Modifier.testTag("info_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Tips & Guidelines",
                                    tint = RackedTextDim
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Date Navigator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.previousDay() },
                            modifier = Modifier
                                .border(1.dp, RackedLine, CircleShape)
                                .size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronLeft,
                                contentDescription = "Previous Day",
                                tint = RackedText
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = dateLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = RackedTextDim
                            )

                            if (!isToday) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .border(1.dp, RackedAccentDim, RoundedCornerShape(20.dp))
                                        .clickable { viewModel.goToToday() }
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "Today",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RackedAccent
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = { viewModel.nextDay() },
                            modifier = Modifier
                                .border(1.dp, RackedLine, CircleShape)
                                .size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Next Day",
                                tint = RackedText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Day Title & Subtext
                    Text(
                        text = currentDay.label.uppercase(Locale.US),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = RackedText,
                        lineHeight = 24.sp
                    )
                    if (currentDay.sub.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentDay.sub,
                            fontSize = 13.sp,
                            color = RackedTextDim
                        )
                    }

                    // Progress Bar
                    if (!currentDay.rest) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Progress bar container
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(RackedSurface2)
                            ) {
                                val animatedWidth by animateFloatAsState(targetValue = progressFraction, label = "Progress Width")
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedWidth)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(RackedAccent)
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$doneSetsCount / $totalSetsCount sets",
                                    fontSize = 11.sp,
                                    color = RackedTextDim,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${(progressFraction * 100).toInt()}% Done",
                                    fontSize = 11.sp,
                                    color = RackedAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Main Scrollable List
                Box(modifier = Modifier.weight(1f)) {
                    if (currentDay.rest) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(30.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "☾",
                                fontSize = 54.sp,
                                color = RackedTextDim,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "FULL REST DAY",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedText,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Relax, sleep, walk, and recover.\nNo heavy training scheduled today.",
                                fontSize = 14.sp,
                                color = RackedTextDim,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Render Warmup if active
                            if (currentDay.warmup) {
                                item {
                                    BlockTitle(title = "WARM-UP (8–10 MIN)")
                                }
                                items(WorkoutSchedule.GENERAL_WARMUP.items) { item ->
                                    ChecklistItemRow(
                                        item = item,
                                        isDone = setStatuses.any { it.itemId == item.id && it.isDone },
                                        onToggle = { viewModel.toggleSetStatus(item.id, 0, setStatuses.any { it.itemId == item.id && it.isDone }) }
                                    )
                                }
                            }

                            // Render blocks
                            currentDay.blocks.forEach { block ->
                                when (block) {
                                    is WorkoutBlock.ExerciseGroup -> {
                                        item {
                                            BlockTitle(title = block.title)
                                        }
                                        items(block.items) { item ->
                                            ExerciseCard(
                                                item = item,
                                                weights = weights,
                                                setStatuses = setStatuses,
                                                onToggleSet = { idx, isDone ->
                                                    viewModel.toggleSetStatus(item.id, idx, isDone)
                                                },
                                                onWeightChange = { currentW, delta ->
                                                    if (delta > 0) viewModel.incrementWeight(item.id, currentW)
                                                    else viewModel.decrementWeight(item.id, currentW)
                                                },
                                                onStartTimer = { sec ->
                                                    viewModel.startRestTimer(sec, item.name)
                                                }
                                            )
                                        }
                                    }

                                    is WorkoutBlock.ChecklistGroup -> {
                                        item {
                                            BlockTitle(title = block.title)
                                        }
                                        items(block.items) { item ->
                                            ChecklistItemRow(
                                                item = item,
                                                isDone = setStatuses.any { it.itemId == item.id && it.isDone },
                                                onToggle = { viewModel.toggleSetStatus(item.id, 0, setStatuses.any { it.itemId == item.id && it.isDone }) }
                                            )
                                        }
                                    }

                                    is WorkoutBlock.CardioBlock -> {
                                        item {
                                            BlockTitle(title = block.title)
                                            CardioCard(
                                                block = block,
                                                isDone = setStatuses.any { it.itemId == block.id && it.isDone },
                                                onToggle = { viewModel.toggleSetStatus(block.id, 0, setStatuses.any { it.itemId == block.id && it.isDone }) }
                                            )
                                        }
                                    }

                                    is WorkoutBlock.CircuitBlock -> {
                                        item {
                                            BlockTitle(title = "${block.title} · ${block.rounds} Rounds")
                                        }
                                        item {
                                            CircuitCard(
                                                block = block,
                                                setStatuses = setStatuses,
                                                onToggleSet = { itemId, roundIdx, isDone ->
                                                    viewModel.toggleSetStatus(itemId, roundIdx, isDone)
                                                }
                                            )
                                        }
                                    }

                                    is WorkoutBlock.NoteBlock -> {
                                        item {
                                            Text(
                                                text = block.text,
                                                fontSize = 13.sp,
                                                color = RackedTextDim,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Personal Logs / Daily Notes input
                            item {
                                Spacer(modifier = Modifier.height(10.dp))
                                BlockTitle(title = "SESSION LOG & DIARY")
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = RackedSurface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Record energy levels, sleep quality, pain points, or custom routines for offline reference:",
                                            fontSize = 11.sp,
                                            color = RackedTextDim,
                                            lineHeight = 15.sp,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )

                                        var noteInput by remember(dayNote) { mutableStateOf(dayNote?.noteText ?: "") }

                                        OutlinedTextField(
                                            value = noteInput,
                                            onValueChange = {
                                                noteInput = it
                                                viewModel.saveDayNote(it)
                                            },
                                            placeholder = { Text("e.g. Felt highly energetic, bench press felt light today!", fontSize = 12.sp, color = RackedTextDim) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(90.dp)
                                                .testTag("note_input"),
                                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 13.sp, color = RackedText),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = RackedAccent,
                                                unfocusedBorderColor = RackedLine,
                                                cursorColor = RackedAccent,
                                                focusedContainerColor = RackedBg,
                                                unfocusedContainerColor = RackedBg
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "✓ Changes auto-saved to local SQLite storage",
                                            fontSize = 10.sp,
                                            color = RackedDone,
                                            modifier = Modifier.align(Alignment.End)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(40.dp))
                            }
                        }
                    }
                }
            }

            // Slide Up Historical & Streak Dashboard Panel
            AnimatedVisibility(
                visible = showProgressDashboard,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ProgressDashboard(
                    completedSetsByDate = completedSetsByDate,
                    allSetStatuses = setStatuses,
                    onClose = { showProgressDashboard = false }
                )
            }

            // Rest Timer Fullscreen Overlay
            AnimatedVisibility(
                visible = isTimerRunning,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                RestTimerOverlay(
                    secondsRemaining = timerSeconds,
                    maxSeconds = timerMaxSeconds,
                    exerciseName = timerExerciseName,
                    onMinus15 = { viewModel.subtractTimerTime() },
                    onPlus15 = { viewModel.addTimerTime() },
                    onSkip = { viewModel.stopRestTimer() }
                )
            }
        }
    }

    // Tips Dialog
    if (showInfoDialog) {
        InfoDialog(onDismiss = { showInfoDialog = false })
    }
}

// --- Sub-Composables ---

@Composable
fun BlockTitle(title: String) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = RackedTextDim,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp, top = 8.dp)
    )
}

@Composable
fun ChecklistItemRow(
    item: ChecklistItem,
    isDone: Boolean,
    onToggle: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = if (isDone) RackedDoneDim else RackedSurface,
        label = "checklist_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isDone) RackedDone else RackedLine,
        label = "checklist_border"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onToggle() }
            .testTag("checklist_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) Color(0xFFDFF0E2) else RackedText
                )
                if (item.target.isNotEmpty()) {
                    Text(
                        text = item.target,
                        fontSize = 12.sp,
                        color = if (isDone) Color(0xFFB5D4BB) else RackedTextDim
                    )
                }
            }

            // Standard M3 completion check circle
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(if (isDone) RackedDone else RackedSurface2)
                    .border(1.dp, if (isDone) RackedDone else RackedLine, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(
    item: ExerciseItem,
    weights: Map<String, Double>,
    setStatuses: List<WorkoutSetStatus>,
    onToggleSet: (idx: Int, isDone: Boolean) -> Unit,
    onWeightChange: (currentWeight: Double, delta: Double) -> Unit,
    onStartTimer: (seconds: Int) -> Unit
) {
    val weight = weights[item.id] ?: 0.0

    Card(
        colors = CardDefaults.cardColors(containerColor = RackedSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("exercise_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Exercise Meta Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = RackedText
                    )
                    if (item.note.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.note,
                            fontSize = 11.sp,
                            color = RackedWarn,
                            lineHeight = 14.sp
                        )
                    }
                }

                // Sets x Reps details
                Column(horizontalAlignment = Alignment.End) {
                    val repsLabel = if (item.customReps != null) item.customReps.joinToString("-") else item.reps
                    Text(
                        text = "${item.sets} × $repsLabel",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = RackedText
                    )
                    Text(
                        text = "SETS × REPS",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = RackedTextDim,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Set Chips Row (square-rounded touch chips)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 0 until item.sets) {
                    val isSetDone = setStatuses.any { it.itemId == item.id && it.setIndex == i && it.isDone }
                    val label = if (item.customReps != null && i < item.customReps.size) item.customReps[i].toString() else (i + 1).toString()

                    val chipBg by animateColorAsState(
                        targetValue = if (isSetDone) RackedDoneDim else RackedSurface2,
                        label = "chip_bg"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (isSetDone) RackedDone else RackedSurface2,
                        label = "chip_border"
                    )

                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBg)
                            .border(width = 2.dp, color = chipBorder, shape = RoundedCornerShape(8.dp))
                            .clickable { onToggleSet(i, isSetDone) }
                            .testTag("set_chip_${item.id}_$i"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSetDone) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Done",
                                tint = Color(0xFFDFF0E2),
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedTextDim
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(11.dp))

            // Control panel: Weight adjusting + Rest timer button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Weight Controller
                if (item.weighted) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, RackedLine, RoundedCornerShape(8.dp))
                            .background(RackedSurface2),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onWeightChange(weight, -2.5) }
                                .testTag("weight_minus_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "−",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedText
                            )
                        }

                        // Display formatted weight
                        val weightStr = if (weight % 1.0 == 0.0) weight.toInt().toString() else weight.toString()
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = weightStr,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedText,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "kg",
                                fontSize = 10.sp,
                                color = RackedTextDim,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { onWeightChange(weight, 2.5) }
                                .testTag("weight_plus_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedText
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                // Rest pill button
                if (item.restSec > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, RackedAccentDim, RoundedCornerShape(20.dp))
                            .clickable { onStartTimer(item.restSec) }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                            .testTag("rest_timer_${item.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Timer",
                            tint = RackedAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = item.restLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = RackedAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CardioCard(
    block: WorkoutBlock.CardioBlock,
    isDone: Boolean,
    onToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RackedSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cardio_card_${block.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = block.desc,
                fontSize = 13.sp,
                color = RackedText,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            val buttonBgColor by animateColorAsState(
                targetValue = if (isDone) RackedDoneDim else RackedSurface2,
                label = "cardio_btn_bg"
            )
            val buttonBorderColor by animateColorAsState(
                targetValue = if (isDone) RackedDone else RackedLine,
                label = "cardio_btn_border"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(buttonBgColor)
                    .border(1.dp, buttonBorderColor, RoundedCornerShape(8.dp))
                    .clickable { onToggle() }
                    .padding(vertical = 10.dp)
                    .testTag("cardio_done_btn_${block.id}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isDone) "✓ Done" else "Mark Done",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) Color(0xFFDFF0E2) else RackedTextDim
                )
            }
        }
    }
}

@Composable
fun CircuitCard(
    block: WorkoutBlock.CircuitBlock,
    setStatuses: List<WorkoutSetStatus>,
    onToggleSet: (itemId: String, roundIdx: Int, isDone: Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RackedSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("circuit_card_${block.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            block.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .border(width = 0.dp, color = Color.Transparent) // placeholder line separator handled below
                        .testTag("circuit_item_${item.id}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RackedText
                        )
                        Text(
                            text = item.target,
                            fontSize = 11.sp,
                            color = RackedTextDim
                        )
                    }

                    // Rounded set chips for circuits
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (r in 0 until block.rounds) {
                            val isRoundDone = setStatuses.any { it.itemId == item.id && it.setIndex == r && it.isDone }

                            val chipBg by animateColorAsState(
                                targetValue = if (isRoundDone) RackedDoneDim else RackedSurface2,
                                label = "circuit_chip_bg"
                            )
                            val chipBorder by animateColorAsState(
                                targetValue = if (isRoundDone) RackedDone else RackedSurface2,
                                label = "circuit_chip_border"
                            )

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(chipBg)
                                    .border(width = 2.dp, color = chipBorder, shape = RoundedCornerShape(7.dp))
                                    .clickable { onToggleSet(item.id, r, isRoundDone) }
                                    .testTag("circuit_chip_${item.id}_$r"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (r + 1).toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isRoundDone) Color(0xFFDFF0E2) else RackedTextDim
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RestTimerOverlay(
    secondsRemaining: Int,
    maxSeconds: Int,
    exerciseName: String,
    onMinus15: () -> Unit,
    onPlus15: () -> Unit,
    onSkip: () -> Unit
) {
    val m = secondsRemaining / 60
    val s = secondsRemaining % 60
    val timeFormatted = String.format(Locale.US, "%02d:%02d", m, s)

    // Dark screen container with rounded popup
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.88f))
            .clickable(enabled = false) {}, // absorb clicks
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(320.dp)
                .wrapContentHeight()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, RackedLine, RoundedCornerShape(16.dp))
                .background(RackedSurface)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "REST — $exerciseName",
                fontSize = 12.sp,
                color = RackedTextDim,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = timeFormatted,
                fontSize = 58.sp,
                fontWeight = FontWeight.ExtraBold,
                color = RackedText,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Timer controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Minus 15 button
                Button(
                    onClick = onMinus15,
                    colors = ButtonDefaults.buttonColors(containerColor = RackedSurface2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("-15s", color = RackedText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Skip (Primary accent)
                Button(
                    onClick = onSkip,
                    colors = ButtonDefaults.buttonColors(containerColor = RackedAccent),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.weight(1.2f).height(46.dp)
                ) {
                    Text("Skip", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Plus 15 button
                Button(
                    onClick = onPlus15,
                    colors = ButtonDefaults.buttonColors(containerColor = RackedSurface2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Text("+15s", color = RackedText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun InfoDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .width(340.dp)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, RackedLine, RoundedCornerShape(16.dp))
                    .background(RackedSurface)
                    .clickable(enabled = false) {} // avoid dismiss on inner click
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RACKED RULES & TIPS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = RackedAccent,
                        letterSpacing = 1.sp
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Dialog",
                            tint = RackedTextDim
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = "Sleep & Protein",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RackedAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sleep 7–8 hours every night. Aim for roughly 1.6–2.0 g protein per kg of body weight (approx. 120–140g daily) to ensure muscle recovery and strength building.",
                            fontSize = 13.sp,
                            color = RackedText,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💡 Good sources: Chicken breasts, eggs, salmon/fish, paneer, Greek yogurt, lentils (dal), and whey isolate if needed.",
                            fontSize = 12.sp,
                            color = RackedTextDim,
                            lineHeight = 17.sp
                        )
                    }

                    item {
                        Text(
                            text = "Progressive Weight Load",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RackedAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Do not add weight every single session. Add reps first. Once you hit the upper rep target for ALL sets (e.g. 10 reps across all 3 sets), increment weight by 2.5 kg the next session. This ensures healthy tendons.",
                            fontSize = 13.sp,
                            color = RackedText,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Example: Bench Press: 25kg × 5 (Week 1) → 25kg × 6 (Week 2) → 27.5kg × 5 (Week 3).",
                            fontSize = 11.sp,
                            color = RackedWarn,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp
                        )
                    }

                    item {
                        Text(
                            text = "The Sustainability Rule",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = RackedAccent
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Every session should end with the feeling: 'I could do that again tomorrow,' rather than feeling completely destroyed. Avoid going to failures on auxiliary sets. Stay safe, train consistent.",
                            fontSize = 13.sp,
                            color = RackedText,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = RackedSurface2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Panel", color = RackedText, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProgressDashboard(
    completedSetsByDate: Map<String, Int>,
    allSetStatuses: List<WorkoutSetStatus>,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.65f)
            .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .border(1.dp, RackedLine, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .background(RackedSurface)
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = "Analytics",
                        tint = RackedAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "TRACK PROGRESS & STATS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = RackedText,
                        letterSpacing = 1.sp
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = RackedTextDim
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Aggregated Summary Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val totalEver = completedSetsByDate.values.sum()
                val totalActiveDays = completedSetsByDate.size

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = RackedSurface2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Active Days", fontSize = 11.sp, color = RackedTextDim, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = totalActiveDays.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = RackedAccent,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = RackedSurface2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RackedLine)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Completed Sets", fontSize = 11.sp, color = RackedTextDim, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = totalEver.toString(),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = RackedDone,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "COMPLETED TRAINING LOGS",
                fontSize = 11.sp,
                color = RackedTextDim,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // History scrollable list
            if (completedSetsByDate.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No workouts logged yet. Tap some sets!",
                        fontSize = 13.sp,
                        color = RackedTextDim,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Sort descending date
                    val sortedDates = completedSetsByDate.keys.sortedDescending()
                    items(sortedDates) { dateStr ->
                        val setsDoneCount = completedSetsByDate[dateStr] ?: 0

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(RackedSurface2)
                                .border(1.dp, RackedLine, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = reformatDateLabel(dateStr),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = RackedText
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(RackedDoneDim)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$setsDoneCount sets completed",
                                    fontSize = 11.sp,
                                    color = Color(0xFFDFF0E2),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Utilities ---

private fun calculateTotalSets(day: WorkoutDay): Int {
    var count = 0
    if (day.warmup) {
        count += WorkoutSchedule.GENERAL_WARMUP.items.size
    }
    day.blocks.forEach { block ->
        when (block) {
            is WorkoutBlock.ExerciseGroup -> {
                block.items.forEach { count += it.sets }
            }
            is WorkoutBlock.ChecklistGroup -> {
                count += block.items.size
            }
            is WorkoutBlock.CardioBlock -> {
                count += 1
            }
            is WorkoutBlock.CircuitBlock -> {
                // Rounds count as items
                count += block.items.size * block.rounds
            }
            is WorkoutBlock.NoteBlock -> {}
        }
    }
    return count
}

private fun isSameDayCalendar(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun reformatDateLabel(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val formatter = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.US)
        val date = parser.parse(dateStr)
        if (date != null) formatter.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}
