package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.components.TruckAppointmentCard
import com.example.myapplication.ui.components.TruckAppointmentDialog
import com.example.myapplication.ui.viewmodel.HighwaySchedulesViewModel

@Composable
fun HighwaySchedulesScreen(
    viewModel: HighwaySchedulesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(message = msg, duration = SnackbarDuration.Long)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text("+ Agendamento", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Cabeçalho da Programação Geral de Agendamentos Rodoviários (RF021)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "📋 Agendamentos Rodoviários (RF021)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Gêmeo Digital do Porto de Santos • Endpoints REST /api/highway/schedules",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Cartões de Métricas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricCard(
                        title = "Total",
                        value = "${uiState.totalAppointmentsCount}",
                        subtitle = "Agendados",
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "Descarga",
                        value = "${uiState.dischargeCount}",
                        subtitle = "↓ Entrada Porto",
                        modifier = Modifier.weight(1.1f)
                    )

                    MetricCard(
                        title = "Retorno",
                        value = "${uiState.returnCargoCount}",
                        subtitle = "↑ Carga Volta",
                        modifier = Modifier.weight(1.1f)
                    )

                    MetricCard(
                        title = "Concluídos",
                        value = "${uiState.completedCount}",
                        subtitle = "✓ Atendidos",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de Busca Reativa (Placa, TRK, Linha, Transportadora ou Carga)
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Buscar por placa, TRK-xxxx, LINHA-001 ou empresa...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Chips de Filtro por Direção Operacional (RN018)
                val filterChips = listOf(
                    "DESCARGA" to "↓ Descarga Portuária",
                    "RETORNO" to "↑ Carga de Volta",
                    "CONCLUIDO" to "✓ Concluído"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.selectedDirectionFilter != null || uiState.searchQuery.isNotBlank()) {
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Limpar Filtros", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    filterChips.forEach { (key, label) ->
                        val isSelected = uiState.selectedDirectionFilter == key
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onDirectionFilterSelected(key) },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }

            // Indicador de Carregamento REST
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }

            // Lista dos Agendamentos Rodoviários
            if (uiState.filteredAppointments.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhum agendamento rodoviário encontrado com os filtros atuais.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(
                        items = uiState.filteredAppointments,
                        key = { item -> item.id }
                    ) { item ->
                        TruckAppointmentCard(
                            item = item,
                            onEditClick = { target -> viewModel.openEditDialog(target) },
                            onDeleteClick = { id -> viewModel.deleteAppointment(id) }
                        )
                    }
                }
            }
        }

        // Diálogo de Adição ou Edição de Agendamento Rodoviário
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
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(6.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                fontSize = 8.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
