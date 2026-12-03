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
import com.example.myapplication.data.model.LocomotiveItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditLocomotiveDialog(
    itemToEdit: LocomotiveItem?,
    nextCodeSuggestion: String,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onConfirm: (
        code: String,
        model: String,
        powerHp: String,
        operator: String,
        wagonsCount: String
    ) -> Unit
) {
    val isEditMode = itemToEdit != null

    var code by remember { mutableStateOf(itemToEdit?.code ?: nextCodeSuggestion) }
    var model by remember { mutableStateOf(itemToEdit?.model ?: "Wabtec ES44ACi") }
    var powerHp by remember { mutableStateOf(itemToEdit?.powerHp ?: "4.500 HP") }
    var wagonsCount by remember { mutableStateOf(itemToEdit?.coupledWagonsCount?.toString() ?: "120") }

    val operatorOptions = listOf("MRS Logística", "Rumo Logística", "VLI Multimodal", "Consórcio FIPS")
    var selectedOperator by remember { mutableStateOf(itemToEdit?.operator ?: operatorOptions[0]) }
    var operatorDropdownExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isEditMode && itemToEdit != null) "Editar Locomotiva (${itemToEdit.code})" else "Registrar Locomotiva (RF013)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Endpoint REST /api/rail/locomotives",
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
                        value = code,
                        onValueChange = { code = it },
                        readOnly = isEditMode, // Código é chave primária
                        label = { Text("Código (ex: LOC-01)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = powerHp,
                        onValueChange = { powerHp = it },
                        label = { Text("Potência (HP)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Modelo (ex: Wabtec ES44ACi)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Selector de Concessionária Operadora
                ExposedDropdownMenuBox(
                    expanded = operatorDropdownExpanded,
                    onExpandedChange = { operatorDropdownExpanded = !operatorDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedOperator,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Concessionária Operadora") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = operatorDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = operatorDropdownExpanded,
                        onDismissRequest = { operatorDropdownExpanded = false }
                    ) {
                        operatorOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    selectedOperator = option
                                    operatorDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = wagonsCount,
                    onValueChange = { wagonsCount = it },
                    label = { Text("Vagões Acoplados (Qtde)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(code, model, powerHp, selectedOperator, wagonsCount)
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
