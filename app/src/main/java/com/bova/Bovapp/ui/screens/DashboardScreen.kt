package com.bova.Bovapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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

@Composable
fun DashboardScreen(
    onMic: () -> Unit,
    onTab: (String) -> Unit,
    activeTab: String,
    paddingValues: PaddingValues = PaddingValues(0.dp),
) {
    val totalProfit = BUSES.sumOf { it.profit }
    val totalIncome = BUSES.sumOf { it.income }
    val totalExpense = BUSES.sumOf { it.expense }
    val maxProfit = BUSES.maxOf { it.profit }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            BovScreenHeader(
                eyebrow = "Octubre 2025",
                title = "Resumen",
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // ─── Hero: total profit ───
                Column(modifier = Modifier.padding(bottom = 22.dp)) {
                    Text(
                        text = "Ganancia neta del mes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = bovFg3,
                        letterSpacing = 0.06.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    BovAmount(value = totalProfit, size = AmountSize.HERO)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(bovWorkedBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            BovIcon(name = "trending-up", size = 14.dp, tint = bovWorkedStrong)
                            Text(
                                text = "+12% vs septiembre",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = bovWorkedStrong,
                            )
                        }
                    }
                }

                // ─── Income / Expense compact ───
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BovCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(
                                text = "Ingresos",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = bovFg3,
                                letterSpacing = 0.04.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            BovAmount(value = totalIncome, size = AmountSize.MD)
                        }
                    }
                    BovCard(modifier = Modifier.weight(1f)) {
                        Column {
                            Text(
                                text = "Gastos",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = bovFg3,
                                letterSpacing = 0.04.sp,
                            )
                            Spacer(Modifier.height(6.dp))
                            BovAmount(value = totalExpense, size = AmountSize.MD, color = bovNotWorkedStrong)
                        }
                    }
                }

                // ─── Per-bus comparison bars ───
                Text(
                    text = "Por bus",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = bovFg3,
                    letterSpacing = 0.06.sp,
                )
                Spacer(Modifier.height(10.dp))

                BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 22.dp)) {
                    Column(
                        modifier = Modifier.padding(18.dp, 18.dp, 16.dp, 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        BUSES.forEach { bus ->
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = bus.alias,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                        )
                                        Text(
                                            text = "· ${bus.days} días",
                                            fontSize = 12.sp,
                                            color = bovFg3,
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
                                        .background(bovSurface2),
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

                // ─── AI insight ───
                Text(
                    text = "Pregúntale a la IA",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = bovFg3,
                    letterSpacing = 0.06.sp,
                )
                Spacer(Modifier.height(10.dp))

                BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            BovIcon(name = "sparkles", size = 16.dp, tint = bovAmber500)
                            Text(
                                text = "Insight",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = bovAmber500,
                                letterSpacing = 0.04.sp,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = buildAnnotatedString {
                                append("En combustible vas gastando ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("S/ 450") }
                                append(" este mes, un ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("22% menos") }
                                append(" que el promedio. A este ritmo, terminás octubre con ")
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("S/ 10,650") }
                                append(" de ganancia.")
                            },
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = bovInk,
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            listOf("¿Cuánto gané hasta hoy?", "Proyectar 2 meses", "Presupuesto caja chica").forEach { label ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(bovSurface2)
                                        .clickable { }
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = bovFg1,
                                    )
                                }
                            }
                        }
                    }
                }

                // ─── Documents ───
                Text(
                    text = "Documentos",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = bovFg3,
                    letterSpacing = 0.06.sp,
                )
                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(bovSurface)
                        .border(1.dp, bovLine, RoundedCornerShape(16.dp)),
                ) {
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
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .then(
                                        if (i < 2) Modifier
                                            .drawBehind {
                                                drawLine(
                                                    color = bovLine,
                                                    start = Offset(0f, size.height),
                                                    end = Offset(size.width, size.height),
                                                    strokeWidth = Dp.Hairline.toPx(),
                                                )
                                            }
                                        else Modifier
                                    ),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSpreadsheet) bovWorkedBg else bovTeal50),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(
                                        name = icon, size = 18.dp,
                                        tint = if (isSpreadsheet) bovWorkedStrong else bovTeal600,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = bovInk,
                                    )
                                    Text(
                                        text = time,
                                        fontSize = 12.sp,
                                        color = bovFg3,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .clickable { },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(name = "download", size = 20.dp, tint = bovFg3)
                                }
                            }
                            if (i < 2) {
                                HorizontalDivider(color = bovLine, thickness = 1.dp)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

// Dp.Hairline for thin borders
private val Dp.Companion.Hairline get() = 0.5.dp

