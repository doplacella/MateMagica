package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_topics")
data class CachedTopicEntity(
    @PrimaryKey val topicId: String,
    val title: String,
    val subtitle: String,
    val gradeRange: String,
    val gufettoTip: String,
    val cachedAtMillis: Long
)

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val grade: Int,
    val avatarId: String,
    val stars: Int,
    val xp: Int,
    val streakDays: Int,
    val lastStudyDate: String,
    val unlockedStickersCsv: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long,
    val pendingSync: Boolean
)

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val studentId: String,
    val topicId: String,
    val activityType: String,
    val title: String,
    val score: Int,
    val correctCount: Int,
    val totalCount: Int,
    val starsEarned: Int,
    val durationSeconds: Int,
    val recordedAtMillis: Long,
    val pendingSync: Boolean
)

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val docId: String,
    val userId: String,
    val studentId: String,
    val badgeId: String,
    val unlockedAtMillis: Long,
    val pendingSync: Boolean
)

@Dao
interface MateMagicaDao {
    @Query("SELECT * FROM cached_topics")
    fun observeTopics(): Flow<List<CachedTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<CachedTopicEntity>)

    @Query("SELECT * FROM students WHERE userId = :userId ORDER BY createdAtMillis ASC")
    fun observeStudents(userId: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE userId = :userId ORDER BY createdAtMillis ASC")
    suspend fun getStudentsOnce(userId: String): List<StudentEntity>

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: String): StudentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentEntity>)

    @Query("SELECT * FROM attempts WHERE userId = :userId ORDER BY recordedAtMillis DESC")
    fun observeAttempts(userId: String): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE userId = :userId AND pendingSync = 1")
    suspend fun getPendingAttempts(userId: String): List<AttemptEntity>

    @Query("SELECT * FROM students WHERE userId = :userId AND pendingSync = 1")
    suspend fun getPendingStudents(userId: String): List<StudentEntity>

    @Query("SELECT * FROM badges WHERE userId = :userId AND pendingSync = 1")
    suspend fun getPendingBadges(userId: String): List<BadgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttempt(attempt: AttemptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttempts(attempts: List<AttemptEntity>)

    @Query("SELECT * FROM badges WHERE userId = :userId ORDER BY unlockedAtMillis DESC")
    fun observeBadges(userId: String): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges WHERE userId = :userId AND studentId = :studentId")
    suspend fun getBadgesForStudent(userId: String, studentId: String): List<BadgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadge(badge: BadgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBadges(badges: List<BadgeEntity>)

    @Query("SELECT * FROM attempts WHERE userId = :userId AND studentId = :studentId")
    suspend fun getAttemptsForStudentOnce(userId: String, studentId: String): List<AttemptEntity>

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudentById(studentId: String)

    @Query("DELETE FROM attempts WHERE userId = :userId AND studentId = :studentId")
    suspend fun deleteAttemptsForStudent(userId: String, studentId: String)

    @Query("DELETE FROM badges WHERE userId = :userId AND studentId = :studentId")
    suspend fun deleteBadgesForStudent(userId: String, studentId: String)

    @Query("UPDATE students SET userId = :toUserId, pendingSync = :pendingSync WHERE userId = :fromUserId")
    suspend fun reassignStudentsUserId(fromUserId: String, toUserId: String, pendingSync: Boolean)

    @Query("UPDATE attempts SET userId = :toUserId, pendingSync = :pendingSync WHERE userId = :fromUserId")
    suspend fun reassignAttemptsUserId(fromUserId: String, toUserId: String, pendingSync: Boolean)

    @Query("UPDATE badges SET userId = :toUserId, pendingSync = :pendingSync WHERE userId = :fromUserId")
    suspend fun reassignBadgesUserId(fromUserId: String, toUserId: String, pendingSync: Boolean)

    @Transaction
    suspend fun migrateUserData(fromUserId: String, toUserId: String, pendingSync: Boolean) {
        if (fromUserId == toUserId) return
        reassignStudentsUserId(fromUserId, toUserId, pendingSync)
        reassignAttemptsUserId(fromUserId, toUserId, pendingSync)
        reassignBadgesUserId(fromUserId, toUserId, pendingSync)
    }
}

@Database(
    entities = [
        CachedTopicEntity::class,
        StudentEntity::class,
        AttemptEntity::class,
        BadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MateMagicaDatabase : RoomDatabase() {
    abstract fun dao(): MateMagicaDao

    companion object {
        @Volatile
        private var INSTANCE: MateMagicaDatabase? = null

        fun getInstance(context: Context): MateMagicaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MateMagicaDatabase::class.java,
                    "matemagica_offline.db"
                ).build().also { INSTANCE = it }
            }
    }
}
