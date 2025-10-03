package com.example.travelbuddies.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CardTravel
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.travelbuddies.R

sealed class BottomNavItem(
    val route: String,
    val icon: @Composable () -> Unit,
    val label: Int
) {
    data object Home : BottomNavItem(
        route = "home",
        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
        label = R.string.home
    )
    data object TravelList : BottomNavItem(
        route = "searchScreen",
        icon = { Icon(Icons.Default.Search , contentDescription = "Search") },
        label = R.string.search_label
    )
    data object Favourites : BottomNavItem(
        route = "favouritesProposals",
        icon = { Icon(Icons.Default.FavoriteBorder , contentDescription = "Favourites") },
        label = R.string.favourites
    )
    data object BookedProposal : BottomNavItem(
        route = "bookedProposals",
        icon = { Icon(Icons.Default.CardTravel, contentDescription = "Booked") },
        label = R.string.booked
    )
    data object Profile : BottomNavItem(
        route = "myUserProfile",
        icon = { Icon(Icons.Default.PersonOutline, contentDescription = "Profile") },
        label = R.string.profile
    )
}

@Composable
fun BottomNavigationBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.TravelList,
        BottomNavItem.Favourites,
        BottomNavItem.BookedProposal,
        BottomNavItem.Profile
    )

    NavigationBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = item.icon,
                label = { Text(stringResource(item.label)) },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) }
            )
        }
    }
} 
