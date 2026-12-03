package com.example.myapplication.data.model

/**
 * RF016 - Modelo de dados da Programação de Chegada de Locomotivas e Trens no Porto de Santos.
 */
data class TrainArrivalItem(
    val id: Long,                   // ID único da chegada
    val locomotiveCode: String,     // Ex: "LOC-01"
    val trainPrefix: String,        // Ex: "RUMO-GO-0403"
    val startHour: String,          // Ex: "08:00"
    val endHour: String,            // Ex: "12:00"
    val wagonsCount: Int,           // Ex: 140
    val totalWeightTons: Double,    // Ex: 14200.0
    val destinationTerminal: String,// Ex: "Moega Subterrânea T39"
    val status: String              // Ex: "OCUPANDO_PERA", "CONCLUIDA", "PROGRAMADA", "EM_APROXIMACAO"
)
