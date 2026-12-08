package com.example.myapplication.data.model

/**
 * RF021 - Modelo de dados do Perfil de Carga Rodoviária (Descarga e Carga de Retorno) no Porto de Santos.
 */
data class HighwayCargoItem(
    val cargoCode: String,          // Ex: "CRG-ROD-01" (Chave primária)
    val cargoName: String,          // Ex: "Soja em Grãos"
    val equipmentType: String,      // Ex: "Tombador Hidráulico"
    val dwellTimeSlots: Int,        // Ex: 12 (12 * 15 min = 180 min = 3h)
    val isReturnCargo: Boolean      // false = ↓ Descarga, true = ↑ Retorno (RN018)
) {
    /**
     * Retorna a duração em formato legível (ex: "3h00 (12 slots de 15 min)")
     */
    fun formatDwellTime(): String {
        val totalMinutes = dwellTimeSlots * 15
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return "%dh%02d (%d slots de 15 min)".format(hours, mins, dwellTimeSlots)
    }
}
