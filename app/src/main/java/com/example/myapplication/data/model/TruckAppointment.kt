package com.example.myapplication.data.model

/**
 * RF021 - Modelo de dados do Agendamento Rodoviário de Caminhão nas Docas do Porto de Santos.
 */
data class TruckAppointment(
    val id: Long,
    val truckCode: String,            // Ex: "TRK-2026"
    val plateAndFleet: String,        // Ex: "ABC-1234 (Rodotrem 74t)"
    val carrierName: String,          // Ex: "TransPorto S/A"
    val cargoName: String,            // Ex: "Soja em Grãos"
    val isReturnCargo: Boolean,       // false = ↓ Descarga, true = ↑ Retorno (RN018)
    val startSlot: Int,               // Slot de 0 a 95 (0 = 00:00, 4 = 01:00, 32 = 08:00)
    val endSlot: Int,                 // Slot final (ex: 37 = 09:15/09:30)
    val lineNumber: Int,              // Doca de 1 a 180 (LINHA-001 .. LINHA-180)
    val status: String = "AGENDADO"   // "AGENDADO", "CONCLUIDO", "EM_DESCARGA"
) {
    /**
     * Retorna a faixa horária formatada (ex: "08:00 às 09:30") a partir dos slots de 15 minutos.
     */
    fun formatTimeRange(): String {
        val startHour = startSlot / 4
        val startMin = (startSlot % 4) * 15
        val endHour = endSlot / 4
        val endMin = (endSlot % 4) * 15
        return "%02d:%02d às %02d:%02d".format(startHour, startMin, endHour, endMin)
    }

    /**
     * RN017: Validação Anti-Sobreposição de Horários na Doca
     */
    fun hasOverlap(otherStart: Int, otherEnd: Int, excludeId: Long? = null): Boolean {
        if (excludeId != null && this.id == excludeId) return false
        return startSlot < otherEnd && endSlot > otherStart
    }
}
