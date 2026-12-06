package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MathCurriculum
import com.example.ui.components.KeycapButton
import com.example.ui.components.KidAvatarView
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.StarGold
import com.example.ui.viewmodel.MateMagicaUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    uiState: MateMagicaUiState,
    onSelectStudent: (String) -> Unit,
    onOpenRewards: () -> Unit,
    modifier: Modifier = Modifier
) {
    val active = uiState.activeStudent
    val totalActivities = uiState.attempts.size
    val avgAccuracy = if (uiState.attempts.isEmpty()) 0 else uiState.attempts.map { it.score }.average().toInt()
    val totalMinutes = (uiState.attempts.sumOf { it.durationSeconds } / 60).coerceAtLeast(if (totalActivities > 0) 1 else 0)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text("Cruscotto Studente", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Statistiche personalizzate e andamento per argomento",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Student Name Row + Rewards Trophy Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.students, key = { it.id }) { student ->
                        FilterChip(
                            selected = student.id == active?.id,
                            onClick = { onSelectStudent(student.id) },
                            label = { Text("${student.name} (${student.grade}ª)") },
                            leadingIcon = {
                                KidAvatarView(
                                    avatarId = student.avatarId,
                                    size = 24.dp,
                                    borderColor = Color.White,
                                    borderWidth = 1.dp
                                )
                            }
                        )
                    }
                }
                KeycapButton(
                    onClick = onOpenRewards,
                    containerColor = StarGold,
                    contentColor = Color.White,
                    ledgeHeight = 4.dp,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dashboard_open_rewards_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Apri Premi",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Premi", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Key KPI Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DashboardKpiCard(
                    label = "Media Voti",
                    value = "$avgAccuracy%",
                    icon = Icons.Rounded.School,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Attività",
                    value = "$totalActivities",
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
                DashboardKpiCard(
                    label = "Minuti",
                    value = "${totalMinutes}m",
                    icon = Icons.Rounded.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Visual Mastery Bar Chart (Custom Compose Canvas)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Padronanza per Argomento", style = MaterialTheme.typography.titleLarge)

                    MathCurriculum.topics.forEach { topic ->
                        val pct = uiState.topicMastery[topic.topicId] ?: 0
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(topic.title, style = MaterialTheme.typography.bodyMedium)
                                Text("$pct%", style = MaterialTheme.typography.labelLarge, color = topic.accentColor)
                            }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                            ) {
                                drawRoundRect(
                                    color = topic.accentColor.copy(alpha = 0.16f),
                                    size = size,
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                val fillW = size.width * (pct / 100f).coerceIn(0f, 1f)
                                if (fillW > 0f) {
                                    drawRoundRect(
                                        color = topic.accentColor,
                                        topLeft = Offset.Zero,
                                        size = Size(fillW, size.height),
                                        cornerRadius = CornerRadius(12f, 12f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent History
        item {
            Text("Ultime Attività Registrate", style = MaterialTheme.typography.titleLarge)
        }

        if (uiState.attempts.isEmpty()) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nessuna attività ancora completata per ${active?.name ?: "questo studente"}. Apri un argomento o un mini gioco per iniziare!",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(uiState.attempts.take(12), key = { it.id }) { attempt ->
                val dateLabel = remember(attempt.recordedAtMillis) {
                    SimpleDateFormat("dd/MM HH:mm", Locale.ITALY).format(Date(attempt.recordedAtMillis))
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(attempt.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "$dateLabel • ${attempt.correctCount}/${attempt.totalCount} risposte",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${attempt.score}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (attempt.score >= 60) EmeraldSuccess else MaterialTheme.colorScheme.tertiary
                            )
                            Surface(color = StarGold.copy(alpha = 0.16f), shape = MaterialTheme.shapes.small) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(14.dp))
                                    Text(" +${attempt.starsEarned}", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
