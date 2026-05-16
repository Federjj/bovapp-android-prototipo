package com.bova.Bovapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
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

    LaunchedEffect(phase) {
        if (phase == VoicePhase.LISTENING) {
            kotlinx.coroutines.delay(2400)
            phase = VoicePhase.PARSED
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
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
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onClose() },
                    contentAlignment = Alignment.Center,
                ) {
                    BovIcon(name = "x", size = 22.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (phase == VoicePhase.LISTENING) bovNotWorked else bovWorked)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (phase == VoicePhase.LISTENING) "ESCUCHANDO" else "LISTO",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onAdvancedChat,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            BovIcon(name = "message-circle", size = 14.dp, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Chat",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }

            // Transcript area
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
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "“trescientos soles llantas para el a1b”",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            )
                            Spacer(Modifier.height(28.dp))

                            // Parsed card
                            BovCard {
                                Column(modifier = Modifier.padding(4.dp)) {
                                    Text(
                                        text = "GASTO NUEVO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    BovAmount(value = 300, size = AmountSize.XL)
                                    Spacer(Modifier.height(16.dp))
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Categoría",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                ) {
                                                    BovIcon(name = "sparkles", size = 12.dp, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "Llantas",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                                    )
                                                }
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Bus",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "a1b",
                                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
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
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        )
                    }
                }
            }

            // Mic / Actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (phase) {
                    VoicePhase.LISTENING -> {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.height(36.dp),
                        ) {
                            val heights = listOf(12, 24, 18, 32, 20, 28, 14, 22, 10, 26, 18)
                            heights.forEachIndexed { i, h ->
                                val infiniteTransition = rememberInfiniteTransition(label = "wave_parent")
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
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                        }
                        Spacer(Modifier.height(16.dp))

                        // Mic button with pulse
                        Box(contentAlignment = Alignment.Center) {
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse_parent")
                            repeat(2) { i ->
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
                                        .border(3.dp, MaterialTheme.colorScheme.primary.copy(alpha = alpha), CircleShape),
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                shadowElevation = 12.dp,
                                modifier = Modifier.size(96.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    BovIcon(name = "mic", size = 40.dp, tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Toca para detener",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                style = MaterialTheme.typography.bodyLarge,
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
