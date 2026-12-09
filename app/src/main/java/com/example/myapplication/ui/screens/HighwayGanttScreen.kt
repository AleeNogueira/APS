package com.example.myapplication.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.model.TruckAppointment
import com.example.myapplication.ui.components.TruckAppointmentDialog
import com.example.myapplication.ui.viewmodel.HighwaySchedulesViewModel

@Composable
fun HighwayGanttScreen(
    viewModel: HighwaySchedulesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var currentPage by remember { mutableIntStateOf(0) } // 36 páginas para 180 docas (5 por página)
    var selectedDay by remember { mutableIntStateOf(1) } // D1 a D30

    val pageSize = 5
    val startLine = currentPage * pageSize + 1
    val endLine = (startLine + pageSize - 1).coerceAtMost(180)

    val pageAppointments = remember(uiState.appointmentsList, currentPage, selectedDay) {
        uiState.appointmentsList.filter { it.lineNumber in startLine..endLine }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Cabeçalho do Gantt Rodoviário
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "📊 Gantt Rodoviário de 180 Docas (RF017)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Régua Temporal de 24h dividida em 96 Slots de 15 Minutos (RN016)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Seletor de Paginação (Docas startLine a endLine)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { if (currentPage > 0) currentPage-- },
                        enabled = currentPage > 0
                    ) {
                        Text("◄ Anteriores")
                    }

                    Text(
                        text = "Docas LINHA-%03d a LINHA-%03d".format(startLine, endLine),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedButton(
                        onClick = { if (currentPage < 35) currentPage++ },
                        enabled = currentPage < 35
                    ) {
                        Text("Próximas ►")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Legenda de Cores (RN018)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LegendItem("↓ Descarga", Color(0xFF3498DB))
                    LegendItem("↑ Retorno", Color(0xFFE67E22))
                    LegendItem("✓ Concluído", Color(0xFF2ECC71))
                }
            }

            // Canvas do Gráfico Gantt das 5 Docas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .horizontalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                GanttCanvasContent(
                    startLineNumber = startLine,
                    appointments = pageAppointments,
                    onAppointmentClick = { appointment ->
                        viewModel.openEditDialog(appointment)
                    }
                )
            }
        }

        if (uiState.showAddOrEditDialog) {
            TruckAppointmentDialog(
                itemToEdit = uiState.itemToEdit,
                allLines = uiState.allLines,
                errorMessage = uiState.errorMessage,
                onDismiss = { viewModel.dismissDialog() },
                onConfirm = { truckCode, plate, carrier, cargo, isReturn, startSlot, endSlot, lineNumber ->
                    viewModel.saveAppointment(
                        truckCodeInput = truckCode,
                        plateAndFleet = plate,
                        carrierName = carrier,
                        cargoName = cargo,
                        isReturnCargo = isReturn,
                        startSlot = startSlot,
                        endSlot = endSlot,
                        lineNumber = lineNumber
                    )
                }
            )
        }
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            modifier = Modifier
                .width(12.dp)
                .height(12.dp),
            shape = RoundedCornerShape(3.dp),
            color = color
        ) {}
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GanttCanvasContent(
    startLineNumber: Int,
    appointments: List<TruckAppointment>,
    onAppointmentClick: (TruckAppointment) -> Unit
) {
    val canvasWidth = 1400f
    val canvasHeight = 450f
    val rowHeight = 70f
    val slotWidth = (canvasWidth - 120f) / 96f // 96 slots

    Canvas(
        modifier = Modifier
            .width(1400.dp)
            .height(450.dp)
            .pointerInput(appointments) {
                detectTapGestures { offset ->
                    val clickedRowIndex = ((offset.y - 40f) / rowHeight).toInt()
                    if (clickedRowIndex in 0..4) {
                        val targetLine = startLineNumber + clickedRowIndex
                        val clickedSlot = ((offset.x - 120f) / slotWidth).toInt().coerceIn(0, 95)

                        val match = appointments.find {
                            it.lineNumber == targetLine && clickedSlot in it.startSlot..it.endSlot
                        }
                        if (match != null) {
                            onAppointmentClick(match)
                        }
                    }
                }
            }
    ) {
        // 1. Linhas e Rótulos das Docas
        for (i in 0..4) {
            val lineNum = startLineNumber + i
            val y = 40f + i * rowHeight

            // Fundo intercalado
            drawRect(
                color = if (i % 2 == 0) Color(0xFFF8F9FA) else Color.White,
                topLeft = Offset(0f, y),
                size = Size(canvasWidth, rowHeight)
            )

            // Linha divisória horizontal
            drawLine(
                color = Color.LightGray,
                start = Offset(0f, y),
                end = Offset(canvasWidth, y),
                strokeWidth = 1f
            )
        }

        // 2. Blocos de Agendamentos Rodoviários
        appointments.forEach { appt ->
            val lineOffset = appt.lineNumber - startLineNumber
            if (lineOffset in 0..4) {
                val y = 45f + lineOffset * rowHeight
                val x = 120f + appt.startSlot * slotWidth
                val width = (appt.endSlot - appt.startSlot + 1) * slotWidth

                val color = when {
                    appt.status.equals("CONCLUIDO", ignoreCase = true) -> Color(0xFF2ECC71)
                    appt.isReturnCargo -> Color(0xFFE67E22) // RN018
                    else -> Color(0xFF3498DB) // RN018
                }

                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(width, rowHeight - 10f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
                )
            }
        }
    }
}
