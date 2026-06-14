package com.example.a220886_niknurulaliaa_sirnelson_project2

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StepTrackerScreen(viewModel: SwiftBiteViewModel) {

    val stepCount = viewModel.stepCount
    val stepGoal = viewModel.stepGoalCount
    val caloriesBurned = viewModel.getCaloriesBurnedFromSteps()
    val distanceKm = (stepCount * 0.000762f)
    val progressPercent = (stepCount.toFloat() / stepGoal * 100).coerceIn(0f, 100f)

    // State for custom goal dialog
    var showGoalDialog by remember { mutableStateOf(false) }
    var goalInput by remember { mutableStateOf(stepGoal.toString()) }

    val animatedProgress by animateFloatAsState(
        targetValue = viewModel.getStepProgressPercent(),
        animationSpec = tween(durationMillis = 1000),
        label = "StepArc"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Step Tracker", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = {
                        goalInput = stepGoal.toString()
                        showGoalDialog = true
                    }) {
                        Text("Set Goal", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { padding ->

        // ── SET GOAL DIALOG ──────────────────────────────────────────────
        if (showGoalDialog) {
            AlertDialog(
                onDismissRequest = { showGoalDialog = false },
                title = { Text("Set Step Goal", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(
                            "Enter your daily step goal:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = goalInput,
                            onValueChange = { goalInput = it },
                            label = { Text("Step Goal") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        // Quick preset buttons
                        Text(
                            "Quick select:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5000, 8000, 10000, 15000).forEach { preset ->
                                FilterChip(
                                    selected = goalInput == preset.toString(),
                                    onClick = { goalInput = preset.toString() },
                                    label = { Text("$preset", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val newGoal = goalInput.toIntOrNull()
                            if (newGoal != null && newGoal > 0) {
                                viewModel.setStepGoal(newGoal)
                                showGoalDialog = false
                            }
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showGoalDialog = false },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Cancel")
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            // ── ANIMATED ARC PROGRESS ────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 28f
                    val arcSize = size.minDimension - strokeWidth
                    val topLeft = Offset(
                        (size.width - arcSize) / 2f,
                        (size.height - arcSize) / 2f
                    )

                    // Background track arc
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Progress arc
                    val progressColor = when {
                        animatedProgress >= 1f   -> primaryColor
                        animatedProgress >= 0.5f -> primaryColor
                        else                     -> primaryColor
                    }
                    drawArc(
                        color = progressColor,
                        startAngle = 135f,
                        sweepAngle = 270f * animatedProgress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = Size(arcSize, arcSize),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👟", fontSize = 28.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "$stepCount",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "/ $stepGoal steps",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${"%.1f".format(progressPercent)}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (progressPercent >= 100f) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Goal reached message
            if (stepCount >= stepGoal) {
                Text(
                    "🎉 Daily Goal Reached! Amazing!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(16.dp))

            // ── STATS ROW ────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "🔥",
                    label = "Calories",
                    value = "$caloriesBurned kcal"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "📍",
                    label = "Distance",
                    value = "${"%.2f".format(distanceKm)} km"
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    emoji = "⏱️",
                    label = "Est. Time",
                    value = "${(stepCount / 100)} min"
                )
            }

            Spacer(Modifier.height(20.dp))

            // ── WEEKLY SIMULATED CHART ───────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "📅 Weekly Overview",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Today's progress vs goal",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))

                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    // Simulated past days data + today's real data at last position
                    val simulatedSteps = listOf(7200, 8500, 6300, 9100, 5400, 8800, stepCount)
                    val maxVal = simulatedSteps.max().coerceAtLeast(stepGoal)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        simulatedSteps.forEachIndexed { index, steps ->
                            val barHeight = (steps.toFloat() / maxVal)
                            val isToday = index == 6
                            val barColor = when {
                                isToday && steps >= stepGoal -> MaterialTheme.colorScheme.tertiary
                                isToday -> MaterialTheme.colorScheme.primary
                                steps >= stepGoal -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isToday) {
                                    Text(
                                        "▼",
                                        fontSize = 8.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.6f)
                                        .fillMaxHeight(barHeight)
                                        .background(
                                            color = barColor,
                                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    days[index],
                                    fontSize = 10.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isToday) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Goal reached", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .background(
                                        MaterialTheme.colorScheme.primary,
                                        CircleShape
                                    )
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Today (live)", fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── RESET BUTTON ─────────────────────────────────────────────
            OutlinedButton(
                onClick = { viewModel.resetSteps() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("🔄 Reset Today's Steps", fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Reusable Stat Card ───────────────────────────────────────────────────────
@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    emoji: String,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                textAlign = TextAlign.Center
            )
            Text(
                label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}