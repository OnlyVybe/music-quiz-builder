package com.onlyvybe.musicquiz.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.onlyvybe.musicquiz.audio.AudioPlayerController
import com.onlyvybe.musicquiz.data.QuizStorage
import com.onlyvybe.musicquiz.model.AppScreen
import com.onlyvybe.musicquiz.model.AudioState
import com.onlyvybe.musicquiz.model.LeaderRaceSeries
import com.onlyvybe.musicquiz.model.NominationResult
import com.onlyvybe.musicquiz.model.PersistedQuizState
import com.onlyvybe.musicquiz.model.Player
import com.onlyvybe.musicquiz.model.QuizMeta
import com.onlyvybe.musicquiz.model.RankedPlayerGroup
import com.onlyvybe.musicquiz.model.RoundPhase
import com.onlyvybe.musicquiz.model.RulesPopupMode
import com.onlyvybe.musicquiz.model.RulesPopupState
import com.onlyvybe.musicquiz.model.Track
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class QuizUiState(
    val persisted: PersistedQuizState = PersistedQuizState(),
    val screen: AppScreen = AppScreen.HOME,
    val activeRound: Int = 1, // 1-based
    val roundPhase: RoundPhase = RoundPhase.GUESS,
    val hintVisible: Boolean = false,
    val volumePopoverVisible: Boolean = false,
    val rulesPopup: RulesPopupState = RulesPopupState(),
    val restartConfirmDialogVisible: Boolean = false,
    val showTrackTitlesInGrid: Boolean = false,
    val expandedResultsStats: Boolean = false,
    val expandedPlayerIdInResults: String? = null,
    val snackbarMessage: String? = null
) {
    val totalRounds: Int
        get() = persisted.tracks.size

    val activeTrack: Track?
        get() = persisted.tracks.getOrNull(activeRound - 1)

    val volume: Float
        get() = persisted.settings.volume

    val hasProgress: Boolean
        get() = persisted.hasProgress

    fun votesForRound(round: Int): Set<String> =
        persisted.votesByRound[round].orEmpty()

    fun rankedGroups(): List<RankedPlayerGroup> {
        if (persisted.players.isEmpty()) return emptyList()
        val sorted = persisted.players
            .map { it to persisted.scoreFor(it.id) }
            .sortedWith(
                compareByDescending<Pair<Player, Int>> { it.second }
                    .thenByDescending { persisted.withoutHintCountFor(it.first.id) }
                    .thenBy { it.first.name }
            )

        val result = mutableListOf<RankedPlayerGroup>()
        var currentPlace = 1
        var index = 0
        while (index < sorted.size) {
            val score = sorted[index].second
            val sameScorePlayers = mutableListOf<Player>()
            while (index < sorted.size && sorted[index].second == score) {
                sameScorePlayers.add(sorted[index].first)
                index++
            }
            result.add(
                RankedPlayerGroup(
                    place = currentPlace,
                    score = score,
                    players = sameScorePlayers
                )
            )
            currentPlace += sameScorePlayers.size
        }
        return result
    }

    fun nominations(): List<NominationResult> {
        val players = persisted.players
        fun bestBy(title: String, metric: (Player) -> Int, unitSuffix: (Int) -> String): NominationResult {
            if (players.isEmpty()) return NominationResult(title, "—", "")
            val scored = players.map { it to metric(it) }
            val maxVal = scored.maxOfOrNull { it.second } ?: 0
            if (maxVal <= 0) return NominationResult(title, "—", "")
            val winners = scored.filter { it.second == maxVal }.map { it.first.name }
            return NominationResult(title, winners.joinToString(", "), unitSuffix(maxVal))
        }

        val list = mutableListOf<NominationResult>()
        persisted.uniqueCategories().take(4).forEach { cat ->
            list.add(
                bestBy(
                    title = "Знаток «$cat»",
                    metric = { persisted.countByCategory(it.id, cat) },
                    unitSuffix = { "$it очк." }
                )
            )
        }
        list.add(
            bestBy(
                title = "Лучшая серия",
                metric = { persisted.bestStreakFor(it.id) },
                unitSuffix = { "$it подряд" }
            )
        )
        return list
    }

    fun leaderRaceTop5(): Pair<List<Int>, List<LeaderRaceSeries>> {
        val played = persisted.playedRoundsOrdered()
        if (played.size < 2 || persisted.players.isEmpty()) return played to emptyList()
        val top5 = persisted.players
            .sortedWith(
                compareByDescending<Player> { persisted.scoreFor(it.id) }
                    .thenByDescending { persisted.withoutHintCountFor(it.id) }
                    .thenBy { it.name }
            )
            .take(5)

        val series = top5.map { player ->
            var sum = 0
            val points = played.map { round ->
                if (player.id in persisted.votesByRound[round].orEmpty()) sum++
                sum
            }
            LeaderRaceSeries(player = player, cumulativeScores = points)
        }
        return played to series
    }

    fun buildShareSummary(): String {
        val total = totalRounds
        val dateStr = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
        val sb = StringBuilder()
        sb.appendLine(persisted.meta.title)
        sb.appendLine("Дата: $dateStr")
        sb.appendLine("Сыграно раундов: ${persisted.completedRounds.size} из $total")
        sb.appendLine("Подсказок использовано: ${persisted.hintUsedRounds.size}")
        sb.appendLine()
        val groups = rankedGroups()
        if (groups.isEmpty()) {
            sb.appendLine("Список игроков пуст.")
        } else {
            sb.appendLine("ТОП-3:")
            groups.filter { it.place <= 3 }.forEach { group ->
                val names = group.players.joinToString(", ") { player ->
                    "${player.name} (без подск.: ${persisted.withoutHintCountFor(player.id)})"
                }
                sb.appendLine("${group.place} место — $names: ${group.score} из $total")
            }
            sb.appendLine()
            sb.appendLine("НОМИНАЦИИ:")
            nominations().forEach { nom ->
                val v = if (nom.valueText.isNotEmpty()) " (${nom.valueText})" else ""
                sb.appendLine("• ${nom.title}: ${nom.winnersText}$v")
            }
            sb.appendLine()
            sb.appendLine("ПОЛНАЯ ТАБЛИЦА:")
            groups.forEach { group ->
                group.players.forEach { player ->
                    val noHint = persisted.withoutHintCountFor(player.id)
                    val streak = persisted.bestStreakFor(player.id)
                    sb.appendLine("#${group.place} ${player.name} — ${group.score} из $total (без подск.: $noHint, серия: $streak)")
                }
            }
        }
        return sb.toString().trim()
    }
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = QuizStorage(application)
    private val audioPlayer = AudioPlayerController(application) { brokenUri ->
        clearBrokenAudioUri(brokenUri)
    }

    private var saveVolumeJob: Job? = null

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()

    val audioState: StateFlow<AudioState> = audioPlayer.audioState

    init {
        val saved = storage.load()
        audioPlayer.setVolume(saved.settings.volume)
        _uiState.value = QuizUiState(
            persisted = saved,
            screen = AppScreen.HOME,
            activeRound = saved.currentRoundNumber,
            rulesPopup = if (saved.settings.showRulesOnLaunch) {
                RulesPopupState(visible = true, mode = RulesPopupMode.FIRST_LAUNCH)
            } else {
                RulesPopupState(visible = false)
            }
        )
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    private fun clearBrokenAudioUri(brokenUri: String) {
        updatePersisted { p ->
            p.copy(
                tracks = p.tracks.map { t ->
                    t.copy(
                        guessAudioUri = if (t.guessAudioUri == brokenUri) null else t.guessAudioUri,
                        guessAudioName = if (t.guessAudioUri == brokenUri) null else t.guessAudioName,
                        answerAudioUri = if (t.answerAudioUri == brokenUri) null else t.answerAudioUri,
                        answerAudioName = if (t.answerAudioUri == brokenUri) null else t.answerAudioName
                    )
                }
            )
        }
        showMessage("Файл удалён или потерян доступ — привязка очищена")
    }

    fun onPlayCardClicked() {
        val state = _uiState.value
        if (state.persisted.tracks.isEmpty()) {
            navigateTo(AppScreen.TRACKS_EDITOR)
            showMessage("Сначала добавьте хотя бы один раунд")
            return
        }
        if (state.persisted.settings.showRulesBeforeStart) {
            _uiState.update {
                it.copy(rulesPopup = RulesPopupState(visible = true, mode = RulesPopupMode.BEFORE_START))
            }
        } else {
            openRound(state.persisted.currentRoundNumber)
        }
    }

    fun openRulesInfo() {
        _uiState.update {
            it.copy(rulesPopup = RulesPopupState(visible = true, mode = RulesPopupMode.INFO))
        }
    }

    fun dismissRulesPopup(dontShowOnLaunch: Boolean? = null) {
        val popup = _uiState.value.rulesPopup
        if (popup.mode == RulesPopupMode.FIRST_LAUNCH && dontShowOnLaunch != null) {
            updatePersisted { p ->
                p.copy(settings = p.settings.copy(showRulesOnLaunch = !dontShowOnLaunch))
            }
        }
        _uiState.update { it.copy(rulesPopup = RulesPopupState(visible = false)) }
    }

    fun confirmStartFromRulesPopup() {
        val round = _uiState.value.persisted.currentRoundNumber
        _uiState.update { it.copy(rulesPopup = RulesPopupState(visible = false)) }
        openRound(round)
    }

    fun requestRestartFromRoundOne() {
        _uiState.update {
            it.copy(
                rulesPopup = RulesPopupState(visible = false),
                restartConfirmDialogVisible = true
            )
        }
    }

    fun dismissRestartConfirmDialog() {
        _uiState.update { it.copy(restartConfirmDialogVisible = false) }
    }

    fun confirmRestartFromRoundOne() {
        audioPlayer.stop()
        updatePersisted { p ->
            p.copy(
                currentRoundIndex = 0,
                completedRounds = emptySet(),
                hintUsedRounds = emptySet(),
                votesByRound = emptyMap()
            )
        }
        val hasTracks = _uiState.value.persisted.tracks.isNotEmpty()
        _uiState.update {
            it.copy(
                screen = if (hasTracks) AppScreen.ROUND else AppScreen.TRACKS_EDITOR,
                activeRound = 1,
                roundPhase = RoundPhase.GUESS,
                hintVisible = false,
                volumePopoverVisible = false,
                expandedPlayerIdInResults = null,
                restartConfirmDialogVisible = false,
                rulesPopup = RulesPopupState(visible = false)
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen != AppScreen.ROUND) {
            audioPlayer.stop()
        }
        _uiState.update {
            it.copy(screen = screen, volumePopoverVisible = false)
        }
    }

    fun openRound(roundNumber: Int) {
        val total = _uiState.value.persisted.tracks.size
        if (total == 0) {
            navigateTo(AppScreen.TRACKS_EDITOR)
            return
        }
        val clamped = roundNumber.coerceIn(1, total)
        audioPlayer.stop()
        _uiState.update {
            it.copy(
                screen = AppScreen.ROUND,
                activeRound = clamped,
                roundPhase = RoundPhase.GUESS,
                hintVisible = false,
                volumePopoverVisible = false,
                persisted = it.persisted.copy(currentRoundIndex = clamped - 1)
            )
        }
        storage.save(_uiState.value.persisted)
    }

    fun closeRoundToHome() {
        audioPlayer.stop()
        _uiState.update {
            it.copy(screen = AppScreen.HOME, volumePopoverVisible = false)
        }
    }

    fun toggleVolumePopover() {
        _uiState.update { it.copy(volumePopoverVisible = !it.volumePopoverVisible) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioPlayer.setVolume(clamped)
        _uiState.update { state ->
            state.copy(
                persisted = state.persisted.copy(
                    settings = state.persisted.settings.copy(volume = clamped)
                )
            )
        }
        saveVolumeJob?.cancel()
        saveVolumeJob = viewModelScope.launch {
            delay(250L)
            storage.save(_uiState.value.persisted)
        }
    }

    fun toggleGuessAudio() {
        audioPlayer.togglePlayPause(_uiState.value.activeTrack?.guessAudioUri)
    }

    fun replayGuessAudio() {
        audioPlayer.replay(_uiState.value.activeTrack?.guessAudioUri)
    }

    fun toggleAnswerAudio() {
        audioPlayer.togglePlayPause(_uiState.value.activeTrack?.answerAudioUri)
    }

    fun replayAnswerAudio() {
        audioPlayer.replay(_uiState.value.activeTrack?.answerAudioUri)
    }

    fun previewUri(uriString: String?) {
        audioPlayer.togglePlayPause(uriString)
    }

    fun stopAudio() {
        audioPlayer.stop()
    }

    fun toggleHint() {
        val wasVisible = _uiState.value.hintVisible
        val round = _uiState.value.activeRound
        _uiState.update { it.copy(hintVisible = !wasVisible) }
        if (!wasVisible && round !in _uiState.value.persisted.hintUsedRounds) {
            updatePersisted { p -> p.copy(hintUsedRounds = p.hintUsedRounds + round) }
        }
    }

    fun revealAnswer() {
        val track = _uiState.value.activeTrack ?: return
        val round = _uiState.value.activeRound
        _uiState.update {
            it.copy(
                roundPhase = RoundPhase.ANSWER,
                volumePopoverVisible = false
            )
        }
        audioPlayer.fadeOutAndThen(durationMs = 550L) {
            if (_uiState.value.activeRound == round && _uiState.value.roundPhase == RoundPhase.ANSWER) {
                if (!track.answerAudioUri.isNullOrBlank()) {
                    audioPlayer.playUri(track.answerAudioUri)
                } else {
                    audioPlayer.stop()
                }
            }
        }
    }

    fun toggleVote(playerId: String) {
        val round = _uiState.value.activeRound
        updatePersisted { p ->
            val currentVotes = p.votesByRound[round].orEmpty().toMutableSet()
            if (!currentVotes.add(playerId)) currentVotes.remove(playerId)
            val newMap = p.votesByRound.toMutableMap()
            if (currentVotes.isEmpty()) newMap.remove(round) else newMap[round] = currentVotes
            p.copy(votesByRound = newMap)
        }
    }

    fun selectAllVotesForActiveRound() {
        val round = _uiState.value.activeRound
        updatePersisted { p ->
            val allIds = p.players.map { it.id }.toSet()
            val newMap = p.votesByRound.toMutableMap()
            if (allIds.isEmpty()) newMap.remove(round) else newMap[round] = allIds
            p.copy(votesByRound = newMap)
        }
    }

    fun clearAllVotesForActiveRound() {
        val round = _uiState.value.activeRound
        updatePersisted { p ->
            val newMap = p.votesByRound.toMutableMap()
            newMap.remove(round)
            p.copy(votesByRound = newMap)
        }
    }

    fun nextRoundOrFinish() {
        val state = _uiState.value
        val current = state.activeRound
        val total = state.totalRounds
        if (total == 0) return

        val updatedCompleted = state.persisted.completedRounds + current
        if (current < total) {
            val next = current + 1
            _uiState.update {
                it.copy(
                    activeRound = next,
                    roundPhase = RoundPhase.GUESS,
                    hintVisible = false,
                    volumePopoverVisible = false,
                    persisted = it.persisted.copy(
                        currentRoundIndex = next - 1,
                        completedRounds = updatedCompleted
                    )
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    screen = AppScreen.RESULTS,
                    volumePopoverVisible = false,
                    persisted = it.persisted.copy(
                        currentRoundIndex = (total - 1).coerceAtLeast(0),
                        completedRounds = updatedCompleted
                    )
                )
            }
        }
        storage.save(_uiState.value.persisted)
        audioPlayer.fadeOutAndThen(durationMs = 550L) {
            audioPlayer.stop()
        }
    }

    // --- Track Builder CRUD ---
    fun resolveUriName(uri: Uri): String {
        runCatching {
            getApplication<Application>().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        return storage.resolveDisplayName(uri)
    }

    fun saveTrack(track: Track) {
        updatePersisted { p ->
            val idx = p.tracks.indexOfFirst { it.id == track.id }
            val updated = if (idx >= 0) {
                p.tracks.toMutableList().apply { set(idx, track) }
            } else {
                p.tracks + track
            }
            p.copy(tracks = updated)
        }
    }

    fun deleteTrack(trackId: String) {
        updatePersisted { p ->
            val idx = p.tracks.indexOfFirst { it.id == trackId }
            if (idx < 0) return@updatePersisted p
            val removedRound = idx + 1
            val updatedTracks = p.tracks.filterNot { it.id == trackId }

            fun shiftSet(set: Set<Int>): Set<Int> = set.mapNotNull { r ->
                when {
                    r < removedRound -> r
                    r > removedRound -> r - 1
                    else -> null
                }
            }.toSet()

            val shiftedVotes = buildMap<Int, Set<String>> {
                p.votesByRound.forEach { (r, ids) ->
                    when {
                        r < removedRound -> put(r, ids)
                        r > removedRound -> put(r - 1, ids)
                    }
                }
            }

            p.copy(
                tracks = updatedTracks,
                currentRoundIndex = if (updatedTracks.isEmpty()) 0 else p.currentRoundIndex.coerceIn(0, updatedTracks.lastIndex),
                completedRounds = shiftSet(p.completedRounds),
                hintUsedRounds = shiftSet(p.hintUsedRounds),
                votesByRound = shiftedVotes
            )
        }
    }

    fun moveTrack(trackId: String, direction: Int) {
        updatePersisted { p ->
            val idx = p.tracks.indexOfFirst { it.id == trackId }
            val targetIdx = idx + direction
            if (idx < 0 || targetIdx !in p.tracks.indices) return@updatePersisted p
            val list = p.tracks.toMutableList()
            val item = list.removeAt(idx)
            list.add(targetIdx, item)
            p.copy(tracks = list)
        }
    }

    // --- Quiz Meta & Export / Import ---
    fun updateMeta(meta: QuizMeta) {
        updatePersisted { p ->
            p.copy(
                meta = meta.copy(
                    title = meta.title.trim().ifBlank { QuizMeta.DEFAULT_TITLE },
                    subtitle = meta.subtitle.trim().ifBlank { QuizMeta.DEFAULT_SUBTITLE },
                    rulesText = meta.rulesText.trim().ifBlank { QuizMeta.DEFAULT_RULES }
                )
            )
        }
        showMessage("Настройки игры сохранены")
    }

    fun exportQuizToUri(uri: Uri) {
        runCatching {
            val json = storage.exportQuizJson(_uiState.value.persisted.meta, _uiState.value.persisted.tracks)
            getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            } ?: error("Cannot open output stream")
        }.onSuccess {
            showMessage("Квиз экспортирован в JSON")
        }.onFailure {
            showMessage("Не удалось экспортировать JSON")
        }
    }

    fun importQuizFromUri(uri: Uri) {
        runCatching {
            val raw = getApplication<Application>().contentResolver.openInputStream(uri)?.use { inp ->
                inp.bufferedReader(Charsets.UTF_8).readText()
            } ?: error("Cannot open input stream")
            storage.importQuizJson(raw).getOrThrow()
        }.onSuccess { (meta, tracks) ->
            audioPlayer.stop()
            updatePersisted { p ->
                p.copy(
                    meta = meta,
                    tracks = tracks,
                    currentRoundIndex = 0,
                    completedRounds = emptySet(),
                    hintUsedRounds = emptySet(),
                    votesByRound = emptyMap()
                )
            }
            showMessage("Импортировано раундов: ${tracks.size}")
        }.onFailure {
            showMessage("Ошибка чтения JSON-файла")
        }
    }

    // --- Players CRUD ---
    fun addPlayer(rawName: String): Boolean {
        val players = _uiState.value.persisted.players
        if (players.size >= 30) return false
        val name = rawName.trim().ifBlank { "Игрок ${players.size + 1}" }
        updatePersisted { p -> p.copy(players = p.players + Player(id = UUID.randomUUID().toString(), name = name)) }
        return true
    }

    fun addTenDefaultPlayers() {
        val current = _uiState.value.persisted.players
        val toAdd = (30 - current.size).coerceAtMost(10)
        if (toAdd <= 0) return
        val newPlayers = (1..toAdd).map { i ->
            Player(id = UUID.randomUUID().toString(), name = "Игрок ${current.size + i}")
        }
        updatePersisted { p -> p.copy(players = p.players + newPlayers) }
    }

    fun renamePlayer(playerId: String, rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return
        updatePersisted { p ->
            p.copy(players = p.players.map { if (it.id == playerId) it.copy(name = trimmed) else it })
        }
    }

    fun deletePlayer(playerId: String) {
        updatePersisted { p ->
            val newPlayers = p.players.filterNot { it.id == playerId }
            val newVotes = p.votesByRound
                .mapValues { (_, ids) -> ids - playerId }
                .filterValues { it.isNotEmpty() }
            p.copy(players = newPlayers, votesByRound = newVotes)
        }
    }

    // --- UI toggles & Settings ---
    fun toggleShowTrackTitlesInGrid(show: Boolean) {
        _uiState.update { it.copy(showTrackTitlesInGrid = show) }
    }

    fun toggleExpandedResultsStats() {
        _uiState.update { it.copy(expandedResultsStats = !it.expandedResultsStats) }
    }

    fun toggleExpandedPlayerInResults(playerId: String) {
        _uiState.update {
            it.copy(expandedPlayerIdInResults = if (it.expandedPlayerIdInResults == playerId) null else playerId)
        }
    }

    fun setShowRulesBeforeStart(enabled: Boolean) {
        updatePersisted { p -> p.copy(settings = p.settings.copy(showRulesBeforeStart = enabled)) }
    }

    fun setShowCategoryBadge(enabled: Boolean) {
        updatePersisted { p -> p.copy(settings = p.settings.copy(showCategoryBadge = enabled)) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        updatePersisted { p -> p.copy(settings = p.settings.copy(keepScreenOn = enabled)) }
    }

    fun setDarkTheme(enabled: Boolean) {
        updatePersisted { p -> p.copy(settings = p.settings.copy(darkTheme = enabled)) }
    }

    fun resetProgressKeepPlayers(openHome: Boolean = false) {
        audioPlayer.stop()
        updatePersisted { p ->
            p.copy(
                currentRoundIndex = 0,
                completedRounds = emptySet(),
                hintUsedRounds = emptySet(),
                votesByRound = emptyMap()
            )
        }
        _uiState.update {
            it.copy(
                activeRound = 1,
                roundPhase = RoundPhase.GUESS,
                hintVisible = false,
                volumePopoverVisible = false,
                expandedPlayerIdInResults = null,
                screen = if (openHome) AppScreen.HOME else it.screen
            )
        }
    }

    fun resetEverything(openHome: Boolean = true) {
        audioPlayer.stop()
        val settings = _uiState.value.persisted.settings
        val fresh = PersistedQuizState(settings = settings)
        _uiState.update {
            it.copy(
                persisted = fresh,
                activeRound = 1,
                roundPhase = RoundPhase.GUESS,
                hintVisible = false,
                volumePopoverVisible = false,
                expandedPlayerIdInResults = null,
                screen = if (openHome) AppScreen.HOME else it.screen
            )
        }
        storage.save(fresh)
    }

    fun pauseAudio() {
        audioPlayer.pause()
    }

    fun releaseAudio() {
        saveVolumeJob?.cancel()
        storage.save(_uiState.value.persisted)
        audioPlayer.release()
    }

    private fun updatePersisted(transform: (PersistedQuizState) -> PersistedQuizState) {
        _uiState.update { it.copy(persisted = transform(it.persisted)) }
        storage.save(_uiState.value.persisted)
    }

    override fun onCleared() {
        releaseAudio()
        super.onCleared()
    }
}
