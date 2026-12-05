package com.example.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.model.LectureItem
import com.example.model.PlatformTrack
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.NextToppersTeal
import com.example.ui.theme.PwDeepIndigo
import com.example.ui.theme.PwElectricViolet
import com.example.ui.theme.StreakAmber

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BatchesScreen(
    batches: List<BatchCourse>,
    enrollmentsState: UiState<List<BatchEnrollment>>,
    onEnrollBatch: (BatchCourse) -> Unit,
    onOpenBatch: (String) -> Unit
) {
    val enrollments = (enrollmentsState as? UiState.Success)?.data ?: emptyList()
    val enrollmentMap = remember(enrollments) { enrollments.associateBy { it.batchId } }

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, PW, NEXT_TOPPERS, ENROLLED

    val visibleBatches = remember(batches, searchQuery, filterMode, enrollmentMap) {
        batches.filter { batch ->
            val matchesFilter = when (filterMode) {
                "PW" -> batch.track == PlatformTrack.PW
                "NEXT_TOPPERS" -> batch.track == PlatformTrack.NEXT_TOPPERS
                "ENROLLED" -> enrollmentMap.containsKey(batch.id)
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                batch.title.lowercase().contains(q) ||
                batch.subtitle.lowercase().contains(q) ||
                batch.subjects.any { it.lowercase().contains(q) }
            matchesFilter && matchesSearch
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Study Batches",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "PW JEE/NEET & Next Toppers Class 9th–12th Courses",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                placeholder = { Text("Search Arjuna, Aarambh, Physics, NEET...") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("batch_search_input")
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = filterMode == "ALL",
                    onClick = { filterMode = "ALL" },
                    label = { Text("All (${batches.size})") }
                )
                FilterChip(
                    selected = filterMode == "PW",
                    onClick = { filterMode = "PW" },
                    label = { Text("PW Batches") }
                )
                FilterChip(
                    selected = filterMode == "NEXT_TOPPERS",
                    onClick = { filterMode = "NEXT_TOPPERS" },
                    label = { Text("Next Toppers") }
                )
                FilterChip(
                    selected = filterMode == "ENROLLED",
                    onClick = { filterMode = "ENROLLED" },
                    label = { Text("My Batches (${enrollments.size})") }
                )
            }
        }

        if (visibleBatches.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No matching batches",
                    subtitle = "Try clearing your search or switching to All Batches."
                )
            }
        } else {
            items(visibleBatches, key = { it.id }) { batch ->
                val enrollment = enrollmentMap[batch.id]
                val isEnrolled = enrollment != null
                val completedCount = enrollment?.completedLectureIds?.size ?: 0
                val totalLectures = batch.lectures.size.coerceAtLeast(1)
                val progress = (completedCount.toFloat() / totalLectures.toFloat()).coerceIn(0f, 1f)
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
                        .fillMaxWidth()
                        .clickable { onOpenBatch(batch.id) }
                        .testTag("batch_card_${batch.id}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(132.dp)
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
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "${batch.track.displayLabel} • ${batch.targetClass}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = batch.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = batch.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = batch.scheduleText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (isEnrolled) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Syllabus Progress",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$completedCount / $totalLectures Classes",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = CorrectGreen
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        color = CorrectGreen,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!isEnrolled) {
                                    Button(
                                        onClick = { onEnrollBatch(batch) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("enroll_batch_${batch.id}")
                                    ) {
                                        Text("Enroll Free")
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onOpenBatch(batch.id) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (isEnrolled) "Continue Classes" else "Explore Syllabus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatchDetailScreen(
    batch: BatchCourse,
    enrollment: BatchEnrollment?,
    onBack: () -> Unit,
    onEnroll: () -> Unit,
    onOpenLecture: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleComplete: (LectureItem) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("ALL") }
    val completedIds = enrollment?.completedLectureIds?.toSet() ?: emptySet()
    val bookmarkedIds = enrollment?.bookmarkedLectureIds?.toSet() ?: emptySet()

    val lectures = remember(batch, selectedSubject) {
        if (selectedSubject == "ALL") batch.lectures else batch.lectures.filter { it.subject == selectedSubject }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = batch.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("batch_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${batch.track.displayLabel} • ${batch.targetClass}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = batch.subtitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = batch.facultySummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                        if (enrollment == null) {
                            Button(
                                onClick = onEnroll,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("detail_enroll_button")
                            ) {
                                Text("Enroll in Batch (+30 XP)")
                            }
                        } else {
                            Text(
                                text = "Enrolled • ${completedIds.size} of ${batch.lectures.size} lectures completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = CorrectGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FilterChip(
                        selected = selectedSubject == "ALL",
                        onClick = { selectedSubject = "ALL" },
                        label = { Text("All Subjects") }
                    )
                    batch.subjects.forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj) }
                        )
                    }
                }
            }

            items(lectures, key = { it.id }) { lecture ->
                val isDone = lecture.id in completedIds
                val isBookmarked = lecture.id in bookmarkedIds

                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenLecture(lecture.id) }
                        .testTag("lecture_card_${lecture.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = CircleShape
                                ) {
                                    Text(
                                        text = "${lecture.subject} • ${lecture.chapter}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                if (lecture.isLiveSession) {
                                    Surface(
                                        color = StreakAmber,
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "LIVE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PwDeepIndigo,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { onToggleBookmark(lecture.id) },
                                    modifier = Modifier.testTag("bookmark_${lecture.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark lecture",
                                        tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleComplete(lecture) },
                                    modifier = Modifier.testTag("complete_${lecture.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "Toggle completion",
                                        tint = if (isDone) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Text(
                            text = lecture.title,
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${lecture.teacher} • ${lecture.durationMinutes} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Watch",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_study_focus_1796482250620),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(130.dp)
                    .clip(MaterialTheme.shapes.medium)
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
