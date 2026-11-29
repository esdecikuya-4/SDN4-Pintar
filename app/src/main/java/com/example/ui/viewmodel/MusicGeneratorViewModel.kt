package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.media.MediaPlayer
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

private const val TAG = "MusicGeneratorVM"

enum class LyriaModelMode(
    val modelId: String,
    val label: String,
    val badge: String,
    val description: String,
    val timeoutMs: Long
) {
    CLIP(
        modelId = "lyria-3-clip-preview",
        label = "Klip Cepat (30 dtk)",
        badge = "30s Clip",
        description = "Cepat dibuat (~30 detik), pas untuk jingle kelas, pengiring senam, atau nada singkat.",
        timeoutMs = 90_000L
    ),
    PRO(
        modelId = "lyria-3-pro-preview",
        label = "Lagu Lengkap (Pro)",
        badge = "Full Track",
        description = "Komposisi lagu penuh (intro, bait, reff) hingga ~3 menit untuk pentas atau mars sekolah.",
        timeoutMs = 120_000L
    )
}

data class MusicPromptPreset(
    val id: String,
    val title: String,
    val style: String,
    val tempoLabel: String,
    val instrumentalOnly: Boolean,
    val prompt: String
)

data class GeneratedMusicTrack(
    val id: String,
    val title: String,
    val prompt: String,
    val modelId: String,
    val filePath: String,
    val mimeType: String,
    val lyricsOrNotes: String,
    val createdAt: Long
)

sealed interface MusicGenUiState {
    data object Idle : MusicGenUiState
    data class Loading(val modelLabel: String, val elapsedSeconds: Int) : MusicGenUiState
    data class Success(val track: GeneratedMusicTrack) : MusicGenUiState
    data class Error(val message: String) : MusicGenUiState
}

data class MusicPlayerState(
    val activeTrackId: String? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0
)

class MusicGeneratorViewModel(application: Application) : AndroidViewModel(application) {

    private val clipModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaModelMode.CLIP.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO, ResponseModality.TEXT)
            }
        )
    }

    private val proModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaModelMode.PRO.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO, ResponseModality.TEXT)
            }
        )
    }

    private val _selectedMode = MutableStateFlow(LyriaModelMode.CLIP)
    val selectedMode: StateFlow<LyriaModelMode> = _selectedMode.asStateFlow()

    private val _uiState = MutableStateFlow<MusicGenUiState>(MusicGenUiState.Idle)
    val uiState: StateFlow<MusicGenUiState> = _uiState.asStateFlow()

    private val _savedTracks = MutableStateFlow<List<GeneratedMusicTrack>>(emptyList())
    val savedTracks: StateFlow<List<GeneratedMusicTrack>> = _savedTracks.asStateFlow()

    private val _playerState = MutableStateFlow(MusicPlayerState())
    val playerState: StateFlow<MusicPlayerState> = _playerState.asStateFlow()

    val presets: List<MusicPromptPreset> = listOf(
        MusicPromptPreset(
            id = "morning_cheer",
            title = "Semangat Pagi SDN 4",
            style = "Pop Anak Ceria",
            tempoLabel = "Sedang (115 BPM)",
            instrumentalOnly = false,
            prompt = "Lagu pop anak Indonesia yang ceria dan penuh semangat pagi di sekolah dasar, dengan petikan gitar akustik, tepuk tangan berirama, dan melodi hangat tentang rajin belajar dan persahabatan."
        ),
        MusicPromptPreset(
            id = "math_memory",
            title = "Lagu Hafalan Perkalian",
            style = "Upbeat Edukasi",
            tempoLabel = "Sedang (110 BPM)",
            instrumentalOnly = false,
            prompt = "Lagu edukasi anak SD yang mudah diingat dan ceria, tempo upbeat 110 BPM, dengan vokal ramah anak untuk menemani menghafal perkalian dan berhitung di kelas."
        ),
        MusicPromptPreset(
            id = "angklung_garut",
            title = "Harmoni Angklung Garut",
            style = "Tradisional Sunda",
            tempoLabel = "Sedang (100 BPM)",
            instrumentalOnly = true,
            prompt = "Musik instrumental hangat memadukan ansambel angklung dan suling Sunda khas Garut dengan iringan akustik modern yang damai dan menyejukkan untuk kegiatan seni budaya."
        ),
        MusicPromptPreset(
            id = "mars_pelajar",
            title = "Mars Pelajar Berkarakter",
            style = "Orkestra Mars",
            tempoLabel = "Cepat (125 BPM)",
            instrumentalOnly = true,
            prompt = "Musik mars sekolah yang gagah, penuh kebanggaan dan semangat upacara bendera, menggunakan brass, snare drum baris-berbaris, dan melodi orkestra yang menginspirasi."
        ),
        MusicPromptPreset(
            id = "lofi_focus",
            title = "Fokus Belajar & Membaca",
            style = "Lo-Fi Fokus",
            tempoLabel = "Lambat (80 BPM)",
            instrumentalOnly = true,
            prompt = "Musik instrumental piano elektrik lembut dan gitar akustik lo-fi yang tenang tanpa vokal, 80 BPM, cocok untuk menemani siswa membaca buku atau mengerjakan soal di kelas."
        )
    )

    private val musicDir: File by lazy {
        File(getApplication<Application>().filesDir, "generated_music").apply {
            if (!exists()) mkdirs()
        }
    }

    private val indexFile: File by lazy {
        File(musicDir, "tracks.json")
    }

    private var mediaPlayer: MediaPlayer? = null
    private var playbackProgressJob: Job? = null

    init {
        loadSavedTracks()
    }

    fun selectMode(mode: LyriaModelMode) {
        _selectedMode.value = mode
    }

    fun generateMusic(
        titleInput: String,
        promptInput: String,
        styleTag: String,
        tempoTag: String,
        instrumentalOnly: Boolean
    ) {
        val cleanPrompt = promptInput.trim()
        if (cleanPrompt.isBlank()) {
            _uiState.value = MusicGenUiState.Error("Silakan tulis deskripsi musik atau tema lagu terlebih dahulu.")
            return
        }

        val mode = _selectedMode.value
        val composedPrompt = buildString {
            append(cleanPrompt)
            if (styleTag.isNotBlank()) {
                append(". Gaya musik: ").append(styleTag)
            }
            if (tempoTag.isNotBlank()) {
                append(". Tempo: ").append(tempoTag)
            }
            if (instrumentalOnly) {
                append(". Instrumental saja tanpa vokal/nyanyian.")
            }
        }

        val finalTitle = titleInput.trim().ifBlank {
            cleanPrompt.take(36).let { if (cleanPrompt.length > 36) "$it..." else it }
        }

        viewModelScope.launch {
            val startTime = System.currentTimeMillis()
            val timerJob = launch {
                while (isActive) {
                    val elapsed = ((System.currentTimeMillis() - startTime) / 1000L).toInt()
                    _uiState.value = MusicGenUiState.Loading(mode.label, elapsed)
                    delay(1000L)
                }
            }

            try {
                val activeModel = when (mode) {
                    LyriaModelMode.CLIP -> clipModel
                    LyriaModelMode.PRO -> proModel
                }

                val response = withTimeout(mode.timeoutMs) {
                    activeModel.generateContent(composedPrompt)
                }

                val audioPart = response.inlineDataParts.firstOrNull {
                    it.mimeType.startsWith("audio/", ignoreCase = true)
                } ?: response.inlineDataParts.firstOrNull()

                if (audioPart == null || audioPart.inlineData.isEmpty()) {
                    val textHint = response.text?.take(160)
                    val msg = if (!textHint.isNullOrBlank()) {
                        "Model tidak mengembalikan data audio. Pesan model: $textHint"
                    } else {
                        "Model tidak mengembalikan file audio. Silakan coba ubah deskripsi musik Anda."
                    }
                    _uiState.value = MusicGenUiState.Error(msg)
                    return@launch
                }

                val track = withContext(Dispatchers.IO) {
                    val ext = extensionForMime(audioPart.mimeType)
                    val trackId = UUID.randomUUID().toString()
                    val now = System.currentTimeMillis()
                    val audioFile = File(musicDir, "lyria_${now}_${trackId.take(6)}.$ext")
                    audioFile.writeBytes(audioPart.inlineData)

                    val notes = response.text?.trim().orEmpty()
                    val newTrack = GeneratedMusicTrack(
                        id = trackId,
                        title = finalTitle,
                        prompt = composedPrompt,
                        modelId = mode.modelId,
                        filePath = audioFile.absolutePath,
                        mimeType = audioPart.mimeType,
                        lyricsOrNotes = notes,
                        createdAt = now
                    )
                    saveTrackToIndex(newTrack)
                    newTrack
                }

                _uiState.value = MusicGenUiState.Success(track)
                playTrack(track)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Music generation timed out for ${mode.modelId}", e)
                _uiState.value = MusicGenUiState.Error(
                    "Pembuatan musik melebihi batas waktu (${mode.timeoutMs / 1000} detik). Silakan coba lagi atau pilih Klip Cepat 30 detik."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Music generation failed for ${mode.modelId}", e)
                _uiState.value = MusicGenUiState.Error(
                    e.localizedMessage ?: "Gagal membuat musik dengan ${mode.modelId}. Periksa koneksi internet dan konfigurasi Firebase App Check."
                )
            } finally {
                timerJob.cancel()
            }
        }
    }

    fun playTrack(track: GeneratedMusicTrack) {
        val currentState = _playerState.value
        if (currentState.activeTrackId == track.id && mediaPlayer != null) {
            togglePlayPause()
            return
        }

        val file = File(track.filePath)
        if (!file.exists()) {
            _uiState.value = MusicGenUiState.Error("File audio tidak ditemukan di penyimpanan perangkat.")
            return
        }

        stopPlayback()
        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                setOnCompletionListener {
                    playbackProgressJob?.cancel()
                    _playerState.value = _playerState.value.copy(
                        isPlaying = false,
                        currentPositionMs = 0
                    )
                }
                start()
            }
            mediaPlayer = mp
            _playerState.value = MusicPlayerState(
                activeTrackId = track.id,
                isPlaying = true,
                currentPositionMs = 0,
                durationMs = mp.duration.coerceAtLeast(1)
            )
            startProgressTicker()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play audio track ${track.filePath}", e)
            _uiState.value = MusicGenUiState.Error(
                "Gagal memutar audio (${e.localizedMessage ?: "format tidak didukung"})."
            )
            stopPlayback()
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        try {
            if (mp.isPlaying) {
                mp.pause()
                playbackProgressJob?.cancel()
                _playerState.value = _playerState.value.copy(
                    isPlaying = false,
                    currentPositionMs = mp.currentPosition
                )
            } else {
                mp.start()
                _playerState.value = _playerState.value.copy(isPlaying = true)
                startProgressTicker()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Playback toggle failed", e)
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        try {
            val clamped = positionMs.coerceIn(0, _playerState.value.durationMs)
            mp.seekTo(clamped)
            _playerState.value = _playerState.value.copy(currentPositionMs = clamped)
        } catch (e: Exception) {
            Log.e(TAG, "Seek failed", e)
        }
    }

    fun stopPlayback() {
        playbackProgressJob?.cancel()
        playbackProgressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _playerState.value = MusicPlayerState()
    }

    fun deleteTrack(track: GeneratedMusicTrack) {
        if (_playerState.value.activeTrackId == track.id) {
            stopPlayback()
        }
        val currentUi = _uiState.value
        if (currentUi is MusicGenUiState.Success && currentUi.track.id == track.id) {
            _uiState.value = MusicGenUiState.Idle
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                File(track.filePath).delete()
            } catch (_: Exception) {
            }
            val updated = _savedTracks.value.filterNot { it.id == track.id }
            persistTracksList(updated)
            _savedTracks.value = updated
        }
    }

    fun createShareIntent(track: GeneratedMusicTrack): Intent? {
        return try {
            val app = getApplication<Application>()
            val file = File(track.filePath)
            if (!file.exists()) return null
            val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = track.mimeType.ifBlank { "audio/*" }
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Musik AI SDN 4 Pintar: ${track.title}")
                putExtra(Intent.EXTRA_TEXT, "Dengarkan musik \"${track.title}\" yang dibuat di Studio Musik AI SDN 4 Pintar!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create share intent", e)
            null
        }
    }

    fun resetError() {
        if (_uiState.value is MusicGenUiState.Error) {
            _uiState.value = MusicGenUiState.Idle
        }
    }

    private fun startProgressTicker() {
        playbackProgressJob?.cancel()
        playbackProgressJob = viewModelScope.launch {
            while (isActive) {
                val mp = mediaPlayer ?: break
                if (mp.isPlaying) {
                    _playerState.value = _playerState.value.copy(
                        isPlaying = true,
                        currentPositionMs = mp.currentPosition,
                        durationMs = mp.duration.coerceAtLeast(1)
                    )
                }
                delay(250L)
            }
        }
    }

    private fun loadSavedTracks() {
        viewModelScope.launch(Dispatchers.IO) {
            if (!indexFile.exists()) return@launch
            try {
                val arr = JSONArray(indexFile.readText())
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val path = obj.optString("filePath")
                        if (path.isNotBlank() && File(path).exists()) {
                            add(
                                GeneratedMusicTrack(
                                    id = obj.optString("id"),
                                    title = obj.optString("title"),
                                    prompt = obj.optString("prompt"),
                                    modelId = obj.optString("modelId"),
                                    filePath = path,
                                    mimeType = obj.optString("mimeType", "audio/mpeg"),
                                    lyricsOrNotes = obj.optString("lyricsOrNotes", ""),
                                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                                )
                            )
                        }
                    }
                }.sortedByDescending { it.createdAt }
                _savedTracks.value = list
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read saved tracks index", e)
            }
        }
    }

    private fun saveTrackToIndex(track: GeneratedMusicTrack) {
        val updated = listOf(track) + _savedTracks.value.filterNot { it.id == track.id }
        persistTracksList(updated)
        _savedTracks.value = updated
    }

    private fun persistTracksList(tracks: List<GeneratedMusicTrack>) {
        try {
            val arr = JSONArray()
            tracks.forEach { t ->
                val obj = JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("prompt", t.prompt)
                    put("modelId", t.modelId)
                    put("filePath", t.filePath)
                    put("mimeType", t.mimeType)
                    put("lyricsOrNotes", t.lyricsOrNotes)
                    put("createdAt", t.createdAt)
                }
                arr.put(obj)
            }
            indexFile.writeText(arr.toString(2))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist tracks index", e)
        }
    }

    private fun extensionForMime(mimeType: String): String {
        return when {
            mimeType.contains("wav", ignoreCase = true) -> "wav"
            mimeType.contains("ogg", ignoreCase = true) -> "ogg"
            mimeType.contains("aac", ignoreCase = true) || mimeType.contains("mp4", ignoreCase = true) -> "m4a"
            mimeType.contains("flac", ignoreCase = true) -> "flac"
            else -> "mp3"
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPlayback()
    }
}
