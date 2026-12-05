package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.MockTest
import com.example.model.PlatformTrack
import com.example.model.TestAttempt
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NextToppersTeal
import com.example.ui.theme.PwElectricViolet
import com.example.ui.theme.WrongRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TestsScreen(
    tests: List<MockTest>,
    attemptsState: UiState<List<TestAttempt>>,
    onOpenTest: (String) -> Unit
) {
    val attempts = (attemptsState as? UiState.Success)?.data ?: emptyList()
    var trackFilter by remember { mutableStateOf<PlatformTrack?>(null) }

    val filteredTests = remember(tests, trackFilter) {
        if (trackFilter == null) tests else tests.filter { it.track == trackFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Test Series & PYQ Drills",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Timed JEE, NEET & CBSE Board tests with instant solutions",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilterChip(
                    selected = trackFilter == null,
                    onClick = { trackFilter = null },
                    label = { Text("All Tests") }
                )
                FilterChip(
                    selected = trackFilter == PlatformTrack.PW,
                    onClick = { trackFilter = PlatformTrack.PW },
                    label = { Text("PW JEE/NEET") }
                )
                FilterChip(
                    selected = trackFilter == PlatformTrack.NEXT_TOPPERS,
                    onClick = { trackFilter = PlatformTrack.NEXT_TOPPERS },
                    label = { Text("Next Toppers Boards") }
                )
            }
        }

        items(filteredTests, key = { it.id }) { test ->
            val trackColor = if (test.track == PlatformTrack.PW) PwElectricViolet else NextToppersTeal
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(color = trackColor.copy(alpha = 0.14f), shape = CircleShape) {
                            Text(
                                text = "${test.track.displayLabel} • ${test.subject}",
                                style = MaterialTheme.typography.labelSmall,
                                color = trackColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "${test.durationMinutes} mins",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(text = test.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${test.questions.size} Questions • ${test.examLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Button(
                        onClick = { onOpenTest(test.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_test_${test.id}")
                    ) {
                        Text("Start Mock Test")
                    }
                }
            }
        }

        if (attempts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Recent Scorecards (${attempts.size})",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            items(attempts, key = { it.id }) { attempt ->
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = attempt.testTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${attempt.subject} • ${attempt.correctCount}✓  ${attempt.wrongCount}✗  ${attempt.skippedCount} skipped",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "${attempt.score}/${attempt.maxScore}",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestRunnerScreen(
    test: MockTest,
    onBack: () -> Unit,
    onSubmitScore: (score: Int, maxScore: Int, correct: Int, wrong: Int, skipped: Int, durationSeconds: Int) -> Unit
) {
    val totalSeconds = test.durationMinutes * 60
    var remainingSeconds by remember(test.id) { mutableIntStateOf(totalSeconds) }
    var currentIndex by remember(test.id) { mutableIntStateOf(0) }
    val selectedAnswers = remember(test.id) { mutableStateMapOf<Int, Int>() }
    var isSubmitted by remember(test.id) { mutableStateOf(false) }

    LaunchedEffect(test.id, isSubmitted) {
        while (!isSubmitted && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
        if (!isSubmitted && remainingSeconds == 0) {
            isSubmitted = true
            val result = computeScore(test, selectedAnswers)
            onSubmitScore(
                result.score,
                result.maxScore,
                result.correct,
                result.wrong,
                result.skipped,
                totalSeconds
            )
        }
    }

    fun finishTest() {
        if (isSubmitted) return
        isSubmitted = true
        val elapsed = (totalSeconds - remainingSeconds).coerceAtLeast(1)
        val result = computeScore(test, selectedAnswers)
        onSubmitScore(
            result.score,
            result.maxScore,
            result.correct,
            result.wrong,
            result.skipped,
            elapsed
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(test.title, maxLines = 1) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("test_runner_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (!isSubmitted) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                        }
                    }
                }
            }
        )

        if (!isSubmitted) {
            val question = test.questions[currentIndex]
            val selectedOption = selectedAnswers[currentIndex]

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LinearProgressIndicator(
                    progress = { (currentIndex + 1).toFloat() / test.questions.size.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${test.questions.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "+${test.marksPerCorrect} / -${test.negativeMarks}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = JetBrainsMonoFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Question Palette Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    test.questions.indices.forEach { idx ->
                        val answered = selectedAnswers.containsKey(idx)
                        Surface(
                            color = when {
                                idx == currentIndex -> MaterialTheme.colorScheme.primary
                                answered -> CorrectGreen.copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = CircleShape,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { currentIndex = idx }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (idx == currentIndex) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { optIndex, optionText ->
                        val isSelected = selectedOption == optIndex
                        val letter = ('A' + optIndex).toString()
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            ),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedAnswers[currentIndex] = optIndex }
                                .testTag("quiz_option_$optIndex")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = letter,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Text(text = optionText, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                if (selectedOption != null) {
                    TextButton(onClick = { selectedAnswers.remove(currentIndex) }) {
                        Text("Clear Response")
                    }
                }
            }

            Surface(tonalElevation = 6.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (currentIndex > 0) currentIndex -= 1 },
                        enabled = currentIndex > 0,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Previous")
                    }
                    if (currentIndex < test.questions.lastIndex) {
                        Button(
                            onClick = { currentIndex += 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quiz_next_button")
                        ) {
                            Text("Next")
                        }
                    } else {
                        Button(
                            onClick = { finishTest() },
                            colors = ButtonDefaults.buttonColors(containerColor = CorrectGreen),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quiz_submit_button")
                        ) {
                            Text("Submit Test")
                        }
                    }
                }
            }
        } else {
            // Instant Scorecard + Solutions
            val result = remember(test.id) { computeScore(test, selectedAnswers) }
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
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
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Score: ${result.score} / ${result.maxScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = JetBrainsMonoFontFamily
                            )
                            Text(
                                text = "${result.correct} Correct  •  ${result.wrong} Wrong  •  ${result.skipped} Skipped",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Button(
                                onClick = onBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("test_done_button")
                            ) {
                                Text("Back to Tests")
                            }
                        }
                    }
                }

                item {
                    Text(text = "Detailed Step-by-Step Solutions", style = MaterialTheme.typography.titleLarge)
                }

                items(test.questions.indices.toList()) { idx ->
                    val q = test.questions[idx]
                    val userChoice = selectedAnswers[idx]
                    val isRight = userChoice == q.correctIndex
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isRight) CorrectGreen else if (userChoice == null) MaterialTheme.colorScheme.onSurfaceVariant else WrongRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Q${idx + 1}. ${q.prompt}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Text(
                                text = "Correct Answer: ${q.options[q.correctIndex]}",
                                style = MaterialTheme.typography.labelMedium,
                                color = CorrectGreen
                            )
                            if (userChoice != null && !isRight) {
                                Text(
                                    text = "Your Answer: ${q.options[userChoice]}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WrongRed
                                )
                            }
                            Text(
                                text = "Solution: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ScoreSummary(
    val score: Int,
    val maxScore: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int
)

private fun computeScore(test: MockTest, answers: Map<Int, Int>): ScoreSummary {
    var correct = 0
    var wrong = 0
    var skipped = 0
    test.questions.forEachIndexed { index, q ->
        val ans = answers[index]
        when {
            ans == null -> skipped++
            ans == q.correctIndex -> correct++
            else -> wrong++
        }
    }
    val score = correct * test.marksPerCorrect - wrong * test.negativeMarks
    val maxScore = test.questions.size * test.marksPerCorrect
    return ScoreSummary(score, maxScore, correct, wrong, skipped)
}
