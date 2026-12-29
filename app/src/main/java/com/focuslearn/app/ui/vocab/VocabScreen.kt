package com.focuslearn.app.ui.vocab

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.data.local.entity.VocabWordEntity
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.domain.model.VocabStatus
import kotlinx.coroutines.launch
import java.util.Locale

private enum class VocabFilter(val label: String) {
    TODAY("Today (10)"),
    REVISION("Revision Due"),
    FAVORITES("Favourites"),
    LEARNED("Learned"),
    DIFFICULT("Difficult")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VocabScreen(
    container: AppContainer,
    onOpenQuiz: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedFilter by remember { mutableStateOf(VocabFilter.TODAY) }
    var todayDayNumber by remember { mutableIntStateOf(1) }

    val allWords by container.vocabRepository.allWords.collectAsStateWithLifecycle(initialValue = emptyList())
    val dueWords by container.vocabRepository.observeDueWords().collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(Unit) {
        container.vocabRepository.ensureSeeded()
        todayDayNumber = container.vocabRepository.getTodayDayNumber()
    }

    // Android native TextToSpeech for word pronunciation
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
        }
    }

    val speakWord: (String) -> Unit = { word ->
        tts?.speak(word, TextToSpeech.QUEUE_FLUSH, null, "vocab_$word")
    }

    val displayedWords = remember(allWords, dueWords, selectedFilter, todayDayNumber) {
        when (selectedFilter) {
            VocabFilter.TODAY -> allWords.filter { it.dayNumber == todayDayNumber }
            VocabFilter.REVISION -> dueWords
            VocabFilter.FAVORITES -> allWords.filter { it.isFavorite }
            VocabFilter.LEARNED -> allWords.filter { it.status == VocabStatus.LEARNED }
            VocabFilter.DIFFICULT -> allWords.filter { it.status == VocabStatus.DIFFICULT }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Daily Vocabulary", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Day $todayDayNumber • 10 curated words with Hindi meaning & SM-2 revision",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = onOpenQuiz) {
                    Icon(Icons.Default.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Quiz")
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VocabFilter.entries.forEach { filter ->
                    val label = when (filter) {
                        VocabFilter.REVISION -> "${filter.label} (${dueWords.size})"
                        else -> filter.label
                    }
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (displayedWords.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No words here yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (selectedFilter) {
                                VocabFilter.REVISION -> "Great job! No spaced-repetition reviews are due right now."
                                VocabFilter.FAVORITES -> "Tap the heart icon on any word to save it for quick revision."
                                VocabFilter.LEARNED -> "Review today's words and mark them Learned."
                                VocabFilter.DIFFICULT -> "Words you rate Hard/Again appear here."
                                VocabFilter.TODAY -> "Loading vocabulary bank..."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(displayedWords, key = { it.id }) { word ->
                VocabWordCard(
                    word = word,
                    onSpeak = { speakWord(word.word) },
                    onToggleFavorite = {
                        scope.launch { container.vocabRepository.toggleFavorite(word) }
                    },
                    onReview = { quality ->
                        scope.launch { container.vocabRepository.reviewWord(word, quality) }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VocabWordCard(
    word: VocabWordEntity,
    onSpeak: () -> Unit,
    onToggleFavorite: () -> Unit,
    onReview: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(word.word, style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            word.partOfSpeech,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        word.phonetic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onSpeak) {
                    Icon(Icons.Default.VolumeUp, contentDescription = "Pronounce", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (word.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favourite",
                        tint = if (word.isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(6.dp))
            Text(word.englishMeaning, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            Text(
                word.hindiMeaning,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )

            if (word.status != VocabStatus.NEW) {
                Spacer(Modifier.height(6.dp))
                val (badgeText, badgeColor) = when (word.status) {
                    VocabStatus.LEARNED -> "Learned • Next in ${word.intervalDays}d" to MaterialTheme.colorScheme.secondary
                    VocabStatus.DIFFICULT -> "Difficult • Review tomorrow" to MaterialTheme.colorScheme.error
                    else -> "Learning • Next in ${word.intervalDays}d" to MaterialTheme.colorScheme.primary
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (word.status == VocabStatus.DIFFICULT) Icons.Default.Warning else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(badgeText, style = MaterialTheme.typography.labelMedium, color = badgeColor)
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(Modifier.padding(top = 12.dp)) {
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Text("Synonyms", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(word.synonyms, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Antonyms", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                    Text(word.antonyms, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Example", style = MaterialTheme.typography.labelLarge)
                    Text(word.exampleEn, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic)
                    Text(word.exampleHi, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(Modifier.height(12.dp))
                    Text("Spaced Repetition Rating (SM-2)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onReview(1) }) { Text("Difficult") }
                        AssistChip(onClick = { onReview(3) }, label = { Text("Hard") })
                        AssistChip(onClick = { onReview(4) }, label = { Text("Good") })
                        Button(onClick = { onReview(5) }) { Text("Mastered") }
                    }
                }
            }
        }
    }
}
