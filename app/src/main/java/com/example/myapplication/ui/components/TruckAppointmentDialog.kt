package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.HighwayLine
import com.example.myapplication.data.model.TruckAppointment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TruckAppointmentDialog(
    itemToEdit: TruckAppointment?,
    allLines: List<HighwayLine>,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        truckCode: String,
        plateAndFleet: String,
        carrierName: String,
        cargoName: String,
        isReturnCargo: Boolean,
        startSlot: Int,
        endSlot: Int,
        lineNumber: Int
    ) -> Unit
) {
    val isEditMode = itemToEdit != null

    var truckCode by remember { mutableStateOf(itemToEdit?.truckCode ?: "TRK-2026") }
    var plateAndFleet by remember { mutableStateOf(itemToEdit?.plateAndFleet ?: "ABC-1234 (Rodotrem 74t)") }
    var carrierName by remember { mutableStateOf(itemToEdit?.carrierName ?: "TransPorto S/A") }
    var cargoName by remember { mutableStateOf(itemToEdit?.cargoName ?: "Soja em Grãos") }
    var isReturnCargo by remember { mutableStateOf(itemToEdit?.isReturnCargo ?: false) }

    var lineNumber by remember { mutableIntStateOf(itemToEdit?.lineNumber ?: 1) }
    var startSlot by remember { mutableIntStateOf(itemToEdit?.startSlot ?: 32) } // 08:00
    var endSlot by remember { mutableIntStateOf(itemToEdit?.endSlot ?: 37) }     // 09:15

    var lineDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isEditMode) "Editar Agendamento Rodoviário" else "Novo Agendamento Rodoviário (RF021)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Endpoint REST /api/highway/schedules",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Seletor de Doca/Linha de 1 a 180
                ExposedDropdownMenuBox(
                    expanded = lineDropdownExpanded,
                    onExpandedChange = { lineDropdownExpanded = !lineDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val lineObj = allLines.find { it.lineNumber == lineNumber }
                    val labelText = "LINHA-%03d (${lineObj?.sectorName ?: "Doca #$lineNumber"})".format(lineNumber)

                    OutlinedTextField(
                        value = labelText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Doca / Linha Física de Destino") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = lineDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = lineDropdownExpanded,
                        onDismissRequest = { lineDropdownExpanded = false }
                    ) {
                        allLines.take(30).forEach { line ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${line.lineCode} – ${line.sectorName} (${line.cargoProfile})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {
                                    lineNumber = line.lineNumber
                                    lineDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = truckCode,
                        onValueChange = { truckCode = it },
                        label = { Text("Código (TRK-2026)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = plateAndFleet,
                        onValueChange = { plateAndFleet = it },
                        label = { Text("Placa & Frota") },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = carrierName,
                    onValueChange = { carrierName = it },
                    label = { Text("Empresa Transportadora") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cargoName,
                    onValueChange = { cargoName = it },
                    label = { Text("Nome da Carga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Slots de Horário de 15 min (0 a 95)
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = startSlot.toString(),
                        onValueChange = { startSlot = it.toIntOrNull()?.coerceIn(0, 95) ?: startSlot },
                        label = { Text("Slot Início (0-95)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = endSlot.toString(),
                        onValueChange = { endSlot = it.toIntOrNull()?.coerceIn(0, 95) ?: endSlot },
                        label = { Text("Slot Fim (0-95)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                val formattedStartHour = "%02d:%02d".format(startSlot / 4, (startSlot % 4) * 15)
                val formattedEndHour = "%02d:%02d".format(endSlot / 4, (endSlot % 4) * 15)
                Text(
                    text = "Horário Calculado: $formattedStartHour às $formattedEndHour",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Sentido Operacional: Descarga vs Retorno (RN018)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isReturnCargo) "↑ Carga de Volta / Retorno" else "↓ Descarga Portuária",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isReturnCargo) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )

                    Switch(
                        checked = isReturnCargo,
                        onCheckedChange = { isReturnCargo = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        truckCode,
                        plateAndFleet,
                        carrierName,
                        cargoName,
                        isReturnCargo,
                        startSlot,
                        endSlot,
                        lineNumber
                    )
                }
            ) {
                Text(if (isEditMode) "Atualizar (REST PUT)" else "Agendar (REST POST)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
