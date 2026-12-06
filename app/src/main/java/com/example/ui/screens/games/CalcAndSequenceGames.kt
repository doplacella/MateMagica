package com.example.ui.screens.games

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LinearScale
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MathTopicId
import com.example.ui.components.KeycapButton
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyOrange
import kotlin.random.Random

private data class CalcChallenge(
    val expression: String,
    val answer: Int,
    val choices: List<Int>,
    val hint: String
)

private data class SequenceChallenge(
    val items: List<Int?>,
    val answer: Int,
    val choices: List<Int>,
    val ruleExplanation: String
)

@Composable
fun StarCatcherGame(
    topicId: MathTopicId,
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(topicId, difficulty, seed) {
        List(8) { generateCalcChallenge(topicId, difficulty) }
    }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Caccia alle Stelle Completata!",
            scoreCount = scoreCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.Bolt,
            accentColor = SunnyOrange,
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
            accentColor = SunnyOrange,
            onBackToMenu = onBackToMenu
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = current.expression,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = current.hint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                    if (lastFeedback != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = lastFeedback ?: "",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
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
                                        lastFeedback = "Stella presa! ⭐"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.answer}!"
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
                                ledgeHeight = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(74.dp)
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
fun NumberSequenceGame(
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(difficulty, seed) {
        List(7) { generateSequenceChallenge(difficulty) }
    }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Catena Magica Risolta!",
            scoreCount = scoreCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.LinearScale,
            accentColor = SkyBlue,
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
            accentColor = SkyBlue,
            onBackToMenu = onBackToMenu
        ) {
            Text(
                text = "Scopri la regola e completa la sequenza!",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        current.items.forEach { num ->
                            Surface(
                                color = if (num == null) StarGold.copy(alpha = 0.25f) else MagicIndigo.copy(alpha = 0.12f),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = num?.toString() ?: "?",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (num == null) SunnyOrange else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp)
                                )
                            }
                        }
                    }
                    if (lastFeedback != null) {
                        Text(
                            text = lastFeedback ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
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
                                        lastFeedback = "Esatto! (${current.ruleExplanation})"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.answer}: ${current.ruleExplanation}"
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
                                containerColor = SkyBlue,
                                ledgeHeight = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(70.dp)
                                    .testTag("sequence_choice_$choice"),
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

private fun generateCalcChallenge(topicId: MathTopicId, difficulty: GameDifficulty): CalcChallenge {
    return when (topicId) {
        MathTopicId.ADDITION -> when (difficulty) {
            GameDifficulty.FACILE -> {
                val isAdd = Random.nextBoolean()
                val a = Random.nextInt(4, 21)
                val b = Random.nextInt(2, 12)
                if (isAdd) {
                    CalcChallenge("$a + $b = ?", a + b, buildIntChoices(a + b, 1), "Calcolo veloce!")
                } else {
                    CalcChallenge("${a + b} - $b = ?", a, buildIntChoices(a, 1), "Torna indietro sulla linea")
                }
            }
            GameDifficulty.MEDIO -> {
                val isAdd = Random.nextBoolean()
                val a = Random.nextInt(28, 95)
                val b = Random.nextInt(15, 65)
                if (isAdd) {
                    CalcChallenge("$a + $b = ?", a + b, buildIntChoices(a + b, 10), "Somma decine e unità")
                } else {
                    val total = a + b
                    CalcChallenge("$total - $b = ?", a, buildIntChoices(a, 5), "Attento al prestito!")
                }
            }
            GameDifficulty.SFIDA -> {
                when (Random.nextInt(3)) {
                    0 -> {
                        val a = Random.nextInt(125, 450)
                        val b = Random.nextInt(65, 280)
                        CalcChallenge("$a + $b = ?", a + b, buildIntChoices(a + b, 50), "Centinaia, decine e unità")
                    }
                    1 -> {
                        val whole = listOf(200, 300, 400, 500, 1000).random()
                        val sub = Random.nextInt(45, 195)
                        CalcChallenge("$whole - $sub = ?", whole - sub, buildIntChoices(whole - sub, 10), "Sottrazione con cambio")
                    }
                    else -> {
                        val a = Random.nextInt(25, 70)
                        val b = Random.nextInt(15, 45)
                        val c = Random.nextInt(8, 25)
                        val ans = a + b - c
                        CalcChallenge("$a + $b - $c = ?", ans, buildIntChoices(ans, 5), "Espressione in ordine")
                    }
                }
            }
        }

        MathTopicId.MULTIPLICATION -> when (difficulty) {
            GameDifficulty.FACILE -> {
                val a = Random.nextInt(2, 6)
                val b = Random.nextInt(2, 10)
                CalcChallenge("$a × $b = ?", a * b, buildIntChoices(a * b, 2), "Tabellina del $a")
            }
            GameDifficulty.MEDIO -> {
                val a = Random.nextInt(4, 10)
                val b = Random.nextInt(4, 10)
                CalcChallenge("$a × $b = ?", a * b, buildIntChoices(a * b, 4), "Tabelline veloci")
            }
            GameDifficulty.SFIDA -> {
                when (Random.nextInt(3)) {
                    0 -> {
                        val a = Random.nextInt(12, 26)
                        val b = Random.nextInt(3, 9)
                        CalcChallenge("$a × $b = ?", a * b, buildIntChoices(a * b, 20), "Spezza in decine e unità!")
                    }
                    1 -> {
                        val a = Random.nextInt(3, 9)
                        val b = Random.nextInt(3, 9)
                        val c = Random.nextInt(5, 25)
                        val ans = a * b + c
                        CalcChallenge("$a × $b + $c = ?", ans, buildIntChoices(ans, 10), "Prima il × poi il +")
                    }
                    else -> {
                        val a = Random.nextInt(15, 65)
                        val mult = listOf(10, 100).random()
                        val ans = a * mult
                        CalcChallenge("$a × $mult = ?", ans, buildIntChoices(ans, 50), "Aggiungi gli zeri!")
                    }
                }
            }
        }

        else -> when (difficulty) {
            GameDifficulty.FACILE -> {
                val d = Random.nextInt(2, 6)
                val q = Random.nextInt(2, 9)
                CalcChallenge("${d * q} ÷ $d = ?", q, buildIntChoices(q, 1), "Quale numero per $d?")
            }
            GameDifficulty.MEDIO -> {
                val d = Random.nextInt(4, 10)
                val q = Random.nextInt(4, 12)
                CalcChallenge("${d * q} ÷ $d = ?", q, buildIntChoices(q, 2), "Tabellina inversa del $d")
            }
            GameDifficulty.SFIDA -> {
                if (Random.nextBoolean()) {
                    val d = listOf(3, 4, 5, 6, 8).random()
                    val q = Random.nextInt(12, 26)
                    CalcChallenge("${d * q} ÷ $d = ?", q, buildIntChoices(q, 5), "Dividi prima le decine!")
                } else {
                    val q = Random.nextInt(15, 95)
                    CalcChallenge("${q * 10} ÷ 10 = ?", q, buildIntChoices(q, 5), "Togli uno zero!")
                }
            }
        }
    }
}

private fun generateSequenceChallenge(difficulty: GameDifficulty): SequenceChallenge {
    val missingIdx = Random.nextInt(1, 5)
    return when (difficulty) {
        GameDifficulty.FACILE -> {
            val step = listOf(2, 3, 5, 10).random()
            val start = Random.nextInt(2, 20)
            val seq = List(5) { start + it * step }
            val ans = seq[missingIdx]
            SequenceChallenge(
                items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                answer = ans,
                choices = buildIntChoices(ans, 1),
                ruleExplanation = "si aggiunge sempre +$step"
            )
        }
        GameDifficulty.MEDIO -> {
            if (Random.nextBoolean()) {
                val step = listOf(6, 7, 8, 12, 15, -6, -8).random()
                val start = if (step < 0) Random.nextInt(60, 120) else Random.nextInt(10, 45)
                val seq = List(5) { start + it * step }
                val ans = seq[missingIdx]
                val sign = if (step > 0) "+$step" else "$step"
                SequenceChallenge(
                    items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                    answer = ans,
                    choices = buildIntChoices(ans, 1),
                    ruleExplanation = "ogni passo è $sign"
                )
            } else {
                val start = listOf(2, 3, 4, 5).random()
                val seq = List(5) { idx -> start * (1 shl idx) }
                val ans = seq[missingIdx]
                SequenceChallenge(
                    items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                    answer = ans,
                    choices = buildIntChoices(ans, 2),
                    ruleExplanation = "si raddoppia (× 2)"
                )
            }
        }
        GameDifficulty.SFIDA -> {
            when (Random.nextInt(3)) {
                0 -> {
                    // Growing step: +d, +2d, +3d, +4d (within primary school reasoning)
                    val base = Random.nextInt(4, 15)
                    val d = listOf(2, 3, 5).random()
                    val seq = mutableListOf(base)
                    for (i in 1..4) seq += seq.last() + i * d
                    val ans = seq[missingIdx]
                    SequenceChallenge(
                        items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                        answer = ans,
                        choices = buildIntChoices(ans, 4),
                        ruleExplanation = "il salto cresce di +$d ogni volta"
                    )
                }
                1 -> {
                    // ×3 or ×2 + step
                    val start = listOf(2, 3, 4).random()
                    val seq = mutableListOf(start)
                    for (i in 1..4) seq += seq.last() * 3
                    val ans = seq[missingIdx]
                    SequenceChallenge(
                        items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                        answer = ans,
                        choices = buildIntChoices(ans, 3),
                        ruleExplanation = "si moltiplica sempre × 3"
                    )
                }
                else -> {
                    // Decreasing large step
                    val step = listOf(-15, -25, -18, 25, 35).random()
                    val start = if (step < 0) Random.nextInt(180, 320) else Random.nextInt(40, 120)
                    val seq = List(5) { start + it * step }
                    val ans = seq[missingIdx]
                    val sign = if (step > 0) "+$step" else "$step"
                    SequenceChallenge(
                        items = seq.mapIndexed { i, v -> if (i == missingIdx) null else v },
                        answer = ans,
                        choices = buildIntChoices(ans, 5),
                        ruleExplanation = "ogni salto vale $sign"
                    )
                }
            }
        }
    }
}
