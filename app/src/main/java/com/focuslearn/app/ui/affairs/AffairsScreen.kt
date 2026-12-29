package com.focuslearn.app.ui.affairs

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.data.local.entity.CurrentAffairsEntity
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.domain.model.AffairsCategory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AffairsScreen(container: AppContainer) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allArticles by container.currentAffairsRepository.allArticles.collectAsStateWithLifecycle(initialValue = emptyList())
    var selectedCategory by remember { mutableStateOf(AffairsCategory.ALL) }
    var showBookmarkedOnly by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var lastSyncMillis by remember { mutableStateOf(container.currentAffairsRepository.getLastSyncMillis()) }

    LaunchedEffect(Unit) {
        container.currentAffairsRepository.ensureSeeded()
    }

    val filteredArticles = remember(allArticles, selectedCategory, showBookmarkedOnly) {
        allArticles.filter { article ->
            val categoryMatch = selectedCategory == AffairsCategory.ALL || article.category == selectedCategory.name
            val bookmarkMatch = !showBookmarkedOnly || article.isBookmarked
            categoryMatch && bookmarkMatch
        }
    }

    val formattedLastUpdated = remember(lastSyncMillis) {
        if (lastSyncMillis <= 0L) {
            "Verified Offline Reference"
        } else {
            val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.ENGLISH)
            "Updated ${fmt.format(Date(lastSyncMillis))}"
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
                    Text("Daily Current Affairs", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "SSC • Railway • Banking • Bihar Govt  |  $formattedLastUpdated",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = {
                        if (isSyncing) return@IconButton
                        isSyncing = true
                        scope.launch {
                            val result = container.currentAffairsRepository.syncLatestAffairs()
                            lastSyncMillis = container.currentAffairsRepository.getLastSyncMillis()
                            isSyncing = false
                            val msg = when {
                                result.items.isNotEmpty() -> "Synced ${result.items.size} items from ${result.sourceDescription}"
                                result.errorMessage != null -> "Offline: ${result.errorMessage}"
                                else -> "Already up to date."
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    }
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = "Sync Latest News")
                    }
                }
            }
        }

        // Category horizontal filter chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = showBookmarkedOnly,
                    onClick = { showBookmarkedOnly = !showBookmarkedOnly },
                    label = { Text("Saved") },
                    leadingIcon = {
                        Icon(
                            imageVector = if (showBookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                AffairsCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat && !showBookmarkedOnly,
                        onClick = {
                            selectedCategory = cat
                            showBookmarkedOnly = false
                        },
                        label = { Text(cat.displayName) }
                    )
                }
            }
        }

        if (filteredArticles.isEmpty()) {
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
                        Text("No news items in this filter", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Tap Refresh to fetch verified official updates or clear the filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredArticles, key = { it.id }) { article ->
                AffairsCard(
                    article = article,
                    onToggleBookmark = {
                        scope.launch { container.currentAffairsRepository.toggleBookmark(article) }
                    },
                    onSelectOption = { idx ->
                        scope.launch { container.currentAffairsRepository.answerMcq(article, idx) }
                    },
                    onOpenSource = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.sourceUrl))
                            context.startActivity(intent)
                        }.onFailure {
                            Toast.makeText(context, "Could not open source link.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AffairsCard(
    article: CurrentAffairsEntity,
    onToggleBookmark: () -> Unit,
    onSelectOption: (Int) -> Unit,
    onOpenSource: () -> Unit
) {
    var showHindi by remember { mutableStateOf(false) }
    var showMcq by remember { mutableStateOf(false) }
    val options = remember(article.mcqOptions) {
        article.mcqOptions.split("|").filter { it.isNotBlank() }
    }
    val categoryLabel = remember(article.category) {
        runCatching { AffairsCategory.valueOf(article.category).displayName }.getOrDefault(article.category)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        article.publishedDate,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (article.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (article.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(article.title, style = MaterialTheme.typography.titleMedium)

            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                article.examTags.split("|").filter { it.isNotBlank() }.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            tag,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (showHindi) "सरल हिंदी सारांश" else "Simple English Summary",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = { showHindi = !showHindi }) {
                    Text(if (showHindi) "Show English" else "हिंदी में पढ़ें")
                }
            }
            Text(
                text = if (showHindi) article.summaryHi else article.summaryEn,
                style = MaterialTheme.typography.bodyMedium
            )

            if (article.keyFacts.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(10.dp)) {
                        Text(
                            "Key Facts, Dates & Stats",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            article.keyFacts,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(
                    onClick = { showMcq = !showMcq },
                    label = {
                        Text(
                            if (article.userSelectedOption != null) "MCQ Answered"
                            else if (showMcq) "Hide MCQ" else "Practice MCQ"
                        )
                    }
                )
                TextButton(onClick = onOpenSource) {
                    Text(article.sourceName)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }

            AnimatedVisibility(visible = showMcq && options.isNotEmpty()) {
                Column(Modifier.padding(top = 8.dp)) {
                    HorizontalDivider()
                    Spacer(Modifier.height(10.dp))
                    Text(article.mcqQuestion, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    options.forEachIndexed { idx, opt ->
                        val answered = article.userSelectedOption != null
                        val isCorrect = idx == article.mcqCorrectIndex
                        val isSelected = article.userSelectedOption == idx
                        OutlinedButton(
                            onClick = { if (!answered) onSelectOption(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            val prefix = when {
                                answered && isCorrect -> "✓ "
                                answered && isSelected && !isCorrect -> "✗ "
                                else -> "${('A' + idx)}. "
                            }
                            Text("$prefix$opt")
                        }
                    }
                    if (article.userSelectedOption != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Explanation: ${article.mcqExplanation}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}
