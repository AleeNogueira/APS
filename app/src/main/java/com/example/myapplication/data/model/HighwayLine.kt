package com.example.myapplication.data.model

/**
 * RF018 - Modelo de dados da Doca/Linha Rodoviária de Recebimento do Porto de Santos (LINHA-001 a LINHA-180).
 */
data class HighwayLine(
    val lineNumber: Int,              // Número de 1 a 180 (ex: 1)
    val lineCode: String,             // Código (ex: "LINHA-001")
    val sectorName: String,           // Setor (ex: "Saboó / Valongo")
    val cargoProfile: String,         // Perfil de carga (ex: "Granéis Sólidos Vegetais")
    val totalAppointmentsMonth: Int = 0 // Total de agendamentos acumulados no mês
)
