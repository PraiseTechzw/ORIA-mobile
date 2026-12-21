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
    val isOfflineCapable: Boolean,
    val qualityLabel: String = "Standard",
    val languageGroup: String = "English"
)

data class AudioSpeedPreset(
    val label: String,
    val rate: Float
)

data class NarratorPersona(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    val pitch: Float,
    val speechRate: Float,
    val pauseMultiplier: Float = 1.0f,
    val previewLine: String = "The Lord is my shepherd; I shall not want. He maketh me to lie down in green pastures."
)

data class AudioQueueItem(
    val label: String,
    val text: String,
    val verseNumber: Int? = null,
    val pauseAfterMs: Long = 0L,
    val textOffset: Int = 0,
    val rawText: String = text
)

data class AudioPlaybackState(
    val isInitialized: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val isPreviewingVoice: Boolean = false,
    val activeLabel: String? = null,
    val activeTitle: String = "",
    val activeVerseNumber: Int? = null,
    val queueIndex: Int = 0,
    val queueSize: Int = 0,
    val speechRate: Float = 1.0f,
    val pitch: Float = 0.94f,
    val activePersonaId: String = "warm_storyteller",
    val selectedVoiceName: String = "",
    val availableVoices: List<AudioVoiceInfo> = emptyList(),
    val verseByVerseMode: Boolean = true,
    val autoAdvanceChapter: Boolean = true,
    val sleepTimerMinutes: Int = 0, // 0 = Off
    val sleepRemainingSeconds: Int = 0,
    val isLocalFilePlayback: Boolean = false,
    val spokenRangeStart: Int = -1,
    val spokenRangeEnd: Int = -1,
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
    @Volatile
    private var activeUtteranceId: String? = null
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
                engine.setPitch(_state.value.pitch)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId == null || utteranceId.startsWith("oria_preview_") || utteranceId.startsWith("oria_pause_")) return
                        if (utteranceId != activeUtteranceId) return
                        scope.launch {
                            _state.value = _state.value.copy(
                                isSpeaking = true,
                                isPaused = false,
                                isPreviewingVoice = false,
                                errorMessage = null
                            )
                        }
                    }

                    override fun onRangeStart(utteranceId: String?, start: Int, end: Int, frame: Int) {
                        if (utteranceId == null || utteranceId != activeUtteranceId) return
                        val currentItem = queue.getOrNull(queueCursor) ?: return
                        val normStart = start - currentItem.textOffset
                        val normEnd = end - currentItem.textOffset
                        if (normEnd <= 0) return
                        val (mappedStart, mappedEnd) = mapNormalizedRangeToRaw(
                            raw = currentItem.rawText,
                            normStart = normStart.coerceAtLeast(0),
                            normEnd = normEnd.coerceAtLeast(normStart.coerceAtLeast(0))
                        )
                        if (mappedEnd <= mappedStart) return
                        scope.launch {
                            if (_state.value.isSpeaking && activeUtteranceId == utteranceId) {
                                _state.value = _state.value.copy(
                                    spokenRangeStart = mappedStart,
                                    spokenRangeEnd = mappedEnd
                                )
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        scope.launch {
                            if (utteranceId?.startsWith("oria_preview_") == true) {
                                _state.value = _state.value.copy(isPreviewingVoice = false)
                                return@launch
                            }
                            if (utteranceId?.startsWith("oria_pause_") == true) return@launch
                            if (utteranceId != null && utteranceId != activeUtteranceId) return@launch
                            if (_state.value.isPaused) return@launch
                            if (queue.isNotEmpty() && queueCursor + 1 < queue.size) {
                                queueCursor++
                                speakCurrentQueueItem()
                            } else {
                                activeUtteranceId = null
                                val finishedCb = onQueueFinishedCallback
                                val shouldAutoAdvance = _state.value.autoAdvanceChapter && finishedCb != null
                                releaseAudioHold()
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    isPaused = false,
                                    isPreviewingVoice = false,
                                    activeLabel = null,
                                    activeVerseNumber = null,
                                    spokenRangeStart = -1,
                                    spokenRangeEnd = -1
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
                            if (utteranceId?.startsWith("oria_preview_") == true) {
                                _state.value = _state.value.copy(
                                    isPreviewingVoice = false,
                                    errorMessage = "Could not preview that voice."
                                )
                                return@launch
                            }
                            releaseAudioHold()
                            _state.value = _state.value.copy(
                                isSpeaking = false,
                                isPaused = false,
                                isPreviewingVoice = false,
                                activeLabel = null,
                                spokenRangeStart = -1,
                                spokenRangeEnd = -1,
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
            val supportedLangs = setOf("en", "sn", "nd", "zu", "xh")
            val filtered = all.filter { it.locale.language in supportedLangs }
                .ifEmpty { all.toList() }
            filtered
                .sortedWith(
                    compareByDescending<Voice> { !it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                        .thenBy { it.locale.displayName }
                        .thenBy { it.name }
                )
                .take(40)
                .mapIndexed { idx, v ->
                    val offline = !v.isNetworkConnectionRequired
                    val qualityLabel = when {
                        v.quality >= Voice.QUALITY_VERY_HIGH -> "HD"
                        v.quality >= Voice.QUALITY_HIGH -> "High"
                        else -> "Std"
                    }
                    val country = v.locale.country.ifBlank { v.locale.language.uppercase(Locale.ROOT) }
                    val lang = v.locale.displayLanguage.replaceFirstChar { it.titlecase(Locale.getDefault()) }
                    val shortTag = extractVoiceShortLabel(v.name, idx + 1)
                    val label = "$lang ($country) · $shortTag"
                    AudioVoiceInfo(
                        name = v.name,
                        displayName = label,
                        localeTag = v.locale.toLanguageTag(),
                        isOfflineCapable = offline,
                        qualityLabel = qualityLabel,
                        languageGroup = lang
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
        engine.setPitch(_state.value.pitch)
        val utteranceId = "oria_${System.currentTimeMillis()}_$queueCursor"
        activeUtteranceId = utteranceId
        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = false,
            isPreviewingVoice = false,
            activeLabel = item.label,
            activeVerseNumber = item.verseNumber,
            queueIndex = queueCursor,
            queueSize = queue.size,
            spokenRangeStart = -1,
            spokenRangeEnd = -1,
            errorMessage = null
        )
        engine.speak(item.text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (item.pauseAfterMs > 0L) {
            engine.playSilentUtterance(item.pauseAfterMs, TextToSpeech.QUEUE_ADD, "oria_pause_$queueCursor")
        }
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
        activeUtteranceId = null
        _state.value = _state.value.copy(
            isPaused = true,
            isSpeaking = false,
            spokenRangeStart = -1,
            spokenRangeEnd = -1
        )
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
        val clamped = clampSpeechRate(rate)
        tts?.setSpeechRate(clamped)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.playbackParams = mp.playbackParams.setSpeed(clamped)
                }
            }
        }
        _state.value = _state.value.copy(
            speechRate = clamped,
            activePersonaId = resolvePersonaId(_state.value.pitch, clamped)
        )
    }

    fun setPitch(pitch: Float) {
        val clamped = clampPitch(pitch)
        tts?.setPitch(clamped)
        _state.value = _state.value.copy(
            pitch = clamped,
            activePersonaId = resolvePersonaId(clamped, _state.value.speechRate)
        )
    }

    fun applyPersona(persona: NarratorPersona) {
        val clampedPitch = clampPitch(persona.pitch)
        val clampedRate = clampSpeechRate(persona.speechRate)
        tts?.setPitch(clampedPitch)
        tts?.setSpeechRate(clampedRate)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) mp.playbackParams = mp.playbackParams.setSpeed(clampedRate)
                }
            }
        }
        _state.value = _state.value.copy(
            pitch = clampedPitch,
            speechRate = clampedRate,
            activePersonaId = persona.id
        )
    }

    fun selectVoice(voiceName: String) {
        applySelectedVoice(voiceName)
        _state.value = _state.value.copy(selectedVoiceName = voiceName)
    }

    fun previewVoice(voiceName: String, customLine: String? = null) {
        val engine = tts ?: return
        if (!_state.value.isInitialized) {
            _state.value = _state.value.copy(errorMessage = "Speech engine is still initializing.")
            return
        }
        if (_state.value.isSpeaking && !_state.value.isLocalFilePlayback) {
            // Pause active chapter playback cleanly so previewing doesn't leave TTS stuck in speaking state
            activeUtteranceId = null
            releaseAudioHold()
            _state.value = _state.value.copy(
                isSpeaking = false,
                isPaused = true,
                spokenRangeStart = -1,
                spokenRangeEnd = -1
            )
            OriaAudioNotificationHelper.updateNotification(appContext, _state.value)
        }
        applySelectedVoice(voiceName)
        engine.setSpeechRate(_state.value.speechRate)
        engine.setPitch(_state.value.pitch)
        _state.value = _state.value.copy(
            selectedVoiceName = voiceName,
            isPreviewingVoice = true,
            errorMessage = null
        )
        val activePersona = NARRATOR_PERSONAS.firstOrNull { it.id == _state.value.activePersonaId }
        val previewLine = customLine ?: activePersona?.previewLine
            ?: "The Lord is my shepherd; I shall not want."
        engine.speak(previewLine, TextToSpeech.QUEUE_FLUSH, null, "oria_preview_${System.currentTimeMillis()}")
    }

    fun previewCurrentVoice() {
        val target = _state.value.selectedVoiceName.ifBlank {
            _state.value.availableVoices.firstOrNull()?.name.orEmpty()
        }
        previewVoice(target)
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
        activeUtteranceId = null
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
            isPreviewingVoice = false,
            isLocalFilePlayback = false,
            activeLabel = null,
            activeTitle = "",
            activeVerseNumber = null,
            queueIndex = 0,
            queueSize = 0,
            spokenRangeStart = -1,
            spokenRangeEnd = -1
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

    companion object {
        val SPEED_PRESETS: List<AudioSpeedPreset> = listOf(
            AudioSpeedPreset("Contemplative", 0.85f),
            AudioSpeedPreset("Clear", 0.95f),
            AudioSpeedPreset("Normal", 1.0f),
            AudioSpeedPreset("Study", 1.15f),
            AudioSpeedPreset("Brisk", 1.35f)
        )

        val NARRATOR_PERSONAS: List<NarratorPersona> = listOf(
            NarratorPersona(
                id = "warm_storyteller",
                name = "Warm Storyteller",
                tagline = "Intimate ebook narration",
                description = "Gentle lower warmth and unhurried rhythm for daily Scripture reading.",
                pitch = 0.94f,
                speechRate = 0.94f,
                pauseMultiplier = 1.15f,
                previewLine = "The Lord is my shepherd; I shall not want. He maketh me to lie down in green pastures."
            ),
            NarratorPersona(
                id = "calm_meditative",
                name = "Calm Meditative",
                tagline = "Evening reflection & sleep",
                description = "Deep resonant tone with slow pacing designed for quiet prayer and rest.",
                pitch = 0.86f,
                speechRate = 0.82f,
                pauseMultiplier = 1.45f,
                previewLine = "Be still, and know that I am God. Peace I leave with you, my peace I give unto you."
            ),
            NarratorPersona(
                id = "classic_scholar",
                name = "Classic Scholar",
                tagline = "Balanced clear diction",
                description = "Crisp, neutral cadence suited for careful verse-by-verse exegesis.",
                pitch = 0.99f,
                speechRate = 1.00f,
                pauseMultiplier = 1.0f,
                previewLine = "In the beginning was the Word, and the Word was with God, and the Word was God."
            ),
            NarratorPersona(
                id = "crisp_study",
                name = "Crisp Study",
                tagline = "Focused chapter overview",
                description = "Clear lifted delivery at a brisker pace to review whole chapters quickly.",
                pitch = 1.04f,
                speechRate = 1.16f,
                pauseMultiplier = 0.85f,
                previewLine = "All scripture is given by inspiration of God, and is profitable for doctrine and instruction."
            ),
            NarratorPersona(
                id = "bright_devotional",
                name = "Bright Devotional",
                tagline = "Warm uplifting morning read",
                description = "Lighter expressive timbre that brings energy to Psalms and epistles.",
                pitch = 1.10f,
                speechRate = 0.97f,
                pauseMultiplier = 1.1f,
                previewLine = "This is the day which the Lord hath made; we will rejoice and be glad in it."
            )
        )

        fun resolvePersonaId(pitch: Float, rate: Float): String {
            return NARRATOR_PERSONAS.firstOrNull {
                kotlin.math.abs(it.pitch - pitch) < 0.025f &&
                    kotlin.math.abs(it.speechRate - rate) < 0.025f
            }?.id ?: "custom"
        }

        fun pitchDescriptor(pitch: Float): String = when {
            pitch < 0.84f -> "Deep resonance"
            pitch < 0.92f -> "Warm baritone"
            pitch <= 1.02f -> "Balanced natural"
            pitch <= 1.12f -> "Light & expressive"
            else -> "Bright & crisp"
        }

        fun clampSpeechRate(rate: Float): Float = rate.coerceIn(0.6f, 1.8f)

        fun clampPitch(pitch: Float): Float = pitch.coerceIn(0.7f, 1.35f)

        /**
         * Formats Scripture into warm, natural ebook/audiobook narration without
         * repeating robotic "Verse N" prefixes before every single line.
         */
        fun formatEbookPassageText(
            bookName: String,
            chapterNumber: Int,
            text: String,
            includeChapterIntro: Boolean
        ): String = formatEbookPassageWithOffset(bookName, chapterNumber, text, includeChapterIntro).first

        /**
         * Returns the formatted narration string plus the character offset of the original verse body,
         * enabling accurate word-level highlight tracking even when a chapter intro is spoken first.
         */
        fun formatEbookPassageWithOffset(
            bookName: String,
            chapterNumber: Int,
            text: String,
            includeChapterIntro: Boolean
        ): Pair<String, Int> {
            val cleaned = text
                .replace(Regex("\\s+"), " ")
                .replace(" ;", ";")
                .replace(" :", ":")
                .replace(" ,", ",")
                .replace(" .", ".")
                .trim()
            return if (includeChapterIntro) {
                val prefix = "$bookName, chapter $chapterNumber. "
                (prefix + cleaned) to prefix.length
            } else {
                cleaned to 0
            }
        }

        /**
         * Maps a character span from whitespace-normalized TTS text back onto the exact
         * matching character span inside the original verse text.
         */
        fun mapNormalizedRangeToRaw(raw: String, normStart: Int, normEnd: Int): Pair<Int, Int> {
            if (raw.isEmpty() || normEnd <= normStart) return 0 to 0
            var nIdx = 0
            var rIdx = 0
            var mappedStart = -1
            var mappedEnd = -1
            var lastWasSpace = true // trims leading whitespace

            while (rIdx < raw.length) {
                val ch = raw[rIdx]
                val isWs = ch.isWhitespace()
                if (isWs) {
                    val nextNonWs = run {
                        var k = rIdx + 1
                        while (k < raw.length && raw[k].isWhitespace()) k++
                        if (k < raw.length) raw[k] else null
                    }
                    val collapsesBeforePunct = nextNonWs != null && nextNonWs in charArrayOf(';', ':', ',', '.')
                    if (!lastWasSpace && nextNonWs != null && !collapsesBeforePunct) {
                        if (mappedStart == -1 && nIdx >= normStart) mappedStart = rIdx
                        if (nIdx >= normEnd && mappedEnd == -1) mappedEnd = rIdx
                        nIdx++
                        lastWasSpace = true
                    }
                } else {
                    if (mappedStart == -1 && nIdx >= normStart) mappedStart = rIdx
                    if (nIdx >= normEnd && mappedEnd == -1) mappedEnd = rIdx
                    nIdx++
                    lastWasSpace = false
                }
                rIdx++
            }
            if (mappedStart == -1) mappedStart = raw.length
            if (mappedEnd == -1) mappedEnd = raw.length
            return mappedStart.coerceIn(0, raw.length) to mappedEnd.coerceIn(mappedStart.coerceIn(0, raw.length), raw.length)
        }

        fun extractVoiceShortLabel(rawVoiceName: String, fallbackIndex: Int): String {
            val tokens = rawVoiceName.split('-', '_', '#').map { it.trim() }.filter { it.isNotEmpty() }
            val styleToken = tokens.lastOrNull { t ->
                t.length in 2..10 && t.lowercase(Locale.ROOT) !in setOf("local", "network", "language", "en", "us", "gb", "au", "in", "za")
            }
            return styleToken?.replaceFirstChar { it.titlecase(Locale.ROOT) } ?: "Voice $fallbackIndex"
        }
    }
}
