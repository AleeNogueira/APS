package com.example.myapplication.data.model

/**
 * RF014 - Modelo de dados de Vagão da Malha Ferroviária de Santos.
 */
data class WagonItem(
    val wagonCode: String,           // Chave única (ex: "HPT-9042-001")
    val locomotiveCode: String,      // Código da locomotiva vinculada (ex: "LOC-01")
    val productCargo: String,        // Produto (ex: "Soja em Grãos (Exportação)")
    val capacityTons: Double,        // Capacidade nominal em toneladas (ex: 105.0)
    val wagonType: String,           // Tipo do vagão (ex: "Hopper HPT", "Tanque TQ")
    val originTerminal: String,      // Origem (ex: "Terminal Rondonópolis (MT)")
    val destinationTerminal: String, // Destino (ex: "Moega Subterrânea T39 – Outeirinhos (Santos)")
    val isLoaded: Boolean = true     // Estado do vagão (true = Cheio, false = Vazio)
)
