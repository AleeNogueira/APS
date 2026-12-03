package com.example.myapplication.data.model

/**
 * RF012 - Modelo de dados dos Eixos Ferroviários da Serra do Mar e Pátios de Triagem FIPS.
 */
data class RailAxisYardItem(
    val code: String,                // Ex: "EIXO-MRS-01"
    val name: String,                // Ex: "Descida da Serra – Cremalheira Paranapiacaba"
    val concessionaire: String,      // Ex: "MRS Logística"
    val operationalCapacity: String, // Ex: "2,4 km (24 AMVs)"
    val status: String,              // Ex: "Operacional (Fluxo Contínuo)"
    val isTrunkAxis: Boolean         // true se for Eixo da Serra, false se for Pátio
)
