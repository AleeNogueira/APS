package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.AppHeaderNavigation
import com.example.myapplication.ui.components.WagonsManagementModal
import com.example.myapplication.ui.screens.HighwayDocksScreen
import com.example.myapplication.ui.screens.HighwaySchedulesScreen
import com.example.myapplication.ui.screens.HighwaySectorsScreen
import com.example.myapplication.ui.screens.LineupScreen
import com.example.myapplication.ui.screens.PortArrivalsScreen
import com.example.myapplication.ui.screens.PortCargosScreen
import com.example.myapplication.ui.screens.PortTidesScreen
import com.example.myapplication.ui.screens.PortVesselsScreen
import com.example.myapplication.ui.screens.RailArrivalsScreen
import com.example.myapplication.ui.screens.RailAxesScreen
import com.example.myapplication.ui.screens.RailBranchesScreen
import com.example.myapplication.ui.screens.RailLocomotivesScreen
import com.example.myapplication.ui.screens.RailPeraScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost()
            }
        }
    }
}

@Composable
fun MainAppHost() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showWagonsGlobalModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppHeaderNavigation(
                onOpenWagonsModalClick = { showWagonsGlobalModal = true }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("⚓", fontSize = 18.sp) },
                    label = { Text("Lineup", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("📋", fontSize = 18.sp) },
                    label = { Text("Agendamentos", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("🛣️", fontSize = 18.sp) },
                    label = { Text("Setores", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Text("🚛", fontSize = 18.sp) },
                    label = { Text("Docas 180", fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Text("🚂", fontSize = 18.sp) },
                    label = { Text("Pera FIPS", fontWeight = if (selectedTab == 4) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    icon = { Text("🚆", fontSize = 18.sp) },
                    label = { Text("Chegadas", fontWeight = if (selectedTab == 5) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 6,
                    onClick = { selectedTab = 6 },
                    icon = { Text("🔀", fontSize = 18.sp) },
                    label = { Text("AMVs", fontWeight = if (selectedTab == 6) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 7,
                    onClick = { selectedTab = 7 },
                    icon = { Text("🏔️", fontSize = 18.sp) },
                    label = { Text("Eixos", fontWeight = if (selectedTab == 7) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 8,
                    onClick = { selectedTab = 8 },
                    icon = { Text("🚜", fontSize = 18.sp) },
                    label = { Text("Locomotivas", fontWeight = if (selectedTab == 8) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 9,
                    onClick = { selectedTab = 9 },
                    icon = { Text("🗓️", fontSize = 18.sp) },
                    label = { Text("Programação", fontWeight = if (selectedTab == 9) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 10,
                    onClick = { selectedTab = 10 },
                    icon = { Text("🚢", fontSize = 18.sp) },
                    label = { Text("Cargas", fontWeight = if (selectedTab == 10) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 11,
                    onClick = { selectedTab = 11 },
                    icon = { Text("🚤", fontSize = 18.sp) },
                    label = { Text("Frota IMO", fontWeight = if (selectedTab == 11) FontWeight.Bold else FontWeight.Normal) }
                )
                NavigationBarItem(
                    selected = selectedTab == 12,
                    onClick = { selectedTab = 12 },
                    icon = { Text("🌊", fontSize = 18.sp) },
                    label = { Text("Marés", fontWeight = if (selectedTab == 12) FontWeight.Bold else FontWeight.Normal) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> LineupScreen()
                1 -> HighwaySchedulesScreen()
                2 -> HighwaySectorsScreen()
                3 -> HighwayDocksScreen()
                4 -> RailPeraScreen()
                5 -> RailArrivalsScreen()
                6 -> RailBranchesScreen()
                7 -> RailAxesScreen()
                8 -> RailLocomotivesScreen()
                9 -> PortArrivalsScreen()
                10 -> PortCargosScreen()
                11 -> PortVesselsScreen()
                12 -> PortTidesScreen()
            }
        }

        if (showWagonsGlobalModal) {
            WagonsManagementModal(
                onDismiss = { showWagonsGlobalModal = false }
            )
        }
    }
}
