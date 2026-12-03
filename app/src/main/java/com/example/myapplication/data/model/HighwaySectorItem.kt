package com.example.myapplication.data.model

/**
 * RF019 - Modelo de dados dos Setores Logísticos e Ecopátio Regulador de Cubatão (Porto de Santos).
 */
data class HighwaySectorItem(
    val code: String,               // Ex: "SETOR-01", "ECOPATIO-01"
    val name: String,               // Ex: "Saboó / Valongo", "Ecopátio Regulador de Cubatão"
    val accessHighway: String,      // Ex: "SP-150 Rodovia Anchieta"
    val docksRange: String,         // Ex: "LINHA-001 a LINHA-030"
    val totalDocksCount: Int,       // Ex: 30
    val status: String,             // Ex: "OPERANDO_NORMAL", "REGULANDO_PATIO", "ATENCAO_LENTIDAO"
    val isEcopatio: Boolean = false // true para o Ecopátio Regulador de Cubatão
)
