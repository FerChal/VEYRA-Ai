package com.veyra.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean
)

private val ChatBackground = Color(0xFF080B14)
private val ChatAccent = Color(0xFF9B8CFF)
private val ChatSecondary = Color(0xFF9DA4B8)

@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean = false,
    onSend: (String) -> Unit,
    onBack: () -> Unit,
    onNewChat: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, isLoading) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatBackground)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 90.dp, top = 70.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(Color(0xFF5543B8).copy(alpha = 0.13f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            ChatTopBar(
                onBack = onBack,
                onNewChat = onNewChat
            )

            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = ChatAccent,
                        modifier = Modifier.size(38.dp)
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        "گفت‌وگوی تازه",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        "هر سؤالی داری، از همین‌جا شروع کن.",
                        color = ChatSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    state = listState,
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 18.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        MessageBubble(message)
                    }

                    if (isLoading) {
                        item {
                            Text(
                                "VEYRA در حال پاسخ‌گویی...",
                                color = ChatAccent,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }
                }
            }

            ChatComposer(
                value = draft,
                onValueChange = { draft = it },
                onSend = {
                    val text = draft.trim()
                    if (text.isNotEmpty() && !isLoading) {
                        onSend(text)
                        draft = ""
                    }
                }
            )

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ChatTopBar(
    onBack: () -> Unit,
    onNewChat: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ChatIconButton(
            icon = Icons.Outlined.ArrowBack,
            description = "بازگشت",
            onClick = onBack
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "VEYRA",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Text(
                "AI CONVERSATION",
                color = ChatSecondary,
                fontSize = 8.sp,
                letterSpacing = 1.4.sp
            )
        }

        ChatIconButton(
            icon = Icons.Outlined.Add,
            description = "گفت‌وگوی جدید",
            onClick = onNewChat
        )
    }
}

@Composable
private fun ChatIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (message.isUser) 20.dp else 5.dp,
                        bottomEnd = if (message.isUser) 5.dp else 20.dp
                    )
                )
                .background(
                    if (message.isUser) {
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF5547A5).copy(alpha = 0.55f),
                                Color(0xFF292849).copy(alpha = 0.72f)
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.105f),
                                Color.White.copy(alpha = 0.055f)
                            )
                        )
                    }
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.11f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 15.dp, vertical = 12.dp)
        ) {
            if (!message.isUser) {
                Text(
                    "VEYRA AI",
                    color = ChatAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(6.dp))
            }

            Text(
                message.text,
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
    }
}

@Composable
private fun ChatComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White.copy(alpha = 0.075f))
            .border(
                1.dp,
                Color.White.copy(alpha = 0.15f),
                RoundedCornerShape(25.dp)
            )
            .padding(
                start = 16.dp,
                end = 9.dp,
                top = 9.dp,
                bottom = 9.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 9.dp),
            textStyle = TextStyle(
                color = Color.White,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ),
            cursorBrush = SolidColor(ChatAccent),
            decorationBox = { innerTextField ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            "پیامت رو بنویس...",
                            color = ChatSecondary,
                            fontSize = 14.sp
                        )
                    }
                    innerTextField()
                }
            }
        )

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFB8AAFF),
                            Color(0xFF7162D9)
                        )
                    )
                )
                .clickable(onClick = onSend),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.ArrowUpward,
                contentDescription = "ارسال پیام",
                tint = Color.White
            )
        }
    }
}
