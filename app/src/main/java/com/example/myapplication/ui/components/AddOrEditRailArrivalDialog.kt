package com.example.myapplication.ui.components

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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.TrainArrivalItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditRailArrivalDialog(
    itemToEdit: TrainArrivalItem?,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        locomotiveCode: String,
        trainPrefix: String,
        startHour: String,
        endHour: String,
        wagonsCount: String,
        totalWeight: String,
        destinationTerminal: String,
        status: String
    ) -> Unit
) {
    val isEditMode = itemToEdit != null

    var locomotiveCode by remember { mutableStateOf(itemToEdit?.locomotiveCode ?: "LOC-01") }
    var trainPrefix by remember { mutableStateOf(itemToEdit?.trainPrefix ?: "RUMO-GO-0403") }
    var startHour by remember { mutableStateOf(itemToEdit?.startHour ?: "08:00") }
    var endHour by remember { mutableStateOf(itemToEdit?.endHour ?: "12:00") }
    var wagonsCount by remember { mutableStateOf(itemToEdit?.wagonsCount?.toString() ?: "140") }
    var weightStr by remember { mutableStateOf(itemToEdit?.totalWeightTons?.toString() ?: "14200.0") }
    var destinationTerminal by remember { mutableStateOf(itemToEdit?.destinationTerminal ?: "Moega Subterrânea T39 – Corredor Exportação") }

    val statusOptions = listOf(
        "OCUPANDO_PERA" to "⚡ Ocupando a Pera",
        "EM_APROXIMACAO" to "🚢 Em Aproximação",
        "CONCLUIDA" to "✓ Concluída / Encerrada",
        "PROGRAMADA" to "⌛ Programada"
    )

    var selectedStatusKey by remember { mutableStateOf(itemToEdit?.status ?: "OCUPANDO_PERA") }
    var statusDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isEditMode) "Editar Chegada de Trem" else "Nova Janela de Chegada (RF016)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Endpoint REST /api/rail/arrivals",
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

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = locomotiveCode,
                        onValueChange = { locomotiveCode = it },
                        label = { Text("Locomotiva (ex: LOC-01)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = trainPrefix,
                        onValueChange = { trainPrefix = it },
                        label = { Text("Prefixo (ex: RUMO-GO-0403)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = startHour,
                        onValueChange = { startHour = it },
                        label = { Text("Hora Início (08:00)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = endHour,
                        onValueChange = { endHour = it },
                        label = { Text("Hora Fim (12:00)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = wagonsCount,
                        onValueChange = { wagonsCount = it },
                        label = { Text("Qtde Vagões") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it },
                        label = { Text("Peso (t)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = destinationTerminal,
                    onValueChange = { destinationTerminal = it },
                    label = { Text("Terminal / Moega de Destino") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Selector de Status
                ExposedDropdownMenuBox(
                    expanded = statusDropdownExpanded,
                    onExpandedChange = { statusDropdownExpanded = !statusDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val currentLabel = statusOptions.find { it.first == selectedStatusKey }?.second ?: selectedStatusKey
                    OutlinedTextField(
                        value = currentLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status da Janela") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = statusDropdownExpanded,
                        onDismissRequest = { statusDropdownExpanded = false }
                    ) {
                        statusOptions.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedStatusKey = key
                                    statusDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        locomotiveCode,
                        trainPrefix,
                        startHour,
                        endHour,
                        wagonsCount,
                        weightStr,
                        destinationTerminal,
                        selectedStatusKey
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
