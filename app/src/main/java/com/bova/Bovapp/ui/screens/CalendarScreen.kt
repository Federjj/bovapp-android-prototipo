package com.bova.Bovapp.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bova.Bovapp.ui.components.*
import com.bova.Bovapp.ui.theme.*
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Calendar
import java.util.Locale

private const val TARIFA_DEFAULT = 210
private val DAY_LABELS = listOf("L", "M", "M", "J", "V", "S", "D")

private data class BusCalendarData(
    val statuses: List<Int>,
    val notes: Map<Int, List<NoteEntry>>,
)

private data class NoteEntry(val desc: String, val monto: Int)

private fun makeDayData(): Map<String, BusCalendarData> {
    return mapOf(
        "a1b" to BusCalendarData(
            statuses = listOf(0,1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,0,1,0,0,0,0,0,1,0,0,0,2,2,2,2),
            notes = mapOf(
                2 to listOf(NoteEntry("Día libre del operador", 0)),
                5 to listOf(NoteEntry("Combustible", 135)),
                9 to listOf(NoteEntry("Llantas delanteras", 300), NoteEntry("Revisión técnica OK", 0)),
            ),
        ),
        "c2d" to BusCalendarData(
            statuses = listOf(0,0,0,0,1,0,0,0,0,0,1,0,0,0,0,0,0,0,1,0,0,0,0,0,0,0,0,2,2,2,2),
            notes = mapOf(
                5 to listOf(NoteEntry("Ruta extra a Zona Norte", 90)),
                8 to listOf(NoteEntry("Pago operador", 900)),
            ),
        ),
        "m3p" to BusCalendarData(
            statuses = listOf(0,0,1,0,0,0,1,0,0,1,0,0,0,0,1,0,0,0,1,0,1,0,0,0,1,0,0,2,2,2,2),
            notes = mapOf(
                3 to listOf(NoteEntry("Falla mecánica", 0)),
                7 to listOf(NoteEntry("Combustible", 150)),
            ),
        ),
    )
}

// ─── CalendarScreen ────────────────────────────────────────────────

@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    onMic: () -> Unit,
    onTab: (String) -> Unit,
    activeTab: String,
    initialBus: String = "a1b",
    paddingValues: PaddingValues = PaddingValues(0.dp),
) {
    var currentMonth by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedBus by remember { mutableStateOf(initialBus) }
    var selectedDay by remember { mutableStateOf<Int?>(null) }
    var showTarifaModal by remember { mutableStateOf(false) }
    var showExportMenu by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }

    val allData = remember { mutableStateOf(makeDayData()) }
    val data = allData.value[selectedBus] ?: BusCalendarData(emptyList(), emptyMap())
    val days = data.statuses
    val busNotes = data.notes
    var tarifa by remember { mutableIntStateOf(TARIFA_DEFAULT) }

    // Handle back press to close modals first
    BackHandler(enabled = selectedDay != null || showTarifaModal) {
        if (selectedDay != null) {
            selectedDay = null
        } else if (showTarifaModal) {
            showTarifaModal = false
        }
    }

    // Summary
    val worked = days.count { it == 0 }
    val notWorked = days.count { it == 1 }
    val totalExpense = busNotes.values.flatten().sumOf { it.monto }
    val income = worked * tarifa
    val profit = income - totalExpense

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(16.dp))
            // Custom header with month navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, -1) } }) {
                        BovIcon(name = "chevron-left", size = 24.dp, tint = MaterialTheme.colorScheme.onSurface)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { showYearPicker = true }
                    ) {
                        Text(
                            text = currentMonth.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("es", "ES"))?.uppercase() ?: "",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            letterSpacing = 0.06.sp,
                        )
                        Text(
                            text = currentMonth.get(Calendar.YEAR).toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(onClick = { currentMonth = (currentMonth.clone() as Calendar).apply { add(Calendar.MONTH, 1) } }) {
                        BovIcon(name = "chevron-right", size = 24.dp, tint = MaterialTheme.colorScheme.onSurface)
                    }
                }
                // Export button
                Box {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .border(1.dp, bovLine, RoundedCornerShape(999.dp))
                            .background(bovSurface)
                            .clickable { showExportMenu = true }
                            .padding(8.dp),
                    ) {
                        BovIcon(name = "download", size = 20.dp, tint = bovFg2)
                    }
                    DropdownMenu(
                        expanded = showExportMenu,
                        onDismissRequest = { showExportMenu = false },
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Excel (.xlsx)",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            onClick = {
                                showExportMenu = false
                                // TODO: exportar a Excel
                            },
                            leadingIcon = {
                                BovIcon(name = "file-spreadsheet", size = 20.dp, tint = bovWorkedStrong)
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "PDF (.pdf)",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            onClick = {
                                showExportMenu = false
                                // TODO: exportar a PDF
                            },
                            leadingIcon = {
                                BovIcon(name = "file-text", size = 20.dp, tint = bovNotWorked)
                            },
                        )
                    }
                }

                // Tarifa button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, bovLine, RoundedCornerShape(999.dp))
                        .background(bovSurface)
                        .clickable { showTarifaModal = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        BovIcon(name = "receipt", size = 16.dp, tint = bovTeal400)
                        Text(
                            text = "S/ $tarifa",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = bovFg2,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                // Bus selector
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 16.dp),
                ) {
                    listOf("a1b", "c2d", "m3p").forEach { alias ->
                        BusChip(
                            alias = alias,
                            active = alias == selectedBus,
                            onClick = {
                                selectedBus = alias
                                selectedDay = null
                            },
                        )
                    }
                }

                // Summary row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryCard("Ganancia", profit, bovInk, Modifier.weight(1f).fillMaxHeight())
                    SummaryCard("Ingresos", income, bovWorkedStrong, Modifier.weight(1f).fillMaxHeight())
                    SummaryCard("Gastos", totalExpense, bovNotWorkedStrong, Modifier.weight(1f).fillMaxHeight())
                }

                // Calendar grid
                BovCard(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                    Column(modifier = Modifier.padding(horizontal = 2.dp, vertical = 14.dp)) {
                        // Day headers
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DAY_LABELS.forEach { label ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = bovFg3,
                                        modifier = Modifier.padding(vertical = 4.dp),
                                    )
                                }
                            }
                        }

                        // Day cells
                        val dayGrid = remember(currentMonth) {
                            val cal = currentMonth.clone() as Calendar
                            cal.set(Calendar.DAY_OF_MONTH, 1)
                            val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) // SUNDAY=1, SATURDAY=7
                            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

                            // Adjust for week starting on Monday
                            val padding = (firstDayOfWeek - Calendar.MONDAY + 7) % 7

                            val list = mutableListOf<Int?>()
                            repeat(padding) { list.add(null) }
                            for (i in 1..daysInMonth) list.add(i)
                            list.chunked(7)
                        }

                        dayGrid.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                week.forEach { dayNum ->
                                    if (dayNum == null) {
                                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    } else {
                                        val st = if (dayNum > days.size) 2 else days[dayNum - 1]
                                        val isToday = dayNum == 9
                                        val isSel = selectedDay == dayNum
                                        val hasNotes = (busNotes[dayNum]?.size ?: 0) > 0

                                        val (cellBg, cellFg, cellDot) = when (st) {
                                            0 -> Triple(bovWorkedBg, bovWorkedStrong, bovWorked)
                                            1 -> Triple(bovNotWorkedBg, bovNotWorkedStrong, bovNotWorked)
                                            2 -> Triple(bovSurface, bovFg3, bovNoRecord)
                                            else -> Triple(Color.Transparent, bovFg4, null)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .then(
                                                    if (st < 3) Modifier.clip(RoundedCornerShape(10.dp)).clickable { selectedDay = dayNum }
                                                    else Modifier
                                                )
                                                .background(
                                                    if (isSel) MaterialTheme.colorScheme.primary else cellBg,
                                                    RoundedCornerShape(10.dp),
                                                )
                                                .then(
                                                    if (st == 2 && !isSel) Modifier.border(1.dp, bovLine, RoundedCornerShape(10.dp))
                                                    else Modifier
                                                )
                                                .then(
                                                    if (isToday && !isSel) Modifier.border(2.dp, bovTeal400, RoundedCornerShape(10.dp))
                                                    else Modifier
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(6.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center,
                                                ) {
                                                    Text(
                                                        text = "$dayNum",
                                                        fontFamily = FontFamily.Monospace,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 15.sp,
                                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else cellFg,
                                                    )
                                                    if (cellDot != null) {
                                                        Spacer(Modifier.height(4.dp))
                                                        Box(
                                                            modifier = Modifier
                                                                .size(5.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSel) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else cellDot),
                                                        )
                                                    }
                                                }
                                                if (hasNotes) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(if (isSel) MaterialTheme.colorScheme.onPrimary else bovTeal400),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                // Fill empty spaces at the end of the last week
                                if (week.size < 7) {
                                    repeat(7 - week.size) {
                                        Box(modifier = Modifier.weight(1f).aspectRatio(1f))
                                    }
                                }
                            }
                        }

                        // Legend
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .drawBehind {
                                    drawLine(
                                        color = bovLine,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = Dp.Hairline.toPx(),
                                    )
                                }
                                .padding(top = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            LegendDot(bovWorked, "Trabajó")
                            LegendDot(bovNotWorked, "No trabajó")
                            LegendDot(bovNoRecord, "Sin registro")
                        }
                    }
                }


            }
        }

        // Year Picker Dialog (outside padded box — full screen)
        if (showYearPicker) {
            YearPickerDialog(
                currentYear = currentMonth.get(Calendar.YEAR),
                onYearSelected = { year ->
                    currentMonth = (currentMonth.clone() as Calendar).apply { set(Calendar.YEAR, year) }
                    showYearPicker = false
                },
                onDismiss = { showYearPicker = false }
            )
        }

        // Day detail bottom sheet (outside padded box — full screen)
        if (selectedDay != null) {
            DayDetailSheet(
                day = selectedDay!!,
                bus = selectedBus,
                status = days[selectedDay!! - 1],
                notes = busNotes[selectedDay] ?: emptyList(),
                tarifa = tarifa,
                onSetStatus = { newSt ->
                    val updated = allData.value.toMutableMap()
                    val cur = updated[selectedBus] ?: return@DayDetailSheet
                    val newStatuses = cur.statuses.toMutableList()
                    newStatuses[selectedDay!! - 1] = newSt
                    updated[selectedBus] = cur.copy(statuses = newStatuses)
                    allData.value = updated
                },
                onSetNotes = { newNotes ->
                    val updated = allData.value.toMutableMap()
                    val cur = updated[selectedBus] ?: return@DayDetailSheet
                    val newNotesMap = cur.notes.toMutableMap()
                    newNotesMap[selectedDay!!] = newNotes
                    updated[selectedBus] = cur.copy(notes = newNotesMap)
                    allData.value = updated
                },
                onClose = { selectedDay = null },
            )
        }

        // Tarifa modal bottom sheet (outside padded box — full screen)
        if (showTarifaModal) {
            TarifaModalSheet(
                tarifa = tarifa,
                onClose = { showTarifaModal = false },
                onSave = { v ->
                    tarifa = v
                    showTarifaModal = false
                },
            )
        }
        }

    }
}

// ─── Year Picker Dialog ──────────────────────────────────────────────

@Composable
private fun YearPickerDialog(
    currentYear: Int,
    onYearSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val years = (currentYear - 10..currentYear + 10).toList()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Seleccionar año") },
        text = {
            LazyColumn {
                items(years) { year ->
                    Text(
                        text = year.toString(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onYearSelected(year) }
                            .padding(vertical = 12.dp),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (year == currentYear) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        }
    )
}

// ─── Summary Card ──────────────────────────────────────────────────

@Composable
private fun SummaryCard(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    BovCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = bovFg3,
                letterSpacing = 0.04.sp,
            )
            Spacer(Modifier.height(4.dp))
            BovAmount(value = value, size = AmountSize.MD, color = color)
        }
    }
}

// ─── Legend Dot ────────────────────────────────────────────────────

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = bovFg3)
    }
}

// ─── DayDetailSheet ────────────────────────────────────────────────

@Composable
private fun DayDetailSheet(
    day: Int,
    bus: String,
    status: Int,
    notes: List<NoteEntry>,
    tarifa: Int,
    onSetStatus: (Int) -> Unit,
    onSetNotes: (List<NoteEntry>) -> Unit,
    onClose: () -> Unit,
) {
    var localNotes by remember(day, bus) { mutableStateOf(notes.ifEmpty { listOf(NoteEntry("", 0)) }) }
    var editing by remember { mutableStateOf(false) }

    val statusLabel = when (status) {
        0 -> "Trabajó"
        1 -> "No trabajó"
        else -> "Sin registro"
    }
    val statusColor = when (status) {
        0 -> bovWorked
        1 -> bovNotWorked
        else -> bovFg3
    }
    val statusBg = when (status) {
        0 -> bovWorkedBg
        1 -> bovNotWorkedBg
        else -> bovNoRecordBg
    }
    val statusIcon = when (status) {
        0 -> "check-circle-2"
        1 -> "x-circle"
        else -> "circle"
    }

    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onClose() },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(surfaceColor)
                    .clickable(enabled = false) { }
                    .navigationBarsPadding()
                    .padding(top = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(outlineVariant)
                        .align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, bottom = 32.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .drawBehind {
                                drawLine(
                                    color = outlineVariant,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = Dp.Hairline.toPx(),
                                )
                            }
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "$day",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                style = MaterialTheme.typography.headlineSmall,
                                color = onSurface,
                            )
                            Column {
                                Text(
                                    text = "$day de octubre de 2025",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = onSurfaceVariant,
                                )
                                Text(
                                    text = bus,
                                    fontFamily = FontFamily.Monospace,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryColor,
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, outlineVariant, CircleShape)
                                .background(surfaceColor)
                                .clickable { onClose() },
                            contentAlignment = Alignment.Center,
                        ) {
                            BovIcon(name = "x", size = 16.dp, tint = onSurfaceVariant)
                        }
                    }

                    // Work status toggle
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .drawBehind {
                                drawLine(
                                    color = bovLine,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = Dp.Hairline.toPx(),
                                )
                            }
                            .padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = "Estado",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = bovFg3,
                            letterSpacing = 0.04.sp,
                        )
                        Spacer(Modifier.height(8.dp))
                        if (!editing && status < 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(statusBg)
                                        .border(2.dp, statusColor, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(vertical = 10.dp),
                                    ) {
                                        BovIcon(name = statusIcon, size = 18.dp, tint = statusColor)
                                        Text(
                                            text = statusLabel,
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = statusColor,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .border(1.dp, outlineVariant, RoundedCornerShape(10.dp))
                                        .clickable { editing = true },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BovIcon(name = "pencil", size = 16.dp, tint = bovFg2)
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                // Trabajó button
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (status == 0) bovWorkedBg else bovSurface)
                                        .border(
                                            if (status == 0) 2.dp else 1.dp,
                                            if (status == 0) bovWorked else bovLine,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onSetStatus(0); editing = false },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(vertical = 12.dp),
                                    ) {
                                        BovIcon(
                                            name = "check-circle-2", size = 18.dp,
                                            tint = if (status == 0) bovWorkedStrong else bovFg3,
                                        )
                                        Text(
                                            text = "Trabajó",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (status == 0) bovWorkedStrong else bovFg2,
                                        )
                                    }
                                }
                                // No trabajó button
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (status == 1) bovNotWorkedBg else bovSurface)
                                        .border(
                                            if (status == 1) 2.dp else 1.dp,
                                            if (status == 1) bovNotWorked else bovLine,
                                            RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onSetStatus(1); editing = false },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(vertical = 12.dp),
                                    ) {
                                        BovIcon(
                                            name = "x-circle", size = 18.dp,
                                            tint = if (status == 1) bovNotWorkedStrong else bovFg3,
                                        )
                                        Text(
                                            text = "No trabajó",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (status == 1) bovNotWorkedStrong else bovFg2,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Tarifa del día
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                            .drawBehind {
                                drawLine(
                                    color = bovLine,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = Dp.Hairline.toPx(),
                                )
                            }
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column {
                            Text(
                                text = "Tarifa del día",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = bovFg3,
                                letterSpacing = 0.04.sp,
                            )
                            BovAmount(value = tarifa, size = AmountSize.MD)
                        }
                        if (status == 0) {
                            Text(
                                text = "= S/ $tarifa ingreso",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = bovWorkedStrong,
                            )
                        }
                    }

                    // Notes & expenses
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Notas y gastos",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = onSurfaceVariant,
                                letterSpacing = 0.04.sp,
                            )
                            IconButton(onClick = { localNotes = localNotes + NoteEntry("", 0) }) {
                                BovIcon(name = "plus", size = 20.dp, tint = primaryColor)
                            }
                        }
                        Spacer(Modifier.height(4.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            localNotes.forEachIndexed { i, note ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    TextField(
                                        value = note.desc,
                                        onValueChange = { v ->
                                            localNotes = localNotes.toMutableList().also { it[i] = it[i].copy(desc = v) }
                                        },
                                        placeholder = { Text("Descripción", color = onSurfaceVariant.copy(alpha = 0.5f)) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = TextFieldDefaults.colors(
                                            unfocusedContainerColor = Color.Transparent,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedIndicatorColor = outlineVariant.copy(alpha = 0.5f),
                                            focusedIndicatorColor = primaryColor,
                                            unfocusedTextColor = onSurface,
                                            focusedTextColor = onSurface,
                                        ),
                                        textStyle = MaterialTheme.typography.bodyMedium,
                                        singleLine = true,
                                    )
                                    Row(
                                        modifier = Modifier.width(100.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "S/",
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            color = onSurfaceVariant,
                                        )
                                        TextField(
                                            value = if (note.monto == 0) "" else "${note.monto}",
                                            onValueChange = { v ->
                                                localNotes = localNotes.toMutableList().also { it[i] = it[i].copy(monto = v.toIntOrNull() ?: 0) }
                                            },
                                            placeholder = { Text("0", color = onSurfaceVariant.copy(alpha = 0.5f)) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = TextFieldDefaults.colors(
                                                unfocusedContainerColor = Color.Transparent,
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedIndicatorColor = outlineVariant.copy(alpha = 0.5f),
                                                focusedIndicatorColor = primaryColor,
                                                unfocusedTextColor = onSurface,
                                                focusedTextColor = onSurface,
                                            ),
                                            textStyle = androidx.compose.ui.text.TextStyle(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 14.sp,
                                            ),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                        )
                                    }
                                    if (localNotes.size > 1) {
                                        IconButton(
                                            onClick = { localNotes = localNotes.toMutableList().also { it.removeAt(i) } },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            BovIcon(name = "trash-2", size = 16.dp, tint = bovNotWorked)
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        BovButton(
                            text = "Guardar",
                            icon = "check",
                            fullWidth = true,
                            onClick = {
                                val cleaned = localNotes.filter { it.desc.trim().isNotEmpty() }
                                onSetNotes(cleaned)
                                onClose()
                            },
                        )
                    }
                }
            }
        }
    }
}

// ─── TarifaModalSheet ──────────────────────────────────────────────

@Composable
private fun TarifaModalSheet(
    tarifa: Int,
    onClose: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var valor by remember { mutableIntStateOf(tarifa) }
    var scope by remember { mutableStateOf<String?>(null) }

    val scopes = listOf(
        Triple("month", "Cambiar para este mes", "Todos los días de octubre usarán esta tarifa"),
        Triple("day", "Cambiar para este día", "Solo aplica al día seleccionado"),
        Triple("from-today", "Cambiar a partir de hoy", "Días anteriores mantienen la tarifa actual"),
    )

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onClose() },
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(enabled = false) { } // prevent scrim click from passing through
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            ) {
                // Handle
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.outlineVariant)
                        .align(Alignment.CenterHorizontally),
                )
                Spacer(Modifier.height(20.dp))

            Text(
                text = "Cambiar tarifa",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Tarifa actual: ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "S/ $tarifa",
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(20.dp))

            // Nueva tarifa input
            Text(
                text = "Nueva tarifa",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Box {
                Text(
                    text = "S/",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 14.dp),
                )
                TextField(
                    value = if (valor == 0) "" else "$valor",
                    onValueChange = { v -> valor = v.toIntOrNull() ?: 0 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 24.sp,
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }

            Spacer(Modifier.height(20.dp))

            // Scope selector
            Text(
                text = "¿Cómo aplicar?",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 0.04.sp,
            )
            Spacer(Modifier.height(10.dp))

            scopes.forEach { (id, label, desc) ->
                val isSelected = scope == id
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp),
                        )
                        .clickable { scope = id }
                        .padding(14.dp, 14.dp, 16.dp, 14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .border(
                                    if (isSelected) 6.dp else 2.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape,
                                ),
                        )
                        Column {
                            Text(
                                text = label,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TextButton(
                    onClick = onClose,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                ) {
                    Text(
                        text = "Cancelar",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                BovButton(
                    text = "Guardar",
                    icon = "check",
                    modifier = Modifier.weight(1f),
                    enabled = scope != null,
                    onClick = { onSave(valor) },
                )
            }
        }
    }
    }
}

// Dp.Hairline for thin borders
private val Dp.Companion.Hairline get() = 0.5.dp
