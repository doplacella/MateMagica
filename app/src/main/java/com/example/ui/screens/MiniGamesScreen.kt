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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MathTopicId
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyOrange
import kotlin.random.Random

private enum class MiniGameMode {
    MENU,
    STAR_CATCHER,
    MAGIC_BALANCE
}

private data class CalcChallenge(
    val expression: String,
    val answer: Int,
    val choices: List<Int>,
    val topicId: MathTopicId
)

private data class BalanceChallenge(
    val leftLabel: String,
    val rightLabel: String,
    val leftValue: Float,
    val rightValue: Float
)

@Composable
fun MiniGamesScreen(
    onGameFinished: (topicId: MathTopicId, title: String, correct: Int, total: Int, durationSec: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var mode by remember { mutableStateOf(MiniGameMode.MENU) }
    var selectedTopic by remember { mutableStateOf(MathTopicId.MULTIPLICATION) }

    when (mode) {
        MiniGameMode.MENU -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Mini Giochi Educativi", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Impara giocando! Ogni partita funziona anche offline e ti fa vincere Stelle.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = SunnyOrange.copy(alpha = 0.16f),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = SunnyOrange,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Column {
                                    Text("Caccia alle Stelle", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "8 sfide rapide di calcolo con serie bonus",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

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

                            Button(
                                onClick = { mode = MiniGameMode.STAR_CATCHER },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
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
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = MagicIndigo.copy(alpha = 0.16f),
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Balance,
                                        contentDescription = null,
                                        tint = MagicIndigo,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Column {
                                    Text("Bilancia delle Frazioni", style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        "Scopri quale frazione o espressione è più grande (<, =, >)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = { mode = MiniGameMode.MAGIC_BALANCE },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("play_magic_balance_button"),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Gioca alla Bilancia Magica")
                            }
                        }
                    }
                }
            }
        }

        MiniGameMode.STAR_CATCHER -> {
            StarCatcherGame(
                topicId = selectedTopic,
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(selectedTopic, "Gioco: Caccia alle Stelle", correct, total, sec)
                }
            )
        }

        MiniGameMode.MAGIC_BALANCE -> {
            MagicBalanceGame(
                onBackToMenu = { mode = MiniGameMode.MENU },
                onComplete = { correct, total, sec ->
                    onGameFinished(MathTopicId.FRACTIONS, "Gioco: Bilancia delle Frazioni", correct, total, sec)
                }
            )
        }
    }
}

@Composable
private fun StarCatcherGame(
    topicId: MathTopicId,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(topicId, seed) { List(8) { generateCalcChallenge(topicId) } }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (finished) {
            Spacer(Modifier.height(24.dp))
            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.size(72.dp))
            Text("Partita Terminata!", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Hai catturato $scoreCount stelle su ${rounds.size}!",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldSuccess
            )
            Button(
                onClick = { seed++ },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Gioca Ancora")
            }
            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Torna ai Mini Giochi")
            }
        } else {
            val current = rounds[index]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBackToMenu) { Text("Esci") }
                Text("Round ${index + 1}/${rounds.size}", style = MaterialTheme.typography.titleMedium)
                Surface(color = StarGold.copy(alpha = 0.2f), shape = MaterialTheme.shapes.small) {
                    Text(
                        text = "🔥 x$combo",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / rounds.size },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(28.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = current.expression,
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    if (lastFeedback != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(lastFeedback ?: "", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            // 2x2 Big Tactile Answer Buttons
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                current.choices.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { choice ->
                            Button(
                                onClick = {
                                    if (choice == current.answer) {
                                        scoreCount++
                                        combo++
                                        lastFeedback = "Stella presa! ⭐"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.answer}!"
                                    }
                                    if (index + 1 < rounds.size) {
                                        index++
                                    } else {
                                        finished = true
                                        val sec = ((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(1)
                                        onComplete(scoreCount, rounds.size, sec)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(72.dp)
                                    .testTag("game_choice_$choice"),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Text("$choice", style = MaterialTheme.typography.headlineMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MagicBalanceGame(
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(seed) {
        listOf(
            BalanceChallenge("1/2", "1/4", 0.5f, 0.25f),
            BalanceChallenge("3/4", "1/2", 0.75f, 0.5f),
            BalanceChallenge("2/4", "1/2", 0.5f, 0.5f),
            BalanceChallenge("1/3", "2/3", 0.33f, 0.66f),
            BalanceChallenge("4/4", "1", 1.0f, 1.0f),
            BalanceChallenge("5/6", "2/6", 0.83f, 0.33f)
        ).shuffled()
    }
    var index by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (finished) {
            Spacer(Modifier.height(24.dp))
            Icon(Icons.Rounded.Balance, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(72.dp))
            Text("Bilancia Equilibrata!", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Risposte esatte: $correctCount su ${rounds.size}",
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldSuccess
            )
            Button(onClick = { seed++ }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Nuova Partita")
            }
            OutlinedButton(onClick = onBackToMenu, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Torna ai Mini Giochi")
            }
        } else {
            val item = rounds[index]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(onClick = onBackToMenu) { Text("Esci") }
                Text("Sfida ${index + 1}/${rounds.size}", style = MaterialTheme.typography.titleMedium)
            }

            Text(
                "Quale simbolo va nel mezzo?",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BalanceCard(label = item.leftLabel, ratio = item.leftValue, modifier = Modifier.weight(1f))
                Text("?", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                BalanceCard(label = item.rightLabel, ratio = item.rightValue, modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("<" to "Minore", "=" to "Uguale", ">" to "Maggiore").forEach { (symbol, desc) ->
                    Button(
                        onClick = {
                            val isRight = when (symbol) {
                                "<" -> item.leftValue < item.rightValue - 0.01f
                                ">" -> item.leftValue > item.rightValue + 0.01f
                                else -> kotlin.math.abs(item.leftValue - item.rightValue) < 0.01f
                            }
                            if (isRight) correctCount++
                            if (index + 1 < rounds.size) {
                                index++
                            } else {
                                finished = true
                                val sec = ((System.currentTimeMillis() - startedAt) / 1000L).toInt().coerceAtLeast(1)
                                onComplete(correctCount, rounds.size, sec)
                            }
                        },
                        modifier = Modifier.weight(1f).height(68.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(symbol, style = MaterialTheme.typography.headlineMedium)
                            Text(desc, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceCard(label: String, ratio: Float, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(label, style = MaterialTheme.typography.displayLarge, color = MagicCoral)
            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                color = MagicCoral,
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)
            )
        }
    }
}

private fun generateCalcChallenge(topicId: MathTopicId): CalcChallenge {
    return when (topicId) {
        MathTopicId.ADDITION -> {
            val isAdd = Random.nextBoolean()
            val a = Random.nextInt(4, 25)
            val b = Random.nextInt(2, 15)
            val expr = if (isAdd) "$a + $b = ?" else "${a + b} - $b = ?"
            val ans = if (isAdd) a + b else a
            CalcChallenge(expr, ans, buildOptions(ans), topicId)
        }
        MathTopicId.MULTIPLICATION -> {
            val a = Random.nextInt(2, 10)
            val b = Random.nextInt(2, 10)
            val ans = a * b
            CalcChallenge("$a × $b = ?", ans, buildOptions(ans), topicId)
        }
        else -> {
            val divisor = Random.nextInt(2, 9)
            val ans = Random.nextInt(2, 10)
            val total = divisor * ans
            CalcChallenge("$total ÷ $divisor = ?", ans, buildOptions(ans), MathTopicId.DIVISION)
        }
    }
}

private fun buildOptions(answer: Int): List<Int> {
    val set = mutableSetOf(answer)
    while (set.size < 4) {
        val offset = listOf(-4, -3, -2, -1, 1, 2, 3, 4, 5).random()
        val candidate = (answer + offset).coerceAtLeast(1)
        set.add(candidate)
    }
    return set.shuffled()
}
