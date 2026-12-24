package com.onlyvybe.musicquiz.model

import java.util.UUID

enum class AppScreen {
    HOME,
    ROUND,
    ROUNDS_GRID,
    TRACKS_EDITOR,
    PLAYERS,
    RESULTS,
    SETTINGS
}

enum class RoundPhase {
    GUESS,
    ANSWER
}

data class Track(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val artist: String = "",
    val year: Int? = null,
    val category: String = "",
    val hint: String = "",
    val guessAudioUri: String? = null,
    val guessAudioName: String? = null,
    val answerAudioUri: String? = null,
    val answerAudioName: String? = null
) {
    fun formattedSubtitle(): String {
        val parts = mutableListOf<String>()
        if (artist.isNotBlank()) parts.add(artist.trim())
        if (year != null && year > 0) parts.add("($year)")
        return parts.joinToString(" ")
    }
}

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String
)

data class QuizMeta(
    val title: String = DEFAULT_TITLE,
    val subtitle: String = DEFAULT_SUBTITLE,
    val rulesText: String = DEFAULT_RULES
) {
    companion object {
        const val DEFAULT_TITLE = "Музыкальный квиз"
        const val DEFAULT_SUBTITLE = "Создайте свой плейлист и играйте с друзьями"
        const val DEFAULT_RULES =
            "Правила игры:\n" +
            "1. Включите короткий фрагмент трека в фазе «Угадываем».\n" +
            "2. Участники называют песню и/или исполнителя (можно играть командами).\n" +
            "3. При необходимости откройте текстовую подсказку.\n" +
            "4. Нажмите «Правильный ответ», чтобы открыть название и отметить тех, кто угадал."
    }
}

data class QuizSettings(
    val volume: Float = 1f,
    val showRulesOnLaunch: Boolean = true,
    val showRulesBeforeStart: Boolean = true,
    val showCategoryBadge: Boolean = false,
    val keepScreenOn: Boolean = true,
    val darkTheme: Boolean = true
)

data class PersistedQuizState(
    val meta: QuizMeta = QuizMeta(),
    val tracks: List<Track> = emptyList(),
    val currentRoundIndex: Int = 0, // 0-based index into tracks
    val completedRounds: Set<Int> = emptySet(), // 1-based round numbers
    val hintUsedRounds: Set<Int> = emptySet(), // 1-based round numbers
    val players: List<Player> = emptyList(),
    val votesByRound: Map<Int, Set<String>> = emptyMap(), // 1-based round -> playerIds
    val settings: QuizSettings = QuizSettings()
) {
    val currentRoundNumber: Int
        get() = if (tracks.isEmpty()) 1 else (currentRoundIndex.coerceIn(0, tracks.lastIndex) + 1)

    val hasProgress: Boolean
        get() = completedRounds.isNotEmpty() || currentRoundIndex > 0 || votesByRound.isNotEmpty()

    fun scoreFor(playerId: String): Int =
        votesByRound.values.count { playerId in it }

    fun guessedRoundsFor(playerId: String): List<Int> =
        votesByRound.entries
            .filter { playerId in it.value }
            .map { it.key }
            .sorted()

    fun withoutHintCountFor(playerId: String): Int =
        votesByRound.entries.count { (round, ids) ->
            playerId in ids && round !in hintUsedRounds
        }

    fun countByCategory(playerId: String, category: String): Int {
        val target = category.trim()
        if (target.isEmpty()) return 0
        return votesByRound.entries.count { (round, ids) ->
            val track = tracks.getOrNull(round - 1)
            playerId in ids && track != null && track.category.trim().equals(target, ignoreCase = true)
        }
    }

    fun uniqueCategories(): List<String> =
        tracks.map { it.category.trim() }
            .filter { it.isNotEmpty() }
            .distinctBy { it.lowercase() }

    fun playedRoundsOrdered(): List<Int> {
        val maxVoted = votesByRound.keys.maxOrNull() ?: 0
        val base = if (completedRounds.isNotEmpty()) {
            completedRounds + votesByRound.keys
        } else if (maxVoted > 0) {
            (1..maxVoted).toSet()
        } else {
            emptySet()
        }
        return base.filter { it in 1..tracks.size }.sorted()
    }

    fun bestStreakFor(playerId: String): Int {
        val played = playedRoundsOrdered()
        if (played.isEmpty()) return 0
        var best = 0
        var current = 0
        for (round in played) {
            if (playerId in votesByRound[round].orEmpty()) {
                current++
                if (current > best) best = current
            } else {
                current = 0
            }
        }
        return best
    }

    fun maxScore(): Int =
        players.maxOfOrNull { scoreFor(it.id) } ?: 0
}

data class AudioState(
    val activeUri: String? = null,
    val isPlaying: Boolean = false,
    val isPrepared: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

enum class RulesPopupMode {
    FIRST_LAUNCH,
    BEFORE_START,
    INFO
}

data class RulesPopupState(
    val visible: Boolean = false,
    val mode: RulesPopupMode = RulesPopupMode.INFO
)

data class RankedPlayerGroup(
    val place: Int,
    val score: Int,
    val players: List<Player>
)

data class NominationResult(
    val title: String,
    val winnersText: String,
    val valueText: String
)

data class LeaderRaceSeries(
    val player: Player,
    val cumulativeScores: List<Int>
)
