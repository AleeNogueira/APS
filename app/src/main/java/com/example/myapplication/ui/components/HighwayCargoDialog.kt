package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.HighwayCargoItem

@Composable
fun HighwayCargoDialog(
    itemToEdit: HighwayCargoItem?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        cargoCode: String,
        cargoName: String,
        equipmentType: String,
        dwellSlotsStr: String,
        isReturnCargo: Boolean
    ) -> Unit
) {
    val isEditMode = itemToEdit != null

    var cargoCode by remember { mutableStateOf(itemToEdit?.cargoCode ?: "CRG-ROD-01") }
    var cargoName by remember { mutableStateOf(itemToEdit?.cargoName ?: "Soja em Grãos (Exportação)") }
    var equipmentType by remember { mutableStateOf(itemToEdit?.equipmentType ?: "Tombador Hidráulico") }
    var dwellTimeSlotsStr by remember { mutableStateOf(itemToEdit?.dwellTimeSlots?.toString() ?: "12") }
    var isReturnCargo by remember { mutableStateOf(itemToEdit?.isReturnCargo ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isEditMode) "Editar Carga Rodoviária" else "Nova Carga Rodoviária (RF021)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Endpoint REST /api/highway/cargos",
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

                OutlinedTextField(
                    value = cargoCode,
                    onValueChange = { cargoCode = it },
                    label = { Text("Código (ex: CRG-ROD-01)") },
                    enabled = !isEditMode,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = cargoName,
                    onValueChange = { cargoName = it },
                    label = { Text("Nome da Carga Rodoviária") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = equipmentType,
                    onValueChange = { equipmentType = it },
                    label = { Text("Equipamento / Método de Descarga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = dwellTimeSlotsStr,
                    onValueChange = { dwellTimeSlotsStr = it },
                    label = { Text("Dwell Time em Slots (1 slot = 15 min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val parsedSlots = dwellTimeSlotsStr.toIntOrNull() ?: 0
                val hours = (parsedSlots * 15) / 60
                val mins = (parsedSlots * 15) % 60
                Text(
                    text = "Duração Calculada: %dh%02d de operação na doca".format(hours, mins),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Sentido Operacional (RN018)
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
                        cargoCode,
                        cargoName,
                        equipmentType,
                        dwellTimeSlotsStr,
                        isReturnCargo
                    )
                }
            ) {
                Text(if (isEditMode) "Atualizar (REST PUT)" else "Cadastrar (REST POST)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
