package com.onlyvybe.musicquiz.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.onlyvybe.musicquiz.model.AudioState
import com.onlyvybe.musicquiz.model.Track
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.ScreenHeader
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette
import java.util.UUID

@Composable
fun TracksEditorScreen(
    state: QuizUiState,
    audioState: AudioState,
    onBack: () -> Unit,
    onSaveTrack: (Track) -> Unit,
    onDeleteTrack: (String) -> Unit,
    onMoveTrack: (String, Int) -> Unit,
    onResolveUriName: (Uri) -> String,
    onPreviewUri: (String?) -> Unit,
    onStopAudio: () -> Unit
) {
    val p = LocalQuizPalette.current
    val tracks = state.persisted.tracks

    var editorTrack by remember { mutableStateOf<Track?>(null) }
    var isNewTrack by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Track?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(
            title = "Конструктор (${tracks.size})",
            onBack = {
                onStopAudio()
                onBack()
            }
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
                    shape = RoundedCornerShape(24.dp),
                    color = p.card,
                    border = BorderStroke(1.dp, p.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.accentStart.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryMusic,
                                contentDescription = null,
                                tint = p.accentStart,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Пока нет ни одного раунда",
                            color = p.textPrimary,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Добавьте свой первый трек, укажите название, подсказку и при желании прикрепите аудиофайлы с телефона.",
                            color = p.textSecondary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = {
                                isNewTrack = true
                                editorTrack = Track(title = "")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.accentEnd,
                                contentColor = p.onAccent
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Добавить первый трек", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(tracks, key = { _, t -> t.id }) { index, track ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                isNewTrack = false
                                editorTrack = track
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = p.card,
                        border = BorderStroke(1.dp, p.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(p.accentStart.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    color = p.accentStart,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    color = p.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = track.formattedSubtitle().ifBlank { "Без исполнителя" }
                                Text(
                                    text = sub,
                                    color = p.textSecondary,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (track.category.isNotBlank()) {
                                        Text(
                                            text = track.category,
                                            color = p.accentStart,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    val hasGuess = !track.guessAudioUri.isNullOrBlank()
                                    val hasAns = !track.answerAudioUri.isNullOrBlank()
                                    Text(
                                        text = when {
                                            hasGuess && hasAns -> "Аудио: вопрос + ответ"
                                            hasGuess -> "Аудио: только вопрос"
                                            hasAns -> "Аудио: только ответ"
                                            else -> "Без аудиофайла"
                                        },
                                        color = if (hasGuess || hasAns) p.emeraldStart else p.textSecondary.copy(alpha = 0.7f),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Column {
                                IconButton(
                                    onClick = { onMoveTrack(track.id, -1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        contentDescription = "Выше",
                                        tint = if (index > 0) p.textSecondary else p.textSecondary.copy(alpha = 0.25f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveTrack(track.id, 1) },
                                    enabled = index < tracks.lastIndex,
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        contentDescription = "Ниже",
                                        tint = if (index < tracks.lastIndex) p.textSecondary else p.textSecondary.copy(alpha = 0.25f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    isNewTrack = false
                                    editorTrack = track
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Edit, "Изменить", tint = p.amberStart, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { deleteTarget = track },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Rounded.Delete, "Удалить", tint = p.dangerStart.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Button(
                    onClick = {
                        isNewTrack = true
                        editorTrack = Track(id = UUID.randomUUID().toString(), title = "")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = p.accentEnd,
                        contentColor = p.onAccent
                    )
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Добавить раунд", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    editorTrack?.let { draft ->
        TrackEditDialog(
            initialTrack = draft,
            isNew = isNewTrack,
            audioState = audioState,
            onResolveUriName = onResolveUriName,
            onPreviewUri = onPreviewUri,
            onStopAudio = onStopAudio,
            onDismiss = {
                onStopAudio()
                editorTrack = null
            },
            onSave = { updated ->
                onStopAudio()
                onSaveTrack(updated)
                editorTrack = null
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = p.cardElevated,
            title = { Text("Удалить раунд?", color = p.textPrimary) },
            text = { Text("Удалить «${target.title}» из списка треков?", color = p.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteTrack(target.id)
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
private fun TrackEditDialog(
    initialTrack: Track,
    isNew: Boolean,
    audioState: AudioState,
    onResolveUriName: (Uri) -> String,
    onPreviewUri: (String?) -> Unit,
    onStopAudio: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (Track) -> Unit
) {
    val p = LocalQuizPalette.current

    var title by remember(initialTrack.id) { mutableStateOf(initialTrack.title) }
    var artist by remember(initialTrack.id) { mutableStateOf(initialTrack.artist) }
    var yearText by remember(initialTrack.id) { mutableStateOf(initialTrack.year?.toString().orEmpty()) }
    var category by remember(initialTrack.id) { mutableStateOf(initialTrack.category) }
    var hint by remember(initialTrack.id) { mutableStateOf(initialTrack.hint) }
    var guessUri by remember(initialTrack.id) { mutableStateOf(initialTrack.guessAudioUri) }
    var guessName by remember(initialTrack.id) { mutableStateOf(initialTrack.guessAudioName) }
    var answerUri by remember(initialTrack.id) { mutableStateOf(initialTrack.answerAudioUri) }
    var answerName by remember(initialTrack.id) { mutableStateOf(initialTrack.answerAudioName) }

    val guessPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            guessUri = uri.toString()
            guessName = onResolveUriName(uri)
        }
    }

    val answerPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            answerUri = uri.toString()
            answerName = onResolveUriName(uri)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = p.cardElevated,
            border = BorderStroke(1.dp, p.cardBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isNew) "Новый раунд" else "Редактировать раунд",
                        color = p.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Закрыть", tint = p.textSecondary)
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название трека *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Исполнитель (необязательно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) yearText = it },
                        label = { Text("Год") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = category,
                        onValueChange = { if (it.length <= 24) category = it },
                        label = { Text("Категория / тег") },
                        placeholder = { Text("Рок, Поп, RU...") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text("Текстовая подсказка (необязательно)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                AudioPickerCard(
                    title = "Аудио вопроса («Угадываем»)",
                    fileName = guessName,
                    uri = guessUri,
                    isPlaying = guessUri != null && audioState.activeUri == guessUri && audioState.isPlaying,
                    onPick = { guessPicker.launch(arrayOf("audio/*")) },
                    onPreview = { onPreviewUri(guessUri) },
                    onClear = {
                        if (audioState.activeUri == guessUri) onStopAudio()
                        guessUri = null
                        guessName = null
                    }
                )

                AudioPickerCard(
                    title = "Аудио ответа («Правильный ответ»)",
                    fileName = answerName,
                    uri = answerUri,
                    isPlaying = answerUri != null && audioState.activeUri == answerUri && audioState.isPlaying,
                    onPick = { answerPicker.launch(arrayOf("audio/*")) },
                    onPreview = { onPreviewUri(answerUri) },
                    onClear = {
                        if (audioState.activeUri == answerUri) onStopAudio()
                        answerUri = null
                        answerName = null
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, p.cardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textSecondary)
                    ) {
                        Text("Отмена")
                    }
                    Button(
                        onClick = {
                            onSave(
                                initialTrack.copy(
                                    title = title.trim(),
                                    artist = artist.trim(),
                                    year = yearText.toIntOrNull()?.takeIf { it > 0 },
                                    category = category.trim(),
                                    hint = hint.trim(),
                                    guessAudioUri = guessUri,
                                    guessAudioName = guessName,
                                    answerAudioUri = answerUri,
                                    answerAudioName = answerName
                                )
                            )
                        },
                        enabled = title.trim().isNotEmpty(),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = p.accentEnd,
                            contentColor = p.onAccent
                        )
                    ) {
                        Text("Сохранить", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioPickerCard(
    title: String,
    fileName: String?,
    uri: String?,
    isPlaying: Boolean,
    onPick: () -> Unit,
    onPreview: () -> Unit,
    onClear: () -> Unit
) {
    val p = LocalQuizPalette.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = p.card,
        border = BorderStroke(1.dp, p.cardBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.AudioFile, null, tint = p.amberStart, modifier = Modifier.size(18.dp))
                Text(title, color = p.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            if (uri.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onPick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, p.accentStart.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.accentStart)
                ) {
                    Text("Выбрать аудиофайл с телефона", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Text(
                    text = fileName ?: "Аудиофайл прикреплён",
                    color = p.emeraldStart,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onPreview,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, p.amberStart.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.amberStart)
                    ) {
                        Icon(if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isPlaying) "Стоп" else "Тест", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onClear,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, p.dangerStart.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.dangerStart)
                    ) {
                        Text("Убрать файл", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
