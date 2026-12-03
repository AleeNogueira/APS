package com.example.myapplication.data.model

/**
 * RF010 - Modelo de dados do Cronograma de Trens da Pera Ferroviária de Outeirinhos (FIPS).
 */
data class TrainScheduleItem(
    val id: Long,
    val trainPrefix: String,        // Ex: "RUMO-GO-0403"
    val cargoName: String,          // Ex: "Milho Exportação"
    val arrivalTime: String,        // Ex: "08:00"
    val departureTime: String,      // Ex: "12:00"
    val arrivalHour: Int,           // Ex: 8
    val departureHour: Int,         // Ex: 12
    val wagonsCount: Int,           // Ex: 140
    val totalWeightTons: Double,    // Ex: 14200.0
    val trunkAxis: String,          // Ex: "Eixo 2: Rumo Mairinque"
    val destinationMoega: String,   // Ex: "Moega Subterrânea T39"
    val isFullTrain: Boolean = true // Trem cheio vs Vagões vazios
)

/**
 * RF010 - Ramais de Descarga, Moegas & AMVs da Pera Ferroviária FIPS.
 */
data class RailBranchItem(
    val code: String,                // Ex: "RAMAL-01"
    val amvCode: String,             // Ex: "AMV-12"
    val description: String,         // Ex: "Moega Subterrânea T39 – Corredor de Exportação"
    val terminalLocation: String,    // Ex: "Outeirinhos • Grãos"
    val capacityWagonsPerDay: Int,   // Ex: 320
    val isAmvActive: Boolean = true  // Estado da chave AMV
)

/**
 * Estado instantâneo da Pera Ferroviária FIPS para a hora selecionada.
 */
data class RailPeraState(
    val date: String,
    val hour: Int,
    val activeTrain: TrainScheduleItem?,
    val dailyTrains: List<TrainScheduleItem>,
    val branches: List<RailBranchItem>
)
