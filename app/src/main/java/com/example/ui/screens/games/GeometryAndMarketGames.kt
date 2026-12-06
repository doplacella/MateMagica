package com.example.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.KeycapButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunnyOrange
import kotlin.random.Random

private enum class GeoShapeKind {
    SQUARE,
    RECTANGLE,
    TRIANGLE,
    RIGHT_ANGLE,
    ACUTE_ANGLE,
    OBTUSE_ANGLE
}

private data class GeometryChallenge(
    val shapeKind: GeoShapeKind,
    val dimensionLabel: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

private data class MarketChallenge(
    val itemsSummary: String,
    val paidLabel: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

@Composable
fun GeometryLabGame(
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(difficulty, seed) { buildGeometryRounds(difficulty) }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Architetto Geometrico!",
            scoreCount = scoreCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.Architecture,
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GeometryDiagram(kind = current.shapeKind, color = GrapePurple)
                    Surface(
                        color = GrapePurple.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = current.dimensionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = GrapePurple,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        text = current.question,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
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
                current.options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { option ->
                            val optionIdx = current.options.indexOf(option)
                            KeycapButton(
                                onClick = {
                                    if (optionIdx == current.correctIndex) {
                                        scoreCount++
                                        combo++
                                        lastFeedback = "Bravo! ${current.explanation}"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.options[current.correctIndex]}: ${current.explanation}"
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
                                    .height(70.dp)
                                    .testTag("geo_choice_$optionIdx"),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GeometryDiagram(kind: GeoShapeKind, color: Color) {
    Canvas(modifier = Modifier.size(116.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 7f, cap = StrokeCap.Round)
        val fill = color.copy(alpha = 0.16f)
        when (kind) {
            GeoShapeKind.SQUARE -> {
                val side = w * 0.72f
                val left = (w - side) / 2f
                val top = (h - side) / 2f
                drawRect(color = fill, topLeft = Offset(left, top), size = Size(side, side))
                drawRect(color = color, topLeft = Offset(left, top), size = Size(side, side), style = stroke)
            }
            GeoShapeKind.RECTANGLE -> {
                val rw = w * 0.86f
                val rh = h * 0.54f
                val left = (w - rw) / 2f
                val top = (h - rh) / 2f
                drawRect(color = fill, topLeft = Offset(left, top), size = Size(rw, rh))
                drawRect(color = color, topLeft = Offset(left, top), size = Size(rw, rh), style = stroke)
            }
            GeoShapeKind.TRIANGLE -> {
                val path = Path().apply {
                    moveTo(w / 2f, h * 0.14f)
                    lineTo(w * 0.86f, h * 0.84f)
                    lineTo(w * 0.14f, h * 0.84f)
                    close()
                }
                drawPath(path = path, color = fill)
                drawPath(path = path, color = color, style = stroke)
            }
            GeoShapeKind.RIGHT_ANGLE -> {
                val origin = Offset(w * 0.25f, h * 0.78f)
                drawLine(color = color, start = origin, end = Offset(w * 0.25f, h * 0.22f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(color = color, start = origin, end = Offset(w * 0.82f, h * 0.78f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawRect(
                    color = MagicCoral,
                    topLeft = Offset(w * 0.25f, h * 0.62f),
                    size = Size(w * 0.16f, h * 0.16f),
                    style = Stroke(width = 4f)
                )
            }
            GeoShapeKind.ACUTE_ANGLE -> {
                val origin = Offset(w * 0.24f, h * 0.76f)
                drawLine(color = color, start = origin, end = Offset(w * 0.68f, h * 0.26f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(color = color, start = origin, end = Offset(w * 0.84f, h * 0.76f), strokeWidth = 8f, cap = StrokeCap.Round)
            }
            GeoShapeKind.OBTUSE_ANGLE -> {
                val origin = Offset(w * 0.42f, h * 0.76f)
                drawLine(color = color, start = origin, end = Offset(w * 0.14f, h * 0.30f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawLine(color = color, start = origin, end = Offset(w * 0.86f, h * 0.76f), strokeWidth = 8f, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
fun MarketChangeGame(
    difficulty: GameDifficulty,
    onBackToMenu: () -> Unit,
    onComplete: (Int, Int, Int) -> Unit
) {
    var seed by remember { mutableIntStateOf(0) }
    val rounds = remember(difficulty, seed) { List(6) { generateMarketChallenge(difficulty) } }
    var index by remember(seed) { mutableIntStateOf(0) }
    var scoreCount by remember(seed) { mutableIntStateOf(0) }
    var combo by remember(seed) { mutableIntStateOf(0) }
    var lastFeedback by remember(seed) { mutableStateOf<String?>(null) }
    var finished by remember(seed) { mutableStateOf(false) }
    val startedAt by remember(seed) { mutableLongStateOf(System.currentTimeMillis()) }

    if (finished) {
        GameFinishedView(
            title = "Campione al Mercatino!",
            scoreCount = scoreCount,
            totalCount = rounds.size,
            icon = Icons.Rounded.ShoppingBag,
            accentColor = EmeraldSuccess,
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
            accentColor = EmeraldSuccess,
            onBackToMenu = onBackToMenu
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = current.itemsSummary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MagicIndigo,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        color = SunnyOrange.copy(alpha = 0.16f),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = current.paidLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = SunnyOrange,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = current.question,
                        style = MaterialTheme.typography.titleLarge,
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
                current.options.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { option ->
                            val optionIdx = current.options.indexOf(option)
                            KeycapButton(
                                onClick = {
                                    if (optionIdx == current.correctIndex) {
                                        scoreCount++
                                        combo++
                                        lastFeedback = "Giusto! ${current.explanation}"
                                    } else {
                                        combo = 0
                                        lastFeedback = "Era ${current.options[current.correctIndex]}: ${current.explanation}"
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
                                    .testTag("market_choice_$optionIdx"),
                                shape = MaterialTheme.shapes.large
                            ) {
                                Text(option, style = MaterialTheme.typography.headlineSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildGeometryRounds(difficulty: GameDifficulty): List<GeometryChallenge> {
    val pool = when (difficulty) {
        GameDifficulty.FACILE -> listOf(
            GeometryChallenge(
                GeoShapeKind.SQUARE, "Quadrato • Lato = 3 cm",
                "Quanto misura il perimetro?",
                listOf("6 cm", "9 cm", "12 cm", "15 cm"), 2, "3 + 3 + 3 + 3 = 12 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.TRIANGLE, "Triangolo • Lati uguali = 4 cm",
                "Quanto misura il perimetro?",
                listOf("8 cm", "12 cm", "16 cm", "10 cm"), 1, "4 + 4 + 4 = 12 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.RECTANGLE, "Rettangolo • Lati 5 cm e 2 cm",
                "Quanto misura il perimetro?",
                listOf("7 cm", "10 cm", "14 cm", "12 cm"), 2, "5 + 2 + 5 + 2 = 14 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.RIGHT_ANGLE, "Angolo di 90°",
                "Come si chiama questo angolo?",
                listOf("Retto", "Acuto", "Ottuso", "Piatto"), 0, "Un angolo di 90° si chiama angolo retto"
            ),
            GeometryChallenge(
                GeoShapeKind.SQUARE, "Quadrato • Lato = 5 cm",
                "Quanti lati uguali ha?",
                listOf("2", "3", "4", "6"), 2, "Il quadrato ha sempre 4 lati uguali"
            ),
            GeometryChallenge(
                GeoShapeKind.TRIANGLE, "Figura con 3 punte",
                "Quanti angoli ha un triangolo?",
                listOf("2", "3", "4", "5"), 1, "Ogni triangolo ha 3 lati e 3 angoli"
            )
        )
        GameDifficulty.MEDIO -> listOf(
            GeometryChallenge(
                GeoShapeKind.RECTANGLE, "Rettangolo • Base 7 cm, Altezza 4 cm",
                "Qual è la sua Area?",
                listOf("11 cm²", "22 cm²", "28 cm²", "14 cm²"), 2, "Area = 7 × 4 = 28 cm²"
            ),
            GeometryChallenge(
                GeoShapeKind.SQUARE, "Quadrato • Lato = 6 cm",
                "Qual è la sua Area?",
                listOf("12 cm²", "24 cm²", "36 cm²", "30 cm²"), 2, "Area del quadrato = 6 × 6 = 36 cm²"
            ),
            GeometryChallenge(
                GeoShapeKind.TRIANGLE, "Triangolo equilatero • Lato = 8 cm",
                "Quanto vale il perimetro?",
                listOf("16 cm", "24 cm", "32 cm", "18 cm"), 1, "8 × 3 = 24 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.ACUTE_ANGLE, "Angolo minore di 90°",
                "Che tipo di angolo è?",
                listOf("Acuto", "Retto", "Ottuso", "Giro"), 0, "Minore di 90° è un angolo acuto"
            ),
            GeometryChallenge(
                GeoShapeKind.OBTUSE_ANGLE, "Angolo maggiore di 90°",
                "Che tipo di angolo è?",
                listOf("Acuto", "Retto", "Ottuso", "Nullo"), 2, "Maggiore di 90° (e < 180°) è ottuso"
            ),
            GeometryChallenge(
                GeoShapeKind.RECTANGLE, "Rettangolo • Base 9 cm, Altezza 3 cm",
                "Quanto misura il perimetro?",
                listOf("12 cm", "24 cm", "27 cm", "18 cm"), 1, "(9 + 3) × 2 = 24 cm"
            )
        )
        GameDifficulty.SFIDA -> listOf(
            GeometryChallenge(
                GeoShapeKind.SQUARE, "Quadrato • Perimetro = 36 cm",
                "Qual è la sua Area?",
                listOf("18 cm²", "36 cm²", "72 cm²", "81 cm²"), 3, "Lato = 36 ÷ 4 = 9 cm, Area = 9 × 9 = 81 cm²"
            ),
            GeometryChallenge(
                GeoShapeKind.RECTANGLE, "Rettangolo • Area = 54 cm², Base = 9 cm",
                "Quanto misura l'altezza?",
                listOf("5 cm", "6 cm", "7 cm", "8 cm"), 1, "Altezza = 54 ÷ 9 = 6 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.TRIANGLE, "Triangolo isoscele • Base 6 cm, Perimetro 20 cm",
                "Quanto misura ciascun lato obliquo?",
                listOf("6 cm", "7 cm", "8 cm", "14 cm"), 1, "(20 - 6) ÷ 2 = 7 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.RECTANGLE, "Campo largo 2 m e lungo 5 m",
                "Quanti centimetri misura il lato da 2 m?",
                listOf("20 cm", "200 cm", "2000 cm", "100 cm"), 1, "1 metro = 100 cm, quindi 2 m = 200 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.SQUARE, "Quadrato • Area = 49 cm²",
                "Quanto misura il suo perimetro?",
                listOf("14 cm", "21 cm", "28 cm", "35 cm"), 2, "Lato = 7 cm (7×7=49), Perimetro = 7 × 4 = 28 cm"
            ),
            GeometryChallenge(
                GeoShapeKind.RIGHT_ANGLE, "Somma di due angoli retti (90° + 90°)",
                "Che angolo formano insieme?",
                listOf("Angolo acuto (45°)", "Angolo retto (90°)", "Angolo piatto (180°)", "Angolo giro (360°)"),
                2, "90° + 90° = 180°, l'angolo piatto"
            )
        )
    }
    return pool.shuffled().take(6)
}

private fun generateMarketChallenge(difficulty: GameDifficulty): MarketChallenge {
    return when (difficulty) {
        GameDifficulty.FACILE -> {
            val a = Random.nextInt(2, 6)
            val b = Random.nextInt(1, 5)
            val total = a + b
            val paid = 10
            val change = paid - total
            val choices = buildIntChoices(change, 1).map { "$it €" }
            MarketChallenge(
                itemsSummary = "🎒 Matita ($a €) + Quaderno ($b €)",
                paidLabel = "Paghi con una banconota da $paid €",
                question = "Quanto ricevi di resto?",
                options = choices,
                correctIndex = choices.indexOf("$change €"),
                explanation = "Spesa $a + $b = $total €. Resto $paid - $total = $change €"
            )
        }
        GameDifficulty.MEDIO -> {
            val a = Random.nextInt(6, 15)
            val b = Random.nextInt(4, 12)
            val total = a + b
            val paid = if (total < 20) 20 else 50
            val change = paid - total
            val choices = buildIntChoices(change, 1).map { "$it €" }
            MarketChallenge(
                itemsSummary = "📚 Libro ($a €) + Astuccio ($b €)",
                paidLabel = "Paghi con $paid €",
                question = "Quanto ricevi di resto?",
                options = choices,
                correctIndex = choices.indexOf("$change €"),
                explanation = "Spesa $a + $b = $total €. Resto $paid - $total = $change €"
            )
        }
        GameDifficulty.SFIDA -> {
            if (Random.nextBoolean()) {
                // Multi-quantity shopping
                val qty = Random.nextInt(2, 5)
                val unit = Random.nextInt(3, 7)
                val extra = Random.nextInt(4, 11)
                val total = qty * unit + extra
                val paid = if (total < 20) 20 else 50
                val change = paid - total
                val choices = buildIntChoices(change, 1).map { "$it €" }
                MarketChallenge(
                    itemsSummary = "🖍️ $qty scatole da $unit € + Zainetto da $extra €",
                    paidLabel = "Paghi con $paid €",
                    question = "Qual è il resto esatto?",
                    options = choices,
                    correctIndex = choices.indexOf("$change €"),
                    explanation = "$qty × $unit + $extra = $total €. Resto: $paid - $total = $change €"
                )
            } else {
                // Half-euro cents (.50) within primary school decimals
                val halfUnitsA = Random.nextInt(5, 14) // 2.50 to 6.50
                val halfUnitsB = Random.nextInt(4, 11) // 2.00 to 5.00
                val centsA = halfUnitsA * 50
                val centsB = halfUnitsB * 50
                val totalCents = centsA + centsB
                val paidCents = 2000 // 20.00 €
                val changeCents = paidCents - totalCents
                val correctStr = formatEuroCents(changeCents)
                val set = mutableSetOf(changeCents)
                while (set.size < 4) {
                    val delta = listOf(-150, -100, -50, 50, 100, 150).random()
                    val c = (changeCents + delta).coerceIn(50, 1900)
                    set.add(c)
                }
                val options = set.shuffled().map { formatEuroCents(it) }
                MarketChallenge(
                    itemsSummary = "🍦 Gelato (${formatEuroCents(centsA)}) + Merenda (${formatEuroCents(centsB)})",
                    paidLabel = "Paghi con 20,00 €",
                    question = "Quanto ricevi di resto?",
                    options = options,
                    correctIndex = options.indexOf(correctStr),
                    explanation = "Totale ${formatEuroCents(totalCents)}. Resto: $correctStr"
                )
            }
        }
    }
}

private fun formatEuroCents(cents: Int): String {
    val euros = cents / 100
    val rem = cents % 100
    val remStr = if (rem < 10) "0$rem" else "$rem"
    return "$euros,$remStr €"
}
