package com.example.myapplication.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp

@Composable
fun PeraCanvas(
    selectedHour: Int,
    activeTrainPrefix: String?,
    isFullTrain: Boolean,
    modifier: Modifier = Modifier
) {
    val titlePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textSize = 28f
            color = android.graphics.Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textSize = 22f
            color = android.graphics.Color.DKGRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val axisLabelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textSize = 20f
            color = android.graphics.Color.parseColor("#16A085")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    val trainLabelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textSize = 24f
            color = android.graphics.Color.parseColor("#2ECC71")
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
    ) {
        val width = size.width
        val height = size.height

        // Fundo com tom sutil de malha ferroviária
        drawRect(
            color = Color(0xFFF4F6F7),
            size = size
        )

        // 1. Eixos de Descida da Serra do Mar (Trunk Axes)
        val axisPath1 = Path().apply {
            moveTo(20f, 40f)
            lineTo(width * 0.35f, height * 0.4f)
        }
        val axisPath2 = Path().apply {
            moveTo(20f, 100f)
            lineTo(width * 0.35f, height * 0.45f)
        }

        // Desenha Eixo 1 (MRS Cremalheira)
        drawPath(
            path = axisPath1,
            color = Color(0xFF7F8C8D),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawContext.canvas.nativeCanvas.drawText(
            "Eixo 1: MRS Cremalheira ↗",
            30f,
            32f,
            axisLabelPaint
        )

        // Desenha Eixo 2 (Rumo Mairinque)
        drawPath(
            path = axisPath2,
            color = Color(0xFF16A085),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawContext.canvas.nativeCanvas.drawText(
            "Eixo 2: Rumo Mairinque ↗",
            30f,
            92f,
            axisLabelPaint
        )

        // 2. Anel em Circuito Fechado da Pera de Outeirinhos (RN009)
        val centerX = width * 0.62f
        val centerY = height * 0.52f
        val radiusX = width * 0.28f
        val radiusY = height * 0.36f

        drawOval(
            color = Color(0xFF2C3E50),
            topLeft = Offset(centerX - radiusX, centerY - radiusY),
            size = Size(radiusX * 2f, radiusY * 2f),
            style = Stroke(width = 6.dp.toPx())
        )

        // Setas do Sentido Anti-Horário de Circulação (RN009)
        val arrowTopX = centerX
        val arrowTopY = centerY - radiusY
        val arrowPath = Path().apply {
            moveTo(arrowTopX, arrowTopY - 12f)
            lineTo(arrowTopX - 16f, arrowTopY + 8f)
            lineTo(arrowTopX + 8f, arrowTopY + 8f)
            close()
        }
        drawPath(path = arrowPath, color = Color(0xFFE74C3C))

        drawContext.canvas.nativeCanvas.drawText(
            "Pera de Outeirinhos (Anel Loop)",
            centerX - 100f,
            centerY - radiusY - 18f,
            labelPaint
        )

        // 3. Representação das Moegas Subterrâneas / Ramais (RAMAL-01 a RAMAL-05)
        val ramalPositions = listOf(
            Offset(centerX + radiusX * 0.7f, centerY - radiusY * 0.5f) to "R-01 (T39)",
            Offset(centerX + radiusX * 0.9f, centerY + radiusY * 0.2f) to "R-02 (T12)",
            Offset(centerX + radiusX * 0.4f, centerY + radiusY * 0.8f) to "R-03 (T42)",
            Offset(centerX - radiusX * 0.5f, centerY + radiusY * 0.8f) to "R-04 (T15)",
            Offset(centerX - radiusX * 0.9f, centerY) to "R-05 (Pátio)"
        )

        ramalPositions.forEach { (pos, label) ->
            drawRoundRect(
                color = Color(0xFF2980B9),
                topLeft = Offset(pos.x - 22f, pos.y - 12f),
                size = Size(44f, 24f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawContext.canvas.nativeCanvas.drawText(
                label,
                pos.x - 28f,
                pos.y + 26f,
                axisLabelPaint
            )
        }

        // 4. Posição Reativa da Composição/Trem na Pera de acordo com a Hora Selecionada
        if (!activeTrainPrefix.isNullOrBlank()) {
            // Calcula o ângulo no anel de acordo com a hora selecionada (0 a 23h)
            val angleRad = (selectedHour * (2 * Math.PI / 24.0) + Math.PI / 2.0).toFloat()
            val trainX = centerX + radiusX * kotlin.math.cos(angleRad)
            val trainY = centerY - radiusY * kotlin.math.sin(angleRad)

            // Trem Cheio vs Vagões Vazios
            if (isFullTrain) {
                // Círculo preenchido em Verde (#2ecc71)
                drawCircle(
                    color = Color(0xFF2ECC71),
                    radius = 16.dp.toPx(),
                    center = Offset(trainX, trainY)
                )
            } else {
                // Círculo vazado em Verde (#2ecc71)
                drawCircle(
                    color = Color(0xFF2ECC71),
                    radius = 16.dp.toPx(),
                    center = Offset(trainX, trainY),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            // Borda de destaque e Glow
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(trainX, trainY)
            )

            // Rótulo da Composição Ativa
            drawRoundRect(
                color = Color(0xFF1E272C),
                topLeft = Offset(trainX - 70f, trainY - 48f),
                size = Size(140f, 32f),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            drawContext.canvas.nativeCanvas.drawText(
                activeTrainPrefix,
                trainX - 60f,
                trainY - 26f,
                titlePaint
            )
        } else {
            // Nenhuma composição ocupando o anel na hora selecionada
            drawContext.canvas.nativeCanvas.drawText(
                "⚪ Pera Livre ($selectedHour:00h)",
                centerX - 60f,
                centerY + 10f,
                labelPaint
            )
        }
    }
}
