package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LOCAL_OFFLINE_USER_ID
import com.example.data.MateMagicaRepository
import com.example.data.SyncState
import com.example.data.local.AttemptEntity
import com.example.data.local.BadgeEntity
import com.example.data.local.StudentEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesManager
import com.example.model.ActivityType
import com.example.model.MathCurriculum
import com.example.model.MathTopicId
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TopicMasterySummary(
    val topicId: MathTopicId,
    val title: String,
    val completedCount: Int,
    val averageScore: Int
)

data class ParentReportSummary(
    val periodLabel: String,
    val studentName: String,
    val grade: Int,
    val totalActivities: Int,
    val totalMinutes: Int,
    val averageScore: Int,
    val starsEarnedInPeriod: Int,
    val topicSummaries: List<TopicMasterySummary>,
    val strongestTopic: String,
    val focusTopic: String,
    val shareableText: String
)

data class MateMagicaUiState(
    val students: List<StudentEntity> = emptyList(),
    val activeStudent: StudentEntity? = null,
    val attempts: List<AttemptEntity> = emptyList(),
    val badges: List<BadgeEntity> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val pendingSyncCount: Int = 0,
    val isOnline: Boolean = true,
    val topicMastery: Map<MathTopicId, Int> = emptyMap(),
    val isInitialReady: Boolean = false,
    val isCloudLinked: Boolean = false,
    val googleAccountEmail: String? = null
)

class MateMagicaViewModel(
    private val repository: MateMagicaRepository,
    private val prefsManager: UserPreferencesManager,
    private val currentUserId: String,
    private val googleAccountEmail: String? = null
) : ViewModel() {

    private val isCloudAccount: Boolean = currentUserId != LOCAL_OFFLINE_USER_ID

    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _isInitialReady = MutableStateFlow(false)

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val uiState: StateFlow<MateMagicaUiState> = combine(
        repository.observeStudents(currentUserId),
        repository.observeAttempts(currentUserId),
        repository.observeBadges(currentUserId),
        repository.observePreferences(),
        _isInitialReady
    ) { students, attempts, badges, prefs, ready ->
        val activeStudent = students.firstOrNull { it.id == prefs.activeStudentId }
            ?: students.firstOrNull()
        val activeId = activeStudent?.id ?: ""
        val studentAttempts = attempts.filter { it.studentId == activeId }
        val studentBadges = badges.filter { it.studentId == activeId }

        val masteryMap = MathTopicId.entries.associateWith { topic ->
            val topicAttempts = studentAttempts.filter { it.topicId == topic.id }
            if (topicAttempts.isEmpty()) 0
            else topicAttempts.map { it.score }.average().toInt().coerceIn(0, 100)
        }

        val pendingCount = students.count { it.pendingSync } +
            attempts.count { it.pendingSync } +
            badges.count { it.pendingSync }

        MateMagicaUiState(
            students = students,
            activeStudent = activeStudent,
            attempts = studentAttempts,
            badges = studentBadges,
            preferences = prefs,
            pendingSyncCount = pendingCount,
            isOnline = repository.isNetworkAvailable(),
            topicMastery = masteryMap,
            isInitialReady = ready,
            isCloudLinked = isCloudAccount,
            googleAccountEmail = googleAccountEmail
        )
    }
        .catch { e ->
            if (e is CancellationException) throw e
            _feedbackMessage.value = e.localizedMessage ?: "Errore nel caricamento locale"
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = MateMagicaUiState(
                isCloudLinked = isCloudAccount,
                googleAccountEmail = googleAccountEmail
            )
        )

    init {
        viewModelScope.launch {
            repository.ensureOfflineSeeded()
            if (isCloudAccount) {
                repository.migrateLocalOfflineDataToCloudUser(currentUserId)
                // Perform initial sync check before deciding whether to ask for student name
                if (repository.isNetworkAvailable()) {
                    _syncState.value = SyncState.Syncing
                    repository.syncPendingToCloud(currentUserId)
                        .onSuccess { _syncState.value = SyncState.Synced(System.currentTimeMillis()) }
                        .onFailure { err ->
                            _syncState.value = SyncState.OfflineQueued(
                                repository.countPending(currentUserId),
                                err.localizedMessage ?: "In attesa di connessione"
                            )
                        }
                }
            } else {
                _syncState.value = SyncState.LocalOnly
            }
            _isInitialReady.value = true
        }
        // Listen to cloud student updates so changes from tablet/phone appear automatically
        if (isCloudAccount) {
            viewModelScope.launch {
                repository.observeCloudStudents(currentUserId)
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect {
                        // When remote changes arrive and local has no pending edits, pull safely
                        if (repository.countPending(currentUserId) == 0) {
                            repository.syncPendingToCloud(currentUserId)
                        }
                    }
            }
        }
    }

    fun triggerCloudSync() {
        if (!isCloudAccount) {
            _syncState.value = SyncState.LocalOnly
            return
        }
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing
            val result = repository.syncPendingToCloud(currentUserId)
            result.onSuccess {
                _syncState.value = SyncState.Synced(System.currentTimeMillis())
            }.onFailure { err ->
                val pending = repository.countPending(currentUserId)
                _syncState.value = SyncState.OfflineQueued(
                    pendingCount = pending,
                    message = err.localizedMessage ?: "In attesa di connessione"
                )
            }
        }
    }

    fun prepareSignOut(onReadyToSignOut: () -> Unit) {
        viewModelScope.launch {
            if (isCloudAccount) {
                repository.preserveDataLocallyOnSignOut(currentUserId)
            }
            onReadyToSignOut()
        }
    }

    fun selectStudent(studentId: String) {
        viewModelScope.launch {
            prefsManager.setActiveStudentId(studentId)
        }
    }

    fun addStudent(name: String, grade: Int, avatarId: String) {
        viewModelScope.launch {
            val result = repository.createStudent(currentUserId, name, grade, avatarId)
            result.onSuccess {
                _feedbackMessage.value = "Profilo di ${it.name} creato!"
                if (isCloudAccount) triggerCloudSync()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Impossibile creare il profilo"
            }
        }
    }

    fun updateStudent(studentId: String, name: String, grade: Int, avatarId: String) {
        viewModelScope.launch {
            val result = repository.updateStudent(currentUserId, studentId, name, grade, avatarId)
            result.onSuccess {
                _feedbackMessage.value = "Profilo di ${it.name} aggiornato!"
                if (isCloudAccount) triggerCloudSync()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Impossibile aggiornare il profilo"
            }
        }
    }

    fun deleteStudent(studentId: String, studentName: String) {
        viewModelScope.launch {
            val result = repository.deleteStudent(currentUserId, studentId)
            result.onSuccess {
                _feedbackMessage.value = "Profilo di $studentName eliminato"
                if (isCloudAccount) triggerCloudSync()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Impossibile eliminare il profilo"
            }
        }
    }

    fun recordActivity(
        topicId: MathTopicId,
        activityType: ActivityType,
        title: String,
        correctCount: Int,
        totalCount: Int,
        durationSeconds: Int,
        onCompleted: (List<String>) -> Unit = {}
    ) {
        val active = uiState.value.activeStudent ?: return
        viewModelScope.launch {
            val result = repository.recordActivityResult(
                userId = currentUserId,
                studentId = active.id,
                topicId = topicId,
                activityType = activityType,
                title = title,
                correctCount = correctCount,
                totalCount = totalCount,
                durationSeconds = durationSeconds
            )
            result.onSuccess { unlockedBadges ->
                onCompleted(unlockedBadges)
                if (isCloudAccount) triggerCloudSync()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Salvataggio non riuscito"
            }
        }
    }

    fun buySticker(stickerId: String, costStars: Int) {
        val active = uiState.value.activeStudent ?: return
        viewModelScope.launch {
            val result = repository.unlockSticker(currentUserId, active.id, stickerId, costStars)
            result.onSuccess {
                _feedbackMessage.value = "Adesivo sbloccato nella collezione!"
                if (isCloudAccount) triggerCloudSync()
            }.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Stelle insufficienti"
            }
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            prefsManager.setThemePreference(theme)
            if (isCloudAccount) triggerCloudSync()
        }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch {
            prefsManager.setLargeText(enabled)
            if (isCloudAccount) triggerCloudSync()
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun buildParentReport(daysWindow: Int): ParentReportSummary {
        val state = uiState.value
        val student = state.activeStudent
        val studentName = student?.name ?: "Studente"
        val grade = student?.grade ?: 3
        val cutoffMillis = System.currentTimeMillis() - (daysWindow * 24L * 60L * 60L * 1000L)
        val filtered = state.attempts.filter { it.recordedAtMillis >= cutoffMillis }

        val periodLabel = if (daysWindow <= 7) "Report Settimanale (Ultimi 7 giorni)" else "Report Mensile (Ultimi 30 giorni)"
        val totalActivities = filtered.size
        val totalMinutes = (filtered.sumOf { it.durationSeconds } / 60).coerceAtLeast(if (totalActivities > 0) 1 else 0)
        val avgScore = if (filtered.isEmpty()) 0 else filtered.map { it.score }.average().toInt()
        val starsPeriod = filtered.sumOf { it.starsEarned }

        val topicSummaries = MathCurriculum.topics.map { topic ->
            val list = filtered.filter { it.topicId == topic.topicId.id }
            TopicMasterySummary(
                topicId = topic.topicId,
                title = topic.title,
                completedCount = list.size,
                averageScore = if (list.isEmpty()) 0 else list.map { it.score }.average().toInt()
            )
        }

        val practiced = topicSummaries.filter { it.completedCount > 0 }
        val strongest = practiced.maxByOrNull { it.averageScore }?.title ?: "Nessuna attività ancora completata"
        val weakest = topicSummaries.minByOrNull { it.averageScore }?.title ?: "Tutte le materie equilibrate"

        val reportText = buildString {
            appendLine("📊 MateMagica - $periodLabel")
            appendLine("Studente: $studentName (${grade}ª Primaria)")
            appendLine("Livello attuale: ${MathCurriculum.levelForXp(student?.xp ?: 0).second}")
            appendLine("Attività completate: $totalActivities | Tempo di studio: $totalMinutes min")
            appendLine("Media accuratezza: $avgScore% | Stelle guadagnate: $starsPeriod ⭐")
            appendLine("")
            appendLine("Dettaglio per argomento:")
            topicSummaries.forEach { summary ->
                appendLine("• ${summary.title}: ${summary.completedCount} attività (${summary.averageScore}%)")
            }
            appendLine("")
            appendLine("🌟 Punto di forza: $strongest")
            appendLine("🎯 Da allenare: $weakest")
        }

        return ParentReportSummary(
            periodLabel = periodLabel,
            studentName = studentName,
            grade = grade,
            totalActivities = totalActivities,
            totalMinutes = totalMinutes,
            averageScore = avgScore,
            starsEarnedInPeriod = starsPeriod,
            topicSummaries = topicSummaries,
            strongestTopic = strongest,
            focusTopic = weakest,
            shareableText = reportText
        )
    }
}
