package com.bova.Bovapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun VoiceScreen(
    onClose: () -> Unit,
    onConfirm: () -> Unit,
    onAdvancedChat: () -> Unit,
) {
    var phase by remember { mutableStateOf(VoicePhase.IDLE) }
    var pressed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // ── Pulse (idle) / glow (listening) animation ──
    val glowTransition = rememberInfiniteTransition(label = "mic_aura")
    val outerRing by glowTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "outerRing",
    )
    val innerRing by glowTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, delayMillis = 150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "innerRing",
    )

    // ── Mic press scale ──
    val micScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 600f),
        label = "micScale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .systemBarsPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Top bar ──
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
                    BovIcon(
                        name = "x",
                        size = 22.dp,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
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
                                    .background(
                                        when (phase) {
                                            VoicePhase.LISTENING -> bovWorked
                                            else -> MaterialTheme.colorScheme.outline
                                        }
                                    ),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (phase) {
                                    VoicePhase.LISTENING -> "ESCUCHANDO"
                                    VoicePhase.IDLE -> "INACTIVO"
                                    else -> "LISTO"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                            BovIcon(
                                name = "message-circle",
                                size = 14.dp,
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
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

            // ── Main content (always shows mic in center) ──
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // ── Transcription area (above mic) ──
                    AnimatedContent(
                        targetState = phase,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith
                                fadeOut(animationSpec = tween(150))
                        },
                        label = "voice_top",
                    ) { currentPhase ->
                        when (currentPhase) {
                            VoicePhase.IDLE -> Box(Modifier.height(1.dp)) // empty spacer
                            VoicePhase.LISTENING -> Text(
                                text = "trescientos soles…",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "TE ENTENDÍ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "“trescientos soles llantas para el a1b”",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(40.dp))

                    // ── Mic button (always visible, visual changes by phase) ──
                    MicButton(
                        phase = phase,
                        pressed = pressed,
                        micScale = micScale,
                        outerRing = outerRing,
                        innerRing = innerRing,
                        onPress = { pressed = true; phase = VoicePhase.LISTENING },
                        onRelease = { pressed = false; phase = VoicePhase.PARSED },
                    )

                    Spacer(Modifier.height(16.dp))

                    // ── Hint text (below mic) ──
                    AnimatedContent(
                        targetState = phase,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(200)) togetherWith
                                fadeOut(animationSpec = tween(150))
                        },
                        label = "voice_hint",
                    ) { currentPhase ->
                        when (currentPhase) {
                            VoicePhase.IDLE -> Text(
                                text = "Mantén presionado para grabar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            VoicePhase.LISTENING -> Text(
                                text = "Suelta para terminar",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            else -> Box(Modifier.height(1.dp))
                        }
                    }
                }
            }

            // ── Bottom area: parsed card + actions (only in PARSED/SAVED) ──
            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    fadeIn(animationSpec = tween(250)) togetherWith
                        fadeOut(animationSpec = tween(200))
                },
                label = "voice_bottom",
                modifier = Modifier.padding(horizontal = 24.dp),
            ) { currentPhase ->
                when (currentPhase) {
                    VoicePhase.PARSED, VoicePhase.SAVED -> ParsedCard(
                        phase = currentPhase,
                        onRetry = {
                            pressed = false
                            phase = VoicePhase.IDLE
                        },
                        onSave = {
                            phase = VoicePhase.SAVED
                            scope.launch {
                                kotlinx.coroutines.delay(700)
                                pressed = false
                                phase = VoicePhase.IDLE
                            }
                        },
                    )
                    else -> Box(Modifier.height(80.dp))
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Mic button — single source of truth, visual changes by phase
// ═══════════════════════════════════════════════════════════════

@Composable
private fun MicButton(
    phase: VoicePhase,
    pressed: Boolean,
    micScale: Float,
    outerRing: Float,
    innerRing: Float,
    onPress: () -> Unit,
    onRelease: () -> Unit,
) {
    val isActive = phase == VoicePhase.LISTENING

    // Aurora glow: two expanding rings + wave bars
    val primary = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        // ── Outer glow ring ──
        if (isActive) {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .scale(outerRing)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.06f)),
            )
            // ── Inner glow ring ──
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .scale(innerRing)
                    .clip(CircleShape)
                    .background(primary.copy(alpha = 0.10f)),
            )
        }

        // ── Wave bars as circular aurora ──
        if (isActive) {
            val heights = listOf(8, 16, 12, 22, 14, 18, 10, 16, 8, 20, 12)
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.height(28.dp),
            ) {
                heights.forEachIndexed { i, h ->
                    val waveTransition = rememberInfiniteTransition(label = "wave_$i")
                    val waveH by waveTransition.animateFloat(
                        initialValue = h * 0.4f,
                        targetValue = h.toFloat(),
                        animationSpec = infiniteRepeatable(
                            animation = tween(500, delayMillis = i * 60),
                            repeatMode = RepeatMode.Reverse,
                        ),
                        label = "wh_$i",
                    )
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(waveH.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(primary.copy(alpha = 0.35f)),
                    )
                }
            }
        }

        // ── Mic button itself ──
        Surface(
            shape = CircleShape,
            color = if (isActive) primary else MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = if (isActive) 6.dp else 2.dp,
            shadowElevation = if (isActive) 8.dp else 0.dp,
            modifier = Modifier
                .size(96.dp)
                .scale(micScale)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            onPress()
                            tryAwaitRelease()
                            onRelease()
                        },
                    )
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                BovIcon(
                    name = if (isActive) "mic" else "mic",
                    size = 40.dp,
                    tint = if (isActive) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Parsed card + actions (bottom sheet)
// ═══════════════════════════════════════════════════════════════

@Composable
private fun ParsedCard(
    phase: VoicePhase,
    onRetry: () -> Unit,
    onSave: () -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = 32.dp)) {
        // ── Parsed card ──
        BovCard {
            Column(modifier = Modifier.padding(4.dp)) {
                Text(
                    text = "GASTO NUEVO",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                BovAmount(value = 300, size = AmountSize.XL)
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Categoría",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                                BovIcon(
                                    name = "sparkles",
                                    size = 12.dp,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Llantas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "a1b",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Actions ──
        if (phase == VoicePhase.PARSED) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BovButton(
                    text = "Reintentar",
                    variant = BovButtonVariant.GHOST,
                    modifier = Modifier.weight(1f),
                    onClick = onRetry,
                )
                BovButton(
                    text = "Guardar",
                    icon = "check",
                    modifier = Modifier.weight(1f),
                    onClick = onSave,
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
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

enum class VoicePhase { IDLE, LISTENING, PARSED, SAVED }
