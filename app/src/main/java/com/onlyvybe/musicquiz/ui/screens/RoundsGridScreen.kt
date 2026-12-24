package com.onlyvybe.musicquiz.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.ScreenHeader
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette

@Composable
fun RoundsGridScreen(
    state: QuizUiState,
    onBack: () -> Unit,
    onOpenEditor: () -> Unit,
    onToggleShowTitles: (Boolean) -> Unit,
    onSelectRound: (Int) -> Unit
) {
    val p = LocalQuizPalette.current
    val tracks = state.persisted.tracks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = if (tracks.isEmpty()) "Все раунды" else "Все раунды (1–${tracks.size})",
            onBack = onBack
        )

        if (tracks.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Раундов пока нет", color = p.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Добавьте треки в конструкторе, чтобы здесь появилась сетка раундов.",
                            color = p.textSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onOpenEditor,
                            colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Добавить первый трек", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Показать названия треков", color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Switch(
                        checked = state.showTrackTitlesInGrid,
                        onCheckedChange = onToggleShowTitles,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = p.onAccent,
                            checkedTrackColor = p.accentStart
                        )
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(tracks, key = { _, t -> t.id }) { index, track ->
                    val roundNum = index + 1
                    val isCompleted = roundNum in state.persisted.completedRounds
                    val isCurrent = roundNum == state.persisted.currentRoundNumber
                    val guessedCount = state.persisted.votesByRound[roundNum]?.size ?: 0

                    val borderColor = when {
                        isCurrent -> p.amberStart
                        isCompleted -> p.emeraldStart
                        else -> p.cardBorder
                    }
                    val bgColor = when {
                        isCompleted -> p.emeraldStart.copy(alpha = 0.14f)
                        isCurrent -> p.amberStart.copy(alpha = 0.12f)
                        else -> p.card
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (state.showTrackTitlesInGrid) 0.9f else 1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectRound(roundNum) },
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isCurrent || isCompleted) 1.6.dp else 1.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "$roundNum",
                                color = if (isCurrent) p.amberStart else p.textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (isCompleted) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Icon(Icons.Rounded.Check, null, tint = p.emeraldStart, modifier = Modifier.size(13.dp))
                                    Text("$guessedCount", color = p.emeraldStart, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (state.showTrackTitlesInGrid) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = track.title,
                                    color = p.textSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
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
