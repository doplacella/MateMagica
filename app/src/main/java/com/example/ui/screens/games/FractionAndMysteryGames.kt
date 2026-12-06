package com.example.ui.screens.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.ui.components.KeycapButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import kotlin.math.abs
import kotlin.random.Random

private data class BalanceChallenge(
    val leftLabel: String,
    val rightLabel: String,
    val leftValue: Float,
    val rightValue: Float,
    val explanation: String
)

private data class MysteryChallenge(
    val prompt: String,
    val riddleSubtitle: String,
    val answer: Int,
    val choices: List<Int>,
    val explanation: String
)

@Composable
fun MagicBalanceGame(
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(difficulty, seed) { buildBalanceRounds(difficulty) }
    var index by remember(seed) { mutableIntStateOf(0) }
    var correctCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Bilancia Equilibrata!",
            scoreCount = correctCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.Balance,
            accentColor = MagicCoral,
            onBackToMenu = onBackToMenu,
            onPlayAgain = { seed++ }
        )
    } else {
        val item = rounds[index]
        val showVisualBar = difficulty != GameDifficulty.SFIDA
        GamePlayScaffold(
            roundIndex = index,
            totalRounds = rounds.size,
            combo = combo,
            difficulty = difficulty,
            accentColor = MagicCoral,
            onBackToMenu = onBackToMenu
        ) {
            Text(
                text = if (showVisualBar) {
                    "Quale simbolo va nel mezzo?"
                } else {
                    "Modalità Sfida (senza barra!): confronta le frazioni!"
                },
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BalanceCard(
                    label = item.leftLabel,
                    ratio = item.leftValue,
                    showBar = showVisualBar,
                    modifier = Modifier.weight(1f)
                )
                Text("?", style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                BalanceCard(
                    label = item.rightLabel,
                    ratio = item.rightValue,
                    showBar = showVisualBar,
                    modifier = Modifier.weight(1f)
                )
            }

            if (lastFeedback != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = lastFeedback ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("<" to "Minore", "=" to "Uguale", ">" to "Maggiore").forEach { (symbol, desc) ->
                    KeycapButton(
                        onClick = {
                            val expected = when {
                                item.leftValue < item.rightValue - 0.005f -> "<"
                                item.leftValue > item.rightValue + 0.005f -> ">"
                                else -> "="
                            }
                            val isRight = symbol == expected
                            if (isRight) {
                                correctCount++
                                combo++
                                lastFeedback = "Esatto! ${item.leftLabel} $expected ${item.rightLabel}"
                            } else {
                                combo = 0
                                lastFeedback = "Era $expected (${item.explanation})"
                            }
                            if (index + 1 < rounds.size) {
                                index++
                            } else {
                                finished = true
                                val sec = ((System.currentTimeMillis() - startedAt) / 1000L)
                                    .toInt()
                                    .coerceAtLeast(1)
                                onComplete(correctCount, rounds.size, sec)
                            }
                        },
                        ledgeHeight = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .testTag("balance_choice_$desc"),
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
private fun BalanceCard(
    label: String,
    ratio: Float,
    showBar: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineMedium,
                color = MagicCoral,
                textAlign = TextAlign.Center
            )
            if (showBar) {
                LinearProgressIndicator(
                    progress = { ratio.coerceIn(0f, 1f) },
                    color = MagicCoral,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = "Ragiona a mente!",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun MysteryNumberGame(
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(difficulty, seed) {
        List(7) { generateMysteryChallenge(difficulty) }
    }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Numero Misterioso Svelato!",
            scoreCount = scoreCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.HelpOutline,
            accentColor = GrapePurple,
            onBackToMenu = onBackToMenu,
            onPlayAgain = { seed++ }
        )
    } else {
        val current = rounds[index]
        GamePlayScaffold(
            roundIndex = index,
            totalRounds = rounds.size,
            combo = combo,
            difficulty = difficulty,
            accentColor = GrapePurple,
            onBackToMenu = onBackToMenu
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(22.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = current.riddleSubtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = MagicIndigo
                    )
                    Text(
                        text = current.prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        textAlign = TextAlign.Center
                    )
                    if (lastFeedback != null) {
                        Text(
                            text = lastFeedback ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = EmeraldSuccess,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                current.choices.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { choice ->
                            KeycapButton(
                                onClick = {
                                    if (choice == current.answer) {
                                        scoreCount++
                                        combo++
                                        lastFeedback = "Perfetto! ${current.explanation}"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.answer}: ${current.explanation}"
                                    }
                                    if (index + 1 < rounds.size) {
                                        index++
                                    } else {
                                        finished = true
                                        val sec = ((System.currentTimeMillis() - startedAt) / 1000L)
                                            .toInt()
                                            .coerceAtLeast(1)
                                        onComplete(scoreCount, rounds.size, sec)
                                    }
                                },
                                containerColor = GrapePurple,
                                ledgeHeight = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(72.dp)
                                    .testTag("mystery_choice_$choice"),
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

private fun buildBalanceRounds(difficulty: GameDifficulty): List<BalanceChallenge> {
    val pool = when (difficulty) {
        GameDifficulty.FACILE -> listOf(
            BalanceChallenge("1/2", "1/4", 0.5f, 0.25f, "1/2 è la metà, 1/4 è un quarto"),
            BalanceChallenge("3/4", "1/4", 0.75f, 0.25f, "3 fette su 4 sono più di 1 fetta su 4"),
            BalanceChallenge("2/4", "1/2", 0.5f, 0.5f, "2/4 vale esattamente metà come 1/2"),
            BalanceChallenge("1/3", "2/3", 0.333f, 0.667f, "2 terzi sono più di 1 terzo"),
            BalanceChallenge("4/4", "1", 1.0f, 1.0f, "4 fette su 4 fanno 1 intero"),
            BalanceChallenge("5/6", "2/6", 0.833f, 0.333f, "5 sesti sono più di 2 sesti")
        )
        GameDifficulty.MEDIO -> listOf(
            BalanceChallenge("3/4", "1/2", 0.75f, 0.5f, "3/4 è più grande della metà"),
            BalanceChallenge("2/3", "1/2", 0.667f, 0.5f, "2/3 = 4/6 mentre 1/2 = 3/6"),
            BalanceChallenge("3/6", "1/2", 0.5f, 0.5f, "3 è esattamente la metà di 6"),
            BalanceChallenge("5/8", "3/8", 0.625f, 0.375f, "Stesso denominatore 8: 5 > 3"),
            BalanceChallenge("3/4", "5/8", 0.75f, 0.625f, "3/4 equivale a 6/8, che supera 5/8"),
            BalanceChallenge("2/5", "3/5", 0.4f, 0.6f, "2 quinti è minore di 3 quinti"),
            BalanceChallenge("6/6", "3/3", 1.0f, 1.0f, "Entrambe valgono 1 intero")
        )
        GameDifficulty.SFIDA -> listOf(
            BalanceChallenge("3/4", "2/3", 0.75f, 0.667f, "9/12 > 8/12"),
            BalanceChallenge("5/8", "1/2", 0.625f, 0.5f, "1/2 = 4/8, quindi 5/8 è maggiore"),
            BalanceChallenge("4/6", "2/3", 0.667f, 0.667f, "Sono frazioni equivalenti!"),
            BalanceChallenge("7/10", "3/5", 0.7f, 0.6f, "3/5 = 6/10, quindi 7/10 > 6/10"),
            BalanceChallenge("3/4 di 12", "2/3 di 15", 9f, 10f, "3/4 di 12 = 9, mentre 2/3 di 15 = 10"),
            BalanceChallenge("1 - 3/8", "5/8", 0.625f, 0.625f, "8/8 - 3/8 fa esattamente 5/8"),
            BalanceChallenge("4/5", "7/8", 0.8f, 0.875f, "A 7/8 manca solo 1/8, a 4/5 manca 1/5 (più grande!)")
        )
    }
    return pool.shuffled().take(6)
}

private fun generateMysteryChallenge(difficulty: GameDifficulty): MysteryChallenge {
    return when (difficulty) {
        GameDifficulty.FACILE -> when (Random.nextInt(3)) {
            0 -> {
                val a = Random.nextInt(5, 16)
                val x = Random.nextInt(3, 14)
                MysteryChallenge(
                    prompt = "$a + ? = ${a + x}",
                    riddleSubtitle = "Trova il numero nascosto",
                    answer = x,
                    choices = buildIntChoices(x, 1),
                    explanation = "${a + x} - $a = $x"
                )
            }
            1 -> {
                val ans = Random.nextInt(4, 15)
                val sub = Random.nextInt(3, 12)
                val start = ans + sub
                MysteryChallenge(
                    prompt = "$start - ? = $ans",
                    riddleSubtitle = "Salto all'indietro",
                    answer = sub,
                    choices = buildIntChoices(sub, 1),
                    explanation = "$start - $sub = $ans"
                )
            }
            else -> {
                val a = Random.nextInt(2, 6)
                val x = Random.nextInt(2, 10)
                MysteryChallenge(
                    prompt = "? × $a = ${a * x}",
                    riddleSubtitle = "Tabellina misteriosa",
                    answer = x,
                    choices = buildIntChoices(x, 1),
                    explanation = "$x × $a = ${a * x}"
                )
            }
        }
        GameDifficulty.MEDIO -> when (Random.nextInt(3)) {
            0 -> {
                val a = Random.nextInt(25, 75)
                val x = Random.nextInt(15, 55)
                MysteryChallenge(
                    prompt = "$a + ? = ${a + x}",
                    riddleSubtitle = "Completa la somma",
                    answer = x,
                    choices = buildIntChoices(x, 5),
                    explanation = "${a + x} - $a = $x"
                )
            }
            1 -> {
                val a = Random.nextInt(4, 10)
                val x = Random.nextInt(4, 11)
                MysteryChallenge(
                    prompt = "? × $a = ${a * x}",
                    riddleSubtitle = "Fattore mancante",
                    answer = x,
                    choices = buildIntChoices(x, 2),
                    explanation = "${a * x} ÷ $a = $x"
                )
            }
            else -> {
                val d = Random.nextInt(3, 10)
                val q = Random.nextInt(3, 10)
                MysteryChallenge(
                    prompt = "${d * q} ÷ ? = $q",
                    riddleSubtitle = "Divisore segreto",
                    answer = d,
                    choices = buildIntChoices(d, 2),
                    explanation = "${d * q} ÷ $d = $q"
                )
            }
        }
        GameDifficulty.SFIDA -> when (Random.nextInt(4)) {
            0 -> {
                val a = Random.nextInt(110, 240)
                val x = Random.nextInt(65, 185)
                MysteryChallenge(
                    prompt = "$a + ? = ${a + x}",
                    riddleSubtitle = "Sfida oltre il 100",
                    answer = x,
                    choices = buildIntChoices(x, 20),
                    explanation = "${a + x} - $a = $x"
                )
            }
            1 -> {
                val factor = Random.nextInt(4, 9)
                val x = Random.nextInt(12, 22)
                MysteryChallenge(
                    prompt = "? × $factor = ${x * factor}",
                    riddleSubtitle = "Moltiplicazione inversa",
                    answer = x,
                    choices = buildIntChoices(x, 6),
                    explanation = "${x * factor} ÷ $factor = $x"
                )
            }
            2 -> {
                val denom = listOf(3, 4, 5).random()
                val num = Random.nextInt(2, denom)
                val unit = Random.nextInt(3, 10)
                val whole = denom * unit
                val ans = num * unit
                MysteryChallenge(
                    prompt = "$num/$denom di $whole = ?",
                    riddleSubtitle = "Frazione di un numero",
                    answer = ans,
                    choices = buildIntChoices(ans, 2),
                    explanation = "$whole ÷ $denom = $unit, poi $unit × $num = $ans"
                )
            }
            else -> {
                val d = Random.nextInt(5, 9)
                val q = Random.nextInt(4, 11)
                val rem = Random.nextInt(1, d)
                val total = d * q + rem
                MysteryChallenge(
                    prompt = "$total ÷ $d = $q con resto ?",
                    riddleSubtitle = "Caccia al resto",
                    answer = rem,
                    choices = buildIntChoices(rem, 1),
                    explanation = "$d × $q = ${d * q}, e $total - ${d * q} = $rem"
                )
            }
        }
    }
}
