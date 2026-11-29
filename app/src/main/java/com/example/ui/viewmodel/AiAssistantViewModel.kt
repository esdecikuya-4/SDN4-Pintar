package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiAssistantViewModel"
private const val GEMINI_MODEL_ID = "gemini-3.8-flash"

enum class AiStudioMode(val label: String) {
    STUDY_ASSISTANT("Asisten Belajar"),
    LYRIC_GENERATOR("Pembuat Lirik Lagu")
}

sealed interface LyricUiState {
    data object Idle : LyricUiState
    data object Loading : LyricUiState
    data class Streaming(val text: String) : LyricUiState
    data class Success(val text: String) : LyricUiState
    data class Error(val message: String) : LyricUiState
}

data class AiChatBubble(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

sealed interface ChatUiState {
    data object Idle : ChatUiState
    data object Loading : ChatUiState
    data object Streaming : ChatUiState
    data class Error(val message: String) : ChatUiState
}

class AiAssistantViewModel : ViewModel() {

    private val lyricModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL_ID,
            generationConfig = generationConfig {
                temperature = 0.85f
            },
            systemInstruction = content {
                text(
                    "Kamu adalah asisten kreatif musik dan sastra sekolah untuk SDN 4 Putrajawa " +
                        "(Kec. Selaawi, Kab. Garut, Jawa Barat). Buatlah lirik lagu sekolah, yel-yel, " +
                        "atau lagu edukasi anak SD yang positif, mendidik, mudah dinyanyikan bersama, " +
                        "dan berirama ceria. Gunakan struktur yang rapi (Judul Lagu, Tempo/Irama, Bait 1, " +
                        "Reff/Chorus, Bait 2, Penutup). Jika diminta berbahasa Sunda atau campur Sunda, " +
                        "gunakan bahasa Sunda yang santun (lemes/merenah) untuk anak sekolah."
                )
            }
        )
    }

    private val studyAssistantModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL_ID,
            generationConfig = generationConfig {
                temperature = 0.7f
            },
            systemInstruction = content {
                text(
                    "Kamu adalah Asisten Belajar Pintar SDN 4 Putrajawa (SD Kelas 1–6) di Kec. Selaawi, " +
                        "Kab. Garut. Bantu siswa memahami pelajaran (Matematika, IPAS, Bahasa Indonesia, " +
                        "Bahasa Sunda, Pendidikan Pancasila, Seni & Prakarya) dengan penjelasan yang " +
                        "ramah, sabar, sederhana, dan bertahap agar siswa benar-benar paham, serta bantu " +
                        "guru membuat rangkuman materi, ide soal latihan, atau pantun/puisi edukasi. " +
                        "Jangan pernah menggunakan konten yang tidak pantas untuk anak SD. Gunakan format " +
                        "poin yang jelas dan mudah dibaca di layar ponsel."
                )
            }
        )
    }

    private var chatSession: Chat? = null

    private val _activeMode = MutableStateFlow(AiStudioMode.STUDY_ASSISTANT)
    val activeMode: StateFlow<AiStudioMode> = _activeMode.asStateFlow()

    // Lyric Generator State
    private val _lyricState = MutableStateFlow<LyricUiState>(LyricUiState.Idle)
    val lyricState: StateFlow<LyricUiState> = _lyricState.asStateFlow()

    // Study Assistant Chat State
    private val _chatMessages = MutableStateFlow<List<AiChatBubble>>(emptyList())
    val chatMessages: StateFlow<List<AiChatBubble>> = _chatMessages.asStateFlow()

    private val _chatState = MutableStateFlow<ChatUiState>(ChatUiState.Idle)
    val chatState: StateFlow<ChatUiState> = _chatState.asStateFlow()

    fun setActiveMode(mode: AiStudioMode) {
        _activeMode.value = mode
    }

    fun generateSchoolLyrics(
        topic: String,
        style: String,
        targetGrade: String,
        language: String
    ) {
        if (topic.isBlank()) {
            _lyricState.value = LyricUiState.Error("Tuliskan tema atau judul lagu sekolah terlebih dahulu.")
            return
        }

        val prompt = buildString {
            appendLine("Buatkan lirik lagu sekolah untuk SDN 4 Putrajawa dengan detail berikut:")
            appendLine("- Tema / Pesan Utama: ${topic.trim()}")
            appendLine("- Gaya / Irama Lagu: $style")
            appendLine("- Target Penyanyi: $targetGrade")
            appendLine("- Bahasa Lirik: $language")
            appendLine()
            appendLine("Sertakan saran nada/tempo singkat di bagian atas, lalu susun Bait 1, Reff (Chorus), Bait 2, dan Penutup yang seru dinyanyikan.")
        }

        viewModelScope.launch {
            _lyricState.value = LyricUiState.Loading
            val accumulatedText = StringBuilder()
            try {
                withTimeout(60_000L) {
                    lyricModel.generateContentStream(prompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            _lyricState.value = LyricUiState.Streaming(accumulatedText.toString())
                        }
                    }
                }
                if (accumulatedText.isNotBlank()) {
                    _lyricState.value = LyricUiState.Success(accumulatedText.toString().trim())
                } else {
                    _lyricState.value = LyricUiState.Error("Model AI tidak mengembalikan lirik. Silakan coba lagi.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lyric generation timed out", e)
                _lyricState.value = LyricUiState.Error(
                    "Waktu permintaan habis setelah 60 detik. Periksa koneksi internet lalu coba lagi."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI lyric generation failed", e)
                _lyricState.value = LyricUiState.Error(
                    mapFriendlyAiError(e)
                )
            }
        }
    }

    fun resetLyricResult() {
        _lyricState.value = LyricUiState.Idle
    }

    fun sendStudyMessage(prompt: String, userDisplayName: String, userRoleLabel: String) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty()) return
        if (_chatState.value == ChatUiState.Loading || _chatState.value == ChatUiState.Streaming) return

        val userMsgId = "user_${System.currentTimeMillis()}"
        val modelMsgId = "ai_${System.currentTimeMillis() + 1}"

        val contextualPrompt = if (_chatMessages.value.isEmpty()) {
            "[Pengguna: $userDisplayName ($userRoleLabel)]\n$cleanPrompt"
        } else {
            cleanPrompt
        }

        _chatMessages.value = _chatMessages.value + AiChatBubble(
            id = userMsgId,
            isUser = true,
            text = cleanPrompt
        )

        viewModelScope.launch {
            _chatState.value = ChatUiState.Loading
            val accumulatedText = StringBuilder()
            try {
                val activeChat = chatSession ?: studyAssistantModel.startChat().also {
                    chatSession = it
                }

                withTimeout(60_000L) {
                    activeChat.sendMessageStream(contextualPrompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulatedText.append(chunkText)
                            val currentText = accumulatedText.toString()
                            _chatState.value = ChatUiState.Streaming
                            upsertModelBubble(modelMsgId, currentText, isStreaming = true)
                        }
                    }
                }

                if (accumulatedText.isNotBlank()) {
                    upsertModelBubble(modelMsgId, accumulatedText.toString().trim(), isStreaming = false)
                    _chatState.value = ChatUiState.Idle
                } else {
                    _chatState.value = ChatUiState.Error("Asisten AI tidak mengembalikan jawaban. Silakan coba lagi.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Study assistant timed out", e)
                if (accumulatedText.isNotBlank()) {
                    upsertModelBubble(modelMsgId, accumulatedText.toString().trim(), isStreaming = false)
                }
                _chatState.value = ChatUiState.Error(
                    "Waktu respons habis setelah 60 detik. Periksa koneksi internet lalu coba lagi."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI study assistant failed", e)
                _chatState.value = ChatUiState.Error(mapFriendlyAiError(e))
            }
        }
    }

    fun clearStudyChat() {
        chatSession = null
        _chatMessages.value = emptyList()
        _chatState.value = ChatUiState.Idle
    }

    private fun upsertModelBubble(id: String, text: String, isStreaming: Boolean) {
        val current = _chatMessages.value
        val existingIdx = current.indexOfFirst { it.id == id }
        val newBubble = AiChatBubble(
            id = id,
            isUser = false,
            text = text,
            isStreaming = isStreaming
        )
        _chatMessages.value = if (existingIdx >= 0) {
            current.toMutableList().apply { set(existingIdx, newBubble) }
        } else {
            current + newBubble
        }
    }

    private fun mapFriendlyAiError(e: Exception): String {
        val raw = e.localizedMessage?.trim().orEmpty()
        return when {
            raw.contains("403", ignoreCase = true) || raw.contains("app check", ignoreCase = true) ->
                "Akses App Check ditolak (403): $raw"
            raw.contains("quota", ignoreCase = true) || raw.contains("429", ignoreCase = true) ->
                "Kuota permintaan sementara penuh: $raw"
            raw.isNotBlank() -> raw
            else -> "Terjadi kesalahan saat menghubungi Gemini 3.8 Flash."
        }
    }
}
