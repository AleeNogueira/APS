package com.example.myapplication.data.model

/**
 * RF013 / RF014 - Modelo de dados de Locomotiva da Malha Ferroviária de Santos.
 */
data class LocomotiveItem(
    val code: String,                 // Ex: "LOC-01" (Chave primária)
    val model: String,                // Ex: "Wabtec ES44ACi"
    val powerHp: String,              // Ex: "4.500 HP"
    val operator: String,             // Ex: "MRS Logística"
    val coupledWagonsCount: Int,      // Ex: 140
    val coupledWagons: List<WagonItem> = emptyList()
)
