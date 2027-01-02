package com.focuslearn.app.ui.gk

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.data.local.gk.GkChaptersRepository
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.domain.model.CramFact
import com.focuslearn.app.domain.model.GkChapter
import com.focuslearn.app.domain.model.GkMcq
import com.focuslearn.app.domain.model.MindMapBranch

@Composable
fun GkChapterScreen(
    container: AppContainer,
    chapterId: String,
    initialTab: Int,
    onBack: () -> Unit
) {
    val chapter = remember(chapterId) {
        GkChaptersRepository.getChapterById(chapterId) ?: GkChaptersRepository.allChapters.first()
    }
    var selectedTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var showHindi by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Column(Modifier.weight(1f)) {
                Text(chapter.title, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                Text(
                    "${chapter.subject} • Lec ${chapter.lectureNumber} • ${chapter.mcqs.size} MCQs",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { showHindi = !showHindi }) {
                Icon(
                    Icons.Default.Translate,
                    contentDescription = "Toggle Hindi",
                    tint = if (showHindi) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Mind Map") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Rat Jao") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("MCQs (${chapter.mcqs.size})") })
        }

        when (selectedTab) {
            0 -> MindMapTab(chapter = chapter, showHindi = showHindi)
            1 -> RatJaoTab(container = container, chapter = chapter, showHindi = showHindi)
            2 -> ChapterMcqTab(container = container, chapter = chapter)
        }
    }
}

// =========================================================================
// TAB 1: INTERACTIVE VISUAL MIND MAP
// =========================================================================
@Composable
private fun MindMapTab(chapter: GkChapter, showHindi: Boolean) {
    var searchQuery by remember { mutableStateOf("") }
    val expandedState = remember(chapter.id) {
        mutableStateMapOf<String, Boolean>().apply {
            chapter.mindMapRoot.forEachIndexed { index, b -> put(b.id, index < 2) }
        }
    }

    val filteredBranches = remember(chapter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) chapter.mindMapRoot
        else chapter.mindMapRoot.filter { branch ->
            branch.title.lowercase().contains(q) ||
                branch.titleHi.contains(q) ||
                branch.nodes.any { n ->
                    n.label.lowercase().contains(q) ||
                        n.detail.lowercase().contains(q) ||
                        n.detailHi.contains(q) ||
                        n.subItems.any { it.lowercase().contains(q) }
                }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search any date, committee, name...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { chapter.mindMapRoot.forEach { expandedState[it.id] = true } },
                    label = { Text("Expand All") }
                )
                AssistChip(
                    onClick = { chapter.mindMapRoot.forEach { expandedState[it.id] = false } },
                    label = { Text("Collapse All") }
                )
            }
        }

        // Root Node Header
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = chapter.title.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (showHindi) {
                        Text(
                            text = chapter.titleHi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        items(filteredBranches, key = { it.id }) { branch ->
            val isExpanded = searchQuery.isNotBlank() || (expandedState[branch.id] ?: false)
            MindMapBranchCard(
                branch = branch,
                isExpanded = isExpanded,
                showHindi = showHindi,
                onToggle = { expandedState[branch.id] = !isExpanded }
            )
        }
    }
}

@Composable
private fun MindMapBranchCard(
    branch: MindMapBranch,
    isExpanded: Boolean,
    showHindi: Boolean,
    onToggle: () -> Unit
) {
    val accent = when (branch.colorKey) {
        "teal" -> Color(0xFF00897B)
        "amber" -> Color(0xFFEF6C00)
        "purple" -> Color(0xFF6A1B9A)
        "blue" -> Color(0xFF1565C0)
        "emerald" -> Color(0xFF2E7D32)
        "rose" -> Color(0xFFC2185B)
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(5.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(branch.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (showHindi) {
                        Text(
                            branch.titleHi,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = 0.14f)
                ) {
                    Text(
                        branch.badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp, start = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    branch.nodes.forEach { node ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(if (node.subItems.isEmpty()) 48.dp else 72.dp)
                                    .background(accent.copy(alpha = 0.4f))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        node.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (node.highlight.isNotBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accent.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                node.highlight,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(node.detail, style = MaterialTheme.typography.bodyMedium)
                                if (showHindi && node.detailHi.isNotBlank()) {
                                    Text(
                                        node.detailHi,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                if (node.subItems.isNotEmpty()) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            node.subItems.forEach { sub ->
                                                Text(
                                                    "• $sub",
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 2: RAT JAO (ACTIVE RECALL FLIP CARDS + SHUFFLE + MASTERY)
// =========================================================================
@Composable
private fun RatJaoTab(
    container: AppContainer,
    chapter: GkChapter,
    showHindi: Boolean
) {
    val masteredIds by container.gkProgressStore.masteredCardIds.collectAsStateWithLifecycle()
    var cardOrder by remember(chapter.id) { mutableStateOf(chapter.cramCards) }
    var hideAllAnswers by remember { mutableStateOf(true) }
    var hideMastered by remember { mutableStateOf(false) }
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }

    val displayedCards = remember(cardOrder, masteredIds, hideMastered) {
        if (hideMastered) cardOrder.filter { it.id !in masteredIds } else cardOrder
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val masteredCount = chapter.cramCards.count { it.id in masteredIds }
            val progress = masteredCount.toFloat() / chapter.cramCards.size.coerceAtLeast(1)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Rat Gaya: $masteredCount / ${chapter.cramCards.size}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        TextButton(onClick = { container.gkProgressStore.resetChapterMastery(chapter.id) }) {
                            Text("Reset")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = {
                        cardOrder = cardOrder.shuffled()
                        revealedMap.clear()
                    },
                    label = { Text("Shuffle Cards") },
                    leadingIcon = { Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                FilterChip(
                    selected = hideAllAnswers,
                    onClick = {
                        hideAllAnswers = !hideAllAnswers
                        revealedMap.clear()
                    },
                    label = { Text(if (hideAllAnswers) "Tap to Reveal" else "All Revealed") },
                    leadingIcon = {
                        Icon(
                            if (hideAllAnswers) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
                FilterChip(
                    selected = hideMastered,
                    onClick = { hideMastered = !hideMastered },
                    label = { Text("Only Remaining") }
                )
            }
        }

        items(displayedCards, key = { it.id }) { card ->
            val isMastered = card.id in masteredIds
            val isRevealed = !hideAllAnswers || (revealedMap[card.id] == true)
            CramFactCard(
                fact = card,
                isRevealed = isRevealed,
                isMastered = isMastered,
                showHindi = showHindi,
                onTapReveal = { revealedMap[card.id] = !(revealedMap[card.id] ?: false) },
                onToggleMastered = { container.gkProgressStore.toggleCardMastered(chapter.id, card.id) }
            )
        }
    }
}

@Composable
private fun CramFactCard(
    fact: CramFact,
    isRevealed: Boolean,
    isMastered: Boolean,
    showHindi: Boolean,
    onTapReveal: () -> Unit,
    onToggleMastered: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMastered) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTapReveal() }
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    fact.topic,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onToggleMastered) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (isMastered) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isMastered) "Rat Gaya ✓" else "Mark Done")
                }
            }
            Text(fact.prompt, style = MaterialTheme.typography.titleMedium)

            AnimatedVisibility(visible = isRevealed) {
                Column(Modifier.padding(top = 8.dp)) {
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    Text(
                        fact.answer,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (showHindi && fact.answerHi.isNotBlank()) {
                        Text(
                            fact.answerHi,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (fact.trick.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)
                        ) {
                            Text(
                                "Trick: ${fact.trick}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            if (!isRevealed) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tap to reveal answer...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// =========================================================================
// TAB 3: FULL CHAPTER MCQ BANK (SHUFFLE QUESTIONS + SHUFFLE OPTIONS)
// =========================================================================
private data class ShuffledMcqItem(
    val original: GkMcq,
    val displayOptions: List<String>,
    val correctDisplayIndex: Int
)

private fun buildShuffledList(
    source: List<GkMcq>,
    shuffleQuestions: Boolean,
    shuffleOptions: Boolean
): List<ShuffledMcqItem> {
    val list = if (shuffleQuestions) source.shuffled() else source
    return list.map { q ->
        if (!shuffleOptions) {
            ShuffledMcqItem(q, q.options, q.correctIndex)
        } else {
            val indexed = q.options.mapIndexed { idx, text -> idx to text }.shuffled()
            val newCorrect = indexed.indexOfFirst { it.first == q.correctIndex }
            ShuffledMcqItem(q, indexed.map { it.second }, newCorrect)
        }
    }
}

@Composable
private fun ChapterMcqTab(container: AppContainer, chapter: GkChapter) {
    val topics = remember(chapter) { listOf("All") + chapter.mcqs.map { it.topic }.distinct() }
    var selectedTopic by remember { mutableStateOf("All") }
    var shuffleQuestions by remember { mutableStateOf(true) }
    var shuffleOptions by remember { mutableStateOf(true) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var wrongOnlyIds by remember { mutableStateOf<Set<Int>?>(null) }

    val baseList = remember(chapter, selectedTopic, wrongOnlyIds) {
        val byTopic = if (selectedTopic == "All") chapter.mcqs else chapter.mcqs.filter { it.topic == selectedTopic }
        val w = wrongOnlyIds
        if (w != null) byTopic.filter { it.id in w } else byTopic
    }

    val quizItems = remember(baseList, shuffleQuestions, shuffleOptions, shuffleSeed) {
        buildShuffledList(baseList, shuffleQuestions, shuffleOptions)
    }

    val selectedAnswers = remember(shuffleSeed, selectedTopic, wrongOnlyIds) {
        mutableStateMapOf<Int, Int>()
    }

    val answeredCount = selectedAnswers.size
    val correctCount = quizItems.count { item ->
        selectedAnswers[item.original.id] == item.correctDisplayIndex
    }
    val wrongIds = quizItems
        .filter { item ->
            val ans = selectedAnswers[item.original.id]
            ans != null && ans != item.correctDisplayIndex
        }
        .map { it.original.id }
        .toSet()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Controls & Score Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Score: $correctCount / $answeredCount answered",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Total in view: ${quizItems.size} • Best ever: ${container.gkProgressStore.getBestMcqScore(chapter.id)}/${chapter.mcqs.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        if (answeredCount > 0) {
                            TextButton(onClick = {
                                container.gkProgressStore.saveMcqResult(chapter.id, correctCount, quizItems.size)
                                shuffleSeed++
                                wrongOnlyIds = null
                            }) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Restart")
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                shuffleQuestions = true
                                shuffleOptions = true
                                shuffleSeed++
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle All")
                        }
                        FilterChip(
                            selected = shuffleQuestions,
                            onClick = {
                                shuffleQuestions = !shuffleQuestions
                                shuffleSeed++
                            },
                            label = { Text("Shuffle Qs") }
                        )
                        FilterChip(
                            selected = shuffleOptions,
                            onClick = {
                                shuffleOptions = !shuffleOptions
                                shuffleSeed++
                            },
                            label = { Text("Shuffle Options") }
                        )
                        if (wrongIds.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    wrongOnlyIds = wrongIds
                                    shuffleSeed++
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Retry Wrong (${wrongIds.size})")
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topics.forEach { topic ->
                    FilterChip(
                        selected = selectedTopic == topic && wrongOnlyIds == null,
                        onClick = {
                            selectedTopic = topic
                            wrongOnlyIds = null
                            shuffleSeed++
                        },
                        label = { Text(topic) }
                    )
                }
            }
        }

        items(quizItems, key = { "${shuffleSeed}_${it.original.id}" }) { item ->
            val chosen = selectedAnswers[item.original.id]
            val idxLabel = quizItems.indexOf(item) + 1
            McqQuestionCard(
                number = idxLabel,
                item = item,
                selectedOption = chosen,
                onSelect = { optIdx ->
                    if (chosen == null) {
                        selectedAnswers[item.original.id] = optIdx
                        val newScore = quizItems.count { q -> selectedAnswers[q.original.id] == q.correctDisplayIndex }
                        if (selectedTopic == "All" && wrongOnlyIds == null) {
                            container.gkProgressStore.saveMcqResult(chapter.id, newScore, quizItems.size)
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun McqQuestionCard(
    number: Int,
    item: ShuffledMcqItem,
    selectedOption: Int?,
    onSelect: (Int) -> Unit
) {
    val answered = selectedOption != null

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Q.$number • ${item.original.topic}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "#${item.original.id}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(item.original.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))

            item.displayOptions.forEachIndexed { idx, optText ->
                val isCorrect = idx == item.correctDisplayIndex
                val isSelected = selectedOption == idx
                val letter = ('A' + idx)

                when {
                    answered && isCorrect -> {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text("✓ $letter. $optText", color = Color.White, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    answered && isSelected && !isCorrect -> {
                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text("✗ $letter. $optText", color = Color.White, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = { onSelect(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Text("$letter. $optText", modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            if (answered) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Explanation: ${item.original.explanation}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}
