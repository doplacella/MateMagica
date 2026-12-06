package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.SyncState
import com.example.data.local.StudentEntity
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ThemePreference
import com.example.ui.viewmodel.MateMagicaUiState
import com.example.ui.viewmodel.ParentReportSummary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ParentReportScreen(
    uiState: MateMagicaUiState,
    syncState: SyncState,
    buildReport: (daysWindow: Int) -> ParentReportSummary,
    onSelectStudent: (String) -> Unit,
    onAddStudent: (name: String, grade: Int) -> Unit,
    onUpdateStudent: (studentId: String, name: String, grade: Int) -> Unit,
    onDeleteStudent: (studentId: String, studentName: String) -> Unit,
    onSyncNow: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onReminderToggle: (enabled: Boolean, hour: Int, minute: Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var reportDays by remember { mutableIntStateOf(7) }
    val report = remember(reportDays, uiState.attempts, uiState.activeStudent) {
        buildReport(reportDays)
    }

    var showAddStudentDialog by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var deletingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    if (showAddStudentDialog) {
        StudentFormDialog(
            title = "Aggiungi Studente",
            initialName = "",
            initialGrade = 3,
            onDismiss = { showAddStudentDialog = false },
            onConfirm = { name, grade ->
                onAddStudent(name, grade)
                showAddStudentDialog = false
            }
        )
    }

    editingStudent?.let { student ->
        StudentFormDialog(
            title = "Modifica Studente",
            initialName = student.name,
            initialGrade = student.grade,
            onDismiss = { editingStudent = null },
            onConfirm = { name, grade ->
                onUpdateStudent(student.id, name, grade)
                editingStudent = null
            }
        )
    }

    deletingStudent?.let { student ->
        AlertDialog(
            onDismissRequest = { deletingStudent = null },
            title = { Text("Elimina Profilo Studente") },
            text = {
                Text(
                    "Vuoi davvero eliminare il profilo di ${student.name}? Tutti i suoi test, stelle e trofei verranno rimossi."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStudent(student.id, student.name)
                        deletingStudent = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_student_button")
                ) {
                    Text("Elimina")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingStudent = null }) {
                    Text("Annulla")
                }
            }
        )
    }

    val prefs = uiState.preferences

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onReminderToggle(true, prefs.reminderHour, prefs.reminderMinute)
        } else {
            onReminderToggle(false, prefs.reminderHour, prefs.reminderMinute)
        }
    }

    fun enableReminderWithPermission(hour: Int, minute: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                onReminderToggle(true, hour, minute)
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onReminderToggle(true, hour, minute)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Area Genitori & Impostazioni", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Gestione studenti, report periodici, notifiche, accessibilità e backup cloud",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 0. Gestione Studenti (Aggiunta, Modifica, Eliminazione)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gestione Studenti", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Aggiungi, modifica o elimina i profili dei bambini",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = { showAddStudentDialog = true },
                            modifier = Modifier.testTag("parent_add_student_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Aggiungi")
                        }
                    }

                    uiState.students.forEachIndexed { idx, student ->
                        if (idx > 0) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                        }
                        val isActive = student.id == uiState.activeStudent?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStudent(student.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    if (isActive) {
                                        Surface(
                                            color = EmeraldSuccess.copy(alpha = 0.16f),
                                            shape = MaterialTheme.shapes.small
                                        ) {
                                            Text(
                                                text = "Attivo",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldSuccess,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${student.grade}ª Elementare • ${student.stars} ⭐ • ${student.xp} XP",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = { editingStudent = student },
                                    modifier = Modifier.testTag("edit_student_${student.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Modifica ${student.name}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { deletingStudent = student },
                                    modifier = Modifier.testTag("delete_student_${student.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Elimina ${student.name}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1. Periodic Parent Report Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Report Periodico Genitori", style = MaterialTheme.typography.titleLarge)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = reportDays == 7,
                            onClick = { reportDays = 7 },
                            label = { Text("Ultimi 7 giorni") }
                        )
                        FilterChip(
                            selected = reportDays == 30,
                            onClick = { reportDays = 30 },
                            label = { Text("Ultimi 30 giorni") }
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "${report.studentName} (${report.grade}ª Elementare) — ${report.periodLabel}",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                "Attività: ${report.totalActivities} • Tempo: ${report.totalMinutes} min • Media: ${report.averageScore}% • Stelle: ${report.starsEarnedInPeriod} ⭐",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "🌟 Punto di forza: ${report.strongestTopic}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                "🎯 Consiglio di ripasso: ${report.focusTopic}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Report MateMagica - ${report.studentName}")
                                putExtra(Intent.EXTRA_TEXT, report.shareableText)
                            }
                            context.startActivity(
                                Intent.createChooser(sendIntent, "Condividi Report Genitori")
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("share_parent_report_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Esporta e Condividi Report")
                    }
                }
            }
        }

        // 2. Daily Study Push Reminders
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Notifiche Giornaliere", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Ricorda la sessione quotidiana alle ${String.format("%02d:%02d", prefs.reminderHour, prefs.reminderMinute)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked) {
                                    enableReminderWithPermission(prefs.reminderHour, prefs.reminderMinute)
                                } else {
                                    onReminderToggle(false, prefs.reminderHour, prefs.reminderMinute)
                                }
                            },
                            modifier = Modifier.testTag("reminder_switch")
                        )
                    }

                    Text("Orario preferito:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(16 to 30, 17 to 30, 18 to 30).forEach { (h, m) ->
                            FilterChip(
                                selected = prefs.reminderHour == h && prefs.reminderMinute == m,
                                onClick = {
                                    if (prefs.reminderEnabled) {
                                        enableReminderWithPermission(h, m)
                                    } else {
                                        onReminderToggle(false, h, m)
                                    }
                                },
                                label = { Text(String.format("%02d:%02d", h, m)) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendTestNotification()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("test_notification_button")
                    ) {
                        Text("Invia Notifica di Prova Ora")
                    }
                }
            }
        }

        // 3. Dark Mode & Accessibility
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Aspetto e Modalità Scura", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "La modalità scura riposa la vista durante lo studio serale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            ThemePreference.LIGHT to "Chiara",
                            ThemePreference.DARK to "Scura",
                            ThemePreference.SYSTEM to "Sistema"
                        ).forEach { (pref, label) ->
                            FilterChip(
                                selected = prefs.themePreference == pref,
                                onClick = { onThemeChange(pref) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_chip_${pref.name}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column {
                                Text("Testo Grande (Accessibilità)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Aumenta la dimensione di testi e numeri",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = prefs.largeText,
                            onCheckedChange = onLargeTextChange,
                            modifier = Modifier.testTag("large_text_switch")
                        )
                    }
                }
            }
        }

        // 4. Cloud Backup & Fast API Sync
        item {
            val lastSyncText = remember(prefs.lastCloudSyncMillis) {
                if (prefs.lastCloudSyncMillis <= 0L) "Mai sincronizzato"
                else SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY).format(Date(prefs.lastCloudSyncMillis))
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Backup Cloud e Sincronizzazione", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Ultimo backup: $lastSyncText • Elementi in coda offline: ${uiState.pendingSyncCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onSyncNow,
                        enabled = syncState !is SyncState.Syncing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("parent_sync_now_button")
                    ) {
                        Text(if (syncState is SyncState.Syncing) "Sincronizzazione in corso..." else "Sincronizza Backup Sul Cloud")
                    }

                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Esci dall'account Google")
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentFormDialog(
    title: String,
    initialName: String,
    initialGrade: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var grade by remember(initialGrade) { mutableIntStateOf(initialGrade.coerceIn(1, 5)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome dello studente") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parent_student_name_input")
                )
                Text("Classe (Scuola Elementare):", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { g ->
                        FilterChip(
                            selected = grade == g,
                            onClick = { grade = g },
                            label = { Text("${g}ª") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onConfirm(trimmed, grade)
                },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.testTag("parent_confirm_student_button")
            ) {
                Text("Salva")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annulla") }
        }
    )
}
