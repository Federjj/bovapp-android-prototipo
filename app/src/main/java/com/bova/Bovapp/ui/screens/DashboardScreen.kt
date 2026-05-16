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
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bova.Bovapp.ui.components.BovAmount
import com.bova.Bovapp.ui.components.BovCard
import com.bova.Bovapp.ui.components.BovIcon
import com.bova.Bovapp.ui.components.BovScreenHeader
import com.bova.Bovapp.ui.components.AmountSize
import com.bova.Bovapp.ui.theme.*

// ─── Data placeholders ───────────────────────────────────────────────

private data class KpiData(val netProfit: Int, val totalIncome: Int, val totalExpenses: Int)
private data class BusFullData(val alias: String, val income: Int, val expense: Int, val profit: Int, val days: Int)
private data class ExpenseByCategory(val category: String, val amount: Int, val percentage: Float)
private data class ActivityData(val alias: String, val daysWorked: Int, val profitPerDay: Int)

private val allBusData = listOf(
    BusFullData("a1b", 4620, 1005, 3615, 22),
    BusFullData("c2d", 5040, 1365, 3675, 24),
    BusFullData("m3p", 4050, 825, 3225, 20),
)
private val expenseData = listOf(
    ExpenseByCategory("Sueldos", 4875, 0.45f),
    ExpenseByCategory("Combustible", 3600, 0.33f),
    ExpenseByCategory("Mantenimiento", 1605, 0.15f),
    ExpenseByCategory("Otros", 750, 0.07f)
)
private val activityData = listOf(
    ActivityData("c2d", 24, 153),
    ActivityData("a1b", 22, 164),
    ActivityData("m3p", 20, 161)
)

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

    // Filtered data based on selection
    val filteredBusData = allBusData.filter { it.alias in selectedBuses }

    val filteredKpis = KpiData(
        netProfit = filteredBusData.sumOf { it.profit },
        totalIncome = filteredBusData.sumOf { it.income },
        totalExpenses = filteredBusData.sumOf { it.expense }
    )
    val filteredActivityData = activityData.filter { it.alias in selectedBuses }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
    ) {
        BovScreenHeader(
            eyebrow = "Octubre 2025",
            title = "Dashboard",
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // 1. Period Selector
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                allBusData.map { it.alias }.forEach { busAlias ->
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiCard("Ganancia Neta", filteredKpis.netProfit, Modifier.weight(1f))
                KpiCard("Ingresos", filteredKpis.totalIncome, Modifier.weight(1f))
                KpiCard("Gastos", filteredKpis.totalExpenses, Modifier.weight(1f), isExpense = true)
            }

            // 3. Bus Performance Chart
            DashboardSection(title = "Rendimiento por Bus") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Placeholder para Gráfico de Barras", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            // 4. Expense Breakdown
            DashboardSection(title = "Resumen de Gastos") {
                expenseData.forEach { expense ->
                    Row(modifier = Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = expense.category,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        BovAmount(value = expense.amount, size = AmountSize.SM)
                    }
                }
            }

            // 5. AI Insights
            DashboardSection(title = "Análisis y Proyecciones (IA)") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "La ganancia de c2d fue un 15% mayor este mes debido a 3 rutas extra y un gasto reducido en combustible.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Proyección para el próximo mes: S/ 11,625 de ganancia neta.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }


            // 6. Activity Table
            DashboardSection(title = "Actividad de la Flota") {
                // Header
                Row(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Bus", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Días Trab.", modifier = Modifier.width(80.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Ganancia/Día", modifier = Modifier.width(100.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                // Rows
                filteredActivityData.forEach { data ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(data.alias, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Monospace)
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
private fun DashboardSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(bottom = 22.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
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
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            BovAmount(
                value = value,
                size = AmountSize.LG,
                color = if (isExpense) bovNotWorkedStrong else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
