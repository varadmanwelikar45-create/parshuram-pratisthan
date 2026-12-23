package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ai.AiChatMessage
import com.example.ui.ai.AiUiState
import com.example.ui.components.PratishthanLogoEmblem
import com.example.ui.theme.PratishthanThemeTokens

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiGuideScreen(
  messages: List<AiChatMessage>,
  uiState: AiUiState,
  starterPrompts: List<String>,
  onSendMessage: (String) -> Unit,
  onRetry: () -> Unit,
  onClearConversation: () -> Unit,
  onBack: () -> Unit
) {
  BackHandler(onBack = onBack)

  val colors = PratishthanThemeTokens.colors
  var inputText by rememberSaveable { mutableStateOf("") }
  val listState = rememberLazyListState()
  val isBusy = uiState is AiUiState.Loading || uiState is AiUiState.Streaming

  val streamingText = (uiState as? AiUiState.Streaming)?.partialText

  LaunchedEffect(messages.size, streamingText, uiState) {
    val totalItems = messages.size +
      (if (uiState is AiUiState.Loading || uiState is AiUiState.Streaming) 1 else 0) +
      (if (uiState is AiUiState.Error) 1 else 0)
    if (totalItems > 0) {
      listState.animateScrollToItem(totalItems - 1)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(colors.creamBackground)
      .imePadding()
  ) {
    // Open Devotional Top Header
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors = listOf(
              colors.saffronTint.copy(alpha = 0.92f),
              colors.creamBackground
            )
          )
        )
        .statusBarsPadding()
        .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp)
          .align(Alignment.Center),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("ai_guide_back_button")
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "मागे जा",
            tint = colors.maroonHeading
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "परिक्रमा मार्गदर्शक",
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
              color = colors.maroonHeading,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Text(
            text = "परिक्रमा टप्पे, मंदिर व प्रतिष्ठान माहिती",
            style = MaterialTheme.typography.bodySmall,
            color = colors.mutedBrown,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        if (messages.isNotEmpty() || uiState is AiUiState.Error) {
          IconButton(
            onClick = onClearConversation,
            modifier = Modifier.testTag("ai_guide_clear_button")
          ) {
            Icon(
              imageVector = Icons.Filled.DeleteSweep,
              contentDescription = "संवाद पुसून टाका",
              tint = colors.maroonHeading
            )
          }
        }
      }
    }

    HorizontalDivider(thickness = 1.dp, color = colors.goldenBorder.copy(alpha = 0.55f))

    // Conversation Area
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentAlignment = Alignment.TopCenter
    ) {
      if (messages.isEmpty() && uiState is AiUiState.Idle) {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              PratishthanLogoEmblem(modifier = Modifier.width(142.dp))
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text = "जय श्री परशुराम!",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.maroonHeading,
                textAlign = TextAlign.Center
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "भार्गव दर्शन परिक्रमेचे १७ टप्पे, श्री क्षेत्र जानापाव, माहूरगड, अक्षय्यतृतीया जन्मोत्सव किंवा मंदिर बांधकाम सहकार्याविषयी काहीही विचारा.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.warmBrownBody,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
              )
            }
          }

          item {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "सुरुवात करण्यासाठी प्रश्न निवडा",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.fillMaxWidth(),
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              starterPrompts.forEachIndexed { index, prompt ->
                Surface(
                  modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(enabled = !isBusy) { onSendMessage(prompt) }
                    .testTag("ai_starter_chip_$index"),
                  shape = RoundedCornerShape(22.dp),
                  color = colors.whiteCard,
                  border = BorderStroke(1.dp, colors.goldenBorder)
                ) {
                  Row(
                    modifier = Modifier
                      .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Filled.TempleHindu,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = prompt,
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                      color = colors.maroonHeading
                    )
                  }
                }
              }
            }
          }
        }
      } else {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .testTag("ai_guide_messages_list"),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(items = messages, key = { it.id }) { message ->
            ChatBubble(message = message)
          }

          if (uiState is AiUiState.Loading) {
            item(key = "loading_indicator") {
              LoadingGuideBubble()
            }
          }

          if (uiState is AiUiState.Streaming) {
            item(key = "streaming_bubble") {
              ChatBubble(
                message = AiChatMessage(
                  id = "streaming",
                  isUser = false,
                  text = uiState.partialText
                ),
                isStreaming = true
              )
            }
          }

          if (uiState is AiUiState.Error) {
            item(key = "error_banner") {
              ErrorGuideBanner(
                message = uiState.message,
                onRetry = onRetry
              )
            }
          }
        }
      }
    }

    // Bottom Prompt Input Bar
    Surface(
      modifier = Modifier.fillMaxWidth(),
      color = colors.whiteCard,
      tonalElevation = 0.dp,
      shadowElevation = 6.dp
    ) {
      Column(modifier = Modifier.navigationBarsPadding()) {
        HorizontalDivider(thickness = 1.dp, color = colors.goldenBorder.copy(alpha = 0.6f))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 680.dp)
            .align(Alignment.CenterHorizontally)
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it.take(500) },
            placeholder = {
              Text(
                text = "तुमचा प्रश्न येथे लिहा...",
                color = colors.mutedBrown
              )
            },
            modifier = Modifier
              .weight(1f)
              .testTag("ai_guide_input"),
            shape = RoundedCornerShape(26.dp),
            maxLines = 3,
            enabled = !isBusy,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(
              onSend = {
                if (inputText.isNotBlank() && !isBusy) {
                  val toSend = inputText
                  inputText = ""
                  onSendMessage(toSend)
                }
              }
            ),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = colors.goldenBorder,
              focusedContainerColor = colors.creamBackground,
              unfocusedContainerColor = colors.creamBackground,
              disabledContainerColor = colors.creamBackground.copy(alpha = 0.6f),
              focusedTextColor = colors.maroonHeading,
              unfocusedTextColor = colors.maroonHeading
            )
          )

          Spacer(modifier = Modifier.width(8.dp))

          val canSend = inputText.isNotBlank() && !isBusy
          Surface(
            modifier = Modifier
              .size(50.dp)
              .clip(CircleShape)
              .clickable(enabled = canSend) {
                val toSend = inputText
                inputText = ""
                onSendMessage(toSend)
              }
              .testTag("ai_guide_send_button"),
            shape = CircleShape,
            color = if (canSend) MaterialTheme.colorScheme.primary else colors.goldenHighlightTint
          ) {
            Box(contentAlignment = Alignment.Center) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(20.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.primary
                )
              } else {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.Send,
                  contentDescription = "प्रश्न पाठवा",
                  tint = if (canSend) Color.White else colors.mutedBrown,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChatBubble(
  message: AiChatMessage,
  isStreaming: Boolean = false
) {
  val colors = PratishthanThemeTokens.colors
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 320.dp),
      shape = if (message.isUser) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp)
      } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp)
      },
      color = if (message.isUser) MaterialTheme.colorScheme.primary else colors.whiteCard,
      border = if (message.isUser) null else BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.7f)),
      shadowElevation = if (message.isUser) 2.dp else 1.dp
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
      ) {
        if (!message.isUser) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp)
          ) {
            Icon(
              imageVector = Icons.Filled.TempleHindu,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = if (isStreaming) "मार्गदर्शक (उत्तर येत आहे...)" else "मार्गदर्शक",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        Text(
          text = message.text,
          style = MaterialTheme.typography.bodyMedium,
          lineHeight = 22.sp,
          color = if (message.isUser) Color.White else colors.maroonHeading
        )
      }
    }
  }
}

@Composable
private fun LoadingGuideBubble() {
  val colors = PratishthanThemeTokens.colors
  AnimatedVisibility(visible = true, enter = fadeIn(), exit = fadeOut()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Start
    ) {
      Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
        color = colors.whiteCard,
        border = BorderStroke(1.dp, colors.goldenBorder.copy(alpha = 0.7f))
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "मार्गदर्शन तयार होत आहे...",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.warmBrownBody
          )
        }
      }
    }
  }
}

@Composable
private fun ErrorGuideBanner(
  message: String,
  onRetry: () -> Unit
) {
  val colors = PratishthanThemeTokens.colors
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("ai_guide_error_banner"),
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(verticalAlignment = Alignment.Top) {
        Icon(
          imageVector = Icons.Filled.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
          modifier = Modifier
            .padding(top = 2.dp)
            .size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onErrorContainer
        )
      }

      OutlinedButton(
        onClick = onRetry,
        modifier = Modifier
          .align(Alignment.End)
          .height(48.dp)
          .testTag("ai_guide_retry_button"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = colors.maroonHeading
        )
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = null,
          modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "पुन्हा प्रयत्न करा",
          style = MaterialTheme.typography.labelLarge
        )
      }
    }
  }
}
