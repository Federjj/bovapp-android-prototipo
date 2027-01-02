package com.bova.Bovapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*

private data class BusSummary(
    val alias: String,
    val income: Int,
    val expense: Int,
    val profit: Int,
    val days: Int,
)

private val BUSES = listOf(
    BusSummary("a1b", 4620, 1005, 3615, 22),
    BusSummary("c2d", 5040, 1365, 3675, 24),
    BusSummary("m3p", 4050, 825, 3225, 20),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SummaryScreen(
    paddingValues: PaddingValues = PaddingValues(0.dp)
) {
    val totalProfit = BUSES.sumOf { it.profit }
    val totalIncome = BUSES.sumOf { it.income }
    val totalExpense = BUSES.sumOf { it.expense }
    val maxProfit = BUSES.maxOf { it.profit }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ) {
        // ─── Scrollable content — pasa detrás del header ───
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Spacer(Modifier.height(96.dp)) // espacio para header overlay

            // Hero: total profit
            Column(modifier = Modifier.padding(bottom = 22.dp)) {
                Text(
                    text = "Ganancia neta del mes",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                BovAmount(value = totalProfit, size = AmountSize.HERO)
            }

            // Income / Expense compact
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 22.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BovCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Text(
                            text = "Ingresos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        BovAmount(value = totalIncome, size = AmountSize.MD)
                    }
                }
                BovCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Text(
                            text = "Gastos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        BovAmount(value = totalExpense, size = AmountSize.MD, color = bovNotWorkedStrong)
                    }
                }
            }

            // Per-bus comparison bars
            Text(
                text = "Por bus",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )

            BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp, 18.dp, 16.dp, 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    BUSES.forEach { bus ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = bus.alias,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    )
                                    Text(
                                        text = "· ${bus.days} días",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                BovAmount(value = bus.profit, size = AmountSize.MD)
                            }
                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                val fraction = if (maxProfit > 0) bus.profit.toFloat() / maxProfit else 0f
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(fraction)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(bovAmber400),
                                )
                            }
                        }
                    }
                }
            }

            // AI insight
            Text(
                text = "Pregúntale a la IA",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        BovIcon(name = "sparkles", size = 16.dp, tint = bovAmber500)
                        Text(
                            text = "Insight",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = bovAmber500
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = buildAnnotatedString {
                            append("En combustible vas gastando ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("S/ 450") }
                            append(" este mes, un ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("22% menos") }
                            append(" que el promedio. A este ritmo, terminas octubre con ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("S/ 10,650") }
                            append(" de ganancia.")
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 23.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("¿Cuánto gané hasta hoy?", "Proyectar 2 meses", "Presupuesto caja chica").forEach { label ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            // Documents
            Text(
                text = "Documentos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                Column {
                    listOf(
                        Triple("Presupuesto noviembre", "hace 2 días", "file-text"),
                        Triple("Proyección caja chica · 3 meses", "hace 1 semana", "file-text"),
                        Triple("Calendario octubre · 3 buses", "hoy", "file-spreadsheet"),
                    ).forEachIndexed { i, (title, time, icon) ->
                        val isSpreadsheet = icon == "file-spreadsheet"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSpreadsheet) bovWorkedBg.copy(alpha=0.5f) else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center,
                            ) {
                                BovIcon(
                                    name = icon, size = 18.dp,
                                    tint = if (isSpreadsheet) bovWorkedStrong else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = time,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { },
                                contentAlignment = Alignment.Center,
                            ) {
                                BovIcon(name = "download", size = 20.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (i < 2) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), thickness = 1.dp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(100.dp)) // espacio para bottom bar glass overlay
        }

        // ─── Header OVERLAY — contenido scrolleable pasa detrás ───
        BovScreenHeader(
            eyebrow = "Octubre 2025",
            title = "Resumen",
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
