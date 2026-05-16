package com.bova.Bovapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.BovAmount
import com.bova.Bovapp.ui.components.BovCard
import com.bova.Bovapp.ui.components.BovIcon
import com.bova.Bovapp.ui.components.BovScreenHeader
import com.bova.Bovapp.ui.components.AmountSize
import com.bova.Bovapp.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

private fun formatCurrency(value: Number): String {
    return "S/ ${NumberFormat.getNumberInstance(Locale.GERMANY).format(value)}"
}

// ─── Data placeholders ───────────────────────────────────────────────

private data class BusFullData(
    val alias: String,
    val income: Int,
    val expenses: Map<String, Int>, // Category -> Amount
    val days: Int
) {
    val totalExpenses = expenses.values.sum()
    val profit = income - totalExpenses
    val profitPerDay = if (days > 0) profit / days else 0
}

private data class ActivityData(val alias: String, val daysWorked: Int, val profitPerDay: Int)

// Monthly data
private val allBusDataMonthly = listOf(
    BusFullData("a1b", 4620, mapOf("Sueldos" to 1500, "Combustible" to 1350, "Mantenimiento" to 630, "Otros" to 225), 22),
    BusFullData("c2d", 5040, mapOf("Sueldos" to 1875, "Combustible" to 1500, "Mantenimiento" to 675, "Otros" to 240), 24),
    BusFullData("m3p", 4050, mapOf("Sueldos" to 1500, "Combustible" to 750, "Mantenimiento" to 300, "Otros" to 285), 20),
)

// Simulated yearly data (monthly * 12)
private val allBusDataYearly = allBusDataMonthly.map { bus ->
    bus.copy(
        income = bus.income * 12,
        expenses = bus.expenses.mapValues { it.value * 12 },
        days = (bus.days * 12.5).toInt() // A bit of variation
    )
}

// ─── DashboardScreen ─────────────────────────────────────────────────

@Composable
fun DashboardScreen(
    onMic: () -> Unit,
    onTab: (String) -> Unit,
    activeTab: String,
    paddingValues: PaddingValues = PaddingValues(0.dp),
) {
    var selectedPeriod by remember { mutableStateOf("Este Mes") }
    val selectedBuses = remember { mutableStateListOf("a1b", "c2d", "m3p") }

    // ====== DYNAMIC DATA based on selection ======
    val activeBusData = if (selectedPeriod == "Este Año") allBusDataYearly else allBusDataMonthly
    val filteredBusData = activeBusData.filter { it.alias in selectedBuses }

    val totalIncome = filteredBusData.sumOf { it.income }
    val totalExpenses = filteredBusData.sumOf { it.totalExpenses }
    val netProfit = totalIncome - totalExpenses
    val maxProfit = if (filteredBusData.isNotEmpty()) filteredBusData.maxOf { it.profit } else 1

    val expenseBreakdown = filteredBusData
        .flatMap { it.expenses.entries }
        .groupBy { it.key }
        .mapValues { entry -> entry.value.sumOf { it.value } }

    val activityData = filteredBusData.map {
        ActivityData(it.alias, it.days, it.profitPerDay)
    }

    // Find best and worst performers
    val bestPerformer = if (activityData.isNotEmpty()) activityData.maxByOrNull { it.daysWorked }?.alias else null
    val worstPerformer = if (activityData.isNotEmpty()) activityData.minByOrNull { it.daysWorked }?.alias else null


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ) {
        BovScreenHeader(eyebrow = "Octubre 2025", title = "Dashboard")

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // 1. Period Selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                listOf("Este Mes", "Este Año", "Personalizado").forEach { period ->
                    val isSelected = selectedPeriod == period
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                            .clickable { selectedPeriod = period }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = period,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Bus Selector
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
                allBusDataMonthly.map { it.alias }.forEach { busAlias ->
                    val isSelected = busAlias in selectedBuses
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                            .clickable {
                                if (isSelected) selectedBuses.remove(busAlias) else selectedBuses.add(busAlias)
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = busAlias,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // 2. KPIs
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Ganancia Neta", netProfit, Modifier.weight(1f))
                KpiCard("Ingresos", totalIncome, Modifier.weight(1f))
                KpiCard("Gastos", totalExpenses, Modifier.weight(1f), isExpense = true)
            }

            // 3. Bus Performance Breakdown
            DashboardSection(title = "Rendimiento por Bus") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    filteredBusData.sortedByDescending { it.profit }.forEach { bus ->
                        BusPerformanceRow(bus = bus, maxProfit = maxProfit)
                    }
                }
            }

            // 4. Expense Breakdown
            DashboardSection(title = "Resumen de Gastos") {
                expenseBreakdown.entries.sortedByDescending { it.value }.forEach { (category, amount) ->
                    Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(text = category, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        BovAmount(value = amount, size = AmountSize.SM)
                    }
                }
            }

            // 5. AI Financial Assistant
            DashboardSection(title = "Asistente Financiero (IA)") {
                FinancialAiInsight(filteredBusData, selectedPeriod, netProfit)
            }


            // 6. Activity Table
            DashboardSection(title = "Actividad de la Flota") {
                Row(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Bus", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Días Trab.", modifier = Modifier.width(80.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Ganancia/Día", modifier = Modifier.width(100.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                activityData.sortedByDescending { it.profitPerDay }.forEach { data ->
                    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(data.alias, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
                            if (data.alias == bestPerformer) BovIcon(name = "crown", size = 16.dp, tint = bovAmber500)
                            if (data.alias == worstPerformer && selectedBuses.size > 1) BovIcon(name = "alert-triangle", size = 14.dp, tint = bovNotWorked)
                        }
                        Text(data.daysWorked.toString(), modifier = Modifier.width(80.dp), fontFamily = FontFamily.Monospace)
                        BovAmount(value = data.profitPerDay, size = AmountSize.SM, modifier = Modifier.width(100.dp))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BusPerformanceRow(bus: BusFullData, maxProfit: Int) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(bus.alias, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            BovAmount(value = bus.profit, size = AmountSize.MD)
        }
        // Progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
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

@Composable
private fun FinancialAiInsight(
    filteredBusData: List<BusFullData>,
    selectedPeriod: String,
    netProfit: Int
) {
    val boldStyle = SpanStyle(fontWeight = FontWeight.Bold)

    val explanationText = buildAnnotatedString {
        when {
            filteredBusData.isEmpty() -> append("Selecciona buses para ver el análisis.")
            filteredBusData.size == 1 -> {
                val bus = filteredBusData.first()
                append("La ganancia de ")
                withStyle(boldStyle) { append(bus.alias) }
                append(" se debe a sus ${bus.days} días trabajados y un gasto de ${formatCurrency(bus.totalExpenses)}.")
            }
            else -> {
                val best = filteredBusData.maxByOrNull { it.profit }
                append("La flota generó ${formatCurrency(netProfit)}. El bus más rentable fue ")
                withStyle(boldStyle) { append(best?.alias ?: "N/A") }
                append(" con ${formatCurrency(best?.profit ?: 0)} de ganancia.")
            }
        }
    }

    val budgetText = buildAnnotatedString {
        val period = if (selectedPeriod == "Este Año") "próximo año" else "próximo mes"
        append("Presupuesto de ganancia para el $period: ")
        withStyle(boldStyle) { append(formatCurrency(netProfit * 1.1)) }
        append(".")
    }

    val reserveText = buildAnnotatedString {
        append("Recomendación de caja chica: ")
        withStyle(boldStyle) { append(formatCurrency(netProfit * 0.08)) }
        append(" para imprevistos.")
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BovIcon(name = "sparkles", size = 18.dp, tint = bovAmber500)
            Text(explanationText, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BovIcon(name = "trending-up", size = 18.dp, tint = bovTeal400)
            Text(budgetText, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BovIcon(name = "wallet", size = 18.dp, tint = bovGreen400)
            Text(reserveText, style = MaterialTheme.typography.bodyMedium, lineHeight = 22.sp)
        }
    }
}


@Composable
private fun DashboardSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(bottom = 22.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
        BovCard {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun KpiCard(title: String, value: Int, modifier: Modifier = Modifier, isExpense: Boolean = false) {
    BovCard(modifier = modifier) {
        Column {
            Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            BovAmount(
                value = value,
                size = AmountSize.LG,
                color = if (isExpense) bovNotWorkedStrong else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
