package com.focuslearn.app.ui.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.focuslearn.app.BuildConfig
import com.focuslearn.app.di.AppContainer
import com.focuslearn.app.domain.model.DailyProgressPoint
import com.focuslearn.app.domain.model.DashboardSummary
import com.focuslearn.app.domain.model.ThemeMode
import com.focuslearn.app.focus.FocusSessionService
import com.focuslearn.app.updater.AppUpdateInfo
import com.focuslearn.app.updater.AppUpdater
import com.focuslearn.app.updater.UpdateCheckResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    container: AppContainer,
    onNavigateFocus: () -> Unit,
    onNavigateVocab: () -> Unit,
    onNavigateAffairs: () -> Unit,
    onNavigateQuiz: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val summary by container.dashboardRepository.observeDashboard()
        .collectAsStateWithLifecycle(initialValue = DashboardSummary())
    val themeMode by container.preferences.themeMode.collectAsStateWithLifecycle()

    var availableUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var isCheckingUpdate by remember { mutableStateOf(false) }

    // Quiet automatic check on launch for newer GitHub Releases
    LaunchedEffect(Unit) {
        val result = AppUpdater.checkForUpdate()
        if (result is UpdateCheckResult.UpdateAvailable) {
            availableUpdate = result.info
        }
    }

    var liveRemaining by remember { mutableLongStateOf(0L) }
    LaunchedEffect(summary.focusState.endAtMillis, summary.focusState.isActive) {
        while (summary.focusState.isActive) {
            liveRemaining = (summary.focusState.endAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with Theme Toggle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("FocusLearn", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "v${BuildConfig.VERSION_NAME} • Self-study command center",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.16f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${summary.streakDays}d streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            if (isCheckingUpdate) return@IconButton
                            isCheckingUpdate = true
                            scope.launch {
                                val res = AppUpdater.checkForUpdate()
                                isCheckingUpdate = false
                                when (res) {
                                    is UpdateCheckResult.UpdateAvailable -> {
                                        availableUpdate = res.info
                                        showUpdateDialog = true
                                    }
                                    is UpdateCheckResult.UpToDate -> {
                                        Toast.makeText(context, "Already on latest version (v${res.currentVersion})", Toast.LENGTH_SHORT).show()
                                    }
                                    is UpdateCheckResult.Error -> {
                                        Toast.makeText(context, "Update check failed: ${res.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    ) {
                        if (isCheckingUpdate) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                Icons.Default.SystemUpdate,
                                contentDescription = "Check for updates",
                                tint = if (availableUpdate != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            val next = when (themeMode) {
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.LIGHT
                                ThemeMode.SYSTEM -> ThemeMode.DARK
                            }
                            container.preferences.setThemeMode(next)
                        }
                    ) {
                        Icon(
                            imageVector = if (themeMode == ThemeMode.DARK) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                }
            }
        }

        // In-App Update Available Banner
        if (availableUpdate != null) {
            item {
                val info = availableUpdate!!
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showUpdateDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "New Update Available: v${info.versionName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                "Tap to download & install directly from GitHub.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // Focus Status Hero Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (summary.focusState.isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateFocus() }
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DoNotDisturbOn,
                        contentDescription = null,
                        tint = if (summary.focusState.isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = if (summary.focusState.isActive) "Focus Mode Active" else "Start a Focus Session",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (summary.focusState.isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (summary.focusState.isActive) {
                                "Time left: ${FocusSessionService.formatMillis(liveRemaining)} • Trusted calls allowed"
                            } else {
                                "Today's focus: ${summary.todayFocusMinutes} min • Tap to block distractions"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (summary.focusState.isActive) {
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            }
                        )
                    }
                }
            }
        }

        // Today's 10 Vocabulary & 10 Current Affairs Progress Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProgressModuleCard(
                    title = "Daily Vocab",
                    value = "${summary.todayVocabCompleted}/${summary.todayVocabTotal}",
                    subtitle = "${summary.dueForRevisionCount} due for revision",
                    progress = if (summary.todayVocabTotal > 0) summary.todayVocabCompleted.toFloat() / summary.todayVocabTotal else 0f,
                    icon = Icons.Default.MenuBook,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateVocab() }
                )
                ProgressModuleCard(
                    title = "Current Affairs",
                    value = "${summary.todayAffairsRead}/${summary.todayAffairsTotal}",
                    subtitle = "Exam-ready notes",
                    progress = if (summary.todayAffairsTotal > 0) summary.todayAffairsRead.toFloat() / summary.todayAffairsTotal else 0f,
                    icon = Icons.Default.Newspaper,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateAffairs() }
                )
            }
        }

        // Quick Metrics Grid (Daily Quiz, Total Learned, Saved Words, Saved News)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Daily Quiz",
                    value = summary.todayQuizScoreText,
                    icon = Icons.Default.Quiz,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateQuiz() }
                )
                StatTile(
                    label = "Vocab Learned",
                    value = "${summary.totalVocabLearned}",
                    icon = Icons.Default.MenuBook,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateVocab() }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatTile(
                    label = "Saved Words",
                    value = "${summary.savedWordsCount}",
                    icon = Icons.Default.Favorite,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateVocab() }
                )
                StatTile(
                    label = "Saved News",
                    value = "${summary.savedAffairsCount}",
                    icon = Icons.Default.Bookmark,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateAffairs() }
                )
            }
        }

        // Weekly Progress Chart
        item {
            WeeklyProgressCard(points = summary.weeklyProgress)
        }
    }

    if (showUpdateDialog && availableUpdate != null) {
        val info = availableUpdate!!
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            title = { Text("Update FocusLearn to v${info.versionName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Current version: v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        info.releaseNotes,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    showUpdateDialog = false
                    AppUpdater.downloadAndInstall(context, info)
                }) {
                    Text("Download & Install")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("Later")
                }
            }
        )
    }
}

@Composable
private fun ProgressModuleCard(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(8.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun WeeklyProgressCard(points: List<DailyProgressPoint>) {
    val maxScore = (points.maxOfOrNull { it.vocabCount + it.affairsCount + (it.focusMinutes / 15) } ?: 1).coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Weekly Study Activity", style = MaterialTheme.typography.titleMedium)
            Text(
                "Vocab reviewed + Current affairs read + Focus blocks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEach { pt ->
                    val score = pt.vocabCount + pt.affairsCount + (pt.focusMinutes / 15)
                    val fraction = (score.toFloat() / maxScore).coerceIn(0.08f, 1f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text(
                            text = if (score > 0) "$score" else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height((72 * fraction).dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (score > 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            pt.shortDayLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
