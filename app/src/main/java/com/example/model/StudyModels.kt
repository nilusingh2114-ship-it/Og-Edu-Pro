package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class PlatformTrack(val wireValue: String, val displayLabel: String) {
    PW("PW", "Physics Wallah"),
    NEXT_TOPPERS("NEXT_TOPPERS", "Next Toppers");

    companion object {
        fun fromWire(value: String): PlatformTrack =
            entries.firstOrNull { it.wireValue == value } ?: PW
    }
}

enum class ExamGoal(val wireValue: String, val label: String) {
    JEE("JEE", "JEE Main & Adv"),
    NEET("NEET", "NEET UG"),
    CBSE_10("CBSE_10", "Class 10 Boards"),
    CBSE_12("CBSE_12", "Class 12 Boards"),
    FOUNDATION("FOUNDATION", "Class 9 Foundation");

    companion object {
        fun fromWire(value: String): ExamGoal =
            entries.firstOrNull { it.wireValue == value } ?: JEE
    }
}

enum class NoteTag(val wireValue: String, val label: String) {
    NOTE("NOTE", "Class Note"),
    FORMULA("FORMULA", "Formula"),
    DOUBT("DOUBT", "Doubt"),
    REVISION("REVISION", "Revision");

    companion object {
        fun fromWire(value: String): NoteTag =
            entries.firstOrNull { it.wireValue == value } ?: NOTE
    }
}

data class ChapterTopic(
    val timestampLabel: String,
    val startSeconds: Int,
    val title: String
)

data class LectureItem(
    val id: String,
    val batchId: String,
    val subject: String,
    val chapter: String,
    val title: String,
    val teacher: String,
    val durationMinutes: Int,
    val isLiveSession: Boolean,
    val keyConcepts: List<String>,
    val dppSummary: String,
    val boardNotes: String,
    val topics: List<ChapterTopic>
)

data class BatchCourse(
    val id: String,
    val title: String,
    val subtitle: String,
    val track: PlatformTrack,
    val examGoal: ExamGoal,
    val targetClass: String,
    val facultySummary: String,
    val scheduleText: String,
    val subjects: List<String>,
    val lectures: List<LectureItem>
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class MockTest(
    val id: String,
    val title: String,
    val track: PlatformTrack,
    val subject: String,
    val examLabel: String,
    val durationMinutes: Int,
    val marksPerCorrect: Int,
    val negativeMarks: Int,
    val questions: List<QuizQuestion>
)

// --- Firestore Persisted Models ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Scholar",
    val targetExam: String = "JEE",
    val streakDays: Long = 1L,
    val totalXp: Long = 0L,
    val dailyGoalMinutes: Long = 120L,
    val studiedMinutesToday: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BatchEnrollment(
    @DocumentId val id: String = "",
    val userId: String = "",
    val batchId: String = "",
    val batchTitle: String = "",
    val platformTrack: String = "PW",
    val completedLectureIds: List<String> = emptyList(),
    val bookmarkedLectureIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val batchId: String = "",
    val subject: String = "Physics",
    val title: String = "",
    val content: String = "",
    val tag: String = "NOTE",
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val subject: String = "",
    val score: Long = 0L,
    val maxScore: Long = 20L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val skippedCount: Long = 0L,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlannerTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "Physics",
    val targetMinutes: Long = 45L,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
