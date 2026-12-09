package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.data.remote.BackendConfig
import com.example.myapplication.ui.components.AppDrawerContent
import com.example.myapplication.ui.components.MainTopAppBar
import com.example.myapplication.ui.components.WagonsManagementModal
import com.example.myapplication.ui.navigation.Screen
import com.example.myapplication.ui.screens.HighwayCargosScreen
import com.example.myapplication.ui.screens.HighwayDocksScreen
import com.example.myapplication.ui.screens.HighwayGanttScreen
import com.example.myapplication.ui.screens.HighwaySchedulesScreen
import com.example.myapplication.ui.screens.HighwaySectorsScreen
import com.example.myapplication.ui.screens.HighwayTrucksScreen
import com.example.myapplication.ui.screens.LineupScreen
import com.example.myapplication.ui.screens.PortArrivalsScreen
import com.example.myapplication.ui.screens.PortBerthsScreen
import com.example.myapplication.ui.screens.PortCargosScreen
import com.example.myapplication.ui.screens.PortTidesScreen
import com.example.myapplication.ui.screens.PortVesselsScreen
import com.example.myapplication.ui.screens.RailAllocationScreen
import com.example.myapplication.ui.screens.RailArrivalsScreen
import com.example.myapplication.ui.screens.RailAxesScreen
import com.example.myapplication.ui.screens.RailBranchesScreen
import com.example.myapplication.ui.screens.RailLocomotivesScreen
import com.example.myapplication.ui.screens.RailPeraScreen
import com.example.myapplication.ui.screens.SettingsScreen
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        BackendConfig.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost()
            }
        }
    }
}

@Composable
fun MainAppHost(
    mainViewModel: MainViewModel = viewModel()
) {
    val mainUiState by mainViewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var showWagonsGlobalModal by remember { mutableStateOf(false) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                AppDrawerContent(
                    currentScreen = mainUiState.currentScreen,
                    isApiOnline = mainUiState.isApiOnline,
                    connectionPillText = mainUiState.connectionPillText,
                    onScreenSelected = { targetScreen ->
                        mainViewModel.selectScreen(targetScreen)
                        scope.launch { drawerState.close() }
                    },
                    onOpenWagonsModalClick = {
                        showWagonsGlobalModal = true
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                MainTopAppBar(
                    currentScreen = mainUiState.currentScreen,
                    isLoading = mainUiState.isLoading,
                    onOpenDrawerClick = {
                        scope.launch { drawerState.open() }
                    },
                    onRefreshClick = {
                        mainViewModel.loadAllData()
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (mainUiState.currentScreen) {
                    // Grupo PORTOS
                    Screen.Lineup -> LineupScreen()
                    Screen.PortBerths -> PortBerthsScreen()
                    Screen.PortCargos -> PortCargosScreen()
                    Screen.PortShips -> PortVesselsScreen()
                    Screen.PortTides -> PortTidesScreen()
                    Screen.PortArrivals -> PortArrivalsScreen()

                    // Grupo FERROVIA
                    Screen.RailPera -> RailPeraScreen()
                    Screen.RailBranches -> RailBranchesScreen()
                    Screen.RailAxes -> RailAxesScreen()
                    Screen.RailLocomotives, Screen.RailWagons -> RailLocomotivesScreen()
                    Screen.RailAllocation -> RailAllocationScreen()
                    Screen.RailArrivals -> RailArrivalsScreen()

                    // Grupo RODOVIA
                    Screen.HighwayGantt -> HighwayGanttScreen()
                    Screen.HighwayDocks -> HighwayDocksScreen()
                    Screen.HighwaySectors -> HighwaySectorsScreen()
                    Screen.HighwayTrucks -> HighwayTrucksScreen()
                    Screen.HighwayCargos -> HighwayCargosScreen()
                    Screen.HighwayAppointments -> HighwaySchedulesScreen()

                    // Sistema
                    Screen.Settings -> SettingsScreen(mainViewModel = mainViewModel)
                }
            }

            if (showWagonsGlobalModal) {
                WagonsManagementModal(
                    onDismiss = { showWagonsGlobalModal = false }
                )
            }
        }
    }
}
