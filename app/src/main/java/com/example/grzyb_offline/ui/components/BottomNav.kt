package com.example.grzyb_offline.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.grzyb_offline.ui.theme.Grzyb
import com.example.grzyb_offline.ui.theme.GrzybType

enum class Tab(val label: String, val icon: ImageVector) {
    START("Start", Icons.Outlined.Home),
    RECOGNIZE("Rozpoznaj", Icons.Outlined.PhotoCamera),
    HISTORY("Historia", Icons.Outlined.History),
}


@Composable
fun BottomNav(selected: Tab, onSelect: (Tab) -> Unit, danger: Boolean = false) {
    val container = if (danger) Grzyb.ErrorNav else Color.White
    val divider = if (danger) Grzyb.ErrorNavDivider else Grzyb.NavDivider
    val active = if (danger) Color.White else Grzyb.Primary
    val inactive = if (danger) Color.White else Grzyb.NavInactive
    val indicator = if (danger) Grzyb.ErrorNavIndicator else Grzyb.NavIndicator

    Column {
        HorizontalDivider(thickness = 1.dp, color = divider)
        NavigationBar(containerColor = container, tonalElevation = 0.dp) {
            Tab.entries.forEach { tab ->
                val isSelected = tab == selected
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelect(tab) },
                    icon = { Icon(imageVector = tab.icon, contentDescription = null, modifier = Modifier.size(22.dp)) },
                    label = {
                        Text(
                            text = tab.label,
                            style = if (isSelected) GrzybType.CaptionBold else GrzybType.Caption,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = active,
                        selectedTextColor = active,
                        unselectedIconColor = inactive,
                        unselectedTextColor = inactive,
                        indicatorColor = indicator,
                    ),
                )
            }
        }
    }
}
