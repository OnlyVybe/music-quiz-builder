package com.onlyvybe.musicquiz.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.onlyvybe.musicquiz.model.PersistedQuizState
import com.onlyvybe.musicquiz.model.Player
import com.onlyvybe.musicquiz.model.QuizMeta
import com.onlyvybe.musicquiz.model.QuizSettings
import com.onlyvybe.musicquiz.model.Track
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class QuizStorage(private val context: Context) {

    private val stateFile: File
        get() = File(context.filesDir, "music_quiz_state.json")

    private val tempFile: File
        get() = File(context.filesDir, "music_quiz_state.json.tmp")

    fun load(): PersistedQuizState {
        val file = stateFile
        if (!file.exists()) return PersistedQuizState()

        return runCatching {
            val root = JSONObject(file.readText(Charsets.UTF_8))

            val metaObj = root.optJSONObject("meta") ?: JSONObject()
            val meta = QuizMeta(
                title = metaObj.optString("title").ifBlank { QuizMeta.DEFAULT_TITLE },
                subtitle = metaObj.optString("subtitle").ifBlank { QuizMeta.DEFAULT_SUBTITLE },
                rulesText = metaObj.optString("rulesText").ifBlank { QuizMeta.DEFAULT_RULES }
            )

            val tracks = parseTracks(root.optJSONArray("tracks"))
            val maxRound = tracks.size

            val playersArr = root.optJSONArray("players") ?: JSONArray()
            val players = buildList {
                for (i in 0 until playersArr.length()) {
                    val obj = playersArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
                    val name = obj.optString("name").takeIf { it.isNotBlank() } ?: "Игрок ${i + 1}"
                    add(Player(id = id, name = name))
                }
            }

            val completedArr = root.optJSONArray("completedRounds") ?: JSONArray()
            val completedRounds = buildSet {
                for (i in 0 until completedArr.length()) {
                    val r = completedArr.optInt(i, -1)
                    if (r in 1..maxRound) add(r)
                }
            }

            val hintArr = root.optJSONArray("hintUsedRounds") ?: JSONArray()
            val hintUsedRounds = buildSet {
                for (i in 0 until hintArr.length()) {
                    val r = hintArr.optInt(i, -1)
                    if (r in 1..maxRound) add(r)
                }
            }

            val votesObj = root.optJSONObject("votesByRound") ?: JSONObject()
            val votesByRound = buildMap<Int, Set<String>> {
                val keys = votesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val roundNum = key.toIntOrNull() ?: continue
                    if (roundNum !in 1..maxRound) continue
                    val arr = votesObj.optJSONArray(key) ?: continue
                    val ids = buildSet {
                        for (i in 0 until arr.length()) {
                            val pid = arr.optString(i)
                            if (pid.isNotBlank()) add(pid)
                        }
                    }
                    if (ids.isNotEmpty()) put(roundNum, ids)
                }
            }

            val sObj = root.optJSONObject("settings") ?: JSONObject()
            val settings = QuizSettings(
                volume = sObj.optDouble("volume", 1.0).toFloat().coerceIn(0f, 1f),
                showRulesOnLaunch = sObj.optBoolean("showRulesOnLaunch", true),
                showRulesBeforeStart = sObj.optBoolean("showRulesBeforeStart", true),
                showCategoryBadge = sObj.optBoolean("showCategoryBadge", false),
                keepScreenOn = sObj.optBoolean("keepScreenOn", true),
                darkTheme = sObj.optBoolean("darkTheme", true)
            )

            val currentRoundIndex = if (tracks.isEmpty()) 0 else {
                root.optInt("currentRoundIndex", 0).coerceIn(0, tracks.lastIndex)
            }

            PersistedQuizState(
                meta = meta,
                tracks = tracks,
                currentRoundIndex = currentRoundIndex,
                completedRounds = completedRounds,
                hintUsedRounds = hintUsedRounds,
                players = players,
                votesByRound = votesByRound,
                settings = settings
            )
        }.getOrElse {
            PersistedQuizState()
        }
    }

    fun save(state: PersistedQuizState) {
        runCatching {
            val root = JSONObject().apply {
                put("meta", encodeMeta(state.meta))
                put("tracks", encodeTracks(state.tracks, includeAudioUris = true))
                put("currentRoundIndex", state.currentRoundIndex)
                put("completedRounds", JSONArray(state.completedRounds.sorted()))
                put("hintUsedRounds", JSONArray(state.hintUsedRounds.sorted()))

                val playersArr = JSONArray()
                state.players.forEach { p ->
                    playersArr.put(
                        JSONObject().apply {
                            put("id", p.id)
                            put("name", p.name)
                        }
                    )
                }
                put("players", playersArr)

                val votesObj = JSONObject()
                state.votesByRound.forEach { (round, ids) ->
                    if (ids.isNotEmpty()) {
                        votesObj.put(round.toString(), JSONArray(ids.toList()))
                    }
                }
                put("votesByRound", votesObj)

                put(
                    "settings",
                    JSONObject().apply {
                        put("volume", state.settings.volume.coerceIn(0f, 1f).toDouble())
                        put("showRulesOnLaunch", state.settings.showRulesOnLaunch)
                        put("showRulesBeforeStart", state.settings.showRulesBeforeStart)
                        put("showCategoryBadge", state.settings.showCategoryBadge)
                        put("keepScreenOn", state.settings.keepScreenOn)
                        put("darkTheme", state.settings.darkTheme)
                    }
                )
            }

            val tmp = tempFile
            tmp.writeText(root.toString(), Charsets.UTF_8)
            val target = stateFile
            if (!tmp.renameTo(target)) {
                target.writeText(root.toString(), Charsets.UTF_8)
                tmp.delete()
            }
        }
    }

    fun exportQuizJson(meta: QuizMeta, tracks: List<Track>): String {
        val root = JSONObject().apply {
            put("format", "music-quiz-builder-v1")
            put("meta", encodeMeta(meta))
            put("tracks", encodeTracks(tracks, includeAudioUris = false))
        }
        return root.toString(2)
    }

    fun importQuizJson(rawJson: String): Result<Pair<QuizMeta, List<Track>>> = runCatching {
        val root = JSONObject(rawJson)
        val metaObj = root.optJSONObject("meta") ?: JSONObject()
        val meta = QuizMeta(
            title = metaObj.optString("title").ifBlank { QuizMeta.DEFAULT_TITLE },
            subtitle = metaObj.optString("subtitle").ifBlank { QuizMeta.DEFAULT_SUBTITLE },
            rulesText = metaObj.optString("rulesText").ifBlank { QuizMeta.DEFAULT_RULES }
        )
        val tracks = parseTracks(root.optJSONArray("tracks")).map {
            it.copy(
                id = UUID.randomUUID().toString(),
                guessAudioUri = null,
                guessAudioName = null,
                answerAudioUri = null,
                answerAudioName = null
            )
        }
        meta to tracks
    }

    fun resolveDisplayName(uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return@use cursor.getString(idx)
                }
                null
            } ?: uri.lastPathSegment ?: "Аудиофайл"
        }.getOrDefault(uri.lastPathSegment ?: "Аудиофайл")
    }

    private fun encodeMeta(meta: QuizMeta): JSONObject = JSONObject().apply {
        put("title", meta.title)
        put("subtitle", meta.subtitle)
        put("rulesText", meta.rulesText)
    }

    private fun encodeTracks(tracks: List<Track>, includeAudioUris: Boolean): JSONArray {
        val arr = JSONArray()
        tracks.forEach { t ->
            arr.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("artist", t.artist)
                    if (t.year != null && t.year > 0) put("year", t.year) else put("year", JSONObject.NULL)
                    put("category", t.category)
                    put("hint", t.hint)
                    if (includeAudioUris) {
                        if (!t.guessAudioUri.isNullOrBlank()) put("guessAudioUri", t.guessAudioUri)
                        if (!t.guessAudioName.isNullOrBlank()) put("guessAudioName", t.guessAudioName)
                        if (!t.answerAudioUri.isNullOrBlank()) put("answerAudioUri", t.answerAudioUri)
                        if (!t.answerAudioName.isNullOrBlank()) put("answerAudioName", t.answerAudioName)
                    }
                }
            )
        }
        return arr
    }

    private fun parseTracks(arr: JSONArray?): List<Track> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val title = obj.optString("title").trim()
                if (title.isEmpty()) continue
                val yearVal = if (obj.isNull("year")) null else obj.optInt("year", 0).takeIf { it > 0 }
                add(
                    Track(
                        id = obj.optString("id").takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
                        title = title,
                        artist = obj.optString("artist", ""),
                        year = yearVal,
                        category = obj.optString("category", ""),
                        hint = obj.optString("hint", ""),
                        guessAudioUri = obj.optString("guessAudioUri").takeIf { it.isNotBlank() },
                        guessAudioName = obj.optString("guessAudioName").takeIf { it.isNotBlank() },
                        answerAudioUri = obj.optString("answerAudioUri").takeIf { it.isNotBlank() },
                        answerAudioName = obj.optString("answerAudioName").takeIf { it.isNotBlank() }
                    )
                )
            }
        }
    }
}
