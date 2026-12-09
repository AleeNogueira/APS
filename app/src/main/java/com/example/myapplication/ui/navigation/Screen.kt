package com.example.myapplication.ui.navigation

/**
 * RF001 - Estrutura de Navegação do Gêmeo Digital do Porto de Santos.
 */
sealed class Screen(
    val route: String,
    val title: String,
    val groupSubtitle: String,
    val sectionGroup: String // "PORTOS", "FERROVIA", "RODOVIA", "SISTEMA"
) {
    // Grupo PORTOS
    object Lineup : Screen("lineup", "Lineup Portuário (60 Berços)", "Porto de Santos • PORTOS", "PORTOS")
    object PortBerths : Screen("port_berths", "Cadastro e Gestão de Berços", "Porto de Santos • PORTOS", "PORTOS")
    object PortCargos : Screen("port_cargos", "Catálogo de Perfis de Carga", "Porto de Santos • PORTOS", "PORTOS")
    object PortShips : Screen("port_ships", "Catálogo de Navios e Embarcações", "Porto de Santos • PORTOS", "PORTOS")
    object PortTides : Screen("port_tides", "Tábua de Marés e Restrições", "Porto de Santos • PORTOS", "PORTOS")
    object PortArrivals : Screen("port_arrivals", "Programação de Atracações", "Porto de Santos • PORTOS", "PORTOS")

    // Grupo FERROVIA
    object RailPera : Screen("rail_pera", "Pera Ferroviária & Ramais (FIPS)", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailBranches : Screen("rail_branches", "Moegas de Descarga & AMVs", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailAxes : Screen("rail_axes", "Eixos Ferroviários & Pátios de Triagem", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailLocomotives : Screen("rail_locomotives", "Locomotivas e Frotas", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailWagons : Screen("rail_wagons", "Vagões por Composição", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailAllocation : Screen("rail_allocation", "Alocação de Vagões em Trens", "Porto de Santos • FERROVIA", "FERROVIA")
    object RailArrivals : Screen("rail_arrivals", "Chegada de Locomotivas", "Porto de Santos • FERROVIA", "FERROVIA")

    // Grupo RODOVIA
    object HighwayGantt : Screen("highway_gantt", "Gantt Rodoviário (180 Docas)", "Porto de Santos • RODOVIA", "RODOVIA")
    object HighwayDocks : Screen("highway_docks", "Docas & Gates Rodoviários", "Porto de Santos • RODOVIA", "RODOVIA")
    object HighwaySectors : Screen("highway_sectors", "Setores Logísticos & Ecopátio", "Porto de Santos • RODOVIA", "RODOVIA")
    object HighwayTrucks : Screen("highway_trucks", "Frota de Caminhões & Frotas", "Porto de Santos • RODOVIA", "RODOVIA")
    object HighwayCargos : Screen("highway_cargos", "Catálogo de Cargas Rodoviárias", "Porto de Santos • RODOVIA", "RODOVIA")
    object HighwayAppointments : Screen("highway_appointments", "Agendamentos Rodoviários", "Porto de Santos • RODOVIA", "RODOVIA")

    // Sistema
    object Settings : Screen("settings", "Configurações & Conexão Backend", "Porto de Santos • SISTEMA", "SISTEMA")

    companion object {
        val portScreens: List<Screen> get() = listOf(Lineup, PortBerths, PortCargos, PortShips, PortTides, PortArrivals)
        val railScreens: List<Screen> get() = listOf(RailPera, RailBranches, RailAxes, RailLocomotives, RailWagons, RailAllocation, RailArrivals)
        val highwayScreens: List<Screen> get() = listOf(HighwayGantt, HighwayDocks, HighwaySectors, HighwayTrucks, HighwayCargos, HighwayAppointments)
    }
}
