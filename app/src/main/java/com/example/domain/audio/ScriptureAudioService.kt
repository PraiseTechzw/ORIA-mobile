package com.example.domain.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class AudioVoiceInfo(
    val name: String,
    val displayName: String,
    val localeTag: String,
    val isOfflineCapable: Boolean
)

data class AudioQueueItem(
    val label: String,
    val text: String,
    val verseNumber: Int? = null
)

data class AudioPlaybackState(
    val isInitialized: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val activeLabel: String? = null,
    val activeTitle: String = "",
    val activeVerseNumber: Int? = null,
    val queueIndex: Int = 0,
    val queueSize: Int = 0,
    val speechRate: Float = 1.0f,
    val selectedVoiceName: String = "",
    val availableVoices: List<AudioVoiceInfo> = emptyList(),
    val verseByVerseMode: Boolean = false,
    val autoAdvanceChapter: Boolean = true,
    val sleepTimerMinutes: Int = 0, // 0 = Off
    val sleepRemainingSeconds: Int = 0,
    val isLocalFilePlayback: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Offline-capable Audio Bible powered by Android TextToSpeech (generated speech synthesis —
 * clearly distinguished from studio-recorded audio in the UI). Supports Play, Pause, Resume,
 * Stop, Speed, Voice selection, Verse-by-Verse queue, Sleep Timer, Audio Focus, and screen-off
 * playback continuity while active.
 */
class ScriptureAudioService(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private val wakeLock: PowerManager.WakeLock? = (appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager)
        ?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "oria:audio_bible_wake")

    private var tts: TextToSpeech? = null
    private var mediaPlayer: MediaPlayer? = null
    private var queue: List<AudioQueueItem> = emptyList()
    private var queueCursor: Int = 0
    private var onQueueFinishedCallback: (() -> Unit)? = null
    private var sleepJob: Job? = null

    init {
        OriaAudioNotificationHelper.activeServiceRef = this
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val result = engine.setLanguage(Locale.US)
                val ready = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
                engine.setSpeechRate(_state.value.speechRate)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        scope.launch {
                            _state.value = _state.value.copy(
                                isSpeaking = true,
                                isPaused = false,
                                errorMessage = null
                            )
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch {
                            if (_state.value.isPaused) return@launch
                            if (queue.isNotEmpty() && queueCursor + 1 < queue.size) {
                                queueCursor++
                                speakCurrentQueueItem()
                            } else {
                                val finishedCb = onQueueFinishedCallback
                                val shouldAutoAdvance = _state.value.autoAdvanceChapter && finishedCb != null
                                releaseAudioHold()
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    isPaused = false,
                                    activeLabel = null,
                                    activeVerseNumber = null
                                )
                                OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
                                if (shouldAutoAdvance) {
                                    finishedCb.invoke()
                                }
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        scope.launch {
                            releaseAudioHold()
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                isPaused = false,
                                activeLabel = null,
                                errorMessage = "Speech playback could not complete."
                            )
                        }
                    }
                })

                val voices = loadVoiceList(engine)
                _state.value = _state.value.copy(
                    isInitialized = ready,
                    availableVoices = voices,
                    selectedVoiceName = _state.value.selectedVoiceName.ifBlank {
                        voices.firstOrNull()?.name.orEmpty()
                    },
                    errorMessage = if (ready) null else "English speech voice is unavailable on this device."
                )
                applySelectedVoice(_state.value.selectedVoiceName)
            } else {
                _state.value = _state.value.copy(
                    isInitialized = false,
                    errorMessage = "Text-to-speech engine could not be initialized."
                )
            }
        }
    }

    private fun loadVoiceList(engine: TextToSpeech): List<AudioVoiceInfo> {
        return try {
            val all: Set<Voice> = engine.voices.orEmpty()
            all.filter { it.locale.language in setOf("en", "sn", "nd", "zu", "xh") }
                .sortedWith(compareByDescending<Voice> { !it.isNetworkConnectionRequired }.thenBy { it.locale.displayName })
                .take(18)
                .map { v ->
                    val offline = !v.isNetworkConnectionRequired
                    val label = "${v.locale.displayLanguage} (${v.locale.country.ifBlank { v.locale.language.uppercase() }}) · ${if (offline) "Offline" else "Online"}"
                    AudioVoiceInfo(
                        name = v.name,
                        displayName = label,
                        localeTag = v.locale.toLanguageTag(),
                        isOfflineCapable = offline
                    )
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun speak(label: String, text: String, title: String = label) {
        startQueue(
            title = title,
            items = listOf(AudioQueueItem(label = label, text = text)),
            onQueueFinished = null
        )
    }

    fun startQueue(
        title: String,
        items: List<AudioQueueItem>,
        startIndex: Int = 0,
        onQueueFinished: (() -> Unit)? = null
    ) {
        if (items.isEmpty()) return
        if (!_state.value.isInitialized) {
            _state.value = _state.value.copy(
                errorMessage = "Speech engine is still initializing. Please try again in a moment."
            )
            return
        }
        queue = items
        queueCursor = startIndex.coerceIn(0, items.lastIndex)
        onQueueFinishedCallback = onQueueFinished
        _state.value = _state.value.copy(
            activeTitle = title,
            queueSize = items.size,
            queueIndex = queueCursor,
            isPaused = false,
            errorMessage = null
        )
        speakCurrentQueueItem()
    }

    private fun speakCurrentQueueItem() {
        val engine = tts ?: return
        val item = queue.getOrNull(queueCursor) ?: return
        acquireAudioHold()
        engine.setSpeechRate(_state.value.speechRate)
        val utteranceId = "oria_${System.currentTimeMillis()}_$queueCursor"
        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = false,
            activeLabel = item.label,
            activeVerseNumber = item.verseNumber,
            queueIndex = queueCursor,
            queueSize = queue.size,
            errorMessage = null
        )
        engine.speak(item.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
    }

    fun playLocalAudioUri(uri: Uri, title: String) {
        stop()
        acquireAudioHold()
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(appContext, uri)
                setOnPreparedListener { player ->
                    runCatching {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            player.playbackParams = player.playbackParams.setSpeed(_state.value.speechRate)
                        }
                    }
                    player.start()
                    _state.value = _state.value.copy(
                        isSpeaking = true,
                        isPaused = false,
                        isLocalFilePlayback = true,
                        activeLabel = "LOCAL_FILE_$title",
                        activeTitle = title,
                        activeVerseNumber = null,
                        queueIndex = 0,
                        queueSize = 1,
                        errorMessage = null
                    )
                    OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
                }
                setOnCompletionListener {
                    stop()
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = _state.value.copy(
                        isSpeaking = false,
                        isPaused = false,
                        isLocalFilePlayback = false,
                        errorMessage = "Could not play the selected audio file. Try MP3, M4A, or OGG."
                    )
                    releaseAudioHold()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            releaseAudioHold()
            _state.value = _state.value.copy(
                isSpeaking = false,
                isPaused = false,
                isLocalFilePlayback = false,
                errorMessage = e.localizedMessage ?: "Unable to open audio file."
            )
        }
    }

    fun pause() {
        if (!_state.value.isSpeaking) return
        _state.value = _state.value.copy(isPaused = true, isSpeaking = false)
        if (_state.value.isLocalFilePlayback) {
            runCatching { mediaPlayer?.pause() }
        } else {
            tts?.stop()
        }
        releaseAudioHold()
        OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
    }

    fun resume() {
        if (!_state.value.isPaused) return
        if (_state.value.isLocalFilePlayback) {
            acquireAudioHold()
            runCatching {
                mediaPlayer?.start()
                _state.value = _state.value.copy(isSpeaking = true, isPaused = false)
                OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
            }
            return
        }
        if (queue.isEmpty()) return
        speakCurrentQueueItem()
    }

    fun skipNext() {
        if (queue.isEmpty()) return
        if (queueCursor + 1 < queue.size) {
            queueCursor++
            speakCurrentQueueItem()
        } else {
            onQueueFinishedCallback?.invoke()
        }
    }

    fun skipPrevious() {
        if (queue.isEmpty()) return
        if (queueCursor > 0) {
            queueCursor--
            speakCurrentQueueItem()
        }
    }

    fun setSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(0.6f, 1.8f)
        tts?.setSpeechRate(clamped)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.playbackParams = mp.playbackParams.setSpeed(clamped)
                }
            }
        }
        _state.value = _state.value.copy(speechRate = clamped)
    }

    fun selectVoice(voiceName: String) {
        applySelectedVoice(voiceName)
        _state.value = _state.value.copy(selectedVoiceName = voiceName)
    }

    private fun applySelectedVoice(voiceName: String) {
        if (voiceName.isBlank()) return
        try {
            val match = tts?.voices?.firstOrNull { it.name == voiceName }
            if (match != null) {
                tts?.voice = match
            }
        } catch (_: Exception) {
            // Keep default system voice gracefully
        }
    }

    fun setVerseByVerseMode(enabled: Boolean) {
        _state.value = _state.value.copy(verseByVerseMode = enabled)
    }

    fun setAutoAdvanceChapter(enabled: Boolean) {
        _state.value = _state.value.copy(autoAdvanceChapter = enabled)
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.value = _state.value.copy(sleepTimerMinutes = 0, sleepRemainingSeconds = 0)
            return
        }
        val totalSec = minutes * 60
        _state.value = _state.value.copy(sleepTimerMinutes = minutes, sleepRemainingSeconds = totalSec)
        sleepJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _state.value = _state.value.copy(sleepRemainingSeconds = remaining)
            }
            stop()
            _state.value = _state.value.copy(sleepTimerMinutes = 0, sleepRemainingSeconds = 0)
        }
    }

    fun stop() {
        sleepJob?.cancel()
        queue = emptyList()
        queueCursor = 0
        onQueueFinishedCallback = null
        tts?.stop()
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        releaseAudioHold()
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            isLocalFilePlayback = false,
            activeLabel = null,
            activeTitle = "",
            activeVerseNumber = null,
            queueIndex = 0,
            queueSize = 0
        )
        OriaAudioNotificationHelper.cancel(appContext)
    }

    private fun acquireAudioHold() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    .setOnAudioFocusChangeListener { focus ->
                        if (focus == AudioManager.AUDIOFOCUS_LOSS || focus == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                            scope.launch { pause() }
                        }
                    }
                    .build()
                focusRequest = req
                audioManager?.requestAudioFocus(req)
            }
            if (wakeLock?.isHeld == false) {
                wakeLock.acquire(60 * 60 * 1000L) // max 1 hour safety cap
            }
        } catch (_: Exception) {
            // Non-fatal
        }
    }

    private fun releaseAudioHold() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager?.abandonAudioFocusRequest(it) }
                focusRequest = null
            }
            if (wakeLock?.isHeld == true) {
                wakeLock.release()
            }
        } catch (_: Exception) {
            // Non-fatal
        }
    }

    fun release() {
        stop()
        if (OriaAudioNotificationHelper.activeServiceRef === this) {
            OriaAudioNotificationHelper.activeServiceRef = null
        }
        tts?.shutdown()
        tts = null
    }
}
