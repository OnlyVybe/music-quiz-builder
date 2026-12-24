package com.onlyvybe.musicquiz.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.model.QuizMeta
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.CopySummaryButton
import com.onlyvybe.musicquiz.ui.components.ScreenHeader
import com.onlyvybe.musicquiz.ui.components.VolumeSliderContent
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette

@Composable
fun SettingsScreen(
    state: QuizUiState,
    onBack: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSaveMeta: (QuizMeta) -> Unit,
    onExportJson: (android.net.Uri) -> Unit,
    onImportJson: (android.net.Uri) -> Unit,
    onOpenRules: () -> Unit,
    onToggleShowRulesBeforeStart: (Boolean) -> Unit,
    onToggleShowCategoryBadge: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onResetProgressKeepPlayers: () -> Unit
) {
    val p = LocalQuizPalette.current
    val settings = state.persisted.settings
    val meta = state.persisted.meta

    var title by remember(meta.title) { mutableStateOf(meta.title) }
    var subtitle by remember(meta.subtitle) { mutableStateOf(meta.subtitle) }
    var rulesText by remember(meta.rulesText) { mutableStateOf(meta.rulesText) }
    var showResetDialog by remember { mutableStateOf(false) }
    var copiedBanner by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJson(uri) }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) onImportJson(uri) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(title = "Правила и настройки", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Volume block
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ГРОМКОСТЬ МУЗЫКИ", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    VolumeSliderContent(volume = settings.volume, onVolumeChange = onVolumeChange)
                }
            }

            // Quiz title, subtitle & rules editor
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("НАЗВАНИЕ И ПРАВИЛА ИГРЫ", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Название игры") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it },
                        label = { Text("Подзаголовок") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = rulesText,
                        onValueChange = { rulesText = it },
                        label = { Text("Текст правил") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onSaveMeta(QuizMeta(title, subtitle, rulesText)) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                        ) {
                            Text("Сохранить", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenRules,
                            modifier = Modifier.height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.MenuBook, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Предпросмотр")
                        }
                    }
                }
            }

            // JSON Export / Import
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ЭКСПОРТ / ИМПОРТ СЦЕНАРИЯ (JSON)", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    Text(
                        text = "Сохраняет название, правила, треки, категории и подсказки (без аудиофайлов).",
                        color = p.textSecondary,
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { exportLauncher.launch("music-quiz.json") },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.accentStart.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.accentStart)
                        ) {
                            Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Экспорт", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                            modifier = Modifier.weight(1f).height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.emeraldStart)
                        ) {
                            Icon(Icons.Rounded.FileDownload, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Импорт", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Gameplay switches
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ПАРАМЕТРЫ ИГРЫ И ОФОРМЛЕНИЯ", color = p.accentStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    SettingSwitchRow("Показывать правила перед стартом", settings.showRulesBeforeStart, onToggleShowRulesBeforeStart)
                    SettingSwitchRow("Показывать категорию/тег в раунде", settings.showCategoryBadge, onToggleShowCategoryBadge)
                    SettingSwitchRow("Не гасить экран во время игры", settings.keepScreenOn, onToggleKeepScreenOn)
                    SettingSwitchRow("Тёмная тема", settings.darkTheme, onToggleDarkTheme)
                }
            }

            // Reset
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = p.card,
                border = BorderStroke(1.dp, p.cardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("СБРОС", color = p.dangerStart, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                    OutlinedButton(
                        onClick = {
                            copiedBanner = false
                            showResetDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, p.dangerStart.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.dangerStart)
                    ) {
                        Text("Сбросить прогресс и очки", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = p.cardElevated,
            title = { Text("Сбросить прогресс и очки?", color = p.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Треки и имена игроков сохранятся, но очки, подсказки и отметки раундов будут очищены.", color = p.textSecondary)
                    CopySummaryButton(summaryText = state.buildShareSummary(), onCopied = { copiedBanner = true })
                    AnimatedVisibility(visible = copiedBanner) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = p.emeraldStart.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, p.emeraldStart.copy(alpha = 0.55f))
                        ) {
                            Text("Итоги скопированы", color = p.emeraldStart, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetProgressKeepPlayers()
                }) {
                    Text("Сбросить", color = p.dangerStart, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Отмена", color = p.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val p = LocalQuizPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = p.textPrimary, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = p.onAccent,
                checkedTrackColor = p.accentStart
            )
        )
    }
}
