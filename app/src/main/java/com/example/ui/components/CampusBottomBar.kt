package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.NavTab
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@Composable
fun CampusBottomBar(
  currentTab: NavTab,
  onTabSelected: (NavTab) -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 8.dp,
    shadowElevation = 8.dp
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      NavigationBar(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 640.dp)
          .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
      ) {
        // 1. HOME
        NavigationBarItem(
          selected = currentTab == NavTab.HOME,
          onClick = { onTabSelected(NavTab.HOME) },
          icon = {
            Icon(
              imageVector = if (currentTab == NavTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
              contentDescription = "Home Feed"
            )
          },
          label = {
            Text(
              "Home",
              fontSize = 10.5.sp,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              fontWeight = if (currentTab == NavTab.HOME) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("nav_home")
        )

        // 2. DISCOVER
        NavigationBarItem(
          selected = currentTab == NavTab.DISCOVER,
          onClick = { onTabSelected(NavTab.DISCOVER) },
          icon = {
            Icon(
              imageVector = if (currentTab == NavTab.DISCOVER) Icons.Filled.Explore else Icons.Outlined.Explore,
              contentDescription = "Discover Students"
            )
          },
          label = {
            Text(
              "Discover",
              fontSize = 10.5.sp,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              fontWeight = if (currentTab == NavTab.DISCOVER) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("nav_discover")
        )

        // 3. CREATE (Special Action Button)
        NavigationBarItem(
          selected = false,
          onClick = { onTabSelected(NavTab.CREATE) },
          icon = {
            Box(
              modifier = Modifier
                .size(40.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(
                  Brush.linearGradient(
                    listOf(CampusPrimary, CampusSecondary)
                  )
                ),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "Create Campus Post",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
              )
            }
          },
          label = {
            Text(
              "Create",
              fontSize = 10.5.sp,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              fontWeight = FontWeight.Bold,
              color = CampusPrimary
            )
          },
          modifier = Modifier.testTag("nav_create")
        )

        // 4. EVENTS
        NavigationBarItem(
          selected = currentTab == NavTab.EVENTS,
          onClick = { onTabSelected(NavTab.EVENTS) },
          icon = {
            Icon(
              imageVector = if (currentTab == NavTab.EVENTS) Icons.Filled.ConfirmationNumber else Icons.Outlined.ConfirmationNumber,
              contentDescription = "Campus Events"
            )
          },
          label = {
            Text(
              "Events",
              fontSize = 10.5.sp,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              fontWeight = if (currentTab == NavTab.EVENTS) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("nav_events")
        )

        // 5. PROFILE
        NavigationBarItem(
          selected = currentTab == NavTab.PROFILE,
          onClick = { onTabSelected(NavTab.PROFILE) },
          icon = {
            Icon(
              imageVector = if (currentTab == NavTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
              contentDescription = "My Student Profile"
            )
          },
          label = {
            Text(
              "Profile",
              fontSize = 10.5.sp,
              maxLines = 1,
              overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
              fontWeight = if (currentTab == NavTab.PROFILE) FontWeight.Bold else FontWeight.Normal
            )
          },
          modifier = Modifier.testTag("nav_profile")
        )
      }
    }
  }
}
