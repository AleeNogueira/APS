package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.navigation.Screen

/**
 * RF001 - Gaveta de Navegação Lateral (ModalNavigationDrawer Sheet Content).
 */
@Composable
fun AppDrawerContent(
    currentScreen: Screen,
    isApiOnline: Boolean,
    connectionPillText: String,
    onScreenSelected: (Screen) -> Unit,
    onOpenWagonsModalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(310.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        // 1. Cabeçalho da Gaveta com Pílula Dinâmica de Conexão (StatusPill)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp)
        ) {
            Text(
                text = "Gêmeo Digital de Santos",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = "Portos • Ferrovia • Rodovia",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // StatusPill Dinâmico
            val (pillColor, pillBg) = if (isApiOnline) {
                Color(0xFF2ECC71) to Color(0xFF2ECC71).copy(alpha = 0.2f)
            } else {
                Color(0xFFE67E22) to Color(0xFFE67E22).copy(alpha = 0.2f)
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = pillBg,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = pillColor.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
            ) {
                Text(
                    text = connectionPillText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = pillColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        HorizontalDivider()

        // 2. Itens de Menu Organizados por Grupos Operacionais
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp)
        ) {
            // Grupo PORTOS ⚓
            DrawerSectionHeader(title = "PORTOS ⚓")
            Screen.portScreens.forEach { screen ->
                DrawerItemRow(
                    screen = screen,
                    isSelected = currentScreen?.route == screen?.route,
                    onClick = { onScreenSelected(screen) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(modifier = Modifier.height(8.dp))

            // Grupo FERROVIA 🚂
            DrawerSectionHeader(title = "FERROVIA 🚂")
            Screen.railScreens.forEach { screen ->
                DrawerItemRow(
                    screen = screen,
                    isSelected = currentScreen?.route == screen?.route,
                    onClick = { onScreenSelected(screen) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp))
            Spacer(modifier = Modifier.height(8.dp))

            // Grupo RODOVIA 🚛
            DrawerSectionHeader(title = "RODOVIA 🚛")
            Screen.highwayScreens.forEach { screen ->
                DrawerItemRow(
                    screen = screen,
                    isSelected = currentScreen?.route == screen?.route,
                    onClick = { onScreenSelected(screen) }
                )
            }
        }

        HorizontalDivider()

        // 3. Atalhos Fixos no Rodapé (FooterShortcuts)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenWagonsModalClick,
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("🚃 Modal Vagões (RF014)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { onScreenSelected(Screen.Settings) },
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("⚙️ Configurações & API", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerItemRow(
    screen: Screen,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = screen.title,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        },
        selected = isSelected,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}
