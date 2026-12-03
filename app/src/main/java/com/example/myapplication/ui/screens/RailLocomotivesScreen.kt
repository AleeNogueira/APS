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
import com.example.myapplication.ui.components.AddOrEditLocomotiveDialog
import com.example.myapplication.ui.components.LocomotiveCard
import com.example.myapplication.ui.components.WagonsManagementModal
import com.example.myapplication.ui.viewmodel.RailLocomotivesViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RailLocomotivesScreen(
    viewModel: RailLocomotivesViewModel = viewModel()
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
                Text("+ Locomotiva", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Cabeçalho da Gestão da Frota de Locomotivas (RF013)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "🚜 Frota de Locomotivas & Vagões (RF013)",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Gêmeo Digital do Porto de Santos • Endpoints REST /api/rail/locomotives",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Cartões de Métricas da Frota
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val formattedWagons = try {
                        NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).format(uiState.totalCoupledWagonsSum)
                    } catch (_: Exception) {
                        "${uiState.totalCoupledWagonsSum}"
                    }

                    MetricCard(
                        title = "Total Locomotivas",
                        value = "${uiState.totalLocomotivesCount}",
                        subtitle = "Cadastradas",
                        modifier = Modifier.weight(1f)
                    )

                    MetricCard(
                        title = "Vagões Acoplados",
                        value = "$formattedWagons",
                        subtitle = "Em Operação",
                        modifier = Modifier.weight(1.2f)
                    )

                    MetricCard(
                        title = "Operadoras",
                        value = "${uiState.distinctOperatorsCount}",
                        subtitle = "MRS/Rumo/VLI/FIPS",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Campo de Busca Reativa (Código, Modelo, Operadora, Potência)
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    placeholder = { Text("Buscar por código (ex: LOC-01), modelo ou operadora...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Chips de Filtro por Operadora
                val operatorOptions = listOf("MRS Logística", "Rumo Logística", "VLI Multimodal", "Consórcio FIPS")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (uiState.selectedOperatorFilter != null || uiState.searchQuery.isNotBlank()) {
                        TextButton(onClick = { viewModel.clearFilters() }) {
                            Text("Limpar Filtros", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }

                    operatorOptions.forEach { op ->
                        val isSelected = uiState.selectedOperatorFilter == op
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onOperatorFilterSelected(op) },
                            label = { Text(op, fontSize = 11.sp) }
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

            // Lista de Locomotivas
            if (uiState.filteredLocomotives.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Nenhuma locomotiva encontrada com os filtros atuais.",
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
                        items = uiState.filteredLocomotives,
                        key = { item -> item.code }
                    ) { item ->
                        LocomotiveCard(
                            item = item,
                            onWagonsClick = { target -> viewModel.openWagonsDialog(target) },
                            onEditClick = { target -> viewModel.openEditDialog(target) },
                            onDeleteClick = { code -> viewModel.deleteLocomotive(code) }
                        )
                    }
                }
            }
        }

        // Diálogo de Adição ou Edição de Locomotiva
        if (uiState.showAddOrEditDialog) {
            val nextSuggestedNum = uiState.locomotivesList.size + 1
            val nextCode = "LOC-%02d".format(nextSuggestedNum)

            AddOrEditLocomotiveDialog(
                itemToEdit = uiState.itemToEdit,
                nextCodeSuggestion = nextCode,
                errorMessage = uiState.errorMessage,
                onDismiss = { viewModel.dismissDialog() },
                onConfirm = { code, model, powerHp, operator, wagonsCount ->
                    viewModel.saveLocomotive(
                        codeInput = code,
                        model = model,
                        powerHp = powerHp,
                        operator = operator,
                        wagonsCountStr = wagonsCount
                    )
                }
            )
        }

        // Diálogo do Modal de Vagões (RF014)
        if (uiState.showWagonsDialog && uiState.selectedLocomotiveForWagons != null) {
            WagonsManagementModal(
                initialLocomotiveCode = uiState.selectedLocomotiveForWagons!!.code,
                onDismiss = { viewModel.dismissWagonsDialog() }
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
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
