package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.R
import com.example.data.local.AttemptEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.CachedTopicEntity
import com.example.data.local.MateMagicaDao
import com.example.data.local.MateMagicaDatabase
import com.example.data.local.StudentEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesManager
import com.example.data.remote.FirestoreBadgeUnlock
import com.example.data.remote.FirestoreLearningAttempt
import com.example.data.remote.FirestoreStudentProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.model.ActivityType
import com.example.model.MathCurriculum
import com.example.model.MathTopicId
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
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface SyncState {
    data object Idle : SyncState
    data object LocalOnly : SyncState
    data object Syncing : SyncState
    data class Synced(val timestampMillis: Long) : SyncState
    data class OfflineQueued(val pendingCount: Int, val message: String) : SyncState
}

const val LOCAL_OFFLINE_USER_ID = "local_offline_user"

class MateMagicaRepository(
    private val appContext: Context,
    private val dao: MateMagicaDao,
    private val db: FirebaseFirestore,
    private val prefsManager: UserPreferencesManager,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        appContext = context.applicationContext,
        dao = MateMagicaDatabase.getInstance(context.applicationContext).dao(),
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        prefsManager = UserPreferencesManager(context.applicationContext)
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("È necessario accedere con Google prima di sincronizzare.")

    fun isNetworkAvailable(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeTopics(): Flow<List<CachedTopicEntity>> = dao.observeTopics()

    fun observeStudents(userId: String): Flow<List<StudentEntity>> = dao.observeStudents(userId)

    fun observeAttempts(userId: String): Flow<List<AttemptEntity>> = dao.observeAttempts(userId)

    fun observeBadges(userId: String): Flow<List<BadgeEntity>> = dao.observeBadges(userId)

    fun observePreferences(): Flow<AppPreferences> = prefsManager.preferencesFlow

    private fun isCloudReadyForUser(userId: String): Boolean =
        userId != LOCAL_OFFLINE_USER_ID && auth.currentUser?.uid == userId

    // Real-time Firestore listener for students (used to merge cloud updates across devices)
    fun observeCloudStudents(userId: String): Flow<List<FirestoreStudentProfile>> {
        if (!isCloudReadyForUser(userId)) return emptyFlow()
        return flow {
            val uid = requireUserId()
            check(uid == userId) { "Account mismatch" }
            val path = "users/$uid/students"
            db.collection("users").document(uid).collection("students")
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    FirestoreStudentProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val ex = firestoreError ?: (error as? Exception)
                if (ex != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(ex, OperationType.LIST, path)
                }
                throw error
            }
            .collect { emit(it) }
        }
    }

    suspend fun migrateLocalOfflineDataToCloudUser(cloudUserId: String) {
        if (cloudUserId.isBlank() || cloudUserId == LOCAL_OFFLINE_USER_ID) return
        dao.migrateUserData(
            fromUserId = LOCAL_OFFLINE_USER_ID,
            toUserId = cloudUserId,
            pendingSync = true
        )
    }

    suspend fun preserveDataLocallyOnSignOut(cloudUserId: String) {
        if (cloudUserId.isBlank() || cloudUserId == LOCAL_OFFLINE_USER_ID) return
        dao.migrateUserData(
            fromUserId = cloudUserId,
            toUserId = LOCAL_OFFLINE_USER_ID,
            pendingSync = false
        )
    }

    suspend fun ensureOfflineSeeded() {
        val now = System.currentTimeMillis()
        // Seed offline curriculum metadata into Room
        val cachedTopics = MathCurriculum.topics.map { topic ->
            CachedTopicEntity(
                topicId = topic.topicId.id,
                title = topic.title,
                subtitle = topic.subtitle,
                gradeRange = topic.gradeRange,
                gufettoTip = topic.gufettoTip,
                cachedAtMillis = now
            )
        }
        dao.insertTopics(cachedTopics)
    }

    suspend fun createStudent(
        userId: String,
        name: String,
        grade: Int,
        avatarId: String
    ): Result<StudentEntity> {
        val cleanName = name.trim().take(40)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Inserisci il nome dello studente"))
        }
        val safeGrade = grade.coerceIn(1, 5)
        val now = System.currentTimeMillis()
        val id = "stud_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val entity = StudentEntity(
            id = id,
            userId = userId,
            name = cleanName,
            grade = safeGrade,
            avatarId = avatarId.ifBlank { "avatar_leo" }.take(40),
            stars = 10,
            xp = 0,
            streakDays = 1,
            lastStudyDate = todayString(),
            unlockedStickersCsv = "",
            createdAtMillis = now,
            updatedAtMillis = now,
            pendingSync = true
        )
        dao.upsertStudent(entity)
        prefsManager.setActiveStudentId(id)
        if (isCloudReadyForUser(userId)) {
            syncPendingToCloud(userId)
        }
        return Result.success(entity)
    }

    suspend fun updateStudent(
        userId: String,
        studentId: String,
        name: String,
        grade: Int,
        avatarId: String
    ): Result<StudentEntity> {
        val cleanName = name.trim().take(40)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Inserisci il nome dello studente"))
        }
        val existing = dao.getStudentById(studentId)
            ?: return Result.failure(IllegalStateException("Studente non trovato"))
        val updated = existing.copy(
            name = cleanName,
            grade = grade.coerceIn(1, 5),
            avatarId = avatarId.ifBlank { existing.avatarId }.take(40),
            updatedAtMillis = System.currentTimeMillis(),
            pendingSync = true
        )
        dao.upsertStudent(updated)
        if (isCloudReadyForUser(userId)) {
            syncPendingToCloud(userId)
        }
        return Result.success(updated)
    }

    suspend fun deleteStudent(userId: String, studentId: String): Result<Unit> {
        dao.deleteAttemptsForStudent(userId, studentId)
        dao.deleteBadgesForStudent(userId, studentId)
        dao.deleteStudentById(studentId)

        val remaining = dao.getStudentsOnce(userId)
        val currentPrefs = prefsManager.preferencesFlow.first()
        if (currentPrefs.activeStudentId == studentId) {
            prefsManager.setActiveStudentId(remaining.firstOrNull()?.id ?: "")
        }
        if (isCloudReadyForUser(userId)) {
            prefsManager.addPendingDeletedStudentId(studentId)
            syncPendingToCloud(userId)
        }
        return Result.success(Unit)
    }

    suspend fun recordActivityResult(
        userId: String,
        studentId: String,
        topicId: MathTopicId,
        activityType: ActivityType,
        title: String,
        correctCount: Int,
        totalCount: Int,
        durationSeconds: Int
    ): Result<List<String>> {
        val student = dao.getStudentById(studentId)
            ?: return Result.failure(IllegalStateException("Profilo studente non trovato"))

        val safeTotal = totalCount.coerceIn(0, 100)
        val safeCorrect = correctCount.coerceIn(0, safeTotal.coerceAtLeast(1))
        val score = if (safeTotal > 0) ((safeCorrect * 100) / safeTotal).coerceIn(0, 100) else 100
        val starsEarned = when (activityType) {
            ActivityType.LESSON -> 5
            ActivityType.GAME -> (safeCorrect * 2).coerceIn(2, 25)
            ActivityType.TEST -> ((score / 10) + if (score >= 80) 5 else 2).coerceIn(2, 20)
        }
        val xpEarned = when (activityType) {
            ActivityType.LESSON -> 20
            ActivityType.GAME -> (safeCorrect * 10).coerceIn(10, 100)
            ActivityType.TEST -> (score / 2 + 15).coerceIn(15, 80)
        }

        val now = System.currentTimeMillis()
        val attemptId = "att_${UUID.randomUUID().toString().replace("-", "").take(14)}"
        val attempt = AttemptEntity(
            id = attemptId,
            userId = userId,
            studentId = studentId,
            topicId = topicId.id,
            activityType = activityType.name,
            title = title.take(100),
            score = score,
            correctCount = safeCorrect,
            totalCount = safeTotal,
            starsEarned = starsEarned,
            durationSeconds = durationSeconds.coerceIn(1, 7200),
            recordedAtMillis = now,
            pendingSync = true
        )
        dao.upsertAttempt(attempt)

        val today = todayString()
        val newStreak = when {
            student.lastStudyDate == today -> student.streakDays.coerceAtLeast(1)
            else -> student.streakDays + 1
        }
        val updatedStudent = student.copy(
            stars = (student.stars + starsEarned).coerceAtMost(1_000_000),
            xp = (student.xp + xpEarned).coerceAtMost(10_000_000),
            streakDays = newStreak,
            lastStudyDate = today,
            updatedAtMillis = now,
            pendingSync = true
        )
        dao.upsertStudent(updatedStudent)

        // Check and unlock earned badges locally
        val existingBadges = dao.getBadgesForStudent(userId, studentId).map { it.badgeId }.toSet()
        val newlyUnlocked = mutableListOf<String>()

        suspend fun award(badgeId: String) {
            if (badgeId !in existingBadges && badgeId !in newlyUnlocked) {
                newlyUnlocked += badgeId
                dao.upsertBadge(
                    BadgeEntity(
                        docId = "${studentId}_$badgeId",
                        userId = userId,
                        studentId = studentId,
                        badgeId = badgeId,
                        unlockedAtMillis = now,
                        pendingSync = true
                    )
                )
            }
        }

        award("first_step")
        if (activityType == ActivityType.TEST && score >= 80) award("quiz_ace")
        if (topicId == MathTopicId.MULTIPLICATION && score >= 60) award("table_master")
        if (topicId == MathTopicId.FRACTIONS) award("pizza_chef")
        if (topicId == MathTopicId.GEOMETRY) award("geo_architect")
        if (newStreak >= 2 || existingBadges.size >= 2) award("streak_3")

        if (isCloudReadyForUser(userId)) {
            syncPendingToCloud(userId)
        }
        return Result.success(newlyUnlocked)
    }

    suspend fun unlockSticker(userId: String, studentId: String, stickerId: String, costStars: Int): Result<Unit> {
        val student = dao.getStudentById(studentId)
            ?: return Result.failure(IllegalStateException("Studente non trovato"))
        val currentSet = student.unlockedStickersCsv
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toMutableSet()

        if (stickerId in currentSet) {
            return Result.success(Unit)
        }
        if (student.stars < costStars) {
            return Result.failure(IllegalStateException("Servono ancora ${costStars - student.stars} stelle!"))
        }

        currentSet.add(stickerId)
        val updated = student.copy(
            stars = student.stars - costStars,
            unlockedStickersCsv = currentSet.take(30).joinToString(","),
            updatedAtMillis = System.currentTimeMillis(),
            pendingSync = true
        )
        dao.upsertStudent(updated)
        if (isCloudReadyForUser(userId)) {
            syncPendingToCloud(userId)
        }
        return Result.success(Unit)
    }

    suspend fun syncPendingToCloud(userId: String): Result<Int> {
        if (!isCloudReadyForUser(userId)) {
            return Result.failure(IllegalStateException("Accedi con Google per attivare il backup sul cloud"))
        }
        if (!isNetworkAvailable()) {
            val pendingCount = countPending(userId)
            return Result.failure(IllegalStateException("Offline: $pendingCount elementi in coda"))
        }
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Account mismatch" }

            // 1. Ensure user account document exists/is updated
            val prefs = prefsManager.preferencesFlow.first()
            val userDocRef = db.collection("users").document(uid)
            val userSnap = userDocRef.get().await()
            val displayName = (auth.currentUser?.displayName ?: "Famiglia MateMagica").take(80).ifBlank { "Famiglia MateMagica" }
            if (!userSnap.exists()) {
                userDocRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to displayName,
                        "darkMode" to prefs.themePreference.name,
                        "largeText" to prefs.largeText,
                        "reminderEnabled" to prefs.reminderEnabled,
                        "reminderHour" to prefs.reminderHour,
                        "reminderMinute" to prefs.reminderMinute,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                userDocRef.update(
                    mapOf(
                        "displayName" to displayName,
                        "darkMode" to prefs.themePreference.name,
                        "largeText" to prefs.largeText,
                        "reminderEnabled" to prefs.reminderEnabled,
                        "reminderHour" to prefs.reminderHour,
                        "reminderMinute" to prefs.reminderMinute,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            var syncedCount = 0

            // 2. Push pending students
            val pendingStudents = dao.getPendingStudents(uid)
            for (student in pendingStudents) {
                val docRef = db.collection("users").document(uid).collection("students").document(student.id)
                val existing = docRef.get().await()
                val stickers = student.unlockedStickersCsv
                    .split(",")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .take(30)
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "name" to student.name,
                            "grade" to student.grade,
                            "avatarId" to student.avatarId,
                            "stars" to student.stars,
                            "xp" to student.xp,
                            "streakDays" to student.streakDays,
                            "lastStudyDate" to student.lastStudyDate,
                            "unlockedStickers" to stickers,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "name" to student.name,
                            "grade" to student.grade,
                            "avatarId" to student.avatarId,
                            "stars" to student.stars,
                            "xp" to student.xp,
                            "streakDays" to student.streakDays,
                            "lastStudyDate" to student.lastStudyDate,
                            "unlockedStickers" to stickers,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                dao.upsertStudent(student.copy(pendingSync = false))
                syncedCount++
            }

            // 3. Push pending attempts
            val pendingAttempts = dao.getPendingAttempts(uid)
            for (attempt in pendingAttempts) {
                val docRef = db.collection("users").document(uid).collection("attempts").document(attempt.id)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "studentId" to attempt.studentId,
                            "topicId" to attempt.topicId,
                            "activityType" to attempt.activityType,
                            "title" to attempt.title,
                            "score" to attempt.score,
                            "correctCount" to attempt.correctCount,
                            "totalCount" to attempt.totalCount,
                            "starsEarned" to attempt.starsEarned,
                            "durationSeconds" to attempt.durationSeconds,
                            "recordedAtMillis" to attempt.recordedAtMillis,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                dao.upsertAttempt(attempt.copy(pendingSync = false))
                syncedCount++
            }

            // 4. Push pending badges (immutable once created)
            val pendingBadges = dao.getPendingBadges(uid)
            for (badge in pendingBadges) {
                val docRef = db.collection("users").document(uid).collection("badges").document(badge.docId)
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "studentId" to badge.studentId,
                            "badgeId" to badge.badgeId,
                            "unlockedAtMillis" to badge.unlockedAtMillis,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                dao.upsertBadge(badge.copy(pendingSync = false))
                syncedCount++
            }

            // 4b. Delete any students queued for deletion in cloud
            for (deletedId in prefs.pendingDeletedStudentIds) {
                deleteStudentFromCloud(uid, deletedId)
                prefsManager.removePendingDeletedStudentId(deletedId)
                syncedCount++
            }

            // 5. Pull cloud backup updates into local Room if missing or newer
            pullCloudBackupIntoRoom(uid)

            prefsManager.setLastCloudSyncMillis(System.currentTimeMillis())
            Result.success(syncedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$userId")
            Result.failure(e)
        }
    }

    private suspend fun deleteStudentFromCloud(uid: String, studentId: String) {
        val userDoc = db.collection("users").document(uid)
        val attemptsSnap = userDoc.collection("attempts").whereEqualTo("studentId", studentId).get().await()
        for (doc in attemptsSnap.documents) {
            doc.reference.delete().await()
        }
        val badgesSnap = userDoc.collection("badges").whereEqualTo("studentId", studentId).get().await()
        for (doc in badgesSnap.documents) {
            doc.reference.delete().await()
        }
        userDoc.collection("students").document(studentId).delete().await()
    }

    private suspend fun pullCloudBackupIntoRoom(uid: String) {
        val deletedIds = prefsManager.preferencesFlow.first().pendingDeletedStudentIds
        val cloudStudents = db.collection("users").document(uid).collection("students")
            .get().await()
            .toObjects(FirestoreStudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

        val localStudentsMap = dao.getStudentsOnce(uid).associateBy { it.id }
        val mergedStudents = cloudStudents.mapNotNull { remote ->
            if (remote.id.isBlank() || remote.id in deletedIds) return@mapNotNull null
            val local = localStudentsMap[remote.id]
            val remoteUpdated = remote.updatedAt?.toDate()?.time ?: 0L
            if (local == null || (!local.pendingSync && remoteUpdated > local.updatedAtMillis)) {
                StudentEntity(
                    id = remote.id,
                    userId = uid,
                    name = remote.name,
                    grade = remote.grade.toInt().coerceIn(1, 5),
                    avatarId = remote.avatarId,
                    stars = remote.stars.toInt().coerceAtLeast(0),
                    xp = remote.xp.toInt().coerceAtLeast(0),
                    streakDays = remote.streakDays.toInt().coerceAtLeast(0),
                    lastStudyDate = remote.lastStudyDate,
                    unlockedStickersCsv = remote.unlockedStickers.joinToString(","),
                    createdAtMillis = remote.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                    updatedAtMillis = remoteUpdated,
                    pendingSync = false
                )
            } else null
        }
        if (mergedStudents.isNotEmpty()) {
            dao.upsertStudents(mergedStudents)
        }

        val cloudAttempts = db.collection("users").document(uid).collection("attempts")
            .get().await()
            .toObjects(FirestoreLearningAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val mergedAttempts = cloudAttempts.mapNotNull { remote ->
            if (remote.id.isBlank()) return@mapNotNull null
            AttemptEntity(
                id = remote.id,
                userId = uid,
                studentId = remote.studentId,
                topicId = remote.topicId,
                activityType = remote.activityType,
                title = remote.title,
                score = remote.score.toInt(),
                correctCount = remote.correctCount.toInt(),
                totalCount = remote.totalCount.toInt(),
                starsEarned = remote.starsEarned.toInt(),
                durationSeconds = remote.durationSeconds.toInt(),
                recordedAtMillis = remote.recordedAtMillis,
                pendingSync = false
            )
        }
        if (mergedAttempts.isNotEmpty()) {
            dao.upsertAttempts(mergedAttempts)
        }

        val cloudBadges = db.collection("users").document(uid).collection("badges")
            .get().await()
            .toObjects(FirestoreBadgeUnlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val mergedBadges = cloudBadges.mapNotNull { remote ->
            if (remote.id.isBlank()) return@mapNotNull null
            BadgeEntity(
                docId = remote.id,
                userId = uid,
                studentId = remote.studentId,
                badgeId = remote.badgeId,
                unlockedAtMillis = remote.unlockedAtMillis,
                pendingSync = false
            )
        }
        if (mergedBadges.isNotEmpty()) {
            dao.upsertBadges(mergedBadges)
        }
    }

    suspend fun countPending(userId: String): Int {
        return dao.getPendingStudents(userId).size +
            dao.getPendingAttempts(userId).size +
            dao.getPendingBadges(userId).size
    }

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
