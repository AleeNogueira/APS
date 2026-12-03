package com.example.myapplication.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.myapplication.data.model.HighwayLine

@Composable
fun HighwayDockCard(
    line: HighwayLine,
    modifier: Modifier = Modifier
) {
    val sectorColor = when {
        line.sectorName.contains("Saboó", ignoreCase = true) -> Color(0xFF27AE60)
        line.sectorName.contains("Macuco", ignoreCase = true) -> Color(0xFF2980B9)
        line.sectorName.contains("Alemoa", ignoreCase = true) -> Color(0xFFE67E22)
        line.sectorName.contains("Guarujá", ignoreCase = true) -> Color(0xFF8E44AD)
        else -> Color(0xFF16A085)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp, horizontal = 12.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            // Linha 1: Código + Setor Logístico Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    )
                ) {
                    Text(
                        text = "${line.lineCode} • Doca #%03d".format(line.lineNumber),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = sectorColor.copy(alpha = 0.15f),
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = sectorColor.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(8.dp)
                    )
                ) {
                    Text(
                        text = line.sectorName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = sectorColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Linha 2: Perfil de Carga / Mercadoria Atendido
            Text(
                text = "🚚 Perfil: ${line.cargoProfile}",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Linha 3: Total de Caminhões Agendados no Mês
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "📊 ${line.totalAppointmentsMonth} caminhões agendados no mês",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}
