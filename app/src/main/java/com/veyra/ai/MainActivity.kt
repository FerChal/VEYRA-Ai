package com.veyra.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.veyra.ai.ui.ChatScreen
import com.veyra.ai.ui.ChatMessage
import com.veyra.ai.data.remote.GeminiApi
import kotlinx.coroutines.launch

private val Background = Color(0xFF080B14)
private val GlassWhite = Color(0xFFFFFFFF)
private val Accent = Color(0xFF9B8CFF)
private val SecondaryText = Color(0xFF9DA4B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(8, 11, 20)
        window.navigationBarColor = android.graphics.Color.rgb(8, 11, 20)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Background,
                    surface = Color(0xFF171B2A),
                    primary = Accent
                )
            ) {
                VeyraApp()
            }
        }
    }
}

@Composable
private fun VeyraApp() {
    var showChat by remember { mutableStateOf(false) }
    var messages by remember { mutableStateOf(emptyList<ChatMessage>()) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    val sendMessage: (String) -> Unit = { text ->
        if (text.isNotBlank() && !isLoading) {
            val conversation = messages + ChatMessage(
                id = System.nanoTime().toString(),
                text = text,
                isUser = true
            )

            messages = conversation
            isLoading = true

            scope.launch {
                try {
                    val answer = GeminiApi.sendMessage(conversation)

                    messages = messages + ChatMessage(
                        id = System.nanoTime().toString(),
                        text = answer,
                        isUser = false
                    )
                } catch (e: Exception) {
                    messages = messages + ChatMessage(
                        id = System.nanoTime().toString(),
                        text = "خطا در دریافت پاسخ: ${e.message ?: "ارتباط برقرار نشد."}",
                        isUser = false
                    )
                } finally {
                    isLoading = false
                }
            }
        }
    }

    if (showChat) {
        ChatScreen(
            messages = messages,
            isLoading = isLoading,
            onSend = sendMessage,
            onBack = { showChat = false },
            onNewChat = {
                if (!isLoading) messages = emptyList()
            }
        )
    } else {
        VeyraHome(
            onSend = { text ->
                showChat = true
                sendMessage(text)
            }
        )
    }
}

@Composable
private fun VeyraHome(onSend: (String) -> Unit) {
    var message by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Soft ambient light
        Box(
            modifier = Modifier
                .offset(x = (-100).dp, y = 90.dp)
                .size(260.dp)
                .blur(90.dp)
                .background(Color(0xFF5543B8).copy(alpha = 0.30f), CircleShape)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 100.dp, y = (-100).dp)
                .size(240.dp)
                .blur(85.dp)
                .background(Color(0xFF236B9C).copy(alpha = 0.20f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            TopBar()

            Spacer(Modifier.weight(1f))

            WelcomeSection()

            Spacer(Modifier.height(32.dp))

            SuggestionGrid(
                onSelect = { message = it }
            )

            Spacer(Modifier.weight(1f))

            MessageComposer(
                value = message,
                onValueChange = { message = it },
                onSend = {
                    if (message.isNotBlank()) {
                        onSend(message.trim())
                        message = ""
                    }
                }
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassSurface(
            modifier = Modifier.size(46.dp),
            shape = CircleShape
        ) {
            Icon(
                Icons.Outlined.Menu,
                contentDescription = "Menu",
                tint = Color.White
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "VEYRA",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Text(
                "ARTIFICIAL INTELLIGENCE",
                color = SecondaryText,
                fontSize = 8.sp,
                letterSpacing = 1.5.sp
            )
        }

        GlassSurface(
            modifier = Modifier.size(46.dp),
            shape = CircleShape
        ) {
            Icon(
                Icons.Outlined.Add,
                contentDescription = "New chat",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun WelcomeSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFB7A9FF).copy(alpha = 0.28f),
                            Color(0xFF5266A8).copy(alpha = 0.12f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.20f),
                    RoundedCornerShape(26.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFFD8D0FF),
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "سلام، خوش اومدی",
            color = Color.White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(9.dp))

        Text(
            "امروز دوست داری چه کاری انجام بدیم؟",
            color = SecondaryText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "YOUR WORLD. WITHOUT LIMITS.",
            color = Accent.copy(alpha = 0.85f),
            fontSize = 9.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun SuggestionGrid(onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SuggestionCard(
                modifier = Modifier.weight(1f),
                title = "ایده‌پردازی",
                subtitle = "ایده‌های تازه پیدا کن",
                icon = Icons.Outlined.AutoAwesome,
                onClick = { onSelect("برای من چند ایده خلاقانه پیشنهاد بده") }
            )
            SuggestionCard(
                modifier = Modifier.weight(1f),
                title = "برنامه‌نویسی",
                subtitle = "کد بنویس و بررسی کن",
                icon = Icons.Outlined.Code,
                onClick = { onSelect("در برنامه‌نویسی کمکم کن") }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SuggestionCard(
                modifier = Modifier.weight(1f),
                title = "تحلیل تصویر",
                subtitle = "عکس‌ها را بررسی کن",
                icon = Icons.Outlined.Image,
                onClick = { onSelect("می‌خواهم یک تصویر را تحلیل کنم") }
            )
            SuggestionCard(
                modifier = Modifier.weight(1f),
                title = "جست‌وجو",
                subtitle = "درباره هر چیزی بپرس",
                icon = Icons.Outlined.Search,
                onClick = { onSelect("درباره یک موضوع برایم تحقیق کن") }
            )
        }
    }
}

@Composable
private fun SuggestionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    GlassSurface(
        modifier = modifier
            .height(104.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        contentPadding = 13.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color(0xFFC5BAFF),
                modifier = Modifier.size(22.dp)
            )

            Column {
                Text(
                    title,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    subtitle,
                    color = SecondaryText,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun MessageComposer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit
) {
    GlassSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(27.dp),
        contentPadding = 14.dp
    ) {
        Column {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 42.dp)
                    .padding(horizontal = 4.dp, vertical = 7.dp),
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp
                ),
                cursorBrush = SolidColor(Accent),
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                "هر چیزی می‌خوای بپرس...",
                                color = SecondaryText,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ComposerTool(Icons.Outlined.Add, "افزودن فایل")
                    Spacer(Modifier.width(8.dp))
                    ComposerTool(Icons.Outlined.Language, "ابزارها")
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    ComposerTool(Icons.Outlined.Mic, "صدا")
                    Spacer(Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(39.dp)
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
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposerTool(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.055f))
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = SecondaryText,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(22.dp),
    contentPadding: androidx.compose.ui.unit.Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.105f),
                        Color.White.copy(alpha = 0.035f),
                        Color.White.copy(alpha = 0.065f)
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.27f),
                            Color.White.copy(alpha = 0.055f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    )
                ),
                shape
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
        content = content
    )
}
