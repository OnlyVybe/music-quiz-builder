package com.onlyvybe.musicquiz.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.model.AppScreen
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.roundsWord
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette

@Composable
fun HomeScreen(
    state: QuizUiState,
    onPlayClick: () -> Unit,
    onRestartClick: () -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val p = LocalQuizPalette.current
    val totalTracks = state.totalRounds
    val completedCount = state.persisted.completedRounds.size
    val playerCount = state.persisted.players.size
    val maxScore = state.persisted.maxScore()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(p.accentBrush),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.GraphicEq,
                contentDescription = null,
                tint = p.onAccent,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = state.persisted.meta.title,
            style = TextStyle(
                brush = Brush.linearGradient(
                    if (p.isDark) listOf(Color(0xFFFFFFFF), p.accentStart)
                    else listOf(p.textPrimary, p.accentEnd)
                ),
                fontSize = 31.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 36.sp
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = state.persisted.meta.subtitle,
            color = p.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Three compact stat pills
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatPill(icon = Icons.Rounded.Groups, value = "$playerCount", tint = p.emeraldStart)
            StatPill(icon = Icons.Rounded.EmojiEvents, value = "$maxScore", tint = p.amberStart)
            StatPill(icon = Icons.Rounded.MusicNote, value = "$completedCount / $totalTracks", tint = p.accentStart)
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (totalTracks == 0) {
            // Empty state CTA
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onNavigate(AppScreen.TRACKS_EDITOR) },
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.accentBrush)
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Добавить первый трек",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Пока нет ни одного раунда — откройте конструктор",
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        } else {
            // Primary Play card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(onClick = onPlayClick),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.amberBrush)
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = p.onAmber,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Играть",
                            color = p.onAmber,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (state.hasProgress) {
                                "Продолжить с раунда ${state.persisted.currentRoundNumber}"
                            } else {
                                "Раунд 1 из $totalTracks"
                            },
                            color = p.onAmber.copy(alpha = 0.82f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = p.onAmber,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            if (state.hasProgress) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRestartClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, p.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        tint = p.amberStart,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Начать сначала (с 1 раунда)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        MenuCard(
            icon = Icons.Rounded.LibraryMusic,
            iconTint = p.accentStart,
            title = "Конструктор треков",
            subtitle = if (totalTracks == 0) "Добавьте свои раунды и аудиофайлы" else "$totalTracks ${roundsWord(totalTracks)} • изменить, порядок",
            onClick = { onNavigate(AppScreen.TRACKS_EDITOR) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        MenuCard(
            icon = Icons.Rounded.GridView,
            iconTint = p.amberStart,
            title = if (totalTracks == 0) "Все раунды" else "Все раунды (1–$totalTracks)",
            subtitle = "Сетка треков и переход к любому номеру",
            onClick = { onNavigate(AppScreen.ROUNDS_GRID) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        MenuCard(
            icon = Icons.Rounded.Groups,
            iconTint = p.emeraldStart,
            title = "Игроки",
            subtitle = if (playerCount == 0) "Добавьте участников игры" else "$playerCount участников • добавить, изменить",
            onClick = { onNavigate(AppScreen.PLAYERS) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        MenuCard(
            icon = Icons.Rounded.EmojiEvents,
            iconTint = p.amberEnd,
            title = "Итоги и Топ-3",
            subtitle = "Пьедестал, номинации и график лидеров",
            onClick = { onNavigate(AppScreen.RESULTS) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        MenuCard(
            icon = Icons.Rounded.Settings,
            iconTint = p.silver,
            title = "Правила и настройки",
            subtitle = "Название, правила, JSON, громкость, тема",
            onClick = { onNavigate(AppScreen.SETTINGS) }
        )

        Spacer(modifier = Modifier.height(18.dp))
    }
}

@Composable
private fun StatPill(icon: ImageVector, value: String, tint: Color) {
    val p = LocalQuizPalette.current
    Surface(
        shape = RoundedCornerShape(50),
        color = p.pillBackground,
        border = BorderStroke(1.dp, p.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
            Text(
                text = value,
                color = p.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MenuCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val p = LocalQuizPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = iconTint, modifier = Modifier.size(24.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = p.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = p.textSecondary,
                    fontSize = 13.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = p.textSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
