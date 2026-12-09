package com.example.myapplication.data.model

/**
 * RF020 - Modelo de cadastro e monitoramento da frota de caminhões rodoviários.
 */
data class RegisteredTruck(
    val truckCode: String,            // Ex: "TRK-2026"
    val licensePlate: String,         // Ex: "ABC-1234"
    val fleetType: String,            // Ex: "Rodotrem 74t", "Bi-Trem 57t", "Carreta Sider"
    val carrierName: String,          // Ex: "TransPorto S/A"
    val driverName: String,           // Ex: "Carlos Eduardo Silva"
    val status: String = "DISPONIVEL" // "DISPONIVEL", "EM_TRANSITO", "EM_DOCA"
)
