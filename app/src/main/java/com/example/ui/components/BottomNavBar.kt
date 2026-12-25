package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import com.example.ui.theme.MuseqPurple
import com.example.ui.theme.MuseqSecondaryBg
import com.example.ui.theme.MuseqTextSecondary

import androidx.compose.material.icons.filled.VideoLibrary

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
  object Home : Screen("home", "Home", Icons.Default.Home)
  object Search : Screen("search", "Search", Icons.Default.Search)
  object YouTube : Screen("youtube", "YouTube", Icons.Default.VideoLibrary)
  object Library : Screen("library", "Library", Icons.Default.LibraryMusic)
  object Admin : Screen("admin", "Admin", Icons.Default.AdminPanelSettings)
  object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun BottomNavBar(currentRoute: String, onNavigate: (String) -> Unit, isAdmin: Boolean) {
  val items = mutableListOf(
    Screen.Home,
    Screen.Search,
    Screen.YouTube,
    Screen.Library,
  )
  if (isAdmin) {
    items.add(Screen.Admin)
  }
  items.add(Screen.Settings)

  NavigationBar(
    containerColor = MuseqSecondaryBg
  ) {
    items.forEach { screen ->
      NavigationBarItem(
        icon = { Icon(screen.icon, contentDescription = screen.title) },
        label = { Text(screen.title) },
        selected = currentRoute == screen.route,
        onClick = { onNavigate(screen.route) },
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MuseqPurple,
          unselectedIconColor = MuseqTextSecondary,
          selectedTextColor = MuseqPurple,
          unselectedTextColor = MuseqTextSecondary,
          indicatorColor = MuseqSecondaryBg
        )
      )
    }
  }
}
