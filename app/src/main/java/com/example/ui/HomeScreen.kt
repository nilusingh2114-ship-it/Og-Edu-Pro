package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BatchCourse
import com.example.model.BatchEnrollment
import com.example.model.ExamGoal
import com.example.model.MockTest
import com.example.model.PlatformTrack
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NextToppersTeal
import com.example.ui.theme.PwDeepIndigo
import com.example.ui.theme.PwElectricViolet
import com.example.ui.theme.StreakAmber

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    profileState: UiState<UserProfile?>,
    enrollmentsState: UiState<List<BatchEnrollment>>,
    attemptsState: UiState<List<TestAttempt>>,
    batches: List<BatchCourse>,
    tests: List<MockTest>,
    onSelectExamGoal: (ExamGoal) -> Unit,
    onOpenBatch: (String) -> Unit,
    onOpenLecture: (String, String) -> Unit,
    onOpenTest: (String) -> Unit,
    onNavigateToTab: (String) -> Unit,
    onSignOutClick: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val attempts = (attemptsState as? UiState.Success)?.data ?: emptyList()
    var showExamPicker by remember { mutableStateOf(false) }
    var selectedTrackFilter by remember { mutableStateOf<PlatformTrack?>(null) }

    val currentExam = ExamGoal.fromWire(profile?.targetExam ?: "JEE")
    val enrolledBatchIds = remember(enrollments) { enrollments.map { it.batchId }.toSet() }
    val filteredBatches = remember(batches, selectedTrackFilter) {
        if (selectedTrackFilter == null) batches else batches.filter { it.track == selectedTrackFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header with Student Name, Streak, XP & Sign Out
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Namaste, ${profile?.displayName?.split(" ")?.firstOrNull() ?: "Scholar"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showExamPicker = true }
                            .padding(vertical = 4.dp)
                            .testTag("exam_goal_selector")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Select target exam",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Target: ${currentExam.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricChip(
                        icon = Icons.Rounded.LocalFireDepartment,
                        value = "${profile?.streakDays ?: 1}d",
                        tint = StreakAmber
                    )
                    MetricChip(
                        icon = Icons.Rounded.Bolt,
                        value = "${profile?.totalXp ?: 0} XP",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onSignOutClick,
                        modifier = Modifier.testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out"
                        )
                    }
                }
            }
        }

        // Hero Banner & Daily Study Progress
        item {
            val studied = (profile?.studiedMinutesToday ?: 0L).toInt()
            val goal = (profile?.dailyGoalMinutes ?: 120L).toInt().coerceAtLeast(15)
            val progress = (studied.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

            Card(
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_study_1796482250909),
                        contentDescription = "Study hub banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(188.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        PwDeepIndigo.copy(alpha = 0.94f),
                                        PwElectricViolet.copy(alpha = 0.78f),
                                        PwDeepIndigo.copy(alpha = 0.60f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = StreakAmber,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "DAILY FOCUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PwDeepIndigo,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${enrollments.size} Batches Active",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }

                        Text(
                            text = "$studied / $goal mins studied today",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )

                        LinearProgressIndicator(
                            progress = { progress },
                            color = StreakAmber,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val resumeBatch = batches.firstOrNull { it.id in enrolledBatchIds }
                                        ?: batches.firstOrNull { it.examGoal == currentExam }
                                        ?: batches.first()
                                    val firstLec = resumeBatch.lectures.first()
                                    onOpenLecture(resumeBatch.id, firstLec.id)
                                },
                                modifier = Modifier.testTag("continue_learning_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Resume Class")
                            }
                            OutlinedButton(
                                onClick = { onNavigateToTab("planner") },
                                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Planner")
                            }
                        }
                    }
                }
            }
        }

        // Quick Tools Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    title = "Mock Tests",
                    subtitle = "${attempts.size} attempted",
                    icon = Icons.Rounded.Quiz,
                    accent = PwElectricViolet,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_mock_tests"),
                    onClick = { onNavigateToTab("tests") }
                )
                QuickActionCard(
                    title = "My Notes",
                    subtitle = "Formulas & Doubts",
                    icon = Icons.Rounded.EditNote,
                    accent = NextToppersTeal,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_notes"),
                    onClick = { onNavigateToTab("notes") }
                )
            }
        }

        // PW & Next Toppers Dual-Track Showcase
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PW & Next Toppers Batches",
                        style = MaterialTheme.typography.titleLarge
                    )
                    TextButton(onClick = { onNavigateToTab("batches") }) {
                        Text("See all")
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedTrackFilter == null,
                        onClick = { selectedTrackFilter = null },
                        label = { Text("All Tracks") }
                    )
                    FilterChip(
                        selected = selectedTrackFilter == PlatformTrack.PW,
                        onClick = { selectedTrackFilter = PlatformTrack.PW },
                        label = { Text("PW Batches") }
                    )
                    FilterChip(
                        selected = selectedTrackFilter == PlatformTrack.NEXT_TOPPERS,
                        onClick = { selectedTrackFilter = PlatformTrack.NEXT_TOPPERS },
                        label = { Text("Next Toppers") }
                    )
                }
            }
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredBatches, key = { it.id }) { batch ->
                    FeaturedBatchCard(
                        batch = batch,
                        isEnrolled = batch.id in enrolledBatchIds,
                        onClick = { onOpenBatch(batch.id) }
                    )
                }
            }
        }

        // Recommended Mock Tests
        item {
            Text(
                text = "Ranker Mock Tests & PYQ Drills",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(tests.take(3), key = { it.id }) { test ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenTest(test.id) }
                    .testTag("home_test_${test.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${test.track.displayLabel} • ${test.subject}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = test.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${test.questions.size} Qs • ${test.durationMinutes} min • ${test.examLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Start",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    if (showExamPicker) {
        AlertDialog(
            onDismissRequest = { showExamPicker = false },
            title = { Text("Choose Your Target Exam") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamGoal.entries.forEach { goal ->
                        Surface(
                            color = if (goal == currentExam) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectExamGoal(goal)
                                    showExamPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = goal.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExamPicker = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun MetricChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = CircleShape
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FeaturedBatchCard(
    batch: BatchCourse,
    isEnrolled: Boolean,
    onClick: () -> Unit
) {
    val imageRes = if (batch.track == PlatformTrack.PW) {
        R.drawable.img_batch_science_1796482249799
    } else {
        R.drawable.img_batch_boards_1796482249813
    }
    val trackColor = if (batch.track == PlatformTrack.PW) PwElectricViolet else NextToppersTeal

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .width(256.dp)
            .clickable(onClick = onClick)
            .testTag("featured_batch_${batch.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = batch.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = trackColor,
                    shape = CircleShape,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = batch.track.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (isEnrolled) {
                    Surface(
                        color = StreakAmber,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Enrolled",
                            style = MaterialTheme.typography.labelSmall,
                            color = PwDeepIndigo,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = batch.targetClass,
                    style = MaterialTheme.typography.labelSmall,
                    color = trackColor
                )
                Text(
                    text = batch.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${batch.lectures.size} Classes • ${batch.subjects.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
