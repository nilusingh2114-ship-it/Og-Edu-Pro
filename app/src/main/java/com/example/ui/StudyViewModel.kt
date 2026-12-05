package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.StudyCatalog
import com.example.data.StudyRepository
import com.example.model.BatchCourse
import com.example.model.BatchEnrollment
import com.example.model.ExamGoal
import com.example.model.MockTest
import com.example.model.NoteTag
import com.example.model.PlannerTask
import com.example.model.StudyNote
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class StudyViewModel(
    private val repository: StudyRepository,
    private val currentUserId: String,
    private val initialDisplayName: String
) : ViewModel() {

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .toUiState("profile")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val enrollmentsState: StateFlow<UiState<List<BatchEnrollment>>> = repository.observeEnrollments(currentUserId)
        .toUiState("enrollments")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val notesState: StateFlow<UiState<List<StudyNote>>> = repository.observeStudyNotes(currentUserId)
        .toUiState("study notes")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val attemptsState: StateFlow<UiState<List<TestAttempt>>> = repository.observeTestAttempts(currentUserId)
        .toUiState("test history")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    val plannerTasksState: StateFlow<UiState<List<PlannerTask>>> = repository.observePlannerTasks(currentUserId)
        .toUiState("study planner")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), UiState.Loading)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
                .onFailure { err ->
                    _feedbackMessage.value = err.localizedMessage ?: "Unable to sync profile."
                }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "Failed to load $label"))
            }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun updateTargetExam(exam: ExamGoal) {
        viewModelScope.launch {
            repository.updateTargetExam(currentUserId, exam)
                .onSuccess { _feedbackMessage.value = "Target exam set to ${exam.label}" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update exam goal" }
        }
    }

    fun updateDailyGoal(minutes: Long) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, minutes)
                .onSuccess { _feedbackMessage.value = "Daily study goal updated to $minutes mins" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Failed to update daily goal" }
        }
    }

    fun enrollInBatch(batch: BatchCourse) {
        viewModelScope.launch {
            repository.enrollInBatch(currentUserId, batch)
                .onSuccess { _feedbackMessage.value = "Enrolled in ${batch.title} (+30 XP)" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Enrollment failed" }
        }
    }

    fun toggleLectureCompleted(batch: BatchCourse, lectureId: String, durationMinutes: Int) {
        val currentEnrollment = (enrollmentsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.batchId == batch.id }
        val completed = currentEnrollment?.completedLectureIds ?: emptyList()
        val bookmarked = currentEnrollment?.bookmarkedLectureIds ?: emptyList()
        val willComplete = !completed.contains(lectureId)
        viewModelScope.launch {
            repository.toggleLectureCompleted(
                userId = currentUserId,
                batch = batch,
                lectureId = lectureId,
                durationMinutes = durationMinutes,
                currentlyCompleted = completed,
                currentlyBookmarked = bookmarked
            ).onSuccess {
                _feedbackMessage.value = if (willComplete) {
                    "Lecture marked completed (+50 XP)"
                } else {
                    "Lecture marked incomplete"
                }
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Could not update lecture progress"
            }
        }
    }

    fun toggleLectureBookmarked(batch: BatchCourse, lectureId: String) {
        val currentEnrollment = (enrollmentsState.value as? UiState.Success)?.data
            ?.firstOrNull { it.batchId == batch.id }
        val completed = currentEnrollment?.completedLectureIds ?: emptyList()
        val bookmarked = currentEnrollment?.bookmarkedLectureIds ?: emptyList()
        val willBookmark = !bookmarked.contains(lectureId)
        viewModelScope.launch {
            repository.toggleLectureBookmarked(
                userId = currentUserId,
                batch = batch,
                lectureId = lectureId,
                currentlyCompleted = completed,
                currentlyBookmarked = bookmarked
            ).onSuccess {
                _feedbackMessage.value = if (willBookmark) "Saved to bookmarks" else "Removed from bookmarks"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Bookmark update failed"
            }
        }
    }

    fun saveLectureSummaryAsNote(batchId: String, subject: String, title: String, content: String) {
        saveStudyNote(
            existingNoteId = null,
            batchId = batchId,
            subject = subject,
            title = title,
            content = content,
            tag = NoteTag.FORMULA,
            resolved = false
        )
    }

    fun saveStudyNote(
        existingNoteId: String?,
        batchId: String,
        subject: String,
        title: String,
        content: String,
        tag: NoteTag,
        resolved: Boolean
    ) {
        viewModelScope.launch {
            repository.saveStudyNote(
                userId = currentUserId,
                existingNoteId = existingNoteId,
                batchId = batchId,
                subject = subject,
                title = title,
                content = content,
                tag = tag,
                resolved = resolved
            ).onSuccess {
                _feedbackMessage.value = if (existingNoteId == null) "Note saved (+15 XP)" else "Note updated"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to save note"
            }
        }
    }

    fun toggleNoteResolved(note: StudyNote) {
        viewModelScope.launch {
            repository.toggleNoteResolved(currentUserId, note.id, !note.resolved)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not update note" }
        }
    }

    fun deleteStudyNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteStudyNote(currentUserId, noteId)
                .onSuccess { _feedbackMessage.value = "Note deleted" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Delete failed" }
        }
    }

    fun submitTestAttempt(
        test: MockTest,
        score: Int,
        maxScore: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            repository.submitTestAttempt(
                userId = currentUserId,
                test = test,
                score = score,
                maxScore = maxScore,
                correctCount = correctCount,
                wrongCount = wrongCount,
                skippedCount = skippedCount,
                durationSeconds = durationSeconds
            ).onSuccess {
                _feedbackMessage.value = "Test score saved! +${25 + correctCount * 10} XP"
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Failed to save test score"
            }
        }
    }

    fun addPlannerTask(title: String, subject: String, targetMinutes: Int) {
        viewModelScope.launch {
            repository.addPlannerTask(currentUserId, title, subject, targetMinutes)
                .onSuccess { _feedbackMessage.value = "Study goal added" }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not add goal" }
        }
    }

    fun togglePlannerTask(task: PlannerTask) {
        viewModelScope.launch {
            repository.togglePlannerTask(currentUserId, task.id, !task.completed, task.targetMinutes)
                .onSuccess {
                    if (!task.completed) _feedbackMessage.value = "Goal completed! (+20 XP)"
                }
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not update goal" }
        }
    }

    fun deletePlannerTask(taskId: String) {
        viewModelScope.launch {
            repository.deletePlannerTask(currentUserId, taskId)
                .onFailure { _feedbackMessage.value = it.localizedMessage ?: "Could not delete goal" }
        }
    }

    fun getCatalogBatches(): List<BatchCourse> = StudyCatalog.batches
    fun getCatalogTests(): List<MockTest> = StudyCatalog.mockTests

    private companion object {
        const val TAG = "StudyVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
