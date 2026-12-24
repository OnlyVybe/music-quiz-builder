package com.onlyvybe.musicquiz.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import com.onlyvybe.musicquiz.model.AudioState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AudioPlayerController(
    private val context: Context,
    private val onBrokenUri: (uri: String) -> Unit = {}
) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var fadeJob: Job? = null
    private var playGeneration: Int = 0
    private var currentVolume: Float = 1f
    private var isReceiverRegistered: Boolean = false

    private val _audioState = MutableStateFlow(AudioState())
    val audioState: StateFlow<AudioState> = _audioState.asStateFlow()

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> pauseImmediately()
        }
    }

    private val focusRequest: AudioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(audioAttributes)
        .setOnAudioFocusChangeListener(focusChangeListener)
        .build()

    private val becomingNoisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                pauseImmediately()
            }
        }
    }

    init {
        registerNoisyReceiver()
    }

    private fun registerNoisyReceiver() {
        if (isReceiverRegistered) return
        runCatching {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(becomingNoisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(becomingNoisyReceiver, filter)
            }
            isReceiverRegistered = true
        }
    }

    private fun unregisterNoisyReceiver() {
        if (!isReceiverRegistered) return
        runCatching { context.unregisterReceiver(becomingNoisyReceiver) }
        isReceiverRegistered = false
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        currentVolume = clamped
        cancelFadeOut()
        runCatching {
            mediaPlayer?.setVolume(clamped, clamped)
        }
    }

    fun togglePlayPause(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        cancelFadeOut()
        val state = _audioState.value
        if (state.activeUri == uriString && state.isPrepared && mediaPlayer != null) {
            if (state.isPlaying) {
                fadeOutThen { pauseImmediately() }
            } else {
                resume()
            }
        } else {
            playUri(uriString)
        }
    }

    fun replay(uriString: String?) {
        if (uriString.isNullOrBlank()) return
        cancelFadeOut()
        val state = _audioState.value
        val mp = mediaPlayer
        if (state.activeUri == uriString && state.isPrepared && mp != null) {
            runCatching {
                requestFocus()
                mp.seekTo(0)
                mp.setVolume(currentVolume, currentVolume)
                mp.start()
                _audioState.value = state.copy(
                    isPlaying = true,
                    positionMs = 0,
                    errorMessage = null
                )
                startProgressLoop(playGeneration)
            }.onFailure {
                playUri(uriString)
            }
        } else {
            playUri(uriString)
        }
    }

    fun fadeOutAndThen(durationMs: Long = 600L, onComplete: () -> Unit) {
        val mp = mediaPlayer
        val isPlayingNow = mp != null && runCatching { mp.isPlaying }.getOrDefault(false)
        if (!isPlayingNow || currentVolume <= 0.01f) {
            cancelFadeOut()
            onComplete()
            return
        }
        fadeOutThen(durationMs) { onComplete() }
    }

    private fun fadeOutThen(durationMs: Long = 600L, onFinished: () -> Unit) {
        cancelFadeOut()
        val startVolume = currentVolume
        val steps = 12
        val stepDelay = (durationMs / steps).coerceAtLeast(16L)
        val gen = playGeneration
        fadeJob = scope.launch {
            for (step in 1..steps) {
                if (!isActive || gen != playGeneration) return@launch
                val factor = 1f - (step.toFloat() / steps.toFloat())
                val vol = (startVolume * factor).coerceIn(0f, 1f)
                runCatching { mediaPlayer?.setVolume(vol, vol) }
                delay(stepDelay)
            }
            if (!isActive || gen != playGeneration) return@launch
            fadeJob = null
            onFinished()
            runCatching { mediaPlayer?.setVolume(currentVolume, currentVolume) }
        }
    }

    private fun cancelFadeOut() {
        fadeJob?.cancel()
        fadeJob = null
    }

    fun playUri(uriString: String?) {
        if (uriString.isNullOrBlank()) {
            stop()
            return
        }
        cancelFadeOut()
        val generation = ++playGeneration
        stopProgressLoop()
        releasePlayerOnly()

        _audioState.value = AudioState(
            activeUri = uriString,
            isPlaying = false,
            isPrepared = false,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null
        )

        try {
            val uri = Uri.parse(uriString)
            requestFocus()
            val player = MediaPlayer().apply {
                setAudioAttributes(audioAttributes)
                setVolume(currentVolume, currentVolume)
                setDataSource(context, uri)
            }
            player.setOnCompletionListener { mp ->
                if (generation != playGeneration) return@setOnCompletionListener
                cancelFadeOut()
                stopProgressLoop()
                val duration = runCatching { mp.duration }.getOrDefault(_audioState.value.durationMs)
                _audioState.value = _audioState.value.copy(
                    isPlaying = false,
                    positionMs = duration,
                    durationMs = duration
                )
                abandonFocus()
            }
            player.setOnErrorListener { _, _, _ ->
                if (generation != playGeneration) return@setOnErrorListener true
                cancelFadeOut()
                stopProgressLoop()
                _audioState.value = _audioState.value.copy(
                    isPlaying = false,
                    isPrepared = false,
                    errorMessage = "Не удалось воспроизвести аудиофайл"
                )
                abandonFocus()
                true
            }
            player.setOnPreparedListener { mp ->
                if (generation != playGeneration) {
                    runCatching { mp.release() }
                    return@setOnPreparedListener
                }
                val duration = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                runCatching {
                    mp.setVolume(currentVolume, currentVolume)
                    mp.start()
                }
                _audioState.value = _audioState.value.copy(
                    activeUri = uriString,
                    isPlaying = true,
                    isPrepared = true,
                    positionMs = 0,
                    durationMs = duration,
                    errorMessage = null
                )
                startProgressLoop(generation)
            }
            mediaPlayer = player
            player.prepareAsync()
        } catch (ex: SecurityException) {
            handleBrokenUri(generation, uriString, "Файл недоступен (потерян доступ). Привязка очищена.")
        } catch (ex: Exception) {
            handleBrokenUri(generation, uriString, "Не удалось открыть аудиофайл. Привязка очищена.")
        }
    }

    private fun handleBrokenUri(generation: Int, uriString: String, message: String) {
        if (generation != playGeneration) return
        releasePlayerOnly()
        abandonFocus()
        _audioState.value = AudioState(
            activeUri = null,
            isPlaying = false,
            isPrepared = false,
            errorMessage = message
        )
        onBrokenUri(uriString)
    }

    fun pause() {
        cancelFadeOut()
        pauseImmediately()
    }

    private fun pauseImmediately() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
            }
            mp.setVolume(currentVolume, currentVolume)
            val pos = runCatching { mp.currentPosition }.getOrDefault(_audioState.value.positionMs)
            _audioState.value = _audioState.value.copy(isPlaying = false, positionMs = pos)
        }
        stopProgressLoop()
        abandonFocus()
    }

    private fun resume() {
        cancelFadeOut()
        val mp = mediaPlayer ?: return
        runCatching {
            requestFocus()
            val pos = runCatching { mp.currentPosition }.getOrDefault(0)
            val dur = runCatching { mp.duration }.getOrDefault(0)
            if (dur > 0 && pos >= dur - 250) {
                mp.seekTo(0)
            }
            mp.setVolume(currentVolume, currentVolume)
            mp.start()
            _audioState.value = _audioState.value.copy(isPlaying = true, errorMessage = null)
            startProgressLoop(playGeneration)
        }.onFailure {
            _audioState.value = _audioState.value.copy(
                isPlaying = false,
                errorMessage = "Не удалось продолжить воспроизведение"
            )
        }
    }

    fun stop() {
        cancelFadeOut()
        playGeneration++
        stopProgressLoop()
        releasePlayerOnly()
        abandonFocus()
        _audioState.value = AudioState()
    }

    private fun startProgressLoop(generation: Int) {
        stopProgressLoop()
        progressJob = scope.launch {
            while (isActive && generation == playGeneration) {
                val mp = mediaPlayer
                if (mp != null) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                    val dur = runCatching { mp.duration }.getOrDefault(_audioState.value.durationMs).coerceAtLeast(0)
                    val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                    _audioState.value = _audioState.value.copy(
                        positionMs = pos.coerceAtMost(if (dur > 0) dur else pos),
                        durationMs = dur,
                        isPlaying = playing
                    )
                    if (!playing) break
                } else {
                    break
                }
                delay(150L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        val old = mediaPlayer
        mediaPlayer = null
        if (old != null) {
            runCatching {
                old.setOnPreparedListener(null)
                old.setOnCompletionListener(null)
                old.setOnErrorListener(null)
                if (old.isPlaying) old.stop()
                old.reset()
                old.release()
            }
        }
    }

    private fun requestFocus() {
        runCatching {
            audioManager.requestAudioFocus(focusRequest)
        }
    }

    private fun abandonFocus() {
        runCatching {
            audioManager.abandonAudioFocusRequest(focusRequest)
        }
    }

    fun release() {
        stop()
        unregisterNoisyReceiver()
        scope.cancel()
    }
}
