package com.bova.Bovapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*

@Composable
fun HomeScreen(
    onNavigateToVoice: () -> Unit,
    onNavigateToTab: (String) -> Unit,
    onOpenBus: () -> Unit,
    activeTab: String,
    paddingValues: PaddingValues = PaddingValues(0.dp),
) {
    val today = "Hoy · jueves 9 oct"

    val buses = remember {
        listOf(
            BusData("a1b", WorkStatus.WORKED, 210, "Ruta normal"),
            BusData("c2d", WorkStatus.WORKED, 210, "Ruta + Norte S/ 90"),
            BusData("m3p", WorkStatus.NOT_WORKED, 0, "Sin reportar motivo"),
        )
    }

    val recent = remember {
        listOf(
            RecentActivity("expense", "Llantas delanteras", "a1b", 300, "Llantas", "hace 12 min"),
            RecentActivity("day", "m3p marcado como no trabajó", null, null, null, "hace 14 min"),
            RecentActivity("expense", "Pago operador", "c2d", 900, "Sueldo", "ayer 18:40"),
            RecentActivity("ruta", "Ruta extra a Zona Norte", "c2d", 90, null, "ayer 17:15"),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BovScreenHeader(
                eyebrow = today,
                title = "Hola, Marco",
                action = {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            .clickable { },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "MA",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // ─── Quick prompt ───
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isSystemInDarkTheme()) bovGlassInk else bovSurface2)
                        .border(
                            1.dp,
                            if (isSystemInDarkTheme()) Color.White.copy(alpha = 0.1f) else bovLine,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onNavigateToVoice() },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(bovAmber400),
                            contentAlignment = Alignment.Center,
                        ) {
                            BovIcon(name = "mic", size = 20.dp, tint = Color.White)
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = "Di un gasto o pregunta…",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            color = bovFg2,
                        )
                        Spacer(Modifier.width(8.dp))
                        BovIcon(name = "sparkles", size = 18.dp, tint = bovAmber500)
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ─── Today's status ───
                Text(
                    text = "Hoy",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = bovFg3,
                    letterSpacing = 0.06.sp,
                )
                Spacer(Modifier.height(10.dp))

                buses.forEach { bus ->
                    BovCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        onClick = onOpenBus,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (bus.status == WorkStatus.WORKED) bovWorkedBg
                                            else bovNotWorkedBg
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(
                                        name = "bus", size = 22.dp,
                                        tint = if (bus.status == WorkStatus.WORKED) bovWorkedStrong
                                        else bovNotWorkedStrong,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = bus.alias,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        StatusPill(kind = bus.status, size = StatusPillSize.SM)
                                    }
                                    Text(
                                        text = bus.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = bovFg3,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            if (bus.tarifa > 0) {
                                Spacer(Modifier.width(8.dp))
                                BovAmount(value = bus.tarifa, size = AmountSize.MD)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ─── Recent activity ───
                Text(
                    text = "Actividad reciente",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = bovFg3,
                    letterSpacing = 0.06.sp,
                )
                Spacer(Modifier.height(10.dp))

                BovCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        recent.forEachIndexed { i, r ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    val iconBg = when (r.kind) {
                                        "expense" -> bovAmber50
                                        "day" -> bovNoRecordBg
                                        else -> bovWorkedBg
                                    }
                                    val iconColor = when (r.kind) {
                                        "expense" -> bovAmber600
                                        "day" -> bovFg2
                                        else -> bovWorkedStrong
                                    }
                                    val iconName = when (r.kind) {
                                        "expense" -> "receipt"
                                        "day" -> "calendar-x"
                                        else -> "route"
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(iconBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        BovIcon(name = iconName, size = 16.dp, tint = iconColor)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = r.desc,
                                            fontWeight = FontWeight.SemiBold,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                        Row {
                                            if (r.bus != null) {
                                                Text(
                                                    text = r.bus,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = bovFg3,
                                                )
                                                Text(" · ", style = MaterialTheme.typography.bodySmall, color = bovFg3)
                                            }
                                            if (r.cat != null) {
                                                Text(
                                                    text = "${r.cat} · ",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = bovFg3,
                                                )
                                            }
                                            Text(text = r.time, style = MaterialTheme.typography.bodySmall, color = bovFg3)
                                        }
                                    }
                                }
                                if (r.amount != null) {
                                    Spacer(Modifier.width(8.dp))
                                    BovAmount(value = r.amount, size = AmountSize.MD)
                                }
                            }
                            if (i < recent.lastIndex) {
                                HorizontalDivider(color = bovLine, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp)) // Extra space at bottom of list
        }
    }
}

private data class BusData(
    val alias: String,
    val status: WorkStatus,
    val tarifa: Int,
    val note: String,
)

private data class RecentActivity(
    val kind: String,
    val desc: String,
    val bus: String?,
    val amount: Int?,
    val cat: String?,
    val time: String,
)
