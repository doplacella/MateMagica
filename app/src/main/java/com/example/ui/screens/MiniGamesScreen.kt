package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.MathTopicId
import com.example.ui.components.KeycapButton
import com.example.ui.screens.games.DifficultySelectorRow
import com.example.ui.screens.games.GameDifficulty
import com.example.ui.screens.games.GeometryLabGame
import com.example.ui.screens.games.MagicBalanceGame
import com.example.ui.screens.games.MarketChangeGame
import com.example.ui.screens.games.MysteryNumberGame
import com.example.ui.screens.games.NumberSequenceGame
import com.example.ui.screens.games.StarCatcherGame
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyOrange

private enum class MiniGameMode {
    MENU,
    STAR_CATCHER,
    MAGIC_BALANCE,
    NUMBER_SEQUENCE,
    MYSTERY_NUMBER,
    GEOMETRY_LAB,
    MARKET_CHANGE
}

@Composable
fun MiniGamesScreen(
    onGameFinished: (topicId: MathTopicId, title: String, correct: Int, total: Int, durationSec: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(MiniGameMode.MENU) }
    var selectedTopic by remember { mutableStateOf(MathTopicId.MULTIPLICATION) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIO) }

    when (mode) {
        MiniGameMode.MENU -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mini Giochi Educativi", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "6 giochi per tutte le classi della Scuola Primaria! Scegli la difficoltà e guadagna Stelle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Livello di difficoltà (Scuola Primaria):",
                            style = MaterialTheme.typography.labelLarge
                        )
                        DifficultySelectorRow(
                            selected = difficulty,
                            onSelect = { difficulty = it }
                        )
                    }
                }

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
                            MiniGameHeaderRow(
                                title = "Caccia alle Stelle",
                                subtitle = "8 sfide rapide di calcolo: da semplici somme alle espressioni",
                                icon = Icons.Rounded.Bolt,
                                accentColor = SunnyOrange,
                                badgeLabel = "Calcolo Rapido"
                            )

                            Text("Scegli l'allenamento:", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    MathTopicId.ADDITION to "+ / -",
                                    MathTopicId.MULTIPLICATION to "Tabelline",
                                    MathTopicId.DIVISION to "Divisioni"
                                ).forEach { (id, label) ->
                                    FilterChip(
                                        selected = selectedTopic == id,
                                        onClick = { selectedTopic = id },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            KeycapButton(
                                onClick = { mode = MiniGameMode.STAR_CATCHER },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("play_star_catcher_button"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Gioca a Caccia alle Stelle")
                            }
                        }
                    }
                }

                item {
                    SimpleMiniGameCard(
                        title = "Bilancia delle Frazioni",
                        subtitle = if (difficulty == GameDifficulty.SFIDA) {
                            "Confronta frazioni diverse senza barra visiva (<, =, >)"
                        } else {
                            "Scopri quale frazione è più grande o equivalente (<, =, >)"
                        },
                        badgeLabel = "Frazioni",
                        buttonLabel = "Gioca alla Bilancia Magica",
                        icon = Icons.Rounded.Balance,
                        accentColor = MagicCoral,
                        buttonColor = MaterialTheme.colorScheme.secondary,
                        buttonContentColor = MaterialTheme.colorScheme.onSecondary,
                        testTag = "play_magic_balance_button",
                        onClick = { mode = MiniGameMode.MAGIC_BALANCE }
                    )
                }

                item {
                    SimpleMiniGameCard(
                        title = "Catena Magica",
                        subtitle = "Scopri la regola nascosta e completa le sequenze numeriche",
                        badgeLabel = "Logica e Sequenze",
                        buttonLabel = "Gioca a Catena Magica",
                        icon = Icons.Rounded.LinearScale,
                        accentColor = SkyBlue,
                        buttonColor = SkyBlue,
                        buttonContentColor = Color.White,
                        testTag = "play_number_sequence_button",
                        onClick = { mode = MiniGameMode.NUMBER_SEQUENCE }
                    )
                }

                item {
                    SimpleMiniGameCard(
                        title = "Numero Misterioso",
                        subtitle = "Trova il numero nascosto tra operazioni inverse, resti e frazioni",
                        badgeLabel = "Problemi e Inversi",
                        buttonLabel = "Gioca a Numero Misterioso",
                        icon = Icons.Rounded.HelpOutline,
                        accentColor = GrapePurple,
                        buttonColor = GrapePurple,
                        buttonContentColor = Color.White,
                        testTag = "play_mystery_number_button",
                        onClick = { mode = MiniGameMode.MYSTERY_NUMBER }
                    )
                }

                item {
                    SimpleMiniGameCard(
                        title = "Architetto Geometrico",
                        subtitle = "Calcola perimetri, aree, lati mancanti e riconosci gli angoli",
                        badgeLabel = "Geometria",
                        buttonLabel = "Gioca ad Architetto Geometrico",
                        icon = Icons.Rounded.Architecture,
                        accentColor = MagicIndigo,
                        buttonColor = MagicIndigo,
                        buttonContentColor = Color.White,
                        testTag = "play_geometry_lab_button",
                        onClick = { mode = MiniGameMode.GEOMETRY_LAB }
                    )
                }

                item {
                    SimpleMiniGameCard(
                        title = "Spesa al Mercatino",
                        subtitle = "Calcola il totale della spesa e il resto esatto in Euro",
                        badgeLabel = "Euro e Resto",
                        buttonLabel = "Gioca a Spesa al Mercatino",
                        icon = Icons.Rounded.ShoppingBag,
                        accentColor = EmeraldSuccess,
                        buttonColor = EmeraldSuccess,
                        buttonContentColor = Color.White,
                        testTag = "play_market_change_button",
                        onClick = { mode = MiniGameMode.MARKET_CHANGE }
                    )
                }
            }
        }

        MiniGameMode.STAR_CATCHER -> {
            StarCatcherGame(
                topicId = selectedTopic,
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(selectedTopic, "Gioco: Caccia alle Stelle (${difficulty.label})", correct, total, sec)
                }
            )
        }

        MiniGameMode.MAGIC_BALANCE -> {
            MagicBalanceGame(
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.FRACTIONS, "Gioco: Bilancia delle Frazioni (${difficulty.label})", correct, total, sec)
                }
            )
        }

        MiniGameMode.NUMBER_SEQUENCE -> {
            NumberSequenceGame(
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.MULTIPLICATION, "Gioco: Catena Magica (${difficulty.label})", correct, total, sec)
                }
            )
        }

        MiniGameMode.MYSTERY_NUMBER -> {
            MysteryNumberGame(
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.DIVISION, "Gioco: Numero Misterioso (${difficulty.label})", correct, total, sec)
                }
            )
        }

        MiniGameMode.GEOMETRY_LAB -> {
            GeometryLabGame(
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.GEOMETRY, "Gioco: Architetto Geometrico (${difficulty.label})", correct, total, sec)
                }
            )
        }

        MiniGameMode.MARKET_CHANGE -> {
            MarketChangeGame(
                difficulty = difficulty,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.ADDITION, "Gioco: Spesa al Mercatino (${difficulty.label})", correct, total, sec)
                }
            )
        }
    }
}

@Composable
private fun MiniGameHeaderRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badgeLabel: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            color = accentColor.copy(alpha = 0.16f),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.size(50.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.padding(11.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
            Surface(
                color = accentColor.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SimpleMiniGameCard(
    title: String,
    subtitle: String,
    badgeLabel: String,
    buttonLabel: String,
    icon: ImageVector,
    accentColor: Color,
    buttonColor: Color,
    buttonContentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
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
            MiniGameHeaderRow(
                title = title,
                subtitle = subtitle,
                icon = icon,
                accentColor = accentColor,
                badgeLabel = badgeLabel
            )

            KeycapButton(
                onClick = onClick,
                containerColor = buttonColor,
                contentColor = buttonContentColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag(testTag),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(buttonLabel)
            }
        }
    }
}
