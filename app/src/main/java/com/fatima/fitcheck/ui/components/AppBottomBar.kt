package com.fatima.fitcheck.ui.components

import android.R.attr.contentDescription
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fatima.fitcheck.ui.theme.DarkInk
import com.fatima.fitcheck.ui.theme.Peach
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.runtime.mutableStateOf
import com.fatima.fitcheck.ui.screen.AddMenuPopup


private data class NavItem(val label: String, val icon: ImageVector)

@Composable
fun AppBottomBar(selectedIndex: Int = 0,
                 onTabSelected: (Int) -> Unit = {}) {
    val onAddItem = LocalOnAddItem.current

    val items = listOf(
        NavItem("Home", Icons.Outlined.Home),
        NavItem("Closet", Icons.Outlined.ShoppingCart),
        NavItem("Outfit", Icons.Outlined.Favorite),
        NavItem("Profile", Icons.Outlined.Person)
    )
    var menuOpen by remember { mutableStateOf(false) }

    Box(contentAlignment = Alignment.TopCenter) {
        NavigationBar(containerColor = Color.White) {
            items.forEachIndexed { index, item ->
                if (index == 2) Spacer(Modifier.width(56.dp))
                NavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { onTabSelected (index)},
                    icon = { Icon(item.icon, item.label) },
                    label = { Text(item.label, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = DarkInk,
                        selectedTextColor = DarkInk,
                        indicatorColor = Peach,
                        unselectedIconColor = DarkInk.copy(alpha = 0.5f),
                        unselectedTextColor = DarkInk.copy(alpha = 0.5f)
                    )
                )
            }
        }
        FloatingActionButton(
            modifier = Modifier.size(50.dp).offset(y = (-3).dp),
            onClick = { menuOpen = !menuOpen },
            shape = CircleShape,
            containerColor = DarkInk,
            contentColor = Color.White,
        ) {
            Icon(
            if (menuOpen) Icons.Filled.Close else Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
            )
        }
        if (menuOpen) {
            AddMenuPopup(onDismiss = { menuOpen = false }, onAddItem = onAddItem)
        }
    }
}