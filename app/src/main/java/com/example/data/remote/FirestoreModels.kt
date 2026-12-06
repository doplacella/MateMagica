package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FirestoreUserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val darkMode: String = "SYSTEM",
    val largeText: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Long = 17L,
    val reminderMinute: Long = 30L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreStudentProfile(
    @DocumentId val id: String = "",
    val name: String = "",
    val grade: Long = 3L,
    val avatarId: String = "gufetto",
    val stars: Long = 0L,
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val lastStudyDate: String = "",
    val unlockedStickers: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreLearningAttempt(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val topicId: String = "",
    val activityType: String = "TEST",
    val title: String = "",
    val score: Long = 0L,
    val correctCount: Long = 0L,
    val totalCount: Long = 0L,
    val starsEarned: Long = 0L,
    val durationSeconds: Long = 0L,
    val recordedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FirestoreBadgeUnlock(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val badgeId: String = "",
    val unlockedAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
