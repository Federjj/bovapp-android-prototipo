package com.bova.Bovapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class Conversation(
    val id: Int,
    val title: String,
    val date: String,
    val active: Boolean,
)

private data class ChatMessage(
    val role: String, // "user" or "ai"
    val text: String,
    val via: String? = null, // "voice" or "text"
    val thinking: Boolean = false,
    val file: Pair<String, String>? = null, // name, size
)

private val CONVERSATIONS = listOf(
    Conversation(1, "Gastos y consultas", "Hoy 14:32", true),
    Conversation(2, "Rutas extra", "Ayer 18:15", false),
    Conversation(3, "Presupuesto noviembre", "12 Oct", false),
)

private val INITIAL_MESSAGES = listOf(
    ChatMessage("user", "¿Cuánto gané hasta hoy?", via = "voice"),
    ChatMessage("ai", "Llevas S/ 10,515 de ganancia neta en lo que va de octubre. El bus c2d es el que más aporta con S/ 3,675."),
    ChatMessage("user", "Hazme un presupuesto de caja chica para 3 meses", via = "voice"),
    ChatMessage("ai", "Listo. Basado en los últimos 6 meses, necesitás mantener S/ 6,300 de caja chica. Generé el documento.", file = Pair("Presupuesto caja chica · 3 meses.pdf", "PDF · 2 pág")),
    ChatMessage("user", "Trescientos soles en llantas para el a1b", via = "voice"),
    ChatMessage("ai", "Registré S/ 300 en llantas para el a1b. ¿Algo más?"),
)

@Composable
fun AdvancedChatScreen(
    onClose: () -> Unit,
) {
    var view by remember { mutableStateOf("list") } // "list" | "chat"
    var activeConv by remember { mutableStateOf(CONVERSATIONS[0]) }
    var messages by remember { mutableStateOf(INITIAL_MESSAGES) }
    var micOn by remember { mutableStateOf(true) }
    var speakerOn by remember { mutableStateOf(true) }
    var inputText by remember { mutableStateOf("") }
    var aiTyping by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val scrollState = rememberScrollState()

    // Auto-scroll when messages change
    LaunchedEffect(messages, aiTyping) {
        // Scroll to bottom with a small delay
        kotlinx.coroutines.delay(50)
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val openConv: (Conversation) -> Unit = { conv ->
        activeConv = conv
        messages = if (conv.id == 1) INITIAL_MESSAGES else listOf(
            ChatMessage("ai", "Hola Marco, ¿en qué te ayudo?")
        )
        view = "chat"
    }

    val newConv: () -> Unit = {
        activeConv = Conversation(System.currentTimeMillis().toInt(), "Nueva conversación", "Ahora", false)
        messages = listOf(ChatMessage("ai", "Hola Marco, ¿en qué te ayudo?"))
        view = "chat"
    }

    val sendText: () -> Unit = {
        val txt = inputText.trim()
        if (txt.isNotEmpty()) {
            inputText = ""
            messages = messages + ChatMessage("user", txt, via = "text")
            aiTyping = true
            // Simulate AI response after 1.8s
            coroutineScope.launch {
                delay(1800)
                aiTyping = false
                messages = messages + ChatMessage("ai", "Entendido. Déjame revisar los datos y te respondo.")
            }
        }
    }

    // ─── Conversation List ───
    if (view == "list") {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bovTeal700)
                .systemBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center,
                    ) {
                        BovIcon(name = "chevron-left", size = 22.dp, tint = Color.White)
                    }
                    Text(
                        text = "Chat avanzado",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(bovTeal400)
                            .clickable { newConv() },
                        contentAlignment = Alignment.Center,
                    ) {
                        BovIcon(name = "plus", size = 22.dp, tint = Color.White)
                    }
                }

                // Conversations list
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = "Conversaciones",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f),
                        letterSpacing = 0.06.sp,
                    )
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CONVERSATIONS.forEach { conv ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (conv.active) Color.White.copy(alpha = 0.08f)
                                        else Color.White.copy(alpha = 0.03f)
                                    )
                                    .clickable { openConv(conv) }
                                    .padding(16.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (conv.active) bovTeal400
                                                else Color.White.copy(alpha = 0.06f)
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BovIcon(
                                            name = "message-circle", size = 20.dp,
                                            tint = if (conv.active) Color.White
                                            else Color.White.copy(alpha = 0.4f),
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp,
                                            color = Color.White,
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            if (conv.active) {
                                                Text(
                                                    text = "Activa",
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp,
                                                    color = bovTeal200,
                                                )
                                                Text("·", fontSize = 12.sp, color = Color.White.copy(alpha = 0.4f))
                                            }
                                            Text(
                                                text = conv.date,
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.4f),
                                            )
                                        }
                                    }
                                    BovIcon(
                                        name = "chevron-right", size = 18.dp,
                                        tint = Color.White.copy(alpha = 0.3f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    // ─── Active Chat View (call-style) ───
    else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bovTeal700)
                .systemBarsPadding(),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // ─── Top bar — call style ───
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.04f))
                        .drawBehind {
                            drawLine(
                                color = Color.White.copy(alpha = 0.08f),
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = Dp.Hairline.toPx(),
                            )
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { view = "list" },
                        contentAlignment = Alignment.Center,
                    ) {
                        BovIcon(name = "chevron-left", size = 20.dp, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeConv.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (micOn) bovWorked else bovFg3),
                            )
                            Text(
                                text = if (micOn) "Micrófono activo" else "Micrófono silenciado",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f),
                            )
                        }
                    }
                    // Waveform indicator when mic on
                    if (micOn) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.height(20.dp),
                        ) {
                            listOf(8, 14, 10, 18, 12, 16, 8).forEachIndexed { i, h ->
                                val infiniteTransition = rememberInfiniteTransition()
                                val animHeight by infiniteTransition.animateFloat(
                                    initialValue = h * 0.4f,
                                    targetValue = h.toFloat(),
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1000, delayMillis = i * 70),
                                        repeatMode = RepeatMode.Reverse,
                                    ),
                                    label = "waveform"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(animHeight.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(bovTeal300),
                                )
                            }
                        }
                    }
                }

                // ─── Messages ───
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    messages.forEach { msg ->
                        if (msg.role == "user") {
                            // User message (right aligned)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = 300.dp)
                                        .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 6.dp))
                                        .background(bovTeal400)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = msg.text,
                                        fontSize = 15.sp,
                                        lineHeight = 21.sp,
                                        color = Color.White,
                                    )
                                }
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    BovIcon(
                                        name = if (msg.via == "voice") "mic" else "keyboard",
                                        size = 10.dp,
                                        tint = Color.White.copy(alpha = 0.3f),
                                    )
                                    Text(
                                        text = if (msg.via == "voice") "Voz" else "Texto",
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.3f),
                                    )
                                }
                            }
                        } else {
                            // AI message (left aligned)
                            Row(
                                modifier = Modifier.widthIn(max = 320.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(name = "sparkles", size = 14.dp, tint = bovTeal200)
                                }
                                Column {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                            .background(Color.White.copy(alpha = 0.06f))
                                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                    ) {
                                        Text(
                                            text = msg.text,
                                            fontSize = 15.sp,
                                            lineHeight = 21.75.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                        )
                                    }

                                    // File attachment
                                    if (msg.file != null) {
                                        Spacer(Modifier.height(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.06f))
                                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                                .clickable { }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(bovTeal400),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    BovIcon(name = "file-text", size = 18.dp, tint = Color.White)
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = msg.file.first,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                    )
                                                    Text(
                                                        text = msg.file.second,
                                                        fontSize = 11.sp,
                                                        color = Color.White.copy(alpha = 0.4f),
                                                    )
                                                }
                                                BovIcon(name = "download", size = 20.dp, tint = bovTeal200)
                                            }
                                        }
                                    }

                                    // Speaker indicator
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(top = 4.dp),
                                    ) {
                                        BovIcon(
                                            name = if (speakerOn) "volume-2" else "volume-x",
                                            size = 10.dp,
                                            tint = Color.White.copy(alpha = 0.3f),
                                        )
                                        Text(
                                            text = if (speakerOn) "Reproducido" else "Silenciado",
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.3f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // AI typing indicator
                    if (aiTyping) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                BovIcon(name = "sparkles", size = 14.dp, tint = bovTeal200)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp))
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    listOf(0, 200, 400).forEach { delayMs ->
                                        val infiniteTransition = rememberInfiniteTransition()
                                        val dotScale by infiniteTransition.animateFloat(
                                            initialValue = 0.6f,
                                            targetValue = 1f,
                                            animationSpec = infiniteRepeatable(
                                                animation = tween(1400, delayMillis = delayMs, easing = LinearEasing),
                                                repeatMode = RepeatMode.Reverse,
                                            ),
                                            label = "bounce"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size((8 * dotScale).dp)
                                                .clip(CircleShape)
                                                .background(bovTeal300),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ─── Bottom controls ───
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind {
                            drawLine(
                                color = Color.White.copy(alpha = 0.06f),
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = Dp.Hairline.toPx(),
                            )
                        },
                ) {
                    // Text input (only when mic is off)
                    if (!micOn) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.03f))
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = { Text("Escribe un mensaje…", color = Color.White.copy(alpha = 0.3f)) },
                                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                                shape = RoundedCornerShape(999.dp),
                                colors = TextFieldDefaults.colors(
                                    unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                                    focusedContainerColor = Color.White.copy(alpha = 0.06f),
                                    unfocusedTextColor = Color.White,
                                    focusedTextColor = Color.White,
                                    cursorColor = bovTeal400,
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontSize = 15.sp,
                                ),
                                singleLine = true,
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (inputText.trim().isNotEmpty()) bovTeal400
                                        else Color.White.copy(alpha = 0.06f)
                                    )
                                    .clickable(enabled = inputText.trim().isNotEmpty()) { sendText() },
                                contentAlignment = Alignment.Center,
                            ) {
                                BovIcon(
                                    name = "send", size = 20.dp,
                                    tint = if (inputText.trim().isNotEmpty()) Color.White
                                    else Color.White.copy(alpha = 0.3f),
                                )
                            }
                        }
                    }

                    // Call controls bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Speaker toggle
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (speakerOn) Color.White.copy(alpha = 0.08f)
                                            else Color.White.copy(alpha = 0.20f)
                                        )
                                        .clickable { speakerOn = !speakerOn },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(
                                        name = if (speakerOn) "volume-2" else "volume-x",
                                        size = 24.dp,
                                        tint = if (speakerOn) Color.White else bovNotWorked,
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (speakerOn) "Bocina" else "Silenciada",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.35f),
                                )
                            }

                            // Mic toggle (big)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(contentAlignment = Alignment.Center) {
                                    // Pulse rings when mic on
                                    if (micOn) {
                                        listOf(0, 800).forEach { delayMs ->
                                            val infiniteTransition = rememberInfiniteTransition()
                                            val pulseScale by infiniteTransition.animateFloat(
                                                initialValue = 1f,
                                                targetValue = 1.6f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(1600, delayMillis = delayMs, easing = LinearEasing),
                                                    repeatMode = RepeatMode.Restart,
                                                ),
                                                label = "micPulse"
                                            )
                                            val pulseAlpha by infiniteTransition.animateFloat(
                                                initialValue = 0.55f,
                                                targetValue = 0f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(1600, delayMillis = delayMs, easing = LinearEasing),
                                                    repeatMode = RepeatMode.Restart,
                                                ),
                                                label = "micPulseAlpha"
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size((72 * pulseScale).dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, bovTeal300.copy(alpha = pulseAlpha), CircleShape),
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape)
                                            .background(if (micOn) bovTeal400 else Color.White.copy(alpha = 0.12f))
                                            .clickable { micOn = !micOn },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BovIcon(
                                            name = if (micOn) "mic" else "mic-off",
                                            size = 32.dp,
                                            tint = Color.White,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = if (micOn) "Hablando" else "Silenciado",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.35f),
                                )
                            }

                            // Hang up
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(bovNotWorked)
                                        .clickable { onClose() },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(name = "phone-off", size = 24.dp, tint = Color.White)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Colgar",
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.35f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Dp.Hairline for thin borders
private val Dp.Companion.Hairline get() = 0.5.dp
