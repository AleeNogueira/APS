package com.example.myapplication.data.local

import com.example.myapplication.data.model.CargoCategory
import com.example.myapplication.data.model.HighwayCargoItem
import com.example.myapplication.data.model.HighwaySectorItem
import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.PortCargoCatalogItem
import com.example.myapplication.data.model.RailAxisYardItem
import com.example.myapplication.data.model.RailBranchItem
import com.example.myapplication.data.model.RegisteredTruck
import com.example.myapplication.data.model.RegisteredVessel
import com.example.myapplication.data.model.TrainArrivalItem
import com.example.myapplication.data.model.TruckAppointment

/**
 * Massa de dados estática em memória para contingência offline inteligente (RNF008).
 */
object SantosPortDefaultData {

    val defaultPortCargos = listOf(
        PortCargoCatalogItem("CRG-01", "Soja em Grãos (Exportação)", "↑ Carga", 25000.0, CargoCategory.SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-02", "Milho (Exportação)", "↑ Carga", 22000.0, CargoCategory.SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-03", "Açúcar VHP (Exportação em Granel)", "↑ Carga", 20000.0, CargoCategory.SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-04", "Trigo (Importação)", "↓ Descarga", 12000.0, CargoCategory.SOLIDOS_VEGETAIS),
        PortCargoCatalogItem("CRG-05", "Fertilizantes NPK (Importação)", "↓ Descarga", 10000.0, CargoCategory.SOLIDOS_MINERAIS),
        PortCargoCatalogItem("CRG-06", "Contêineres Reefer & Dry (TECON)", "↓↑ Descarga & Carga", 18000.0, CargoCategory.CONTEINERES),
        PortCargoCatalogItem("CRG-07", "Celulose em Fardos", "↑ Carga", 15000.0, CargoCategory.CELULOSE),
        PortCargoCatalogItem("CRG-08", "Óleo Vegetal & Etanol (Granel Líquido)", "↓↑ Descarga & Carga", 14000.0, CargoCategory.LIQUIDOS),
        PortCargoCatalogItem("CRG-09", "Suco de Laranja Concentrado (FCOJ)", "↑ Carga", 8000.0, CargoCategory.SUCOS),
        PortCargoCatalogItem("CRG-10", "Carga Geral & Equipamentos Eólicos", "↓↑ Descarga & Carga", 6000.0, CargoCategory.CARGA_GERAL)
    )

    val defaultVessels = listOf(
        RegisteredVessel("IMO-9812345", "MV Santos Express", "Panamax Graneleiro", 12.5, 45000.0, "Fertilizantes NPK", "Soja em Grãos"),
        RegisteredVessel("IMO-9823456", "MS Atlantic Star", "Kamsarmax Bulk Carrier", 13.2, 52000.0, "Trigo Importação", "Milho Exportação"),
        RegisteredVessel("IMO-9834567", "CMA CGM Paranaguá", "Post-Panamax Contêineres", 14.0, 68000.0, "Contêineres Dry", "Contêineres Reefer"),
        RegisteredVessel("IMO-9845678", "MV Eldorado Titan", "Capesize Bulk Carrier", 11.8, 38000.0, "Não Aplicável", "Celulose em Fardos")
    )

    val defaultRailBranches = listOf(
        RailBranchItem("RAMAL-01", "AMV-12", "Terminal T39 – Corredor Exportação", "Outeirinhos • Grãos", 320, isAmvActive = true),
        RailBranchItem("RAMAL-02", "AMV-24", "Eldorado Celulose – Moega T12", "Ponta da Praia • Celulose", 280, isAmvActive = true),
        RailBranchItem("RAMAL-03", "AMV-58", "Cofco Agrícola – Terminal T42", "Outeirinhos • Sul", 350, isAmvActive = true),
        RailBranchItem("RAMAL-04", "AMV-73", "Terminais T16/T17 – Corredor Leste", "Macuco • Fertilizantes", 240, isAmvActive = false)
    )

    val defaultRailAxesYards = listOf(
        RailAxisYardItem("EIXO-MRS-01", "Descida da Serra – Cremalheira Paranapiacaba", "MRS Logística", "10,5 km de rampa", "Operacional (Fluxo Contínuo)", isTrunkAxis = true),
        RailAxisYardItem("EIXO-RUMO-02", "Ramal Mairinque-Santos via Embu-Guaçu", "Rumo Logística", "Rampa Adesão (Bitola Larga)", "Ativo (Recebendo Supertrens)", isTrunkAxis = true),
        RailAxisYardItem("PATIO-FIPS-CG", "Pátio de Triagem Campo Grande", "Consórcio FIPS", "1.200 vagões/dia", "Ativo (Triagem Principal)", isTrunkAxis = false)
    )

    val defaultRailArrivals = listOf(
        TrainArrivalItem(1L, "LOC-01", "RUMO-GO-0403", "08:00", "12:00", 140, 14200.0, "Moega Subterrânea T39", "OCUPANDO_PERA"),
        TrainArrivalItem(2L, "LOC-02", "MRS-SP-1102", "04:00", "07:30", 120, 12000.0, "Moega Subterrânea T12", "CONCLUIDA"),
        TrainArrivalItem(3L, "LOC-03", "VLI-MG-0891", "13:00", "17:00", 150, 15500.0, "Moega Subterrânea T42", "EM_APROXIMACAO")
    )

    val defaultHighwaySectors = listOf(
        HighwaySectorItem("SETOR-01", "Saboó / Valongo", "SP-150 Rodovia Anchieta (km 64)", "LINHA-001 a LINHA-030", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-02", "Alemoa / Industrial", "SP-150 Via Anchieta & Marginal Alemoa", "LINHA-031 a LINHA-060", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-03", "Macuco / Ponta da Praia", "Avenida Cais & SP-150 Anchieta", "LINHA-061 a LINHA-090", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("ECOPATIO-01", "Ecopátio Regulador de Cubatão / Imigrantes", "SP-160 Rodovia dos Imigrantes (km 263)", "Triagem & Controle de Fluxo Geral", 180, "REGULANDO_PATIO", isEcopatio = true)
    )

    val defaultHighwayCargos = listOf(
        HighwayCargoItem("CRG-ROD-01", "Soja em Grãos (Exportação)", "Tombador Hidráulico", 12, isReturnCargo = false),
        HighwayCargoItem("CRG-ROD-02", "Milho (Exportação em Granel)", "Moega Rodoviária Subterrânea", 10, isReturnCargo = false),
        HighwayCargoItem("CRG-ROD-03", "Fertilizante KCl (Importação)", "Carregamento por Moega / Caçamba", 8, isReturnCargo = true),
        HighwayCargoItem("CRG-ROD-04", "Contêiner Dry 40ft (TECON)", "Reach Stacker / Portêiner", 6, isReturnCargo = false)
    )

    val defaultTruckAppointments = listOf(
        TruckAppointment(1L, "TRK-2026", "ABC-1234 (Rodotrem 74t)", "TransPorto S/A", "Soja em Grãos", false, 32, 37, 1, "AGENDADO"),
        TruckAppointment(2L, "TRK-2027", "XYZ-9876 (Bi-Trem 57t)", "Logística Brasil", "Milho Exportação", false, 38, 42, 1, "AGENDADO"),
        TruckAppointment(3L, "TRK-2028", "KKL-5544 (Carreta Baú)", "Santos Cargas", "Fertilizantes Importação", true, 44, 48, 2, "CONCLUIDO")
    )

    val defaultRegisteredTrucks = listOf(
        RegisteredTruck("TRK-2026", "ABC-1234", "Rodotrem 74t", "TransPorto S/A", "Carlos Eduardo Silva", "DISPONIVEL"),
        RegisteredTruck("TRK-2027", "XYZ-9876", "Bi-Trem 57t", "Logística Brasil", "Roberto Santos Alencar", "EM_TRANSITO"),
        RegisteredTruck("TRK-2028", "KKL-5544", "Carreta Baú 3 Eixos", "Santos Cargas", "Fernando Gomes Prado", "EM_DOCA")
    )
}
