package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.MathCurriculum
import com.example.model.MathTopicId
import com.example.ui.components.GufettoCloudBubble
import com.example.ui.components.GufettoCloudStyle
import com.example.ui.components.KeycapButton
import com.example.ui.components.KeycapOutlinedButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.StarGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    topicId: MathTopicId,
    onBack: () -> Unit,
    onQuizFinished: (correct: Int, total: Int, durationSec: Int, onBadgesUnlocked: (List<String>) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val topic = remember(topicId) { MathCurriculum.topicById(topicId) }
    var sessionSeed by remember(topicId) { mutableIntStateOf(0) }
    val questions = remember(topicId, sessionSeed) {
        MathCurriculum.questionsForTopic(topicId, limit = 5)
    }

    var currentIndex by remember(sessionSeed) { mutableIntStateOf(0) }
    var selectedOption by remember(sessionSeed) { mutableStateOf<Int?>(null) }
    var correctCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var showHint by remember(sessionSeed) { mutableStateOf(false) }
    var isFinished by remember(sessionSeed) { mutableStateOf(false) }
    var unlockedBadges by remember(sessionSeed) { mutableStateOf<List<String>>(emptyList()) }
    val startTimeMillis by remember(sessionSeed) { mutableLongStateOf(System.currentTimeMillis()) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0.dp),
        topBar = {
            TopAppBar(
                title = { Text("Test: ${topic.title}") },
                windowInsets = WindowInsets(0.dp),
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Esci dal test")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isFinished) {
            val total = questions.size.coerceAtLeast(1)
            val pct = (correctCount * 100) / total
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Surface(
                    color = StarGold.copy(alpha = 0.18f),
                    shape = CircleShape,
                    modifier = Modifier.size(96.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = StarGold,
                        modifier = Modifier.padding(20.dp)
                    )
                }

                Text(
                    text = when {
                        pct >= 80 -> "Fantastico! Sei un campione!"
                        pct >= 60 -> "Ottimo lavoro! Continua così!"
                        else -> "Bravo per l'impegno! Riprova dopo un ripasso!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "$correctCount su $total risposte esatte ($pct%)",
                            style = MaterialTheme.typography.titleLarge,
                            color = topic.accentColor
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Risultati salvati nel tuo cruscotto e sul cloud!",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                if (unlockedBadges.isNotEmpty()) {
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.15f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🎉 Nuovo Trofeo Sbloccato! Controlla la sezione Premi!",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldSuccess,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }

                KeycapButton(
                    onClick = { sessionSeed++ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("retry_quiz_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Fai un altro Test")
                }

                KeycapOutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Torna all'argomento")
                }
            }
        } else {
            val question = questions[currentIndex]
            val answered = selectedOption != null
            val isCorrect = selectedOption == question.correctIndex

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Progress Header
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Domanda ${currentIndex + 1} di ${questions.size}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            text = "Corrette: $correctCount",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldSuccess
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (currentIndex + 1).toFloat() / questions.size.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = topic.accentColor
                    )
                }

                // Question Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = topic.accentColor.copy(alpha = 0.14f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = "${question.difficultyGrade}ª Primaria" +
                                    if (question.difficultyGrade >= 4) " • Sfida" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = topic.accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        TextButton(
                            onClick = { showHint = !showHint },
                            modifier = Modifier.testTag("quiz_hint_button")
                        ) {
                            Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = StarGold)
                            Spacer(Modifier.width(6.dp))
                            Text(if (showHint) "Nascondi suggerimento" else "Serve un aiuto da Gufetto?")
                        }
                        AnimatedVisibility(visible = showHint) {
                            GufettoCloudBubble(
                                title = "Aiuto di Gufetto",
                                style = GufettoCloudStyle.SUNNY_GOLD,
                                avatarSize = 48.dp
                            ) { textColor, _ ->
                                Text(
                                    text = question.visualHint,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textColor
                                )
                            }
                        }
                    }
                }

                // Answer Options (Minimum 56dp height for kids accessibility)
                question.options.forEachIndexed { index, optionText ->
                    val bgColor = when {
                        !answered -> MaterialTheme.colorScheme.surfaceVariant
                        index == question.correctIndex -> EmeraldSuccess.copy(alpha = 0.22f)
                        index == selectedOption -> MagicCoral.copy(alpha = 0.22f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
                    val contentColor = when {
                        !answered -> MaterialTheme.colorScheme.onSurface
                        index == question.correctIndex -> EmeraldSuccess
                        index == selectedOption -> MagicCoral
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    KeycapButton(
                        onClick = {
                            if (!answered) {
                                selectedOption = index
                                if (index == question.correctIndex) {
                                    correctCount++
                                }
                            }
                        },
                        containerColor = bgColor,
                        contentColor = contentColor,
                        borderColor = if (!answered) MaterialTheme.colorScheme.outline.copy(alpha = 0.7f) else contentColor.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .testTag("quiz_option_$index")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.Unspecified
                            )
                            if (answered && index == question.correctIndex) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Risposta corretta")
                            }
                        }
                    }
                }

                // Explanation & Next Button
                AnimatedVisibility(visible = answered) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = if (isCorrect) EmeraldSuccess.copy(alpha = 0.14f) else MagicCoral.copy(alpha = 0.14f),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (isCorrect) "Esatto! 🌟" else "Quasi! Ecco perché:",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isCorrect) EmeraldSuccess else MagicCoral
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        KeycapButton(
                            onClick = {
                                if (currentIndex + 1 < questions.size) {
                                    currentIndex++
                                    selectedOption = null
                                    showHint = false
                                } else {
                                    val duration = ((System.currentTimeMillis() - startTimeMillis) / 1000L)
                                        .toInt()
                                        .coerceAtLeast(1)
                                    isFinished = true
                                    onQuizFinished(correctCount, questions.size, duration) { badges ->
                                        unlockedBadges = badges
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("quiz_next_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                if (currentIndex + 1 < questions.size) "Prossima Domanda" else "Vedi Risultato",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
