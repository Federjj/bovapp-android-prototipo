package com.bova.Bovapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceScreen(
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    onAdvancedChat: () -> Unit,
) {
    var phase by remember { mutableStateOf(VoicePhase.LISTENING) }
    val scope = rememberCoroutineScope()

    // Auto-advance after 2.4s
    LaunchedEffect(phase) {
        if (phase == VoicePhase.LISTENING) {
            kotlinx.coroutines.delay(2400)
            phase = VoicePhase.PARSED
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bovTeal700) // always-dark background for voice screen
            .systemBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ─── Top bar ───
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Close button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    BovIcon(name = "x", size = 22.dp, tint = Color.White)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Status badge
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.08f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (phase == VoicePhase.LISTENING) bovNotWorked
                                        else bovWorked
                                    )
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (phase == VoicePhase.LISTENING) "ESCUCHANDO" else "LISTO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.8f),
                                letterSpacing = 0.04.sp,
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    // Chat button
                    Surface(
                        onClick = onAdvancedChat,
                        shape = RoundedCornerShape(999.dp),
                        color = bovTeal400,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            BovIcon(name = "message-circle", size = 14.dp, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Chat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                            )
                        }
                    }
                }
            }

            // ─── Transcript area ───
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 24.dp)
                    .padding(top = 32.dp),
                contentAlignment = Alignment.BottomStart,
            ) {
                when (phase) {
                    VoicePhase.PARSED, VoicePhase.SAVED -> {
                        Column {
                            Text(
                                text = "TE ENTENDÍ",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = bovTeal200,
                                letterSpacing = 0.06.sp,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "“trescientos soles llantas para el a1b”",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.5f),
                                lineHeight = 31.sp,
                            )
                            Spacer(Modifier.height(28.dp))

                            // Parsed card
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, Color.White.copy(alpha = 0.10f)
                                ),
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "GASTO NUEVO",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.5f),
                                        letterSpacing = 0.08.sp,
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    // Amount
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "S/",
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 24.sp,
                                            color = Color.White.copy(alpha = 0.5f),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "300",
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 48.sp,
                                            color = Color.White,
                                            letterSpacing = (-0.03).sp,
                                        )
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Categoría",
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.5f),
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = bovTeal200,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(
                                                        horizontal = 10.dp, vertical = 4.dp
                                                    ),
                                                ) {
                                                    BovIcon(
                                                        name = "sparkles", size = 12.dp,
                                                        tint = bovTeal700,
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "Llantas",
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = bovTeal700,
                                                    )
                                                }
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Bus",
                                                fontSize = 11.sp,
                                                color = Color.White.copy(alpha = 0.5f),
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "a1b",
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    VoicePhase.LISTENING -> {
                        Text(
                            text = "trescientos soles…",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.55f),
                            lineHeight = 33.sp,
                        )
                    }
                }
            }

            // ─── Mic / Actions ───
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (phase) {
                    VoicePhase.LISTENING -> {
                        // Waveform
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.height(36.dp),
                        ) {
                            val heights = listOf(12, 24, 18, 32, 20, 28, 14, 22, 10, 26, 18)
                            heights.forEachIndexed { i, h ->
                                val infiniteTransition = rememberInfiniteTransition()
                                val animHeight by infiniteTransition.animateFloat(
                                    initialValue = h * 0.4f,
                                    targetValue = h.toFloat(),
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(600, delayMillis = i * 80),
                                        repeatMode = RepeatMode.Reverse,
                                    ),
                                    label = "wave"
                                )
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(animHeight.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(bovTeal300),
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                        Spacer(Modifier.height(16.dp))

                        // Mic button with pulse
                        Box(contentAlignment = Alignment.Center) {
                            // Pulse rings
                            repeat(2) { i ->
                                val infiniteTransition = rememberInfiniteTransition()
                                val scale by infiniteTransition.animateFloat(
                                    initialValue = 1f,
                                    targetValue = 1.6f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1600, delayMillis = i * 800, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart,
                                    ),
                                    label = "pulse"
                                )
                                val alpha by infiniteTransition.animateFloat(
                                    initialValue = 0.55f,
                                    targetValue = 0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(1600, delayMillis = i * 800, easing = LinearEasing),
                                        repeatMode = RepeatMode.Restart,
                                    ),
                                    label = "pulseAlpha"
                                )
                                Box(
                                    modifier = Modifier
                                        .size((96 * scale).dp)
                                        .clip(CircleShape)
                                        .border(3.dp, bovTeal300.copy(alpha = alpha), CircleShape),
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = bovAmber400,
                                shadowElevation = 12.dp,
                                modifier = Modifier.size(96.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    BovIcon(name = "mic", size = 40.dp, tint = Color.White)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Toca para detener",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.55f),
                        )
                    }

                    VoicePhase.PARSED -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            BovButton(
                                text = "Editar",
                                variant = BovButtonVariant.GHOST,
                                modifier = Modifier.weight(1f),
                                onClick = { },
                            )
                            BovButton(
                                text = "Guardar",
                                icon = "check",
                                modifier = Modifier.weight(2f),
                                onClick = {
                                    phase = VoicePhase.SAVED
                                    scope.launch {
                                        kotlinx.coroutines.delay(700)
                                        onConfirm()
                                    }
                                },
                            )
                        }
                    }

                    VoicePhase.SAVED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BovIcon(name = "check-circle", size = 28.dp, tint = bovWorked)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Guardado",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = bovWorked,
                            )
                        }
                    }
                }
            }
        }
    }
}

enum class VoicePhase { LISTENING, PARSED, SAVED }
