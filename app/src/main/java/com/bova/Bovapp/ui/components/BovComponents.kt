package com.bova.Bovapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.theme.*

// ═══════════════════════════════════════════════════════════════
// Icon wrapper — uses Material Icons (Lucide-compatible mapping)
// ═══════════════════════════════════════════════════════════════

@Composable
fun BovIcon(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    tint: Color = Color.Unspecified,
    stroke: Float = 2f,
) {
    val icon = rememberIcon(name)
    if (icon != null) {
        Icon(
            imageVector = icon,
            contentDescription = name,
            modifier = modifier.size(size),
            tint = tint,
        )
    }
}

// Map Lucide icon names → Material Icons
@Composable
fun rememberIcon(name: String): ImageVector? {
    return when (name) {
        "home" -> Icons.Filled.Home
        "calendar-days", "calendar" -> Icons.Filled.DateRange
        "bar-chart-3", "bar-chart" -> Icons.Filled.BarChart
        "mic" -> Icons.Filled.Mic
        "mic-off" -> Icons.Filled.MicOff
        "bus" -> Icons.Filled.DirectionsBus
        "receipt" -> Icons.Filled.Receipt
        "wallet" -> Icons.Filled.AccountBalanceWallet
        "trending-up" -> Icons.Filled.TrendingUp
        "trending-down" -> Icons.Filled.TrendingDown
        "file-text" -> Icons.Filled.Description
        "file-spreadsheet" -> Icons.Filled.TableChart
        "download" -> Icons.Filled.Download
        "plus" -> Icons.Filled.Add
        "pencil" -> Icons.Filled.Edit
        "check" -> Icons.Filled.Check
        "x" -> Icons.Filled.Close
        "chevron-left" -> Icons.Filled.ChevronLeft
        "chevron-right" -> Icons.Filled.ChevronRight
        "more-vertical", "more-horizontal" -> Icons.Filled.MoreHoriz
        "message-circle" -> Icons.Filled.Chat
        "sparkles" -> Icons.Filled.AutoAwesome
        "arrow-up-right" -> Icons.Filled.OpenInNew
        "circle" -> Icons.Filled.Circle
        "check-circle-2", "check-circle" -> Icons.Filled.CheckCircle
        "x-circle" -> Icons.Filled.Cancel
        "trash-2" -> Icons.Filled.Delete
        "user" -> Icons.Filled.Person
        "search" -> Icons.Filled.Search
        "arrow-up" -> Icons.Filled.ArrowUpward
        "send" -> Icons.Filled.Send
        "phone-off" -> Icons.Filled.PhoneDisabled
        "volume-2" -> Icons.Filled.VolumeUp
        "volume-x" -> Icons.Filled.VolumeOff
        "keyboard" -> Icons.Filled.Keyboard
        "route" -> Icons.Filled.Route
        "calendar-x" -> Icons.Filled.EventBusy
        "message-circle-plus" -> Icons.Filled.AddComment
        "terminal" -> Icons.Filled.Terminal
        "grid-3x3", "grid" -> Icons.Filled.GridView
        else -> Icons.Filled.HelpOutline
    }
}

// ═══════════════════════════════════════════════════════════════
// BusChip
// ═══════════════════════════════════════════════════════════════

@Composable
fun BusChip(
    alias: String,
    active: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
        border = if (active) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 8.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (active) bovAmber400 else bovAmber100.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                BovIcon(
                    name = "bus",
                    size = 14.dp,
                    tint = if (active) Color.White else bovAmber600,
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = alias,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// StatusPill
// ═══════════════════════════════════════════════════════════════

enum class WorkStatus { WORKED, NOT_WORKED, NO_RECORD }

data class StatusConfig(
    val bg: Color,
    val fg: Color,
    val dot: Color,
    val label: String,
)

fun statusConfig(kind: WorkStatus): StatusConfig = when (kind) {
    WorkStatus.WORKED -> StatusConfig(bovWorkedBg, bovWorkedStrong, bovWorked, "Trabajó")
    WorkStatus.NOT_WORKED -> StatusConfig(bovNotWorkedBg, bovNotWorkedStrong, bovNotWorked, "No trabajó")
    WorkStatus.NO_RECORD -> StatusConfig(bovNoRecordBg, bovFg2, bovNoRecord, "Sin registro")
}

@Composable
fun StatusPill(
    kind: WorkStatus,
    modifier: Modifier = Modifier,
    size: StatusPillSize = StatusPillSize.MD,
) {
    val cfg = statusConfig(kind)
    val padding = if (size == StatusPillSize.SM) 2.dp else 4.dp
    val dotSize = if (size == StatusPillSize.SM) 5.dp else 6.dp
    val fontSize = if (size == StatusPillSize.SM) 11.sp else 12.sp

    Surface(
        shape = RoundedCornerShape(999.dp),
        color = cfg.bg,
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = padding + 4.dp, vertical = padding),
        ) {
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(cfg.dot)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = cfg.label,
                fontSize = fontSize,
                fontWeight = FontWeight.SemiBold,
                color = cfg.fg,
            )
        }
    }
}

enum class StatusPillSize { SM, MD }

// ═══════════════════════════════════════════════════════════════
// Button variants
// ═══════════════════════════════════════════════════════════════

enum class BovButtonVariant { PRIMARY, SECONDARY, GHOST, INK }

@Composable
fun BovButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: BovButtonVariant = BovButtonVariant.PRIMARY,
    icon: String? = null,
    enabled: Boolean = true,
    fullWidth: Boolean = false,
) {
    val shape = RoundedCornerShape(12.dp)
    val colors = when (variant) {
        BovButtonVariant.PRIMARY -> ButtonDefaults.buttonColors(
            containerColor = bovAmber400,
            contentColor = Color.White,
            disabledContainerColor = bovAmber400.copy(alpha = 0.4f),
        )
        BovButtonVariant.SECONDARY -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
        )
        BovButtonVariant.GHOST -> ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onSurface,
        )
        BovButtonVariant.INK -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = Color.White,
        )
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 48.dp),
        shape = shape,
        colors = colors,
        border = if (variant == BovButtonVariant.SECONDARY) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)) else null,
        enabled = enabled,
    ) {
        if (icon != null) {
            BovIcon(name = icon, size = 20.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, fontWeight = FontWeight.SemiBold)
    }
}

// ═══════════════════════════════════════════════════════════════
// TabBar (bottom navigation)
// ═══════════════════════════════════════════════════════════════

data class BovTab(val id: String, val label: String, val iconName: String, val isCta: Boolean = false)

@Composable
fun BovTabBar(
    tabs: List<BovTab>,
    activeTab: String,
    onTabChange: (String) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = bovGlassBg,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                bovLine.copy(alpha = 0.5f)
            ),
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEach { tab ->
                    val isActive = activeTab == tab.id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { if (tab.isCta) onMicClick() else onTabChange(tab.id) }
                            .padding(vertical = 4.dp),
                    ) {
                        if (tab.isCta) {
                            Spacer(Modifier.height(22.dp))
                        } else {
                            BovIcon(
                                name = tab.iconName,
                                size = 20.dp,
                                tint = if (isActive) bovTeal400 else bovFg3,
                            )
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (tab.isCta) Color.Transparent else if (isActive) bovTeal400 else bovFg3,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Mic CTA flotante
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-6).dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                onClick = onMicClick,
                shape = CircleShape,
                color = bovAmber400,
                shadowElevation = 8.dp,
                modifier = Modifier.size(58.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    BovIcon(name = "mic", size = 28.dp, tint = Color.White)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// ScreenHeader
// ═══════════════════════════════════════════════════════════════

@Composable
fun BovScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    action: @Composable (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
) {
    val glassColor = bovGlassBg

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = glassColor,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp)) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        BovIcon(name = "chevron-left", size = 24.dp, tint = MaterialTheme.colorScheme.onBackground)
                    }
                }
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        if (eyebrow != null) {
                            Text(
                                text = eyebrow.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                letterSpacing = 0.06.sp,
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    if (action != null) action()
                }
            }
        }

        // ─── Gradient scrim at bottom — frosted edge where glass meets content ───
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .align(Alignment.BottomCenter)
                .background(
                    brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(glassColor, Color.Transparent)
                    )
                )
        )
    }
}
// ═══════════════════════════════════════════════════════════════
// Card
// ═══════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BovCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    val cardInteractionSource = remember { MutableInteractionSource() }
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = onClick ?: { },
        interactionSource = cardInteractionSource,
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

// ═══════════════════════════════════════════════════════════════
// Amount (monospace, tabular numbers)
// ═══════════════════════════════════════════════════════════════

enum class AmountSize { SM, MD, LG, XL, HERO }

@Composable
fun BovAmount(
    value: Number,
    modifier: Modifier = Modifier,
    size: AmountSize = AmountSize.MD,
    color: Color = bovFg1,
    prefix: String = "S/",
) {
    val fontSize = when (size) {
        AmountSize.SM -> 14.sp
        AmountSize.MD -> 16.sp
        AmountSize.LG -> 22.sp
        AmountSize.XL -> 38.sp
        AmountSize.HERO -> 56.sp
    }
    val lineHeight = when (size) {
        AmountSize.XL, AmountSize.HERO -> 1.05
        else -> 1.2
    }
    val formatted = when (value) {
        is Int -> "%,d".format(value)
        is Double -> "%,.0f".format(value)
        is Float -> "%,.0f".format(value)
        is Long -> "%,d".format(value)
        else -> value.toString()
    }

    // Adjust font size for large numbers in MD size to prevent clipping
    val finalFontSize = if (size == AmountSize.MD && formatted.length > 5) 14.sp else fontSize

    Row(
        verticalAlignment = Alignment.Bottom,
        modifier = modifier,
    ) {
        if (prefix.isNotEmpty()) {
            Text(
                text = "$prefix ",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = finalFontSize * 0.75f,
                color = bovFg3,
            )
        }
        Text(
            text = formatted,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = finalFontSize,
            lineHeight = finalFontSize * lineHeight,
            letterSpacing = (-0.02).sp,
            color = color,
            softWrap = false,
        )
    }
}

// ═══════════════════════════════════════════════════════════════
// Glass Surface
// ═══════════════════════════════════════════════════════════════

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val glassSurfaceColor = bovGlassBg
    val borderColor = Color.White.copy(alpha = 0.6f)

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = glassSurfaceColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        tonalElevation = 3.dp,
        shadowElevation = 0.dp,
    ) {
        content()
    }
}

// ═══════════════════════════════════════════════════════════════
// Empty State
// ═══════════════════════════════════════════════════════════════

@Composable
fun BovEmptyState(
    icon: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            BovIcon(name = icon, size = 32.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        )
        if (action != null) {
            Spacer(Modifier.height(12.dp))
            action()
        }
    }
}
