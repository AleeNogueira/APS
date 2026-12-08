package com.example.myapplication.data.remote

import com.example.myapplication.data.model.CargoCategory
import com.example.myapplication.data.model.HighwayCargoItem
import com.example.myapplication.data.model.HighwayLine
import com.example.myapplication.data.model.HighwaySectorItem
import com.example.myapplication.data.model.LocomotiveItem
import com.example.myapplication.data.model.PortCargoCatalogItem
import com.example.myapplication.data.model.RailAxisYardItem
import com.example.myapplication.data.model.RailBranchItem
import com.example.myapplication.data.model.RailPeraState
import com.example.myapplication.data.model.RegisteredVessel
import com.example.myapplication.data.model.TideData
import com.example.myapplication.data.model.TideMeasurement
import com.example.myapplication.data.model.TideTable
import com.example.myapplication.data.model.TrainArrivalItem
import com.example.myapplication.data.model.TrainScheduleItem
import com.example.myapplication.data.model.TruckAppointment
import com.example.myapplication.data.model.WagonItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Collections
import kotlin.math.sin

/**
 * Cliente API REST do Gêmeo Digital do Porto de Santos.
 */
object BackendApiClient {

    // 1. Perfis de Carga (/api/port/cargos)
    private val mockCargosDatabase: MutableList<PortCargoCatalogItem> = Collections.synchronizedList(
        mutableListOf(
            PortCargoCatalogItem("CRG-01", "Soja em Grãos (Exportação)", "↑ Carga", 25000.0, CargoCategory.SOLIDOS_VEGETAIS),
            PortCargoCatalogItem("CRG-02", "Milho (Exportação)", "↑ Carga", 22000.0, CargoCategory.SOLIDOS_VEGETAIS),
            PortCargoCatalogItem("CRG-03", "Açúcar VHP (Exportação em Granel)", "↑ Carga", 20000.0, CargoCategory.SOLIDOS_VEGETAIS),
            PortCargoCatalogItem("CRG-04", "Trigo (Importação)", "↓ Descarga", 12000.0, CargoCategory.SOLIDOS_VEGETAIS),
            PortCargoCatalogItem("CRG-05", "Fertilizantes NPK (Importação)", "↓ Descarga", 10000.0, CargoCategory.SOLIDOS_MINERAIS),
            PortCargoCatalogItem("CRG-06", "Contêineres Reefer & Dry (TECON)", "↓↑ Descarga & Carga", 18000.0, CargoCategory.CONTEINERES),
            PortCargoCatalogItem("CRG-07", "Celulose em Fardos", "↑ Carga", 15000.0, CargoCategory.CELULOSE),
            PortCargoCatalogItem("CRG-08", "Óleo Vegetal & Etanol (Granel Líquido)", "↓↑ Descarga & Carga", 14000.0, CargoCategory.LIQUIDOS),
            PortCargoCatalogItem("CRG-09", "Suco de Laranja Concentrado (FCOJ)", "↑ Carga", 8000.0, CargoCategory.SUCOS),
            PortCargoCatalogItem("CRG-10", "Carga Geral & Equipamentos Eólicos", "↓↑ Descarga & Carga", 6000.0, CargoCategory.CARGA_GERAL),
            PortCargoCatalogItem("CRG-11", "Navios de Cruzeiro & Passageiros (Concais)", "↓↑ Descarga & Carga", 2500.0, CargoCategory.PASSAGEIROS),
            PortCargoCatalogItem("CRG-12", "Apoio Marítimo & Subsea Offshore", "↓↑ Descarga & Carga", 4000.0, CargoCategory.OFFSHORE)
        )
    )

    // 2. Frota de Navios Mercantes (/api/port/vessels)
    private val mockVesselsDatabase: MutableList<RegisteredVessel> = Collections.synchronizedList(
        generateMockVessels()
    )

    // 3. Tábuas de Marés Astronômicas (/api/port/tides/*)
    private val mockTideTablesDatabase: MutableList<TideTable> = Collections.synchronizedList(
        generateMockTideTables()
    )

    // 4. Ramais & Moegas da Pera Ferroviária FIPS (/api/rail/branches - RF011)
    private val mockRailBranchesDatabase: MutableList<RailBranchItem> = Collections.synchronizedList(
        mutableListOf(
            RailBranchItem("RAMAL-01", "AMV-12", "Terminal T39 – Corredor de Exportação", "Outeirinhos • Grãos Vegetais", 320, isAmvActive = true),
            RailBranchItem("RAMAL-02", "AMV-24", "Eldorado Celulose – Moega Subterrânea T12", "Ponta da Praia • Celulose & Papel", 280, isAmvActive = true),
            RailBranchItem("RAMAL-03", "AMV-58", "Cofco Agrícola – Terminal Graneleiro T42", "Outeirinhos • Sul", 350, isAmvActive = true),
            RailBranchItem("RAMAL-04", "AMV-73", "Terminais T16/T17 – Corredor Leste", "Macuco • Fertilizantes & Granéis", 240, isAmvActive = false),
            RailBranchItem("RAMAL-05", "AMV-90", "Pátio C6 – Padrão Manobras FIPS", "Pátio C6 • Triagem", 450, isAmvActive = true),
            RailBranchItem("RAMAL-06", "AMV-102", "Terminal TEAG – Açúcar & Granéis Vegetais", "Outeirinhos • Açúcar VHP", 300, isAmvActive = true),
            RailBranchItem("RAMAL-07", "AMV-115", "Pátio Cordeirinho – Pera de Retorno", "Cordeirinho • Manobras", 400, isAmvActive = false),
            RailBranchItem("RAMAL-08", "AMV-126", "Terminal TGG – Terminal de Grãos do Guarujá", "Margem Esquerda • Guarujá", 380, isAmvActive = true)
        )
    )

    // 5. Eixos-Tronco da Serra e Pátios de Triagem (/api/rail/axes-yards - RF012)
    private val mockRailAxesYards: List<RailAxisYardItem> = listOf(
        RailAxisYardItem("EIXO-MRS-01", "Descida da Serra – Cremalheira Paranapiacaba", "MRS Logística", "10,5 km de rampa (Cremalheira)", "Operacional (Fluxo Contínuo)", isTrunkAxis = true),
        RailAxisYardItem("EIXO-RUMO-02", "Ramal Mairinque-Santos via Embu-Guaçu", "Rumo Logística", "Rampa Adesão (Bitola Larga)", "Ativo (Recebendo Supertrens)", isTrunkAxis = true),
        RailAxisYardItem("PATIO-FIPS-CG", "Pátio de Triagem Campo Grande", "Consórcio FIPS", "1.200 vagões/dia (18 linhas)", "Ativo (Triagem Principal)", isTrunkAxis = false),
        RailAxisYardItem("PATIO-FIPS-AR", "Pátio de Manobra Areais / Cubatão", "Consórcio FIPS", "800 vagões/dia (12 linhas)", "Ativo (Formação Composições)", isTrunkAxis = false),
        RailAxisYardItem("PATIO-FIPS-OT", "Anel da Pera Ferroviária de Outeirinhos", "Consórcio FIPS", "Anel Contínuo 2,4 km (24 AMVs)", "Ativo (Alimentando Moegas)", isTrunkAxis = false),
        RailAxisYardItem("PATIO-FIPS-CZ", "Pátio Ferroviário Conceiçãozinha / Guarujá", "Consórcio FIPS", "600 vagões/dia (Margem Esquerda)", "Ativo (Margem Esquerda)", isTrunkAxis = false)
    )

    // 6. Repositório de Vagões (/api/rail/wagons - RF014)
    private val mockWagonsDatabase: MutableList<WagonItem> = Collections.synchronizedList(
        generateMockWagons()
    )

    // 7. Frota de Locomotivas (/api/rail/locomotives - RF013)
    private val mockLocomotivesDatabase: MutableList<LocomotiveItem> = Collections.synchronizedList(
        generateMockLocomotives()
    )

    // 8. Programação de Chegada de Trens/Locomotivas (/api/rail/arrivals - RF016)
    private val mockRailArrivalsDatabase: MutableList<TrainArrivalItem> = Collections.synchronizedList(
        mutableListOf(
            TrainArrivalItem(1L, "LOC-01", "RUMO-GO-0403", "08:00", "12:00", 140, 14200.0, "Moega Subterrânea T39 – Corredor Exportação", "OCUPANDO_PERA"),
            TrainArrivalItem(2L, "LOC-02", "MRS-SP-1102", "04:00", "07:30", 120, 12000.0, "Moega Subterrânea T12 – Ponta da Praia", "CONCLUIDA"),
            TrainArrivalItem(3L, "LOC-03", "VLI-MG-0891", "13:00", "17:00", 150, 15500.0, "Moega Subterrânea T42 – Grãos Sul", "EM_APROXIMACAO"),
            TrainArrivalItem(4L, "LOC-04", "MRS-SP-2204", "18:00", "21:00", 100, 9800.0, "Moega Subterrânea T15 – Celulose", "PROGRAMADA"),
            TrainArrivalItem(5L, "LOC-05", "RUMO-MT-0955", "22:00", "03:00", 160, 16200.0, "Moega Subterrânea T39 – Corredor Exportação", "PROGRAMADA")
        )
    )

    // 9. Cadastro das 180 Docas e Gates Rodoviários (/api/highway/lines - RF018)
    private val mockHighwayLinesDatabase: List<HighwayLine> = generateMockHighwayLines()

    // 10. Setores Logísticos e Ecopátio Regulador (/api/highway/sectors - RF019)
    private val mockHighwaySectorsDatabase: List<HighwaySectorItem> = listOf(
        HighwaySectorItem("SETOR-01", "Saboó / Valongo", "SP-150 Rodovia Anchieta (km 64)", "LINHA-001 a LINHA-030", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-02", "Alemoa / Industrial", "SP-150 Via Anchieta & Marginal Alemoa", "LINHA-031 a LINHA-060", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-03", "Macuco / Ponta da Praia", "Avenida Cais & SP-150 Anchieta", "LINHA-061 a LINHA-090", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-04", "Outeirinhos / Corredor Exportação", "Avenida Portuária & Perimetral", "LINHA-091 a LINHA-120", 30, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-05", "Celulose & Papel / Ponta da Praia", "Perimetral Direita", "LINHA-121 a LINHA-140", 20, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("SETOR-06", "Margem Esquerda (Guarujá)", "SP-055 Rodovia Cônego Domênico Rangoni", "LINHA-141 a LINHA-180", 40, "OPERANDO_NORMAL", isEcopatio = false),
        HighwaySectorItem("ECOPATIO-01", "Ecopátio Regulador de Cubatão / Imigrantes", "SP-160 Rodovia dos Imigrantes (km 263)", "Triagem & Controle de Fluxo Geral", 180, "REGULANDO_PATIO", isEcopatio = true)
    )

    // 11. Programação de Agendamentos Rodoviários nas Docas (/api/highway/schedules - RF021)
    private val mockTruckAppointmentsDatabase: MutableList<TruckAppointment> = Collections.synchronizedList(
        mutableListOf(
            TruckAppointment(1L, "TRK-2026", "ABC-1234 (Rodotrem 74t)", "TransPorto S/A", "Soja em Grãos", false, 32, 37, 1, "AGENDADO"),
            TruckAppointment(2L, "TRK-2027", "XYZ-9876 (Bi-Trem 57t)", "Logística Brasil", "Milho Exportação", false, 38, 42, 1, "AGENDADO"),
            TruckAppointment(3L, "TRK-2028", "KKL-5544 (Carreta Baú)", "Santos Cargas", "Fertilizantes Importação", true, 44, 48, 2, "CONCLUIDO"),
            TruckAppointment(4L, "TRK-2029", "FGT-3321 (Rodotrem 74t)", "Rondonópolis Logística", "Farelo de Soja", false, 28, 34, 3, "AGENDADO"),
            TruckAppointment(5L, "TRK-2030", "MER-8899 (Carreta Sider)", "Eldorado Transportes", "Celulose em Fardos", true, 40, 46, 121, "EM_DESCARGA")
        )
    )

    // 12. Catálogo de Cargas Rodoviárias (/api/highway/cargos - RF021 / RN018)
    private val mockHighwayCargosDatabase: MutableList<HighwayCargoItem> = Collections.synchronizedList(
        mutableListOf(
            HighwayCargoItem("CRG-ROD-01", "Soja em Grãos (Exportação)", "Tombador Hidráulico", 12, isReturnCargo = false),
            HighwayCargoItem("CRG-ROD-02", "Milho (Exportação em Granel)", "Moega Rodoviária Subterrânea", 10, isReturnCargo = false),
            HighwayCargoItem("CRG-ROD-03", "Fertilizante KCl (Importação)", "Carregamento por Moega / Caçamba", 8, isReturnCargo = true),
            HighwayCargoItem("CRG-ROD-04", "Contêiner Dry 40ft (TECON)", "Reach Stacker / Portêiner", 6, isReturnCargo = false),
            HighwayCargoItem("CRG-ROD-05", "Contêiner Reefer 40ft (Refrigerado)", "Reach Stacker + Tomada Reefer", 6, isReturnCargo = false),
            HighwayCargoItem("CRG-ROD-06", "Açúcar VHP Ensacado", "Empilhadeira / Esteira Rolante", 14, isReturnCargo = false),
            HighwayCargoItem("CRG-ROD-07", "Celulose em Fardos", "Carregamento Lateral Sider", 8, isReturnCargo = true),
            HighwayCargoItem("CRG-ROD-08", "Sucos Cítricos (FCOJ - Granel)", "Braço de Carregamento Inox", 10, isReturnCargo = true)
        )
    )

    // 13. Cronograma Diário de Trens (/api/rail/pera/state)
    private val mockDailyTrains: List<TrainScheduleItem> = listOf(
        TrainScheduleItem(1L, "RUMO-GO-0403", "Milho Exportação", "08:00", "12:00", 8, 12, 140, 14200.0, "Eixo 2: Rumo Mairinque", "Moega Subterrânea T39", isFullTrain = true),
        TrainScheduleItem(2L, "MRS-SP-1102", "Açúcar VHP", "04:00", "07:30", 4, 7, 120, 12000.0, "Eixo 1: MRS Cremalheira", "Moega Subterrânea T12", isFullTrain = true),
        TrainScheduleItem(3L, "VLI-MG-0891", "Soja em Grãos", "13:00", "17:00", 13, 17, 150, 15500.0, "Eixo 2: Rumo Mairinque", "Moega Subterrânea T42", isFullTrain = true),
        TrainScheduleItem(4L, "MRS-SP-2204", "Celulose em Fardos", "18:00", "21:00", 18, 21, 100, 9800.0, "Eixo 1: MRS Cremalheira", "Moega Subterrânea T15", isFullTrain = true),
        TrainScheduleItem(5L, "RUMO-MT-0955", "Farelo de Soja", "22:00", "03:00", 22, 3, 160, 16200.0, "Eixo 2: Rumo Mairinque", "Moega Subterrânea T39", isFullTrain = true),
        TrainScheduleItem(6L, "VLI-SP-0105", "Vagões Vazios de Fertilizantes", "00:00", "03:30", 0, 3, 80, 2400.0, "Eixo 1: MRS Cremalheira", "Moega Subterrânea T08", isFullTrain = false)
    )

    init {
        mockTideTablesDatabase.find { it.isActive }?.let { active ->
            TideData.setActiveTable(active)
        }
    }

    private fun generateMockHighwayLines(): List<HighwayLine> {
        val sectors = listOf(
            "Saboó / Valongo",
            "Macuco / Ponta da Praia",
            "Alemoa / Industrial",
            "Margem Esquerda (Guarujá)",
            "Ecopátio Cubatão / Triagem"
        )

        val profiles = listOf(
            "Granéis Sólidos Vegetais (Soja/Milho)",
            "Contêineres Full / Reefer",
            "Líquidos, Óleos & Químicos",
            "Celulose em Fardos & Papel",
            "Fertilizantes & Granéis Minerais",
            "Carga Geral & Projetos Especializados"
        )

        val list = mutableListOf<HighwayLine>()
        for (i in 1..180) {
            val code = "LINHA-%03d".format(i)
            val sector = sectors[(i - 1) % sectors.size]
            val cargo = profiles[(i - 1) % profiles.size]
            val monthTrucks = 18 + ((i * 13 + i * 7) % 75)

            list.add(
                HighwayLine(
                    lineNumber = i,
                    lineCode = code,
                    sectorName = sector,
                    cargoProfile = cargo,
                    totalAppointmentsMonth = monthTrucks
                )
            )
        }
        return list
    }

    private fun generateMockWagons(): MutableList<WagonItem> {
        val list = mutableListOf<WagonItem>()

        val locoCodes = listOf("LOC-01", "LOC-02", "LOC-03", "LOC-04", "LOC-05", "LOC-06", "LOC-07", "LOC-08")
        val cargoes = listOf(
            "Soja em Grãos (Exportação)", "Milho Exportação", "Açúcar VHP", "Celulose em Fardos",
            "Fertilizantes NPK", "Óleo Vegetal", "Etanol Anidro", "Trigo Importação"
        )
        val wagonTypes = listOf("Hopper HPT", "Gôndola GND", "Prancha PR", "Tanque TQ")
        val origins = listOf("Terminal Rondonópolis (MT) – Rumo", "Pátio Campo Grande – MRS", "Terminal Araguari (MG) – VLI", "Terminal Rio Verde (GO)")
        val destinations = listOf("Moega Subterrânea T39 – Outeirinhos (Santos)", "Moega Subterrânea T12 – Ponta da Praia", "Moega Subterrânea T42 – Grãos")

        locoCodes.forEachIndexed { locoIndex, locoCode ->
            val numWagons = 7 + (locoIndex % 5)
            for (w in 1..numWagons) {
                val type = wagonTypes[w % wagonTypes.size]
                val typePrefix = when {
                    type.contains("Hopper") -> "HPT"
                    type.contains("Gôndola") -> "GND"
                    type.contains("Tanque") -> "TQ"
                    else -> "PRN"
                }
                val wagonCode = "$typePrefix-${locoCode.takeLast(2)}%02d-%03d".format(locoIndex + 1, w)
                val cargo = cargoes[(locoIndex + w) % cargoes.size]
                val origin = origins[(locoIndex + w) % origins.size]
                val dest = destinations[(locoIndex + w) % destinations.size]

                list.add(
                    WagonItem(
                        wagonCode = wagonCode,
                        locomotiveCode = locoCode,
                        productCargo = cargo,
                        capacityTons = 105.0,
                        wagonType = type,
                        originTerminal = origin,
                        destinationTerminal = dest,
                        isLoaded = w % 4 != 0
                    )
                )
            }
        }

        return list
    }

    private fun generateMockLocomotives(): MutableList<LocomotiveItem> {
        val list = mutableListOf<LocomotiveItem>()

        val rawLocos = listOf(
            Triple("LOC-01", "Wabtec ES44ACi", "4.500 HP" to "MRS Logística"),
            Triple("LOC-02", "Stadler He 4/4 Cremalheira", "5.000 kW" to "MRS Logística"),
            Triple("LOC-03", "GE AC44i Heavy Haul", "4.400 HP" to "Rumo Logística"),
            Triple("LOC-04", "EMD SD70ACe", "4.300 HP" to "VLI Multimodal"),
            Triple("LOC-05", "Wabtec Evolution Series", "4.500 HP" to "Rumo Logística"),
            Triple("LOC-06", "GE C30-7 Bipolar", "3.000 HP" to "Consórcio FIPS"),
            Triple("LOC-07", "EMD GT38AC", "3.800 HP" to "MRS Logística"),
            Triple("LOC-08", "Stadler Cremalheira II", "5.000 kW" to "MRS Logística")
        )

        rawLocos.forEach { (code, model, powerOp) ->
            val (powerHp, operator) = powerOp
            val locoWagons = mockWagonsDatabase.filter { it.locomotiveCode == code }

            list.add(
                LocomotiveItem(
                    code = code,
                    model = model,
                    powerHp = powerHp,
                    operator = operator,
                    coupledWagonsCount = locoWagons.size,
                    coupledWagons = locoWagons
                )
            )
        }

        return list
    }

    private fun generateMockVessels(): MutableList<RegisteredVessel> {
        val vesselClasses = listOf(
            "Panamax Graneleiro", "Kamsarmax Bulk Carrier", "Capesize Bulk Carrier",
            "Post-Panamax Contêineres", "Aframax Petroleiro", "Suezmax Tanque",
            "Navio de Cruzeiro", "Apoio Offshore (PSV)"
        )

        val prefixes = listOf("MV", "MS", "MT", "CMA CGM", "Maersk", "MSC", "Hapag-Lloyd", "ONE", "COSCO", "Evergreen", "Pacific", "Oceanic")
        val vesselNames = listOf(
            "Santos Express", "Atlantic Star", "Paranaguá Glory", "Vanguard Titan", "Amazon Horizon",
            "Pacifica Leader", "Cap San Lorenzo", "Meridian Pioneer", "Polaris Victory", "Navegante I",
            "Suape Fortune", "Itaqui Monarch", "Rio Breeze", "Guanabara Star", "Brazuca Giant"
        )

        val imports = listOf("Trigo Importação", "Fertilizantes NPK", "Contêineres Dry", "Óleo Cruto", "Bauxita", "Cloreto de Potássio")
        val exports = listOf("Soja em Grãos", "Milho Exportação", "Açúcar VHP", "Fardos de Celulose", "Suco de Laranja (FCOJ)", "Etanol")

        val list = mutableListOf<RegisteredVessel>()

        for (i in 1..153) {
            val imoNum = 9800000 + i * 3 + (i % 7)
            val imoCode = "IMO-%07d".format(imoNum)
            val vesselClass = vesselClasses[(i - 1) % vesselClasses.size]
            val prefix = prefixes[(i - 1) % prefixes.size]
            val name = vesselNames[(i - 1) % vesselNames.size]
            val shipName = "$prefix $name ${if (i > 15) i else ""}".trim()

            val maxDraft = 10.5 + ((i * 3) % 45) * 0.1
            val standardTonnage = 25000.0 + ((i * 1700) % 55000)
            val importCargo = imports[(i - 1) % imports.size]
            val exportCargo = exports[(i - 1) % exports.size]

            list.add(
                RegisteredVessel(
                    imoCode = imoCode,
                    shipName = shipName,
                    vesselClass = vesselClass,
                    maxDraft = Math.round(maxDraft * 10.0) / 10.0,
                    standardTonnage = Math.round(standardTonnage * 10.0) / 10.0,
                    typicalImportCargo = importCargo,
                    typicalExportCargo = exportCargo
                )
            )
        }
        return list
    }

    private fun generateMockTideTables(): MutableList<TideTable> {
        val tables = mutableListOf<TideTable>()

        val months = listOf(
            Pair(1L, "Novembro / 2026"),
            Pair(2L, "Setembro / 2026"),
            Pair(3L, "Junho / 2026")
        )

        var measurementIdCounter = 1L

        months.forEachIndexed { monthIndex, (tableId, monthKey) ->
            val isActive = monthIndex == 0
            val measurementsList = mutableListOf<TideMeasurement>()
            val phaseShift = monthIndex * 2.5

            for (day in 1..30) {
                for (slot in 0 until 48) {
                    val timeInHours = slot * 0.5
                    val dayPhase = (day - 1 + phaseShift) * (2 * Math.PI / 14.76)
                    val tideOscillation = sin(2 * Math.PI * timeInHours / 12.42)
                    val amplitude = 1.25 + 0.75 * sin(dayPhase)
                    val baseLevel = 2.15

                    var height = baseLevel + amplitude * tideOscillation
                    if (monthIndex == 0 && (day in 7..9 || day in 21..23) && slot in 18..28) {
                        height -= 1.4
                    }

                    height = (Math.round(height * 100.0) / 100.0).coerceAtLeast(0.3)

                    measurementsList.add(
                        TideMeasurement(
                            id = measurementIdCounter++,
                            dayNumber = day,
                            timeSlot = slot,
                            height = height
                        )
                    )
                }
            }

            tables.add(
                TideTable(
                    id = tableId,
                    monthKey = monthKey,
                    isActive = isActive,
                    measurements = measurementsList
                )
            )
        }

        return tables
    }

    // --- ENDPOINTS /api/port/cargos ---

    suspend fun fetchPortCargos(): List<PortCargoCatalogItem> = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockCargosDatabase) { mockCargosDatabase.toList() }
    }

    suspend fun addPortCargo(item: PortCargoCatalogItem): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockCargosDatabase) {
            if (mockCargosDatabase.any { it.productCode.equals(item.productCode, ignoreCase = true) }) {
                throw IllegalArgumentException("Já existe um produto cadastrado com o código ${item.productCode}.")
            }
            mockCargosDatabase.add(item)
            true
        }
    }

    suspend fun updatePortCargo(item: PortCargoCatalogItem): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockCargosDatabase) {
            val idx = mockCargosDatabase.indexOfFirst { it.productCode.equals(item.productCode, ignoreCase = true) }
            if (idx == -1) {
                throw NoSuchElementException("Produto ${item.productCode} não foi encontrado para atualização.")
            }
            mockCargosDatabase[idx] = item
            true
        }
    }

    suspend fun deletePortCargo(productCode: String): Boolean = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockCargosDatabase) {
            val removed = mockCargosDatabase.removeIf { it.productCode.equals(productCode, ignoreCase = true) }
            if (!removed) {
                throw NoSuchElementException("Produto $productCode não encontrado.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/port/vessels (RF007 / RN007) ---

    suspend fun fetchRegisteredVessels(): List<RegisteredVessel> = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockVesselsDatabase) { mockVesselsDatabase.toList() }
    }

    suspend fun addRegisteredVessel(vessel: RegisteredVessel): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockVesselsDatabase) {
            if (mockVesselsDatabase.any { it.imoCode.equals(vessel.imoCode, ignoreCase = true) }) {
                throw IllegalArgumentException("RN007: Já existe um navio registrado com o Código IMO ${vessel.imoCode}.")
            }
            mockVesselsDatabase.add(0, vessel)
            true
        }
    }

    suspend fun updateRegisteredVessel(vessel: RegisteredVessel): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockVesselsDatabase) {
            val idx = mockVesselsDatabase.indexOfFirst { it.imoCode.equals(vessel.imoCode, ignoreCase = true) }
            if (idx == -1) {
                throw NoSuchElementException("Navio com IMO ${vessel.imoCode} não foi encontrado no cadastro.")
            }
            mockVesselsDatabase[idx] = vessel
            true
        }
    }

    suspend fun deleteRegisteredVessel(imoCode: String): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockVesselsDatabase) {
            val removed = mockVesselsDatabase.removeIf { it.imoCode.equals(imoCode, ignoreCase = true) }
            if (!removed) {
                throw NoSuchElementException("Navio com Código IMO $imoCode não encontrado no servidor.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/port/tides/* (RF008 / RN002 / RN008) ---

    suspend fun fetchTideTables(): List<TideTable> = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockTideTablesDatabase) { mockTideTablesDatabase.toList() }
    }

    suspend fun activateTideTable(tableId: Long): TideTable = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockTideTablesDatabase) {
            val targetIdx = mockTideTablesDatabase.indexOfFirst { it.id == tableId }
            if (targetIdx == -1) {
                throw NoSuchElementException("Tábua de Marés não encontrada para o ID $tableId.")
            }

            for (i in mockTideTablesDatabase.indices) {
                val table = mockTideTablesDatabase[i]
                val isTarget = table.id == tableId
                mockTideTablesDatabase[i] = table.copy(isActive = isTarget)
            }

            val activatedTable = mockTideTablesDatabase[targetIdx]
            TideData.setActiveTable(activatedTable)
            activatedTable
        }
    }

    // --- ENDPOINTS /api/rail/* (RF010 / RF011 / RF012 / RF013 / RF014 / RF016) ---

    suspend fun fetchRailPeraState(date: String, hour: Int): RailPeraState = withContext(Dispatchers.IO) {
        delay(150)
        val activeTrain = mockDailyTrains.find { train ->
            if (train.arrivalHour <= train.departureHour) {
                hour in train.arrivalHour..train.departureHour
            } else {
                hour >= train.arrivalHour || hour <= train.departureHour
            }
        }

        synchronized(mockRailBranchesDatabase) {
            RailPeraState(
                date = date,
                hour = hour,
                activeTrain = activeTrain,
                dailyTrains = mockDailyTrains,
                branches = mockRailBranchesDatabase.toList()
            )
        }
    }

    suspend fun fetchRailBranches(): List<RailBranchItem> = withContext(Dispatchers.IO) {
        delay(100)
        synchronized(mockRailBranchesDatabase) { mockRailBranchesDatabase.toList() }
    }

    suspend fun patchAmvState(amvCode: String, isAmvActive: Boolean): RailBranchItem = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockRailBranchesDatabase) {
            val idx = mockRailBranchesDatabase.indexOfFirst { it.amvCode.equals(amvCode, ignoreCase = true) }
            if (idx == -1) {
                throw NoSuchElementException("Chave AMV $amvCode não encontrada no servidor.")
            }

            val updated = mockRailBranchesDatabase[idx].copy(isAmvActive = isAmvActive)
            mockRailBranchesDatabase[idx] = updated
            updated
        }
    }

    suspend fun fetchRailAxesYards(): List<RailAxisYardItem> = withContext(Dispatchers.IO) {
        delay(150)
        mockRailAxesYards
    }

    // --- ENDPOINTS /api/rail/locomotives (RF013) ---

    suspend fun fetchLocomotives(): List<LocomotiveItem> = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockLocomotivesDatabase) {
            mockLocomotivesDatabase.map { loco ->
                val wagons = mockWagonsDatabase.filter { it.locomotiveCode.equals(loco.code, ignoreCase = true) }
                loco.copy(
                    coupledWagonsCount = wagons.size,
                    coupledWagons = wagons
                )
            }
        }
    }

    suspend fun addLocomotive(item: LocomotiveItem): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockLocomotivesDatabase) {
            if (mockLocomotivesDatabase.any { it.code.equals(item.code, ignoreCase = true) }) {
                throw IllegalArgumentException("Já existe uma locomotiva cadastrada com o código ${item.code}.")
            }
            mockLocomotivesDatabase.add(0, item)
            true
        }
    }

    suspend fun updateLocomotive(item: LocomotiveItem): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockLocomotivesDatabase) {
            val idx = mockLocomotivesDatabase.indexOfFirst { it.code.equals(item.code, ignoreCase = true) }
            if (idx == -1) {
                throw NoSuchElementException("Locomotiva ${item.code} não foi encontrada no servidor.")
            }
            mockLocomotivesDatabase[idx] = item
            true
        }
    }

    suspend fun deleteLocomotive(code: String): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockLocomotivesDatabase) {
            val removed = mockLocomotivesDatabase.removeIf { it.code.equals(code, ignoreCase = true) }
            if (!removed) {
                throw NoSuchElementException("Locomotiva com código $code não encontrada.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/rail/wagons (RF014) ---

    suspend fun fetchWagons(locomotiveCode: String? = null): List<WagonItem> = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockWagonsDatabase) {
            if (locomotiveCode.isNullOrBlank()) {
                mockWagonsDatabase.toList()
            } else {
                mockWagonsDatabase.filter { it.locomotiveCode.equals(locomotiveCode, ignoreCase = true) }
            }
        }
    }

    suspend fun addWagon(item: WagonItem): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockWagonsDatabase) {
            if (mockWagonsDatabase.any { it.wagonCode.equals(item.wagonCode, ignoreCase = true) }) {
                throw IllegalArgumentException("Já existe um vagão cadastrado com o código ${item.wagonCode}.")
            }
            mockWagonsDatabase.add(0, item)
            true
        }
    }

    suspend fun deleteWagon(wagonCode: String): Boolean = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockWagonsDatabase) {
            val removed = mockWagonsDatabase.removeIf { it.wagonCode.equals(wagonCode, ignoreCase = true) }
            if (!removed) {
                throw NoSuchElementException("Vagão $wagonCode não encontrado no servidor.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/rail/arrivals (RF016) ---

    suspend fun fetchRailArrivals(): List<TrainArrivalItem> = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockRailArrivalsDatabase) { mockRailArrivalsDatabase.toList() }
    }

    suspend fun addRailArrival(item: TrainArrivalItem): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockRailArrivalsDatabase) {
            mockRailArrivalsDatabase.add(0, item)
            true
        }
    }

    suspend fun updateRailArrival(item: TrainArrivalItem): Boolean = withContext(Dispatchers.IO) {
        delay(250)
        synchronized(mockRailArrivalsDatabase) {
            val idx = mockRailArrivalsDatabase.indexOfFirst { it.id == item.id }
            if (idx == -1) {
                throw NoSuchElementException("Chegada com ID ${item.id} não encontrada.")
            }
            mockRailArrivalsDatabase[idx] = item
            true
        }
    }

    suspend fun deleteRailArrival(id: Long): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockRailArrivalsDatabase) {
            val removed = mockRailArrivalsDatabase.removeIf { it.id == id }
            if (!removed) {
                throw NoSuchElementException("Chegada com ID $id não encontrada.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/highway/* (RF018 / RF019 / RF021) ---

    suspend fun fetchHighwayLines(): List<HighwayLine> = withContext(Dispatchers.IO) {
        delay(150)
        mockHighwayLinesDatabase
    }

    suspend fun fetchHighwaySectors(): List<HighwaySectorItem> = withContext(Dispatchers.IO) {
        delay(150)
        mockHighwaySectorsDatabase
    }

    suspend fun fetchTruckAppointments(): List<TruckAppointment> = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockTruckAppointmentsDatabase) { mockTruckAppointmentsDatabase.toList() }
    }

    suspend fun addTruckAppointment(item: TruckAppointment): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockTruckAppointmentsDatabase) {
            val hasConflict = mockTruckAppointmentsDatabase.any {
                it.lineNumber == item.lineNumber && it.hasOverlap(item.startSlot, item.endSlot)
            }
            if (hasConflict) {
                throw IllegalStateException("RN017: Conflito de agendamento na LINHA-%03d para o intervalo informado!".format(item.lineNumber))
            }
            mockTruckAppointmentsDatabase.add(0, item)
            true
        }
    }

    suspend fun updateTruckAppointment(item: TruckAppointment): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockTruckAppointmentsDatabase) {
            val idx = mockTruckAppointmentsDatabase.indexOfFirst { it.id == item.id }
            if (idx == -1) {
                throw NoSuchElementException("Agendamento com ID ${item.id} não encontrado.")
            }

            val hasConflict = mockTruckAppointmentsDatabase.any {
                it.lineNumber == item.lineNumber && it.hasOverlap(item.startSlot, item.endSlot, excludeId = item.id)
            }
            if (hasConflict) {
                throw IllegalStateException("RN017: Conflito de agendamento na LINHA-%03d para o intervalo informado!".format(item.lineNumber))
            }

            mockTruckAppointmentsDatabase[idx] = item
            true
        }
    }

    suspend fun deleteTruckAppointment(id: Long): Boolean = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockTruckAppointmentsDatabase) {
            val removed = mockTruckAppointmentsDatabase.removeIf { it.id == id }
            if (!removed) {
                throw NoSuchElementException("Agendamento com ID $id não encontrado.")
            }
            true
        }
    }

    // --- ENDPOINTS /api/highway/cargos (RF021 / RN018) ---

    suspend fun fetchHighwayCargos(): List<HighwayCargoItem> = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockHighwayCargosDatabase) { mockHighwayCargosDatabase.toList() }
    }

    suspend fun addHighwayCargo(item: HighwayCargoItem): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockHighwayCargosDatabase) {
            if (mockHighwayCargosDatabase.any { it.cargoCode.equals(item.cargoCode, ignoreCase = true) }) {
                throw IllegalArgumentException("Já existe uma carga cadastrada com o código ${item.cargoCode}.")
            }
            mockHighwayCargosDatabase.add(0, item)
            true
        }
    }

    suspend fun updateHighwayCargo(item: HighwayCargoItem): Boolean = withContext(Dispatchers.IO) {
        delay(200)
        synchronized(mockHighwayCargosDatabase) {
            val idx = mockHighwayCargosDatabase.indexOfFirst { it.cargoCode.equals(item.cargoCode, ignoreCase = true) }
            if (idx == -1) {
                throw NoSuchElementException("Carga com código ${item.cargoCode} não encontrada.")
            }
            mockHighwayCargosDatabase[idx] = item
            true
        }
    }

    suspend fun deleteHighwayCargo(cargoCode: String): Boolean = withContext(Dispatchers.IO) {
        delay(150)
        synchronized(mockHighwayCargosDatabase) {
            val removed = mockHighwayCargosDatabase.removeIf { it.cargoCode.equals(cargoCode, ignoreCase = true) }
            if (!removed) {
                throw NoSuchElementException("Carga com código $cargoCode não encontrada.")
            }
            true
        }
    }
}
