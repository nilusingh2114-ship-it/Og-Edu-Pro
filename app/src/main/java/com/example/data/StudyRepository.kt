package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BatchCourse
import com.example.model.BatchEnrollment
import com.example.model.ExamGoal
import com.example.model.MockTest
import com.example.model.NoteTag
import com.example.model.PlannerTask
import com.example.model.StudyNote
import com.example.model.TestAttempt
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    suspend fun ensureUserProfile(userId: String, rawDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid)
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                val safeName = rawDisplayName.trim().ifBlank { "Topper Scholar" }.take(80)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "targetExam" to ExamGoal.JEE.wireValue,
                    "streakDays" to 1L,
                    "totalXp" to 25L,
                    "dailyGoalMinutes" to 120L,
                    "studiedMinutesToday" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                }
        )
    }

    fun observeEnrollments(userId: String): Flow<List<BatchEnrollment>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/enrollments"
        emitAll(
            userDoc(uid).collection("enrollments").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BatchEnrollment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeStudyNotes(userId: String): Flow<List<StudyNote>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/studyNotes"
        emitAll(
            userDoc(uid).collection("studyNotes").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(StudyNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeTestAttempts(userId: String): Flow<List<TestAttempt>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/testAttempts"
        emitAll(
            userDoc(uid).collection("testAttempts").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observePlannerTasks(userId: String): Flow<List<PlannerTask>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/plannerTasks"
        emitAll(
            userDoc(uid).collection("plannerTasks").snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PlannerTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(
                            compareBy<PlannerTask> { it.completed }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun updateTargetExam(userId: String, exam: ExamGoal): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            userDoc(uid).update(
                mapOf(
                    "targetExam" to exam.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDailyGoal(userId: String, minutes: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val clamped = minutes.coerceIn(15L, 720L)
            userDoc(uid).update(
                mapOf(
                    "dailyGoalMinutes" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun enrollInBatch(userId: String, batch: BatchCourse): Result<Unit> {
        val path = "users/$userId/enrollments/${batch.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("enrollments").document(batch.id)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "batchId" to batch.id.take(64),
                    "batchTitle" to batch.title.take(100),
                    "platformTrack" to batch.track.wireValue,
                    "completedLectureIds" to emptyList<String>(),
                    "bookmarkedLectureIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                userDoc(uid).update(
                    mapOf(
                        "totalXp" to FieldValue.increment(30L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLectureCompleted(
        userId: String,
        batch: BatchCourse,
        lectureId: String,
        durationMinutes: Int,
        currentlyCompleted: List<String>,
        currentlyBookmarked: List<String>
    ): Result<Unit> {
        val path = "users/$userId/enrollments/${batch.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("enrollments").document(batch.id)
            val snap = docRef.get().await()
            val isAdding = !currentlyCompleted.contains(lectureId)
            val updatedList = if (isAdding) {
                (currentlyCompleted + lectureId).distinct().take(200)
            } else {
                currentlyCompleted.filterNot { it == lectureId }
            }

            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "batchId" to batch.id.take(64),
                        "batchTitle" to batch.title.take(100),
                        "platformTrack" to batch.track.wireValue,
                        "completedLectureIds" to updatedList,
                        "bookmarkedLectureIds" to currentlyBookmarked.take(200),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "completedLectureIds" to updatedList,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            if (isAdding) {
                val minutesCredit = durationMinutes.coerceIn(5, 120).toLong()
                userDoc(uid).update(
                    mapOf(
                        "totalXp" to FieldValue.increment(50L),
                        "studiedMinutesToday" to FieldValue.increment(minutesCredit),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLectureBookmarked(
        userId: String,
        batch: BatchCourse,
        lectureId: String,
        currentlyCompleted: List<String>,
        currentlyBookmarked: List<String>
    ): Result<Unit> {
        val path = "users/$userId/enrollments/${batch.id}"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDoc(uid).collection("enrollments").document(batch.id)
            val snap = docRef.get().await()
            val updatedList = if (currentlyBookmarked.contains(lectureId)) {
                currentlyBookmarked.filterNot { it == lectureId }
            } else {
                (currentlyBookmarked + lectureId).distinct().take(200)
            }

            if (!snap.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "batchId" to batch.id.take(64),
                        "batchTitle" to batch.title.take(100),
                        "platformTrack" to batch.track.wireValue,
                        "completedLectureIds" to currentlyCompleted.take(200),
                        "bookmarkedLectureIds" to updatedList,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "bookmarkedLectureIds" to updatedList,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveStudyNote(
        userId: String,
        existingNoteId: String?,
        batchId: String,
        subject: String,
        title: String,
        content: String,
        tag: NoteTag,
        resolved: Boolean
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanContent = content.trim().take(2000)
        val cleanSubject = subject.trim().ifBlank { "General" }.take(40)
        val cleanBatchId = batchId.trim().ifBlank { "general" }.take(64)
        if (cleanTitle.isEmpty() || cleanContent.isEmpty()) {
            return Result.failure(IllegalArgumentException("Title and note content cannot be empty."))
        }

        val collectionRef = userDoc(userId).collection("studyNotes")
        val docRef = if (existingNoteId.isNullOrBlank()) collectionRef.document() else collectionRef.document(existingNoteId)
        val path = docRef.path

        return try {
            val uid = requireUserId(userId)
            if (existingNoteId.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "batchId" to cleanBatchId,
                        "subject" to cleanSubject,
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "tag" to tag.wireValue,
                        "resolved" to resolved,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                userDoc(uid).update(
                    mapOf(
                        "totalXp" to FieldValue.increment(15L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "batchId" to cleanBatchId,
                        "subject" to cleanSubject,
                        "title" to cleanTitle,
                        "content" to cleanContent,
                        "tag" to tag.wireValue,
                        "resolved" to resolved,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingNoteId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleNoteResolved(userId: String, noteId: String, resolved: Boolean): Result<Unit> {
        val path = "users/$userId/studyNotes/$noteId"
        return try {
            val uid = requireUserId(userId)
            require(noteId.isNotBlank()) { "Note ID cannot be blank" }
            userDoc(uid).collection("studyNotes").document(noteId).update(
                mapOf(
                    "resolved" to resolved,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyNote(userId: String, noteId: String): Result<Unit> {
        val path = "users/$userId/studyNotes/$noteId"
        return try {
            val uid = requireUserId(userId)
            require(noteId.isNotBlank()) { "Note ID cannot be blank" }
            userDoc(uid).collection("studyNotes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitTestAttempt(
        userId: String,
        test: MockTest,
        score: Int,
        maxScore: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        durationSeconds: Int
    ): Result<Unit> {
        val docRef = userDoc(userId).collection("testAttempts").document()
        val path = docRef.path
        return try {
            val uid = requireUserId(userId)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "testId" to test.id.take(64),
                    "testTitle" to test.title.take(120),
                    "subject" to test.subject.take(40),
                    "score" to score.coerceIn(-500, 1000).toLong(),
                    "maxScore" to maxScore.coerceIn(1, 1000).toLong(),
                    "correctCount" to correctCount.coerceIn(0, 200).toLong(),
                    "wrongCount" to wrongCount.coerceIn(0, 200).toLong(),
                    "skippedCount" to skippedCount.coerceIn(0, 200).toLong(),
                    "durationSeconds" to durationSeconds.coerceIn(0, 18000).toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val minutesSpent = (durationSeconds / 60).coerceAtLeast(2).toLong()
            val xpEarned = (25 + correctCount * 10).toLong()
            userDoc(uid).update(
                mapOf(
                    "totalXp" to FieldValue.increment(xpEarned),
                    "studiedMinutesToday" to FieldValue.increment(minutesSpent),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addPlannerTask(
        userId: String,
        title: String,
        subject: String,
        targetMinutes: Int
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        val cleanSubject = subject.trim().ifBlank { "Physics" }.take(40)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Study goal title cannot be empty."))
        }
        val docRef = userDoc(userId).collection("plannerTasks").document()
        val path = docRef.path
        return try {
            val uid = requireUserId(userId)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to cleanSubject,
                    "targetMinutes" to targetMinutes.coerceIn(5, 360).toLong(),
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePlannerTask(
        userId: String,
        taskId: String,
        completed: Boolean,
        targetMinutes: Long
    ): Result<Unit> {
        val path = "users/$userId/plannerTasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank" }
            userDoc(uid).collection("plannerTasks").document(taskId).update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (completed) {
                userDoc(uid).update(
                    mapOf(
                        "totalXp" to FieldValue.increment(20L),
                        "studiedMinutesToday" to FieldValue.increment(targetMinutes.coerceIn(5L, 180L)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePlannerTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/plannerTasks/$taskId"
        return try {
            val uid = requireUserId(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank" }
            userDoc(uid).collection("plannerTasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
