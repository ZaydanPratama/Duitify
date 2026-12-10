
package com.example.duitify.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.duitify.ui.components.localizedString

enum class BottomNavDestination {
    HOME,
    HISTORY,
    STATISTICS,
    PROFILE
}

@Composable
fun FloatingBottomNavigationBar(
    selectedDestination: BottomNavDestination,
    onDestinationSelected: (BottomNavDestination) -> Unit,
    onAddClick: () -> Unit
) {
    Box(
    modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(
            horizontal = 20.dp,
            vertical = 12.dp
        ),
    contentAlignment = Alignment.Center
) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationItem(
                    icon = Icons.Outlined.Home,
                    selected = selectedDestination == BottomNavDestination.HOME,
                    onClick = {
                        onDestinationSelected(BottomNavDestination.HOME)
                    }
                )

                NavigationItem(
                    icon = Icons.Outlined.History,
                    selected = selectedDestination == BottomNavDestination.HISTORY,
                    onClick = {
                        onDestinationSelected(BottomNavDestination.HISTORY)
                    }
                )

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .clickable(onClick = onAddClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = localizedString("Add transaction"),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                NavigationItem(
                    icon = Icons.Outlined.BarChart,
                    selected = selectedDestination == BottomNavDestination.STATISTICS,
                    onClick = {
                        onDestinationSelected(BottomNavDestination.STATISTICS)
                    }
                )

                NavigationItem(
                    icon = Icons.Outlined.PersonOutline,
                    selected = selectedDestination == BottomNavDestination.PROFILE,
                    onClick = {
                        onDestinationSelected(BottomNavDestination.PROFILE)
                    }
                )
            }
        }
    }
}

@Composable
private fun NavigationItem(
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(25.dp)
        )
    }
}
