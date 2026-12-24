package com.onlyvybe.musicquiz.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.onlyvybe.musicquiz.model.Player
import com.onlyvybe.musicquiz.ui.QuizUiState
import com.onlyvybe.musicquiz.ui.components.ScreenHeader
import com.onlyvybe.musicquiz.ui.theme.LocalQuizPalette

@Composable
fun PlayersScreen(
    state: QuizUiState,
    onBack: () -> Unit,
    onAddPlayer: (String) -> Boolean,
    onAddTenPlayers: () -> Unit,
    onRenamePlayer: (String, String) -> Unit,
    onDeletePlayer: (String) -> Unit
) {
    val p = LocalQuizPalette.current
    val players = state.persisted.players

    var showAddDialog by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<Player?>(null) }
    var deleteTarget by remember { mutableStateOf<Player?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ScreenHeader(title = "Игроки (${players.size} / 30)", onBack = onBack)

        if (players.isEmpty()) {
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
                        Text("Список игроков пуст", color = p.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Добавьте участников по одному или создайте сразу 10 игроков для быстрого старта.",
                            color = p.textSecondary,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddTenPlayers,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                        ) {
                            Icon(Icons.Rounded.GroupAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Добавить 10 игроков", fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showAddDialog = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, p.cardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.textPrimary)
                        ) {
                            Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Добавить одного игрока")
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
                items(players, key = { it.id }) { player ->
                    val score = state.persisted.scoreFor(player.id)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { renameTarget = player },
                        shape = RoundedCornerShape(18.dp),
                        color = p.card,
                        border = BorderStroke(1.dp, p.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(player.name, color = p.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Text("Счёт: $score", color = p.emeraldStart, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            IconButton(onClick = { renameTarget = player }) {
                                Icon(Icons.Rounded.Edit, "Переименовать", tint = p.amberStart)
                            }
                            IconButton(onClick = {
                                if (score > 0) deleteTarget = player else onDeletePlayer(player.id)
                            }) {
                                Icon(Icons.Rounded.Delete, "Удалить", tint = p.textSecondary)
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
                    onClick = { showAddDialog = true },
                    enabled = players.size < 30,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accentEnd, contentColor = p.onAccent)
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Добавить игрока", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showAddDialog) {
        PlayerNameDialog(
            title = "Добавить игрока",
            initialName = "Игрок ${players.size + 1}",
            confirmLabel = "Добавить",
            onDismiss = { showAddDialog = false },
            onConfirm = { name ->
                onAddPlayer(name)
                showAddDialog = false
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
            text = { Text("У игрока «${target.name}» уже $score очков. Удалить?", color = p.textSecondary) },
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
