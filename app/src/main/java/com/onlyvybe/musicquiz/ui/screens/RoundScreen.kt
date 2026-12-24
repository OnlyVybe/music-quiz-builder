package com.onlyvybe.musicquiz.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.model.AudioState
import com.onlyvybe.musicquiz.model.Player
import com.onlyvybe.musicquiz.model.RoundPhase
import com.onlyvybe.musicquiz.model.Track
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.QuizPill
import com.onlyvybe.musicquiz.ui.components.RoundProgressDots
import com.onlyvybe.musicquiz.ui.components.VolumeSliderContent
import com.onlyvybe.musicquiz.ui.components.formatTimeMs
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette
import kotlin.math.roundToInt

@Composable
fun RoundScreen(
    state: QuizUiState,
    audioState: AudioState,
    onClose: () -> Unit,
    onOpenEditor: () -> Unit,
    onToggleVolumePopover: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleHint: () -> Unit,
    onToggleGuessPlay: () -> Unit,
    onReplayGuess: () -> Unit,
    onRevealAnswer: () -> Unit,
    onToggleAnswerPlay: () -> Unit,
    onReplayAnswer: () -> Unit,
    onToggleVote: (String) -> Unit,
    onSelectAllVotes: () -> Unit,
    onClearAllVotes: () -> Unit,
    onAddPlayer: (String) -> Boolean,
    onRenamePlayer: (String, String) -> Unit,
    onDeletePlayer: (String) -> Unit,
    onNextOrFinish: () -> Unit
) {
    val p = LocalQuizPalette.current
    val track = state.activeTrack
    val totalTracks = state.totalRounds
    val volumePercent = (state.volume * 100f).roundToInt()

    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Player?>(null) }
    var deleteTarget by remember { mutableStateOf<Player?>(null) }
    var showFullscreenAnswer by remember(state.activeRound, state.roundPhase) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClose),
                    shape = CircleShape,
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Close, "На главный экран", tint = p.textPrimary, modifier = Modifier.size(22.dp))
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Раунд ${state.activeRound}",
                        color = p.textPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${state.activeRound} из $totalTracks",
                        color = p.textSecondary,
                        fontSize = 12.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleVolumePopover),
                        shape = CircleShape,
                        color = if (state.volumePopoverVisible) p.amberEnd else p.card,
                        border = BorderStroke(1.dp, p.cardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (volumePercent == 0) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Громкость",
                                tint = if (state.volumePopoverVisible) p.onAmber else p.amberStart,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (state.roundPhase == RoundPhase.GUESS && !track?.hint.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleHint),
                            shape = CircleShape,
                            color = if (state.hintVisible) p.accentEnd else p.card,
                            border = BorderStroke(1.dp, p.cardBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Lightbulb,
                                    contentDescription = "Подсказка",
                                    tint = if (state.hintVisible) Color.White else p.amberStart,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Progress bar
            val roundProgress = (state.activeRound.toFloat() / totalTracks.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(p.card)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(roundProgress)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(p.accentStart, p.emeraldStart)))
                )
            }

            // Floating Volume Popover
            AnimatedVisibility(visible = state.volumePopoverVisible) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = p.cardElevated,
                    border = BorderStroke(1.2.dp, p.amberStart.copy(alpha = 0.5f)),
                    shadowElevation = 8.dp
                ) {
                    VolumeSliderContent(
                        volume = state.volume,
                        onVolumeChange = onVolumeChange,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }

            if (track == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Раундов пока нет", color = p.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onOpenEditor,
                            colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                        ) {
                            Text("Открыть конструктор")
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = state.roundPhase,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "roundPhase"
                ) { phase ->
                    when (phase) {
                        RoundPhase.GUESS -> GuessPhaseContent(
                            track = track,
                            showCategory = state.persisted.settings.showCategoryBadge,
                            hintVisible = state.hintVisible,
                            audioState = audioState,
                            onTogglePlay = onToggleGuessPlay,
                            onReplay = onReplayGuess,
                            onToggleHint = onToggleHint,
                            onOpenEditor = onOpenEditor
                        )

                        RoundPhase.ANSWER -> AnswerPhaseContent(
                            track = track,
                            state = state,
                            audioState = audioState,
                            onTogglePlay = onToggleAnswerPlay,
                            onReplay = onReplayAnswer,
                            onOpenFullscreen = { showFullscreenAnswer = true },
                            onToggleVote = onToggleVote,
                            onSelectAllVotes = onSelectAllVotes,
                            onClearAllVotes = onClearAllVotes,
                            onAddPlayerClick = { showAddPlayerDialog = true },
                            onRenameClick = { renameTarget = it },
                            onDeleteClick = { deleteTarget = it }
                        )
                    }
                }

                // Bottom pinned CTA
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    if (state.roundPhase == RoundPhase.GUESS) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.accentBrush)
                                .clickable(onClick = onRevealAnswer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Правильный ответ", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        val label = if (state.activeRound < totalTracks) {
                            "Следующий раунд (${state.activeRound + 1}) →"
                        } else {
                            "Завершить и показать Топ-3"
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.emeraldBrush)
                                .clickable(onClick = onNextOrFinish),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Fullscreen Answer Overlay
        AnimatedVisibility(
            visible = showFullscreenAnswer && track != null && state.roundPhase == RoundPhase.ANSWER,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (track != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(p.backgroundBrush)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showFullscreenAnswer = false }
                        .padding(24.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showFullscreenAnswer = false },
                        shape = CircleShape,
                        color = p.card,
                        border = BorderStroke(1.dp, p.cardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, "Закрыть", tint = p.textPrimary)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QuizPill(
                            text = "ПРАВИЛЬНЫЙ ОТВЕТ • РАУНД ${state.activeRound}",
                            borderColor = p.emeraldStart.copy(alpha = 0.7f),
                            textColor = p.emeraldStart,
                            backgroundColor = p.emeraldStart.copy(alpha = 0.14f)
                        )
                        Spacer(modifier = Modifier.height(28.dp))
                        Text(
                            text = "«${track.title}»",
                            color = p.textPrimary,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 44.sp,
                            textAlign = TextAlign.Center
                        )
                        if (track.artist.isNotBlank()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = track.artist,
                                color = p.textSecondary,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (track.year != null && track.year > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "(${track.year})",
                                color = p.amberStart,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Text(
                        text = "Нажмите в любое место, чтобы вернуться",
                        color = p.textSecondary.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )
                }
            }
        }
    }

    if (showAddPlayerDialog) {
        PlayerNameDialog(
            title = "Добавить игрока",
            initialName = "Игрок ${state.persisted.players.size + 1}",
            confirmLabel = "Добавить",
            onDismiss = { showAddPlayerDialog = false },
            onConfirm = { name ->
                onAddPlayer(name)
                showAddPlayerDialog = false
            }
        )
    }

    renameTarget?.let { target ->
        PlayerNameDialog(
            title = "Переименовать игрока",
            initialName = target.name,
            confirmLabel = "Сохранить",
            onDismiss = { renameTarget = null },
            onConfirm = { name ->
                onRenamePlayer(target.id, name)
                renameTarget = null
            }
        )
    }

    deleteTarget?.let { target ->
        val score = state.persisted.scoreFor(target.id)
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = p.cardElevated,
            title = { Text("Удалить игрока?", color = p.textPrimary) },
            text = {
                Text(
                    text = if (score > 0) "У игрока «${target.name}» уже $score очков. Удалить?" else "Удалить «${target.name}»?",
                    color = p.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePlayer(target.id)
                    deleteTarget = null
                }) {
                    Text("Удалить", color = p.dangerStart, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Отмена", color = p.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun GuessPhaseContent(
    track: Track,
    showCategory: Boolean,
    hintVisible: Boolean,
    audioState: AudioState,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onToggleHint: () -> Unit,
    onOpenEditor: () -> Unit
) {
    val p = LocalQuizPalette.current
    val hasAudio = !track.guessAudioUri.isNullOrBlank()
    val isThisPlaying = hasAudio && audioState.activeUri == track.guessAudioUri && audioState.isPlaying
    val pos = if (hasAudio && audioState.activeUri == track.guessAudioUri) audioState.positionMs else 0
    val dur = if (hasAudio && audioState.activeUri == track.guessAudioUri) audioState.durationMs else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        if (hasAudio) {
            PlayButtonWithOptionalPulse(isPlaying = isThisPlaying, onClick = onTogglePlay)
            Spacer(modifier = Modifier.height(10.dp))
            MiniEqualizer(isPlaying = isThisPlaying)
            Spacer(modifier = Modifier.height(12.dp))
            RoundProgressDots(positionMs = pos, durationMs = dur, dotCount = 14, activeColor = p.amberStart)
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${formatTimeMs(pos)} / ${formatTimeMs(dur)} • ", color = p.textSecondary, fontSize = 14.sp)
                Text(
                    text = "повторить",
                    color = p.amberStart,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onReplay)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        } else {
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
                    Icon(Icons.Rounded.AudioFile, null, tint = p.accentStart, modifier = Modifier.size(38.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Аудио не прикреплено",
                        color = p.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Можно играть с внешнего плеера или прикрепить файл в редакторе.",
                        color = p.textSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenEditor,
                        border = BorderStroke(1.dp, p.accentStart.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.accentStart)
                    ) {
                        Text("Открыть конструктор", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        if (audioState.errorMessage != null && hasAudio) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(audioState.errorMessage, color = p.dangerStart, fontSize = 13.sp, textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

        val pillText = if (showCategory && track.category.isNotBlank()) {
            "УГАДЫВАЕМ • ${track.category.uppercase()}"
        } else {
            "УГАДЫВАЕМ"
        }
        QuizPill(
            text = pillText,
            borderColor = p.accentStart.copy(alpha = 0.6f),
            textColor = p.accentStart,
            backgroundColor = p.accentStart.copy(alpha = 0.12f)
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Что это за песня?",
            color = p.textPrimary,
            fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )

        if (track.hint.isNotBlank()) {
            Spacer(modifier = Modifier.height(22.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onToggleHint),
                shape = RoundedCornerShape(18.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.amberStart.copy(alpha = if (hintVisible) 0.7f else 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Lightbulb, null, tint = p.amberStart, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hintVisible) "Скрыть подсказку" else "Показать подсказку",
                        color = p.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = hintVisible) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = p.cardElevated,
                    border = BorderStroke(1.2.dp, p.amberStart.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("ПОДСКАЗКА", color = p.amberStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(track.hint, color = p.textPrimary, fontSize = 18.sp, lineHeight = 25.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PlayButtonWithOptionalPulse(isPlaying: Boolean, onClick: () -> Unit) {
    val p = LocalQuizPalette.current
    Box(modifier = Modifier.size(190.dp), contentAlignment = Alignment.Center) {
        if (isPlaying) {
            val transition = rememberInfiniteTransition(label = "pulse")
            val pulse1 by transition.animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
                label = "p1"
            )
            val pulse2 by transition.animateFloat(
                0f, 1f,
                infiniteRepeatable(tween(1500, delayMillis = 750, easing = LinearEasing), RepeatMode.Restart),
                label = "p2"
            )
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .scale(1f + pulse1 * 0.42f)
                    .clip(CircleShape)
                    .border(2.dp, p.amberStart.copy(alpha = (1f - pulse1) * 0.55f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .scale(1f + pulse2 * 0.42f)
                    .clip(CircleShape)
                    .border(2.dp, p.accentStart.copy(alpha = (1f - pulse2) * 0.45f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .border(1.dp, p.amberStart.copy(alpha = 0.2f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(158.dp)
                    .clip(CircleShape)
                    .border(1.2.dp, p.amberStart.copy(alpha = 0.35f), CircleShape)
            )
        }

        Box(
            modifier = Modifier
                .size(136.dp)
                .clip(CircleShape)
                .background(p.amberBrush)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isPlaying) "Пауза" else "Играть",
                tint = p.onAmber,
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@Composable
private fun MiniEqualizer(isPlaying: Boolean) {
    val p = LocalQuizPalette.current
    val fractions = if (isPlaying) {
        val t = rememberInfiniteTransition(label = "eq")
        val b1 by t.animateFloat(0.25f, 1f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "b1")
        val b2 by t.animateFloat(0.9f, 0.3f, infiniteRepeatable(tween(360), RepeatMode.Reverse), label = "b2")
        val b3 by t.animateFloat(0.35f, 0.95f, infiniteRepeatable(tween(500), RepeatMode.Reverse), label = "b3")
        val b4 by t.animateFloat(0.8f, 0.2f, infiniteRepeatable(tween(390), RepeatMode.Reverse), label = "b4")
        listOf(b1, b2, b3, b4)
    } else {
        listOf(0.28f, 0.42f, 0.34f, 0.25f)
    }

    Row(
        modifier = Modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        fractions.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height((18f * frac).dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isPlaying) p.amberStart else p.textSecondary.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
private fun AnswerPhaseContent(
    track: Track,
    state: QuizUiState,
    audioState: AudioState,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onToggleVote: (String) -> Unit,
    onSelectAllVotes: () -> Unit,
    onClearAllVotes: () -> Unit,
    onAddPlayerClick: () -> Unit,
    onRenameClick: (Player) -> Unit,
    onDeleteClick: (Player) -> Unit
) {
    val p = LocalQuizPalette.current
    val hasAnswerAudio = !track.answerAudioUri.isNullOrBlank()
    val isThisPlaying = hasAnswerAudio && audioState.activeUri == track.answerAudioUri && audioState.isPlaying
    val pos = if (hasAnswerAudio && audioState.activeUri == track.answerAudioUri) audioState.positionMs else 0
    val dur = if (hasAnswerAudio && audioState.activeUri == track.answerAudioUri) audioState.durationMs else 0
    val roundVotes = state.votesForRound(state.activeRound)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(onClick = onOpenFullscreen),
            shape = RoundedCornerShape(24.dp),
            color = p.cardElevated,
            border = BorderStroke(1.4.dp, p.emeraldStart.copy(alpha = 0.65f))
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "На весь экран",
                    tint = p.textSecondary.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(20.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QuizPill(
                        text = "ПРАВИЛЬНЫЙ ОТВЕТ",
                        borderColor = p.emeraldStart.copy(alpha = 0.7f),
                        textColor = p.emeraldStart,
                        backgroundColor = p.emeraldStart.copy(alpha = 0.14f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "«${track.title}»",
                        color = p.textPrimary,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 30.sp,
                        textAlign = TextAlign.Center
                    )
                    val subtitle = track.formattedSubtitle()
                    if (subtitle.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(subtitle, color = p.textSecondary, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Нажмите на карточку, чтобы показать на весь экран",
                        color = p.textSecondary.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )

                    if (hasAnswerAudio) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(p.amberBrush)
                                    .clickable(onClick = onTogglePlay),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = p.onAmber,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text("${formatTimeMs(pos)} / ${formatTimeMs(dur)}", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onReplay),
                                shape = RoundedCornerShape(50),
                                color = p.card,
                                border = BorderStroke(1.dp, p.cardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Replay, null, tint = p.amberStart, modifier = Modifier.size(16.dp))
                                    Text("Повторить", color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Аудио ответа не прикреплено", color = p.textSecondary.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Кто угадал этот трек?", color = p.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text("галочка = +1 очко", color = p.emeraldStart, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.persisted.players.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSelectAllVotes,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.emeraldStart)
                ) {
                    Icon(Icons.Rounded.Check, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Отметить всех", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onClearAllVotes,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, p.cardBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textSecondary)
                ) {
                    Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Снять все", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.persisted.players.forEach { player ->
                val checked = player.id in roundVotes
                val totalScore = state.persisted.scoreFor(player.id)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onToggleVote(player.id) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (checked) p.emeraldStart.copy(alpha = 0.14f) else p.card,
                    border = BorderStroke(1.dp, if (checked) p.emeraldStart.copy(alpha = 0.7f) else p.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(player.name, color = p.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            Text("Всего: $totalScore", color = if (checked) p.emeraldStart else p.textSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = { onRenameClick(player) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Edit, "Переименовать", tint = p.textSecondary.copy(alpha = 0.75f), modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteClick(player) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Delete, "Удалить", tint = p.textSecondary.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onToggleVote(player.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = p.emeraldStart,
                                checkmarkColor = Color.White,
                                uncheckedColor = p.textSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onAddPlayerClick,
            enabled = state.persisted.players.size < 30,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, p.cardBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
        ) {
            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Добавить игрока", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun PlayerNameDialog(
    title: String,
    initialName: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val p = LocalQuizPalette.current
    var text by remember(initialName) { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.cardElevated,
        title = { Text(title, color = p.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 32) text = it },
                singleLine = true,
                label = { Text("Имя игрока") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = text.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = p.textSecondary)
            }
        }
    )
}
