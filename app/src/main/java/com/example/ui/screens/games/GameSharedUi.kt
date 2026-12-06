package com.example.ui.screens.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.KeycapButton
import com.example.ui.components.KeycapOutlinedButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyOrange

enum class GameDifficulty(
    val label: String,
    val gradeHint: String,
    val accentColor: Color
) {
    FACILE("Facile", "1ª–2ª", EmeraldSuccess),
    MEDIO("Medio", "3ª–4ª", SunnyOrange),
    SFIDA("Sfida", "5ª", MagicCoral)
}

@Composable
fun DifficultySelectorRow(
    selected: GameDifficulty,
    onSelect: (GameDifficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        GameDifficulty.entries.forEach { level ->
            val isSelected = selected == level
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(level) },
                label = {
                    Text(
                        text = "${level.label} (${level.gradeHint})",
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = level.accentColor.copy(alpha = 0.18f),
                    selectedLabelColor = level.accentColor
                ),
                modifier = Modifier.testTag("difficulty_chip_${level.name.lowercase()}")
            )
        }
    }
}

@Composable
fun GamePlayScaffold(
    roundIndex: Int,
    totalRounds: Int,
    combo: Int,
    difficulty: GameDifficulty,
    accentColor: Color,
    onBackToMenu: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onBackToMenu)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            KeycapOutlinedButton(
                onClick = onBackToMenu,
                ledgeHeight = 4.dp,
                modifier = Modifier.testTag("game_exit_button")
            ) {
                Text("Esci")
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Round ${roundIndex + 1}/$totalRounds",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${difficulty.label} • ${difficulty.gradeHint} Primaria",
                    style = MaterialTheme.typography.labelSmall,
                    color = difficulty.accentColor
                )
            }
            Surface(color = StarGold.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small) {
                Text(
                    text = "🔥 x$combo",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        LinearProgressIndicator(
            progress = { (roundIndex + 1).toFloat() / totalRounds.coerceAtLeast(1).toFloat() },
            color = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
        )

        content()
    }
}

@Composable
fun GameFinishedView(
    title: String,
    scoreCount: Int,
    totalCount: Int,
    icon: ImageVector = Icons.Rounded.Star,
    accentColor: Color = StarGold,
    onBackToMenu: () -> Unit,
    onPlayAgain: () -> Unit
) {
    BackHandler(onBack = onBackToMenu)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        Surface(
            color = accentColor.copy(alpha = 0.16f),
            shape = CircleShape,
            modifier = Modifier.size(96.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.padding(22.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Risposte corrette: $scoreCount su $totalCount!",
            style = MaterialTheme.typography.titleLarge,
            color = EmeraldSuccess,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (scoreCount >= totalCount - 1) {
                "Risultato stellare! Prova il livello successivo per una sfida ancora più grande!"
            } else {
                "Ottimo allenamento! Ogni partita ti fa guadagnare Stelle e esperienza!"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        KeycapButton(
            onClick = onPlayAgain,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("game_play_again_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Gioca Ancora")
        }
        KeycapOutlinedButton(
            onClick = onBackToMenu,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("game_back_to_menu_button")
        ) {
            Text("Torna ai Mini Giochi")
        }
    }
}

fun buildIntChoices(answer: Int, minVal: Int = 0): List<Int> {
    val set = mutableSetOf(answer)
    val offsets = if (answer >= 100) {
        listOf(-20, -10, -5, -2, -1, 1, 2, 5, 10, 20)
    } else if (answer >= 30) {
        listOf(-10, -6, -4, -2, -1, 1, 2, 4, 6, 10)
    } else {
        listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5)
    }
    while (set.size < 4) {
        val candidate = (answer + offsets.random()).coerceAtLeast(minVal)
        set.add(candidate)
    }
    return set.shuffled()
}
