package com.example.myapplication.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.viewmodel.WagonsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WagonsManagementModal(
    initialLocomotiveCode: String? = null,
    onDismiss: () -> Unit,
    viewModel: WagonsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var locoDropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(initialLocomotiveCode) {
        viewModel.loadData(initialLocomotiveCode)
    }

    val activeLoco = uiState.allLocomotives.find { it.code.equals(uiState.selectedLocomotiveCode, ignoreCase = true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "🚃 Inspeção & Cadastro de Vagões (RF014)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "Endpoint REST /api/rail/wagons",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Mensagens de Alerta ou Sucesso
                if (!uiState.errorMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = uiState.errorMessage!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                if (!uiState.successMessage.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFE8F8F5)
                    ) {
                        Text(
                            text = uiState.successMessage!!,
                            color = Color(0xFF27AE60),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // 1. Seletor de Locomotiva Ativa (DropdownMenu / ExposedDropdownMenuBox)
                ExposedDropdownMenuBox(
                    expanded = locoDropdownExpanded,
                    onExpandedChange = { locoDropdownExpanded = !locoDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = "${uiState.selectedLocomotiveCode} – ${activeLoco?.model ?: "Wabtec"} (${activeLoco?.operator ?: "Operadora"})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Locomotiva Vinculada") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locoDropdownExpanded) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = locoDropdownExpanded,
                        onDismissRequest = { locoDropdownExpanded = false }
                    ) {
                        uiState.allLocomotives.forEach { loco ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "${loco.code} • ${loco.model} (${loco.operator})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                },
                                onClick = {
                                    viewModel.onSelectLocomotive(loco.code)
                                    locoDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Contador Dinâmico e Botão de Inclusão (+ Vagão)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vagões Alocados (${uiState.coupledCount})",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Button(
                        onClick = { viewModel.openAddWagonDialog() },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("+ Vagão", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }

                // 3. Lista Interna Rolável (`LazyColumn`) dos Vagões Engatados
                if (uiState.wagonsList.isEmpty() && !uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhum vagão engatado nesta locomotiva.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        items(
                            items = uiState.wagonsList,
                            key = { w -> w.wagonCode }
                        ) { wagon ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        // Código do Vagão
                                        Text(
                                            text = wagon.wagonCode,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        // Produto e Capacidade
                                        Text(
                                            text = "${wagon.productCargo} • %.1f ton (${wagon.wagonType})".format(wagon.capacityTons),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Rota Logística de Origem e Destino
                                        Text(
                                            text = "🛤️ ${wagon.originTerminal} → ${wagon.destinationTerminal}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Ícone de Lixeira para Exclusão Individual via REST
                                    IconButton(
                                        onClick = { viewModel.deleteWagon(wagon.wagonCode) }
                                    ) {
                                        Text("🗑️", fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Fechar Modal")
            }
        }
    )

    // Sub-Diálogo para Adicionar Novo Vagão
    if (uiState.showAddWagonSubDialog) {
        val nextWagonNum = uiState.wagonsList.size + 1
        val suggestedCode = "HPT-%s-%03d".format(uiState.selectedLocomotiveCode.takeLast(2), nextWagonNum)

        AddWagonSubDialog(
            suggestedCode = suggestedCode,
            onDismiss = { viewModel.dismissAddWagonDialog() },
            onConfirm = { code, cargo, capacity, type, origin, dest ->
                viewModel.addWagon(code, cargo, capacity, type, origin, dest)
            }
        )
    }
}

@Composable
private fun AddWagonSubDialog(
    suggestedCode: String,
    onDismiss: () -> Unit,
    onConfirm: (
        wagonCode: String,
        cargo: String,
        capacity: String,
        wagonType: String,
        origin: String,
        destination: String
    ) -> Unit
) {
    var wagonCode by remember { mutableStateOf(suggestedCode) }
    var cargo by remember { mutableStateOf("Soja em Grãos (Exportação)") }
    var capacity by remember { mutableStateOf("105.0") }
    var wagonType by remember { mutableStateOf("Hopper HPT") }
    var origin by remember { mutableStateOf("Terminal Rondonópolis (MT) – Rumo") }
    var destination by remember { mutableStateOf("Moega Subterrânea T39 – Outeirinhos (Santos)") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cadastrar & Acoplar Vagão (REST POST)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = wagonCode,
                    onValueChange = { wagonCode = it },
                    label = { Text("Código do Vagão (ex: HPT-9042-001)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = cargo,
                    onValueChange = { cargo = it },
                    label = { Text("Produto de Carga") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = capacity,
                        onValueChange = { capacity = it },
                        label = { Text("Capacidade (ton)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    OutlinedTextField(
                        value = wagonType,
                        onValueChange = { wagonType = it },
                        label = { Text("Tipo (ex: Hopper HPT)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = origin,
                    onValueChange = { origin = it },
                    label = { Text("Terminal de Origem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = destination,
                    onValueChange = { destination = it },
                    label = { Text("Moega/Terminal de Destino") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(wagonCode, cargo, capacity, wagonType, origin, destination) }
            ) {
                Text("Acoplar Vagão")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
