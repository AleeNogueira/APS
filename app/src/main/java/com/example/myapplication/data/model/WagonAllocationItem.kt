package com.example.myapplication.data.model

/**
 * RF015 - Modelo de alocação de vagões em composições ferroviárias.
 */
data class WagonAllocationItem(
    val id: Long = 0L,
    val locomotiveCode: String,
    val wagonCode: String,
    val trainPrefix: String,
    val sequenceOrder: Int = 1,
    val allocationStatus: String = "ALOCADO"
)
