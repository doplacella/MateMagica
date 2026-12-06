package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MathTopicId
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.StarGold
import com.example.ui.theme.SunnyOrange

@Composable
fun InteractiveTopicIllustration(
    topicId: MathTopicId,
    modifier: Modifier = Modifier
) {
    when (topicId) {
        MathTopicId.ADDITION -> NumberLineFrogLab(modifier)
        MathTopicId.MULTIPLICATION -> MultiplicationMatrixLab(modifier)
        MathTopicId.DIVISION -> CookieSharingLab(modifier)
        MathTopicId.FRACTIONS -> FractionPizzaLab(modifier)
        MathTopicId.GEOMETRY -> GeometryGeoboardLab(modifier)
    }
}

@Composable
private fun NumberLineFrogLab(modifier: Modifier = Modifier) {
    var startNum by remember { mutableIntStateOf(4) }
    var delta by remember { mutableIntStateOf(3) }
    var isAddition by remember { mutableStateOf(true) }

    val result = if (isAddition) (startNum + delta).coerceAtMost(15) else (startNum - delta).coerceAtLeast(0)
    val animatedPos by animateFloatAsState(
        targetValue = result.toFloat(),
        animationSpec = spring(),
        label = "frogPos"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val outlineColor = MaterialTheme.colorScheme.outline

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Salta sulla Linea dei Numeri!", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isAddition,
                        onClick = { isAddition = true },
                        label = { Text("+ Somma") }
                    )
                    FilterChip(
                        selected = !isAddition,
                        onClick = { isAddition = false },
                        label = { Text("- Togli") }
                    )
                }
            }

            // Equation display
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isAddition) "$startNum + $delta = $result" else "$startNum - $delta = $result",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }

            // Visual Canvas Number Line (0..15)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(horizontal = 8.dp)
            ) {
                val maxTick = 15
                val leftPad = 16f
                val rightPad = size.width - 16f
                val step = (rightPad - leftPad) / maxTick
                val lineY = size.height * 0.68f

                // Base line
                drawLine(
                    color = outlineColor,
                    start = Offset(leftPad, lineY),
                    end = Offset(rightPad, lineY),
                    strokeWidth = 6f
                )

                // Ticks
                for (i in 0..maxTick) {
                    val x = leftPad + i * step
                    drawLine(
                        color = if (i == startNum || i == result) primaryColor else outlineColor,
                        start = Offset(x, lineY - 12f),
                        end = Offset(x, lineY + 12f),
                        strokeWidth = if (i == result) 6f else 3f
                    )
                }

                // Jump arc from startNum to result
                val startX = leftPad + startNum * step
                val endX = leftPad + animatedPos * step
                val arcPath = Path().apply {
                    moveTo(startX, lineY - 14f)
                    quadraticTo(
                        (startX + endX) / 2f,
                        10f,
                        endX,
                        lineY - 16f
                    )
                }
                drawPath(
                    path = arcPath,
                    color = if (isAddition) secondaryColor else tertiaryColor,
                    style = Stroke(width = 6f)
                )

                // Frog token at animated position
                drawCircle(
                    color = EmeraldSuccess,
                    radius = 18f,
                    center = Offset(endX, lineY - 22f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5f,
                    center = Offset(endX - 6f, lineY - 27f)
                )
                drawCircle(
                    color = Color.White,
                    radius = 5f,
                    center = Offset(endX + 6f, lineY - 27f)
                )
            }

            // Number labels 0..15
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(0, 3, 6, 9, 12, 15).forEach { n ->
                    Text(
                        text = "$n",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepControl("Partenza: $startNum", onMinus = { if (startNum > 1) startNum-- }, onPlus = { if (startNum < 12) startNum++ })
                StepControl("Salti: $delta", onMinus = { if (delta > 1) delta-- }, onPlus = { if (delta < 8) delta++ })
            }
        }
    }
}

@Composable
private fun MultiplicationMatrixLab(modifier: Modifier = Modifier) {
    var rows by remember { mutableIntStateOf(3) }
    var cols by remember { mutableIntStateOf(4) }
    val total = rows * cols

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Costruisci il Rettangolo delle Tabelline!", style = MaterialTheme.typography.titleMedium)

            Surface(
                color = SunnyOrange.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$rows × $cols = $total",
                        style = MaterialTheme.typography.headlineMedium,
                        color = SunnyOrange
                    )
                    val repeatedSum = (1..rows).joinToString(" + ") { "$cols" }
                    Text(
                        text = "È uguale a: $repeatedSum",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Star Array Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (r in 1..rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 1..cols) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepControl("Righe: $rows", onMinus = { if (rows > 1) rows-- }, onPlus = { if (rows < 7) rows++ })
                StepControl("Colonne: $cols", onMinus = { if (cols > 1) cols-- }, onPlus = { if (cols < 8) cols++ })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CookieSharingLab(modifier: Modifier = Modifier) {
    var totalCookies by remember { mutableIntStateOf(12) }
    var friendsCount by remember { mutableIntStateOf(3) }
    val perFriend = totalCookies / friendsCount
    val remainder = totalCookies % friendsCount

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Distribuisci i Biscotti in Parti Uguali!", style = MaterialTheme.typography.titleMedium)

            Surface(
                color = EmeraldSuccess.copy(alpha = 0.16f),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$totalCookies ÷ $friendsCount = $perFriend a testa",
                        style = MaterialTheme.typography.headlineSmall,
                        color = EmeraldSuccess
                    )
                    Text(
                        text = if (remainder == 0) "Perfetto! Nessun biscotto avanza (Resto 0)."
                        else "Avanzano $remainder biscotti nel piatto (Resto $remainder)!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (friendIdx in 1..friendsCount) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .border(1.5.dp, EmeraldSuccess.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                            .padding(10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Amico $friendIdx", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "🍪".repeat(perFriend.coerceAtMost(8)),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "$perFriend biscotti",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepControl("Biscotti: $totalCookies", onMinus = { if (totalCookies > 4) totalCookies-- }, onPlus = { if (totalCookies < 24) totalCookies++ })
                StepControl("Amici: $friendsCount", onMinus = { if (friendsCount > 2) friendsCount-- }, onPlus = { if (friendsCount < 6) friendsCount++ })
            }
        }
    }
}

@Composable
private fun FractionPizzaLab(modifier: Modifier = Modifier) {
    var numerator by remember { mutableIntStateOf(3) }
    var denominator by remember { mutableIntStateOf(4) }
    val safeNumerator = numerator.coerceIn(0, denominator)

    val sliceColor = MagicCoral
    val emptyColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Taglia e Colora la Pizza delle Frazioni!", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Canvas(modifier = Modifier.size(150.dp)) {
                    val sweep = 360f / denominator
                    for (i in 0 until denominator) {
                        val startAngle = -90f + i * sweep
                        val isFilled = i < safeNumerator
                        drawArc(
                            color = if (isFilled) sliceColor else emptyColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            size = Size(size.width, size.height)
                        )
                        drawArc(
                            color = borderColor,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            size = Size(size.width, size.height),
                            style = Stroke(width = 4f)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$safeNumerator / $denominator",
                        style = MaterialTheme.typography.displayLarge,
                        color = MagicCoral
                    )
                    Text(
                        text = when {
                            safeNumerator == 0 -> "Nessuna fetta presa"
                            safeNumerator == denominator -> "Pizza intera! (1)"
                            safeNumerator * 2 == denominator -> "Esattamente la metà!"
                            else -> "$safeNumerator fette su $denominator"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepControl(
                    label = "Prese: $safeNumerator",
                    onMinus = { if (numerator > 0) numerator-- },
                    onPlus = { if (numerator < denominator) numerator++ }
                )
                StepControl(
                    label = "Fette: $denominator",
                    onMinus = {
                        if (denominator > 2) {
                            denominator--
                            if (numerator > denominator) numerator = denominator
                        }
                    },
                    onPlus = { if (denominator < 10) denominator++ }
                )
            }
        }
    }
}

@Composable
private fun GeometryGeoboardLab(modifier: Modifier = Modifier) {
    var widthUnits by remember { mutableIntStateOf(4) }
    var heightUnits by remember { mutableIntStateOf(3) }
    val perimeter = 2 * (widthUnits + heightUnits)
    val area = widthUnits * heightUnits
    val shapeName = if (widthUnits == heightUnits) "Quadrato" else "Rettangolo"

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Lavagna Magica: Perimetro e Area!", style = MaterialTheme.typography.titleMedium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = GrapePurple.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Figura", style = MaterialTheme.typography.labelMedium)
                        Text(shapeName, style = MaterialTheme.typography.titleMedium, color = GrapePurple)
                    }
                }
                Surface(
                    color = MagicIndigo.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Perimetro", style = MaterialTheme.typography.labelMedium)
                        Text("$perimeter unità", style = MaterialTheme.typography.titleMedium, color = MagicIndigo)
                    }
                }
                Surface(
                    color = EmeraldSuccess.copy(alpha = 0.14f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Area", style = MaterialTheme.typography.labelMedium)
                        Text("$area quadretti", style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess)
                    }
                }
            }

            // Grid visualization
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (r in 1..heightUnits) {
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            for (c in 1..widthUnits) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(GrapePurple.copy(alpha = 0.28f))
                                        .border(1.5.dp, GrapePurple, RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StepControl("Base: $widthUnits", onMinus = { if (widthUnits > 1) widthUnits-- }, onPlus = { if (widthUnits < 7) widthUnits++ })
                StepControl("Altezza: $heightUnits", onMinus = { if (heightUnits > 1) heightUnits-- }, onPlus = { if (heightUnits < 6) heightUnits++ })
            }
        }
    }
}

@Composable
private fun StepControl(
    label: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        KeycapButton(
            onClick = onMinus,
            ledgeHeight = 4.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(48.dp)
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Diminuisci $label")
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        KeycapButton(
            onClick = onPlus,
            ledgeHeight = 4.dp,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(48.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Aumenta $label")
        }
    }
}
