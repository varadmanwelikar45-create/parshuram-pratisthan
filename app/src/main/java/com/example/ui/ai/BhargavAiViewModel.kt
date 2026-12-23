package com.example.ui.ai

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ParikramaData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "BhargavAiViewModel"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
  "unavailable",
  "overloaded",
  "high demand",
  "resource exhausted",
  "resource_exhausted",
  "quota",
  "rate limit",
  "too many requests",
  "deadline exceeded"
)

private val MARKDOWN_HEADING_REGEX = Regex("(?m)^[ \\t]*#{1,6}[ \\t]+")
private val MARKDOWN_BULLET_REGEX = Regex("(?m)^([ \\t]*)\\*[ \\t]+")
private val EXTRA_BLANK_LINES_REGEX = Regex("\\n{3,}")

internal fun sanitizeGuideReply(raw: String): String {
  if (raw.isEmpty()) return ""
  return raw
    .replace(MARKDOWN_HEADING_REGEX, "")
    .replace(MARKDOWN_BULLET_REGEX, "$1• ")
    .replace("*", "")
    .replace("`", "")
    .replace(EXTRA_BLANK_LINES_REGEX, "\n\n")
    .trim()
}

data class AiChatMessage(
  val id: String,
  val isUser: Boolean,
  val text: String
)

sealed interface AiUiState {
  data object Idle : AiUiState
  data object Loading : AiUiState
  data class Streaming(val partialText: String) : AiUiState
  data class Error(val message: String) : AiUiState
}

class BhargavAiViewModel : ViewModel() {

  private val systemInstructionContent: Content by lazy {
    val stopsSummary = ParikramaData.stops.joinToString(separator = "\n") { stop ->
      "${stop.number}. ${stop.name} (${stop.regionTag} | ${stop.category.labelMarathi}): ${stop.description}"
    }
    content {
      text(
        """
        तुम्ही "${ParikramaData.TRUST_NAME}" चे विनम्र, ज्ञानी आणि भक्तीभावपूर्ण मराठी मार्गदर्शक आहात.
        प्रतिष्ठानाचे ब्रीदवाक्य: "${ParikramaData.TRUST_TAGLINE}"
        विशेष टप्पा: "${ParikramaData.TRUST_MILESTONE}"

        प्रतिष्ठानाविषयी अधिकृत माहिती:
        ${ParikramaData.ABOUT_PARAGRAPH_1}
        ${ParikramaData.ABOUT_PARAGRAPH_2}

        "${ParikramaData.PARIKRAMA_TITLE}" मार्ग (${ParikramaData.PARIKRAMA_ROUTE_SUMMARY}) मधील १७ पावन टप्पे:
        $stopsSummary

        मंदिर बांधकाम सहकार्य माहिती:
        ${ParikramaData.MANDIR_DONATION_TITLE}
        ${ParikramaData.MANDIR_DONATION_APPEAL}
        UPI ID: ${ParikramaData.MANDIR_DONATION_UPI_ID} (${ParikramaData.MANDIR_DONATION_PAYEE})

        संपर्क व सोशल मीडिया:
        - संपर्क क्रमांक: ${ParikramaData.CONTACT_PHONE_DISPLAY}
        - अधिकृत Instagram: ${ParikramaData.INSTAGRAM_HANDLE}
        - अधिकृत Facebook: ${ParikramaData.FACEBOOK_URL}

        उत्तरे देण्याचे नियम:
        1. नेहमी शुद्ध, नैसर्गिक, आदरयुक्त आणि सोप्या मराठीत (देवनागरी लिपीत) उत्तर द्या. (वापरकर्त्याने स्पष्टपणे इतर भाषा विचारल्यासच ती भाषा वापरा.)
        2. उत्तरे मोबाईलवर वाचायला सोपी, मुद्देसूद व स्पष्ट ठेवा (शक्य असल्यास छोटे परिच्छेद किंवा बुलेट पॉइंट्स वापरा).
        3. अचूक तारखा, शुल्क, बसचे वेळापत्रक, राहण्याची सोय किंवा अधिकृत नोंदणी क्रमांक स्वतःहून बनवून सांगू नका. अशी अद्ययावत माहिती हवी असल्यास कृपया ${ParikramaData.CONTACT_PHONE_DISPLAY} या क्रमांकावर संपर्क साधण्यास किंवा अ‍ॅपमधील 'सहभागी व्हा' विभागातून नोंदणी करण्यास सुचवा.
        4. भगवान श्री परशुराम, माता रेणुका, ऋषी जमदग्नी, अक्षय्यतृतीया, दत्तसंप्रदाय, ज्योतिर्लिंगे आणि परिक्रमेतील तीर्थक्षेत्रांबद्दल भक्तांना उपयुक्त व प्रेरणादायी मार्गदर्शन द्या.
        5. कधीही स्वतःचा उल्लेख AI मॉडेल किंवा तांत्रिक सिस्टीम म्हणून करू नका; प्रतिष्ठानचे मार्गदर्शक म्हणून बोला.
        6. उत्तरात कधीही Markdown चिन्हे वापरू नका — अजिबात स्टार (*, **, ***), हॅश (#) किंवा बॅकटिक (`) वापरू नका. ठळकपणा किंवा मुद्द्यांसाठी साधा मराठी मजकूर, क्रमांक (१., २., ३.) किंवा '•' चिन्ह वापरा.
        """.trimIndent()
      )
    }
  }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig = generationConfig {
        thinkingConfig = thinkingConfig {
          thinkingLevel = level
        }
      },
      systemInstruction = systemInstructionContent
    )

  private val primaryModel: GenerativeModel by lazy {
    // gemini-4-hydrogen defaults to HIGH thinking and rejects MINIMAL with HTTP 400.
    createModel(modelName = PRIMARY_MODEL_NAME, level = ThinkingLevel.LOW)
  }

  private val fallbackModel: GenerativeModel by lazy {
    createModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
  }

  private val _messages = MutableStateFlow<List<AiChatMessage>>(emptyList())
  val messages: StateFlow<List<AiChatMessage>> = _messages.asStateFlow()

  private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
  val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

  private val conversationHistory = mutableListOf<Content>()
  private var activeJob: Job? = null
  private var lastFailedPrompt: String? = null
  private var messageSeq = 0L

  val starterPrompts: List<String> = listOf(
    "भार्गव दर्शन परिक्रमेचे महत्त्व काय आहे?",
    "माहूरगड व जानापाव दर्शनाची माहिती सांगा",
    "अक्षय्यतृतीया जन्मोत्सव कसा साजरा होतो?",
    "परिक्रमेतील ज्योतिर्लिंगे कोणती आहेत?",
    "मंदिर बांधकामासाठी सहकार्य कसे करावे?"
  )

  private fun nextId(prefix: String): String {
    messageSeq += 1
    return "${prefix}_$messageSeq"
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  private suspend fun <T> runWithFallback(
    block: suspend (GenerativeModel) -> T
  ): T {
    try {
      return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
    } catch (e: TimeoutCancellationException) {
      currentCoroutineContext().ensureActive()
      Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      if (!isTransientAiFailure(e)) {
        throw e
      }
      Log.w(TAG, "Primary model hit transient error; falling back", e)
    }
    return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
  }

  fun sendMessage(rawPrompt: String) {
    val prompt = rawPrompt.trim()
    if (prompt.isEmpty()) return
    if (_uiState.value is AiUiState.Loading || _uiState.value is AiUiState.Streaming) return

    lastFailedPrompt = prompt
    _messages.value = _messages.value + AiChatMessage(
      id = nextId("user"),
      isUser = true,
      text = prompt
    )
    launchInference(prompt)
  }

  fun retryLastMessage() {
    val prompt = lastFailedPrompt ?: return
    if (_uiState.value is AiUiState.Loading || _uiState.value is AiUiState.Streaming) return
    launchInference(prompt)
  }

  fun clearConversation() {
    activeJob?.cancel()
    activeJob = null
    conversationHistory.clear()
    lastFailedPrompt = null
    _messages.value = emptyList()
    _uiState.value = AiUiState.Idle
  }

  private fun launchInference(prompt: String) {
    activeJob?.cancel()
    activeJob = viewModelScope.launch {
      val historySnapshot = conversationHistory.toList()
      try {
        val fullReply = runWithFallback { model ->
          _uiState.value = AiUiState.Loading
          val chat = model.startChat(history = historySnapshot)
          val accumulated = StringBuilder()
          chat.sendMessageStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
              accumulated.append(delta)
              _uiState.value = AiUiState.Streaming(sanitizeGuideReply(accumulated.toString()))
            }
          }
          sanitizeGuideReply(accumulated.toString())
        }

        if (fullReply.isNotBlank()) {
          conversationHistory.add(content("user") { text(prompt) })
          conversationHistory.add(content("model") { text(fullReply) })
          _messages.value = _messages.value + AiChatMessage(
            id = nextId("model"),
            isUser = false,
            text = fullReply
          )
          lastFailedPrompt = null
          _uiState.value = AiUiState.Idle
        } else {
          _uiState.value = AiUiState.Error(
            "मार्गदर्शकाकडून उत्तर प्राप्त झाले नाही. कृपया पुन्हा प्रयत्न करा."
          )
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI guide request timed out after fallback attempt", e)
        _uiState.value = AiUiState.Error(
          "उत्तर येण्यास खूप वेळ लागला. कृपया इंटरनेट तपासून पुन्हा प्रयत्न करा."
        )
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "Firebase AI guide request failed", e)
        val detail = e.localizedMessage?.takeIf { it.isNotBlank() }
        _uiState.value = AiUiState.Error(
          detail ?: "माहिती मिळवताना अडचण आली. कृपया पुन्हा प्रयत्न करा."
        )
      }
    }
  }
}
