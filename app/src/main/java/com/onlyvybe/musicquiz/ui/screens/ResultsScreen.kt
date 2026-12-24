package com.onlyvybe.musicquiz.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.model.LeaderRaceSeries
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.CopySummaryButton
import com.onlyvybe.musicquiz.ui.components.ScreenHeader
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette

private val ChartColors = listOf(
    Color(0xFF6366F1), // Indigo
    Color(0xFF10B981), // Emerald
    Color(0xFFF59E0B), // Amber
    Color(0xFFEF4444), // Red
    Color(0xFF06B6D4)  // Cyan
)

@Composable
fun ResultsScreen(
    state: QuizUiState,
    onBack: () -> Unit,
    onGoToRounds: () -> Unit,
    onGoToPlayers: () -> Unit,
    onToggleExpandedStats: () -> Unit,
    onToggleExpandedPlayer: (String) -> Unit,
    onResetKeepPlayers: () -> Unit,
    onResetAll: () -> Unit
) {
    val p = LocalQuizPalette.current
    val context = LocalContext.current
    val totalTracks = state.totalRounds
    val rankedGroups = state.rankedGroups()
    val top3Groups = rankedGroups.filter { it.place <= 3 }
    val nominations = state.nominations()
    val (playedRounds, raceSeries) = state.leaderRaceTop5()

    var showNewGameDialog by remember { mutableStateOf(false) }
    var copiedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(title = "Итоги игры", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.EmojiEvents, null, tint = p.amberStart, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text("Итоги игры", color = p.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("Сыграно раундов: ${state.persisted.completedRounds.size} из $totalTracks", color = p.textSecondary, fontSize = 15.sp)
            Text(
                text = "Подсказок использовано: ${state.persisted.hintUsedRounds.size}",
                color = p.accentStart,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (rankedGroups.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Пока нет ни одного игрока", color = p.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onGoToPlayers,
                            colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                        ) {
                            Text("Добавить игроков", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Top-3 podium cards
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    top3Groups.forEach { group ->
                        val accent = when (group.place) {
                            1 -> p.amberStart
                            2 -> p.silver
                            else -> p.bronze
                        }
                        val orderedPlayers = group.players.sortedByDescending { state.persisted.withoutHintCountFor(it.id) }
                        val namesLine = orderedPlayers.joinToString(", ") { it.name }
                        val withoutHintSubtitle = if (orderedPlayers.size == 1) {
                            val nh = state.persisted.withoutHintCountFor(orderedPlayers[0].id)
                            "Без подсказки: $nh из ${group.score}"
                        } else {
                            orderedPlayers.joinToString(" • ") {
                                "${it.name}: без подск. ${state.persisted.withoutHintCountFor(it.id)}"
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = if (group.place == 1) accent.copy(alpha = 0.14f) else p.card,
                            border = BorderStroke(if (group.place == 1) 1.8.dp else 1.2.dp, accent.copy(alpha = 0.72f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${group.place}", color = accent, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${group.place} место", color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(namesLine, color = p.textPrimary, fontSize = if (group.place == 1) 20.sp else 18.sp, fontWeight = FontWeight.ExtraBold)
                                    if (group.score > 0) {
                                        Text(withoutHintSubtitle, color = p.textSecondary, fontSize = 12.sp)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${group.score}", color = accent, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("из $totalTracks", color = p.textSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Dynamic category nominations + Best Streak
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("НОМИНАЦИИ", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                        nominations.forEach { nom ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(nom.title, color = p.textSecondary, fontSize = 13.sp)
                                    Text(nom.winnersText, color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                }
                                if (nom.valueText.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = p.emeraldStart.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = nom.valueText,
                                            color = p.emeraldStart,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Collapsible full stats + Canvas chart
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onToggleExpandedStats),
                    shape = RoundedCornerShape(18.dp),
                    color = p.cardElevated,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (state.expandedResultsStats) "Скрыть статистику" else "Вся статистика всех игроков",
                            color = p.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (state.expandedResultsStats) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = p.accentStart
                        )
                    }
                }

                AnimatedVisibility(visible = state.expandedResultsStats) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LeaderRaceChartCard(playedRounds = playedRounds, series = raceSeries)

                        rankedGroups.forEach { group ->
                            group.players
                                .sortedByDescending { state.persisted.withoutHintCountFor(it.id) }
                                .forEach { player ->
                                    val expanded = state.expandedPlayerIdInResults == player.id
                                    val guessed = state.persisted.guessedRoundsFor(player.id)
                                    val noHint = state.persisted.withoutHintCountFor(player.id)
                                    val streak = state.persisted.bestStreakFor(player.id)

                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { onToggleExpandedPlayer(player.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = p.card,
                                        border = BorderStroke(1.dp, p.cardBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text("#${group.place}", color = p.accentStart, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(38.dp))
                                                Text(player.name, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                                Text("${group.score}", color = p.emeraldStart, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            AnimatedVisibility(visible = expanded) {
                                                Column(
                                                    modifier = Modifier.padding(top = 8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "Без подсказки: $noHint из ${group.score} • Лучшая серия: $streak подряд",
                                                        color = p.amberStart,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                    Text(
                                                        text = if (guessed.isEmpty()) "Угаданные треки: пока нет" else "Угадал треки: ${guessed.joinToString(", ")}",
                                                        color = p.textSecondary,
                                                        fontSize = 13.sp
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

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onGoToRounds,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
            ) {
                Text("Вернуться к раундам", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, state.buildShareSummary())
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, "Поделиться результатами"))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, p.cardBorder),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
            ) {
                Icon(Icons.Rounded.Share, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Поделиться результатами", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    copiedBanner = false
                    showNewGameDialog = true
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, p.dangerStart.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = p.dangerStart)
            ) {
                Text("Начать новую игру", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showNewGameDialog) {
        AlertDialog(
            onDismissRequest = { showNewGameDialog = false },
            containerColor = p.cardElevated,
            title = { Text("Начать новую игру?", color = p.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Перед сбросом вы можете сохранить полные итоги:", color = p.textSecondary, fontSize = 14.sp)
                    CopySummaryButton(summaryText = state.buildShareSummary(), onCopied = { copiedBanner = true })
                    AnimatedVisibility(visible = copiedBanner) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = p.emeraldStart.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "Итоги скопированы",
                                color = p.emeraldStart,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    Button(
                        onClick = {
                            showNewGameDialog = false
                            onResetKeepPlayers()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                    ) {
                        Text("Сбросить только очки (оставить треки и игроков)", textAlign = TextAlign.Center)
                    }
                    OutlinedButton(
                        onClick = {
                            showNewGameDialog = false
                            onResetAll()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, p.dangerStart.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.dangerStart)
                    ) {
                        Text("Сбросить всё")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showNewGameDialog = false }) {
                    Text("Отмена", color = p.textSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LeaderRaceChartCard(
    playedRounds: List<Int>,
    series: List<LeaderRaceSeries>
) {
    val p = LocalQuizPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.cardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("ГОНКА ЛИДЕРОВ (ТОП-5)", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Spacer(modifier = Modifier.height(10.dp))

            if (playedRounds.size < 2 || series.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                    Text("Сыграйте хотя бы 2 раунда, чтобы увидеть график", color = p.textSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            } else {
                val maxScore = (series.maxOfOrNull { it.cumulativeScores.maxOrNull() ?: 0 } ?: 1).coerceAtLeast(1)
                val gridColor = p.textSecondary.copy(alpha = 0.2f)

                Canvas(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                    val leftPad = 14.dp.toPx()
                    val rightPad = 10.dp.toPx()
                    val topPad = 12.dp.toPx()
                    val bottomPad = 14.dp.toPx()
                    val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                    val gridSteps = minOf(maxScore, 4).coerceAtLeast(1)
                    for (step in 0..gridSteps) {
                        val y = topPad + chartH * (1f - step.toFloat() / gridSteps.toFloat())
                        drawLine(gridColor, Offset(leftPad, y), Offset(leftPad + chartW, y), strokeWidth = 1.dp.toPx())
                    }
                    drawLine(gridColor.copy(alpha = 0.45f), Offset(leftPad, topPad), Offset(leftPad, topPad + chartH), strokeWidth = 1.4.dp.toPx())

                    val denomX = (playedRounds.size - 1).coerceAtLeast(1).toFloat()
                    series.forEachIndexed { idx, lineSeries ->
                        val color = ChartColors[idx % ChartColors.size]
                        val path = Path()
                        lineSeries.cumulativeScores.forEachIndexed { pointIdx, score ->
                            val x = leftPad + (pointIdx.toFloat() / denomX) * chartW
                            val y = topPad + chartH * (1f - score.toFloat() / maxScore.toFloat())
                            if (pointIdx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, color, style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                        val lastIdx = lineSeries.cumulativeScores.lastIndex
                        val endX = leftPad + (lastIdx.toFloat() / denomX) * chartW
                        val endY = topPad + chartH * (1f - lineSeries.cumulativeScores[lastIdx].toFloat() / maxScore.toFloat())
                        drawCircle(color, radius = 3.5.dp.toPx(), center = Offset(endX, endY))
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Р${playedRounds.first()}", color = p.textSecondary, fontSize = 11.sp)
                    Text("макс. $maxScore", color = p.textSecondary, fontSize = 11.sp)
                    Text("Р${playedRounds.last()}", color = p.textSecondary, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    series.forEachIndexed { idx, lineSeries ->
                        val color = ChartColors[idx % ChartColors.size]
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
                            Text(lineSeries.player.name, color = p.textPrimary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
