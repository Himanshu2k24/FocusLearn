package com.focuslearn.app.ui.vocab

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.data.local.entity.VocabWordEntity
import com.focuslearn.app.di.AppContainer
import kotlinx.coroutines.launch

private data class QuizQuestion(
    val word: VocabWordEntity,
    val options: List<String>,
    val correctIndex: Int
)

@Composable
fun VocabQuizScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val allWords by container.vocabRepository.allWords.collectAsStateWithLifecycle(initialValue = emptyList())
    var todayDayNumber by remember { mutableIntStateOf(1) }

    LaunchedEffect(Unit) {
        todayDayNumber = container.vocabRepository.getTodayDayNumber()
    }

    val questions = remember(allWords, todayDayNumber) {
        if (allWords.size < 4) return@remember emptyList()
        val targetWords = allWords.filter { it.dayNumber == todayDayNumber }.ifEmpty { allWords.take(10) }
        targetWords.map { target ->
            val distractors = allWords
                .filter { it.id != target.id }
                .shuffled()
                .take(3)
                .map { it.hindiMeaning }
            val allOptions = (distractors + target.hindiMeaning).shuffled()
            QuizQuestion(
                word = target,
                options = allOptions,
                correctIndex = allOptions.indexOf(target.hindiMeaning)
            )
        }
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text("Daily Vocabulary Quiz", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(Modifier.height(12.dp))

        if (questions.isEmpty()) {
            Text("Loading quiz questions...", style = MaterialTheme.typography.bodyLarge)
            return@Column
        }

        if (finished) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height(48.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Quiz Complete!", style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Your Score: $score / ${questions.size}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (score >= (questions.size * 0.8)) "Excellent recall! Keep the streak alive."
                        else "Review the missed words using spaced repetition.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back to Vocabulary")
                    }
                }
            }
            return@Column
        }

        val current = questions[currentIndex]
        LinearProgressIndicator(
            progress = { (currentIndex + 1).toFloat() / questions.size },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Question ${currentIndex + 1} of ${questions.size} • Score: $score",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("Select the correct Hindi meaning:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Text(current.word.word, style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                Text(current.word.phonetic, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Text(current.word.englishMeaning, style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(Modifier.height(16.dp))

        current.options.forEachIndexed { idx, optionText ->
            val isSelected = selectedOption == idx
            val isCorrect = idx == current.correctIndex
            val showAnswer = selectedOption != null

            val buttonContent: @Composable () -> Unit = {
                Text(optionText, modifier = Modifier.padding(vertical = 4.dp))
            }

            if (showAnswer && (isCorrect || isSelected)) {
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    enabled = false
                ) {
                    val prefix = if (isCorrect) "✓ " else "✗ "
                    Text("$prefix$optionText")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        if (selectedOption == null) {
                            selectedOption = idx
                            val correct = idx == current.correctIndex
                            if (correct) score++
                            scope.launch {
                                container.vocabRepository.reviewWord(
                                    current.word,
                                    if (correct) 4 else 1
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    buttonContent()
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (selectedOption != null) {
            Button(
                onClick = {
                    if (currentIndex + 1 < questions.size) {
                        currentIndex++
                        selectedOption = null
                    } else {
                        finished = true
                        scope.launch {
                            container.vocabRepository.recordQuizAttempt(score, questions.size)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (currentIndex + 1 < questions.size) "Next Question" else "Finish & Save Score")
            }
        }
    }
}
