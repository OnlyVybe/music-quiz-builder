package com.onlyvybe.musicquiz.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.onlyvybe.musicquiz.model.RulesPopupMode
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette
import kotlin.math.roundToInt

@Composable
fun QuizBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalQuizPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(p.backgroundBrush),
        content = content
    )
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    val p = LocalQuizPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            shape = CircleShape,
            color = p.card,
            border = BorderStroke(1.dp, p.cardBorder)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Назад",
                    tint = p.textPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Text(
            text = title,
            color = p.textPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun RulesPopupDialog(
    rulesText: String,
    mode: RulesPopupMode,
    hasProgress: Boolean = false,
    currentRound: Int = 1,
    onDismiss: (dontShowOnLaunch: Boolean?) -> Unit,
    onStart: () -> Unit,
    onRestartFromRoundOne: () -> Unit = {}
) {
    val p = LocalQuizPalette.current
    var dontShowAgain by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (mode != RulesPopupMode.FIRST_LAUNCH) onDismiss(null) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = p.cardElevated,
            border = BorderStroke(1.2.dp, p.cardBorder),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(p.accentBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = p.onAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = "Правила игры",
                        color = p.textPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Text(
                        text = rulesText,
                        color = p.textPrimary,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RuleTipRow(
                        icon = { Icon(Icons.Rounded.PlayArrow, null, tint = p.amberStart, modifier = Modifier.size(18.dp)) },
                        text = "Нажмите кнопку Play, чтобы включить фрагмент вопроса."
                    )
                    RuleTipRow(
                        icon = { Icon(Icons.Rounded.Lightbulb, null, tint = p.amberStart, modifier = Modifier.size(18.dp)) },
                        text = "Если трудно — откройте текстовую подсказку."
                    )
                    RuleTipRow(
                        icon = { Icon(Icons.Rounded.CheckCircle, null, tint = p.emeraldStart, modifier = Modifier.size(18.dp)) },
                        text = "Нажмите «Правильный ответ» — откроется название и голосование галочками."
                    )
                }

                if (mode == RulesPopupMode.FIRST_LAUNCH) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { dontShowAgain = !dontShowAgain }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = dontShowAgain,
                            onCheckedChange = { dontShowAgain = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = p.accentStart,
                                uncheckedColor = p.textSecondary
                            )
                        )
                        Text(
                            text = "Не показывать при запуске",
                            color = p.textSecondary,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (mode) {
                    RulesPopupMode.FIRST_LAUNCH -> {
                        Button(
                            onClick = { onDismiss(dontShowAgain) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.accentEnd,
                                contentColor = p.onAccent
                            )
                        ) {
                            Text("Понятно, поехали!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    RulesPopupMode.BEFORE_START -> {
                        if (hasProgress) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = onStart,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = p.accentEnd,
                                        contentColor = p.onAccent
                                    )
                                ) {
                                    Text("Продолжить (раунд $currentRound)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onDismiss(null) },
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, p.cardBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
                                    ) {
                                        Text("Отмена", fontSize = 14.sp)
                                    }
                                    OutlinedButton(
                                        onClick = onRestartFromRoundOne,
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(48.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, p.dangerStart.copy(alpha = 0.6f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.dangerStart)
                                    ) {
                                        Text("Начать с 1 раунда", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onDismiss(null) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.dp, p.cardBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
                                ) {
                                    Text("Отмена", fontSize = 15.sp)
                                }
                                Button(
                                    onClick = onStart,
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = p.accentEnd,
                                        contentColor = p.onAccent
                                    )
                                ) {
                                    Text("Начать!", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    RulesPopupMode.INFO -> {
                        Button(
                            onClick = { onDismiss(null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.accentEnd,
                                contentColor = p.onAccent
                            )
                        ) {
                            Text("Закрыть", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleTipRow(icon: @Composable () -> Unit, text: String) {
    val p = LocalQuizPalette.current
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(modifier = Modifier.padding(top = 2.dp)) { icon() }
        Text(
            text = text,
            color = p.textSecondary,
            fontSize = 14.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
fun VolumeSliderContent(
    volume: Float,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalQuizPalette.current
    val percent = (volume.coerceIn(0f, 1f) * 100f).roundToInt()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (percent == 0) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = p.amberStart,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Громкость",
                    color = p.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "$percent%",
                color = p.amberStart,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = volume.coerceIn(0f, 1f),
            onValueChange = onVolumeChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = p.amberStart,
                activeTrackColor = p.amberEnd,
                inactiveTrackColor = p.cardBorder
            )
        )
    }
}

@Composable
fun RoundProgressDots(
    positionMs: Int,
    durationMs: Int,
    dotCount: Int = 14,
    activeColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalQuizPalette.current
    val fill = activeColor ?: p.amberStart
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val filledDots = (progress * dotCount).roundToInt().coerceIn(0, dotCount)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(dotCount) { index ->
            val active = index < filledDots
            Box(
                modifier = Modifier
                    .size(if (active) 9.dp else 7.dp)
                    .clip(CircleShape)
                    .background(if (active) fill else p.textSecondary.copy(alpha = 0.25f))
            )
        }
    }
}

@Composable
fun QuizPill(
    text: String,
    borderColor: Color,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CopySummaryButton(
    summaryText: String,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalQuizPalette.current
    val clipboard = LocalClipboardManager.current
    OutlinedButton(
        onClick = {
            clipboard.setText(AnnotatedString(summaryText))
            onCopied()
        },
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.7f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.emeraldStart)
    ) {
        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Скопировать итоги в буфер обмена", textAlign = TextAlign.Center)
    }
}

@Composable
fun RestartConfirmDialog(
    summaryText: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val p = LocalQuizPalette.current
    var copiedBanner by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.cardElevated,
        title = { Text("Начать игру заново с 1-го раунда?", color = p.textPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Текущие очки и отметки будут сброшены. Треки, игроки, громкость и настройки сохранятся.",
                    color = p.textSecondary,
                    fontSize = 14.sp
                )
                CopySummaryButton(
                    summaryText = summaryText,
                    onCopied = { copiedBanner = true }
                )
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
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = p.accentEnd,
                    contentColor = p.onAccent
                )
            ) {
                Text("Начать с 1 раунда", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = p.textSecondary)
            }
        }
    )
}

fun formatTimeMs(ms: Int): String {
    val totalSec = (ms.coerceAtLeast(0) / 1000)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}

fun roundsWord(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        mod100 in 11..14 -> "раундов"
        mod10 == 1 -> "раунд"
        mod10 in 2..4 -> "раунда"
        else -> "раундов"
    }
}
