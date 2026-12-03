package com.example.myapplication.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.model.TrainScheduleItem
import java.text.NumberFormat
import java.util.Locale

@Composable
fun TrainCard(
    train: TrainScheduleItem,
    selectedHour: Int,
    modifier: Modifier = Modifier
) {
    val isCurrentlyActive = if (train.arrivalHour <= train.departureHour) {
        selectedHour in train.arrivalHour..train.departureHour
    } else {
        selectedHour >= train.arrivalHour || selectedHour <= train.departureHour
    }

    val isCompleted = selectedHour > train.departureHour && train.arrivalHour <= train.departureHour

    val statusText = when {
        isCurrentlyActive -> "⚡ OCUPANDO AGORA"
        isCompleted -> "✓ Ciclo Concluído"
        else -> "⌛ Programado"
    }

    val statusColor = when {
        isCurrentlyActive -> Color(0xFF2980B9)
        isCompleted -> Color(0xFF27AE60)
        else -> Color(0xFFE67E22)
    }

    val formattedWeight = try {
        NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR")).format(train.totalWeightTons)
    } catch (_: Exception) {
        "%.0f".format(train.totalWeightTons)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp, horizontal = 12.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrentlyActive) 4.dp else 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentlyActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Linha 1: Prefixo do Trem + Badge de Status Operacional
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚂 ${train.trainPrefix}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = statusColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    )
                ) {
                    Text(
                        text = statusText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Linha 2: Carga + Horário
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${train.cargoName} (${if (train.isFullTrain) "Trem Cheio" else "Vagões Vazios"})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = "⏰ ${train.arrivalTime} às ${train.departureTime}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Linha 3: Eixo de Origem & Moega de Destino
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "🛤️ Origem: ${train.trunkAxis}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "📍 Destino: ${train.destinationMoega} • ${train.wagonsCount} vagões ($formattedWeight t)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
