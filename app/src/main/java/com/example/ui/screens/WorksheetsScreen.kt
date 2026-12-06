package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.PrintableWorksheet
import com.example.model.WorksheetDoodleTheme
import com.example.model.WorksheetExercise
import com.example.model.WorksheetFigure
import com.example.model.WorksheetFigureType
import com.example.model.WorksheetGenerator
import com.example.model.WorksheetSourceId
import com.example.model.WorksheetSourceKind
import com.example.print.WorksheetPdfPrinter
import com.example.ui.components.KeycapButton
import com.example.ui.components.KeycapOutlinedButton
import com.example.ui.screens.games.DifficultySelectorRow
import com.example.ui.screens.games.GameDifficulty
import com.example.ui.theme.LightOnSurface
import com.example.ui.theme.LightOnSurfaceVariant
import com.example.ui.theme.LightOutline
import com.example.ui.theme.LightSurface
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.MagicIndigoDark
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorksheetsScreen(
    studentName: String?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedKind by remember { mutableStateOf(WorksheetSourceKind.TOPIC) }
    var selectedSource by remember { mutableStateOf(WorksheetSourceId.TOPIC_ADDITION) }
    var difficulty by remember { mutableStateOf(GameDifficulty.MEDIO) }
    var includeAnswerKey by remember { mutableStateOf(true) }
    var seedCounter by remember { mutableIntStateOf(1) }

    val availableSources = remember(selectedKind) {
        WorksheetSourceId.entries.filter { it.kind == selectedKind }
    }

    val worksheet = remember(selectedSource, difficulty, seedCounter) {
        WorksheetGenerator.generate(
            source = selectedSource,
            difficulty = difficulty,
            seedNumber = seedCounter * 137 + selectedSource.ordinal * 19
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text("Schede da Stampare") },
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("worksheets_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Torna indietro"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Scegli Argomento o Mini Gioco",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedKind == WorksheetSourceKind.TOPIC,
                            onClick = {
                                selectedKind = WorksheetSourceKind.TOPIC
                                selectedSource = WorksheetSourceId.TOPIC_ADDITION
                            },
                            label = { Text("Argomenti (5)") },
                            modifier = Modifier.testTag("worksheet_kind_topics")
                        )
                        FilterChip(
                            selected = selectedKind == WorksheetSourceKind.GAME,
                            onClick = {
                                selectedKind = WorksheetSourceKind.GAME
                                selectedSource = WorksheetSourceId.GAME_STAR_CATCHER
                            },
                            label = { Text("Mini Giochi (6)") },
                            modifier = Modifier.testTag("worksheet_kind_games")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableSources.forEach { source ->
                            FilterChip(
                                selected = selectedSource == source,
                                onClick = { selectedSource = source },
                                label = { Text(source.title) },
                                modifier = Modifier.testTag("worksheet_source_${source.id}")
                            )
                        }
                    }

                    Text(
                        text = "Difficoltà:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    DifficultySelectorRow(
                        selected = difficulty,
                        onSelect = { difficulty = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Includi pagina soluzioni",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Aggiunge una seconda pagina per correggere facilmente",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = includeAnswerKey,
                            onCheckedChange = { includeAnswerKey = it },
                            modifier = Modifier.testTag("worksheet_answers_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KeycapOutlinedButton(
                            onClick = { seedCounter++ },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("worksheet_regenerate_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Rounded.Casino, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Nuova Casuale")
                        }
                        KeycapButton(
                            onClick = {
                                WorksheetPdfPrinter.printWorksheet(
                                    context = context,
                                    worksheet = worksheet,
                                    studentName = studentName,
                                    includeAnswerKey = includeAnswerKey
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("worksheet_print_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Rounded.Print, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Stampa / PDF")
                        }
                    }
                }
            }

            Text(
                text = "Anteprima Scheda da Stampare e Colorare",
                style = MaterialTheme.typography.titleMedium
            )

            WorksheetCloudPreview(
                worksheet = worksheet,
                studentName = studentName
            )

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WorksheetCloudPreview(
    worksheet: PrintableWorksheet,
    studentName: String?
) {
    // Paper preview is always white with dark ink so it accurately mirrors the printed sheet
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .drawBehind {
                val pad = 10.dp.toPx()
                val bump = 9.dp.toPx()
                val left = pad
                val top = pad
                val right = size.width - pad
                val bottom = size.height - pad
                val hBumps = 16
                val vBumps = 22

                val path = Path().apply {
                    moveTo(left, top)
                    val hStep = (right - left) / hBumps
                    for (i in 0 until hBumps) {
                        val x1 = left + i * hStep
                        val x2 = x1 + hStep
                        quadraticTo((x1 + x2) / 2f, top - bump, x2, top)
                    }
                    val vStep = (bottom - top) / vBumps
                    for (i in 0 until vBumps) {
                        val y1 = top + i * vStep
                        val y2 = y1 + vStep
                        quadraticTo(right + bump, (y1 + y2) / 2f, right, y2)
                    }
                    for (i in 0 until hBumps) {
                        val x1 = right - i * hStep
                        val x2 = x1 - hStep
                        quadraticTo((x1 + x2) / 2f, bottom + bump, x2, bottom)
                    }
                    for (i in 0 until vBumps) {
                        val y1 = bottom - i * vStep
                        val y2 = y1 - vStep
                        quadraticTo(left - bump, (y1 + y2) / 2f, left, y2)
                    }
                    close()
                }
                drawPath(path = path, color = LightSurface)
                drawPath(path = path, color = MagicIndigoDark, style = Stroke(width = 2.4.dp.toPx()))
            }
            .padding(24.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // App Logo & Sheet Header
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
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "Logo MateMagica",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, MagicIndigoDark, RoundedCornerShape(12.dp))
                    )
                    Column {
                        Text(
                            text = "MateMagica",
                            style = MaterialTheme.typography.titleLarge,
                            color = MagicIndigoDark,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Scheda da Stampare e Colorare • #${worksheet.seedNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = LightOnSurfaceVariant
                        )
                    }
                }
                ColorableThemeIcon(theme = worksheet.source.doodleTheme)
            }

            Text(
                text = "Nome: ${studentName?.takeIf { it.isNotBlank() } ?: "___________"}   •   Classe: ____ Primaria   •   Data: ____/____",
                style = MaterialTheme.typography.bodySmall,
                color = LightOnSurface
            )

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.5.dp, MagicIndigo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${worksheet.title} (${worksheet.difficulty.label} • ${worksheet.difficulty.gradeHint} Primaria)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MagicIndigoDark,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = worksheet.instructions,
                        style = MaterialTheme.typography.bodySmall,
                        color = LightOnSurfaceVariant
                    )
                }
            }

            worksheet.exercises.forEach { ex ->
                PreviewExerciseRow(ex = ex)
            }

            // Colorable stars footer
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.2.dp, MagicIndigo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Angolo Colora & Premi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MagicIndigoDark
                    )
                    Text(
                        text = worksheet.coloringPrompt,
                        style = MaterialTheme.typography.bodySmall,
                        color = LightOnSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) {
                            OutlineStarIcon()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewExerciseRow(ex: WorksheetExercise) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, LightOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .border(1.5.dp, MagicIndigoDark, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${ex.number}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MagicIndigoDark,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = ex.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = LightOnSurface,
                modifier = Modifier.weight(1f)
            )
            if (ex.figure.type != WorksheetFigureType.NONE) {
                PreviewColorableFigure(figure = ex.figure)
            }
            if (ex.answerSpaceHint.isNotBlank()) {
                Text(
                    text = ex.answerSpaceHint,
                    style = MaterialTheme.typography.labelLarge,
                    color = LightOnSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun PreviewColorableFigure(figure: WorksheetFigure) {
    Canvas(modifier = Modifier.size(width = 64.dp, height = 30.dp)) {
        val stroke = Stroke(width = 1.6.dp.toPx())
        when (figure.type) {
            WorksheetFigureType.FRACTION_BAR -> {
                val parts = figure.denominator.coerceIn(2, 10)
                val pw = size.width / parts
                val bh = 18.dp.toPx()
                val top = (size.height - bh) / 2f
                for (i in 0 until parts) {
                    if (i < figure.numerator) {
                        drawRect(LightOutline.copy(alpha = 0.6f), Offset(i * pw, top), Size(pw, bh))
                    }
                    drawRect(LightOnSurface, Offset(i * pw, top), Size(pw, bh), style = stroke)
                }
            }
            WorksheetFigureType.SQUARE -> {
                val s = 24.dp.toPx()
                drawRect(LightOnSurface, Offset((size.width - s) / 2f, (size.height - s) / 2f), Size(s, s), style = stroke)
            }
            WorksheetFigureType.RECTANGLE -> {
                val rw = 36.dp.toPx()
                val rh = 20.dp.toPx()
                drawRect(LightOnSurface, Offset((size.width - rw) / 2f, (size.height - rh) / 2f), Size(rw, rh), style = stroke)
            }
            WorksheetFigureType.TRIANGLE -> {
                val cx = size.width / 2f
                val path = Path().apply {
                    moveTo(cx, 3.dp.toPx())
                    lineTo(cx + 15.dp.toPx(), size.height - 3.dp.toPx())
                    lineTo(cx - 15.dp.toPx(), size.height - 3.dp.toPx())
                    close()
                }
                drawPath(path, LightOnSurface, style = stroke)
            }
            WorksheetFigureType.RIGHT_ANGLE -> {
                val x = size.width * 0.3f
                val b = size.height - 4.dp.toPx()
                drawLine(LightOnSurface, Offset(x, 4.dp.toPx()), Offset(x, b), strokeWidth = 1.8.dp.toPx())
                drawLine(LightOnSurface, Offset(x, b), Offset(x + 24.dp.toPx(), b), strokeWidth = 1.8.dp.toPx())
                drawRect(LightOnSurface, Offset(x, b - 8.dp.toPx()), Size(8.dp.toPx(), 8.dp.toPx()), style = stroke)
            }
            WorksheetFigureType.NONE -> Unit
        }
    }
}

@Composable
private fun ColorableThemeIcon(theme: WorksheetDoodleTheme) {
    Canvas(modifier = Modifier.size(36.dp)) {
        val stroke = Stroke(width = 1.6.dp.toPx())
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (theme) {
            WorksheetDoodleTheme.STARS -> {
                val path = starPath(cx, cy, 14.dp.toPx())
                drawPath(path, LightOnSurface, style = stroke)
            }
            WorksheetDoodleTheme.PIZZA -> {
                val r = 13.dp.toPx()
                drawCircle(LightOnSurface, radius = r, center = Offset(cx, cy), style = stroke)
                drawLine(LightOnSurface, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.4.dp.toPx())
                drawLine(LightOnSurface, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.4.dp.toPx())
            }
            WorksheetDoodleTheme.SHAPES -> {
                drawRect(LightOnSurface, Offset(4.dp.toPx(), 8.dp.toPx()), Size(14.dp.toPx(), 14.dp.toPx()), style = stroke)
                val tri = Path().apply {
                    moveTo(25.dp.toPx(), 6.dp.toPx())
                    lineTo(33.dp.toPx(), 24.dp.toPx())
                    lineTo(17.dp.toPx(), 24.dp.toPx())
                    close()
                }
                drawPath(tri, LightOnSurface, style = stroke)
            }
            WorksheetDoodleTheme.COINS -> {
                drawCircle(LightOnSurface, radius = 9.dp.toPx(), center = Offset(cx - 4.dp.toPx(), cy), style = stroke)
                drawCircle(LightOnSurface, radius = 7.dp.toPx(), center = Offset(cx + 6.dp.toPx(), cy + 3.dp.toPx()), style = stroke)
            }
            WorksheetDoodleTheme.CLOUDS -> {
                drawRoundRect(
                    color = LightOnSurface,
                    topLeft = Offset(4.dp.toPx(), 11.dp.toPx()),
                    size = Size(28.dp.toPx(), 16.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                    style = stroke
                )
            }
        }
    }
}

@Composable
private fun OutlineStarIcon() {
    Canvas(modifier = Modifier.size(24.dp)) {
        drawPath(
            path = starPath(size.width / 2f, size.height / 2f, 10.dp.toPx()),
            color = LightOnSurface,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

private fun starPath(cx: Float, cy: Float, outerR: Float): Path {
    val innerR = outerR * 0.45f
    return Path().apply {
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = Math.toRadians((i * 36 - 90).toDouble())
            val x = cx + (r * cos(angle)).toFloat()
            val y = cy + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}
