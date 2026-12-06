package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleSignInButton
import com.example.data.SyncState
import com.example.data.local.StudentEntity
import com.example.parental.FamilyLinkHelper
import com.example.ui.components.AvatarPickerGrid
import com.example.ui.components.KeycapButton
import com.example.ui.components.KeycapOutlinedButton
import com.example.ui.components.KidAvatarView
import com.example.ui.components.StudentAvatarCatalog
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
    onAddStudent: (name: String, grade: Int, avatarId: String) -> Unit,
    onUpdateStudent: (studentId: String, name: String, grade: Int, avatarId: String) -> Unit,
    onDeleteStudent: (studentId: String, studentName: String) -> Unit,
    onSyncNow: () -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onGoogleBackupLinked: () -> Unit,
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
    var cloudAuthError by remember { mutableStateOf<String?>(null) }

    // Collapsible states for every settings menu section
    var studentsExpanded by remember { mutableStateOf(true) }
    var reportExpanded by remember { mutableStateOf(false) }
    var appearanceExpanded by remember { mutableStateOf(false) }
    var familyLinkExpanded by remember { mutableStateOf(false) }
    var backupExpanded by remember { mutableStateOf(false) }

    if (showAddStudentDialog) {
        StudentFormDialog(
            title = "Aggiungi Studente",
            initialName = "",
            initialGrade = 3,
            initialAvatarId = StudentAvatarCatalog.defaultId,
            onDismiss = { showAddStudentDialog = false },
            onConfirm = { name, grade, avatarId ->
                onAddStudent(name, grade, avatarId)
                showAddStudentDialog = false
            }
        )
    }

    editingStudent?.let { student ->
        StudentFormDialog(
            title = "Modifica Studente",
            initialName = student.name,
            initialGrade = student.grade,
            initialAvatarId = student.avatarId,
            onDismiss = { editingStudent = null },
            onConfirm = { name, grade, avatarId ->
                onUpdateStudent(student.id, name, grade, avatarId)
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
                KeycapButton(
                    onClick = {
                        onDeleteStudent(student.id, student.name)
                        deletingStudent = null
                    },
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                    ledgeHeight = 4.dp,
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Impostazioni", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Gestione studenti, report, aspetto, Family Link e backup cloud",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 1. Gestione Studenti (Aggiunta, Modifica, Avatar, Eliminazione)
        item {
            CollapsibleSettingsCard(
                title = "Gestione Studenti",
                subtitle = "${uiState.students.size} profili • Avatar, nome e classe",
                icon = Icons.Rounded.Group,
                expanded = studentsExpanded,
                onToggle = { studentsExpanded = !studentsExpanded },
                testTag = "settings_section_students"
            ) {
                KeycapButton(
                    onClick = { showAddStudentDialog = true },
                    ledgeHeight = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("parent_add_student_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Aggiungi Studente")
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
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KidAvatarView(
                            avatarId = student.avatarId,
                            size = 44.dp,
                            borderColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            borderWidth = 2.dp
                        )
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
                                text = "${student.grade}ª Primaria • ${student.stars} ⭐ • ${student.xp} XP",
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

        // 2. Report Periodico
        item {
            CollapsibleSettingsCard(
                title = "Report Periodico",
                subtitle = "${report.studentName} • Media ${report.averageScore}% (${report.totalActivities} attività)",
                icon = Icons.Rounded.BarChart,
                expanded = reportExpanded,
                onToggle = { reportExpanded = !reportExpanded },
                testTag = "settings_section_report"
            ) {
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
                            "${report.studentName} (${report.grade}ª Primaria) — ${report.periodLabel}",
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

                KeycapButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Report MateMagica - ${report.studentName}")
                            putExtra(Intent.EXTRA_TEXT, report.shareableText)
                        }
                        context.startActivity(
                            Intent.createChooser(sendIntent, "Condividi Report")
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("share_parent_report_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Esporta e Condividi Report")
                }
            }
        }

        // 3. Aspetto e Modalità Scura & Accessibilità
        item {
            val themeLabel = when (prefs.themePreference) {
                ThemePreference.LIGHT -> "Tema Chiaro"
                ThemePreference.DARK -> "Tema Scuro"
                ThemePreference.SYSTEM -> "Sistema"
            }
            CollapsibleSettingsCard(
                title = "Aspetto e Accessibilità",
                subtitle = "$themeLabel • ${if (prefs.largeText) "Testo grande attivo" else "Testo standard"}",
                icon = Icons.Rounded.DarkMode,
                expanded = appearanceExpanded,
                onToggle = { appearanceExpanded = !appearanceExpanded },
                testTag = "settings_section_appearance"
            ) {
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

        // 4. Controllo Nativo Google Family Link
        item {
            val supervision = remember(context) { FamilyLinkHelper.inspectDeviceSupervision(context) }
            CollapsibleSettingsCard(
                title = "Controllo Nativo Google Family Link",
                subtitle = if (supervision.anyFamilyLinkInstalled) "Family Link rilevato" else "Gestione dispositivo Android",
                icon = Icons.Rounded.SupervisorAccount,
                expanded = familyLinkExpanded,
                onToggle = { familyLinkExpanded = !familyLinkExpanded },
                testTag = "settings_section_family_link"
            ) {
                Text(
                    text = "Limiti giornalieri di utilizzo, orari di riposo e permessi dell'app sono gestiti nativamente da Android e Google Family Link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val appStatus = when {
                            supervision.familyLinkParentInstalled && supervision.familyLinkChildInstalled ->
                                "Family Link Genitori e Bambini presenti"
                            supervision.familyLinkParentInstalled ->
                                "App Family Link (Genitori) installata"
                            supervision.familyLinkChildInstalled ->
                                "Dispositivo supervisionato con Family Link"
                            else ->
                                "App Family Link non rilevata su questo dispositivo"
                        }
                        val restrictionStatus = if (supervision.anySystemRestrictionActive) {
                            "Restrizioni account/app Android attive"
                        } else {
                            "Nessuna restrizione account di sistema rilevata"
                        }
                        Text(text = "• $appStatus", style = MaterialTheme.typography.bodySmall)
                        Text(text = "• $restrictionStatus", style = MaterialTheme.typography.bodySmall)
                    }
                }

                KeycapButton(
                    onClick = { FamilyLinkHelper.openFamilyLink(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("open_family_link_button")
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (supervision.anyFamilyLinkInstalled) "Apri Google Family Link"
                        else "Installa o Apri Family Link"
                    )
                }

                KeycapOutlinedButton(
                    onClick = { FamilyLinkHelper.openParentalControlsSettings(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("open_parental_settings_button")
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Impostazioni Controllo Genitori Android")
                }
            }
        }

        // 5. Backup Cloud (Facoltativo)
        item {
            val lastSyncText = remember(prefs.lastCloudSyncMillis) {
                if (prefs.lastCloudSyncMillis <= 0L) "Mai sincronizzato"
                else SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.ITALY).format(Date(prefs.lastCloudSyncMillis))
            }
            CollapsibleSettingsCard(
                title = "Backup Cloud (Facoltativo)",
                subtitle = if (uiState.isCloudLinked) {
                    uiState.googleAccountEmail ?: "Account collegato"
                } else {
                    "Solo salvataggio locale attivo"
                },
                icon = Icons.Rounded.CloudSync,
                expanded = backupExpanded,
                onToggle = { backupExpanded = !backupExpanded },
                testTag = "settings_section_backup"
            ) {
                if (!uiState.isCloudLinked) {
                    Text(
                        text = "L'accesso con Google è facoltativo: i progressi vengono salvati in locale su questo dispositivo. Accedi con Google solo se vuoi attivare il backup sul cloud e sincronizzare tra più dispositivi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (cloudAuthError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = cloudAuthError ?: "",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        KeycapOutlinedButton(
                            onClick = { FamilyLinkHelper.openFamilyLink(context) },
                            ledgeHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Apri Google Family Link")
                        }
                    }
                    GoogleSignInButton(
                        onAuthSuccess = {
                            cloudAuthError = null
                            onGoogleBackupLinked()
                        },
                        onAuthError = { msg -> cloudAuthError = msg }
                    )
                } else {
                    val accountLabel = uiState.googleAccountEmail?.takeIf { it.isNotBlank() } ?: "Account Google collegato"
                    Text(
                        text = "Account: $accountLabel\nUltimo backup: $lastSyncText • In coda offline: ${uiState.pendingSyncCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    KeycapButton(
                        onClick = onSyncNow,
                        enabled = syncState !is SyncState.Syncing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("parent_sync_now_button")
                    ) {
                        Text(if (syncState is SyncState.Syncing) "Sincronizzazione in corso..." else "Sincronizza Backup Sul Cloud")
                    }

                    KeycapOutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Disconnetti Backup Google")
                    }
                }
            }
        }
    }
}

@Composable
private fun CollapsibleSettingsCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .testTag(testTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Comprimi $title" else "Espandi $title",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    content()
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
    initialAvatarId: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var grade by remember(initialGrade) { mutableIntStateOf(initialGrade.coerceIn(1, 5)) }
    var avatarId by remember(initialAvatarId) {
        mutableStateOf(StudentAvatarCatalog.byId(initialAvatarId).id)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KidAvatarView(
                        avatarId = avatarId,
                        size = 56.dp,
                        borderColor = MaterialTheme.colorScheme.primary,
                        borderWidth = 2.5.dp
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nome dello studente") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("parent_student_name_input")
                    )
                }
                Text("Classe (Scuola Primaria):", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { g ->
                        FilterChip(
                            selected = grade == g,
                            onClick = { grade = g },
                            label = { Text("${g}ª") }
                        )
                    }
                }
                Text("Scegli l'avatar:", style = MaterialTheme.typography.labelLarge)
                AvatarPickerGrid(
                    selectedAvatarId = avatarId,
                    onSelectAvatar = { avatarId = it }
                )
            }
        },
        confirmButton = {
            KeycapButton(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) onConfirm(trimmed, grade, avatarId)
                },
                enabled = name.trim().isNotEmpty(),
                ledgeHeight = 4.dp,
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
