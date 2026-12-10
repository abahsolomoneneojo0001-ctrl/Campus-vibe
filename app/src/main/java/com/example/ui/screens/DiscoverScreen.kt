package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CampusViewModel
import com.example.ui.DiscoverScope
import com.example.ui.DiscoverSubTab
import com.example.ui.components.StudentCard
import com.example.ui.theme.CampusPrimary

@Composable
fun DiscoverScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val students by viewModel.discoverStudents.collectAsState()
  val currentUser by viewModel.currentUser.collectAsState()
  val discoverSubTab by viewModel.discoverSubTab.collectAsState()
  val discoverScope by viewModel.discoverScope.collectAsState()
  val searchQuery by viewModel.searchQuery.collectAsState()

  // Filter students based on tab, scope, and search
  val filteredStudents = remember(students, discoverSubTab, discoverScope, searchQuery) {
    var result = students

    // Scope filter
    result = when (discoverScope) {
      DiscoverScope.SAME_CAMPUS -> result.filter { it.distanceDesc.contains("0.") || it.distanceDesc.contains("km") }
      DiscoverScope.SAME_INSTITUTION -> result.filter { it.institution == currentUser.institution }
      DiscoverScope.SAME_CITY -> result.filter { it.city == currentUser.city }
      DiscoverScope.SAME_STATE -> result.filter { it.state == currentUser.state }
      DiscoverScope.ALL -> result
    }

    // Sub-tab filter
    result = when (discoverSubTab) {
      DiscoverSubTab.PEOPLE -> result
      DiscoverSubTab.SUGGESTED -> result.sortedByDescending { it.matchPercentage }
      DiscoverSubTab.NEARBY -> result.sortedBy { it.distanceDesc }
    }

    // Search query filter
    if (searchQuery.isNotBlank()) {
      val query = searchQuery.trim().lowercase()
      result = result.filter {
        it.name.lowercase().contains(query) ||
        it.department.lowercase().contains(query) ||
        it.handle.lowercase().contains(query) ||
        it.institution.lowercase().contains(query) ||
        it.interests.any { tag -> tag.lowercase().contains(query) }
      }
    }

    result
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .testTag("discover_screen")
  ) {
    // 1. Search Bar
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 1.dp
    ) {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { viewModel.setSearchQuery(it) },
        placeholder = { Text("Search students, majors, hobbies, handles...", fontSize = 13.sp) },
        leadingIcon = {
          Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.primary)
        },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.setSearchQuery("") }) {
              Icon(Icons.Default.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("discover_search_input")
      )
    }

    // 2. Sub-Tabs: People, Suggested Friends, Nearby
    TabRow(
      selectedTabIndex = discoverSubTab.ordinal,
      containerColor = MaterialTheme.colorScheme.surface,
      contentColor = CampusPrimary
    ) {
      DiscoverSubTab.entries.forEach { subTab ->
        val selected = discoverSubTab == subTab
        Tab(
          selected = selected,
          onClick = { viewModel.setDiscoverSubTab(subTab) },
          text = {
            Text(
              text = subTab.label,
              fontSize = 13.sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
          },
          modifier = Modifier.testTag("discover_subtab_${subTab.name}")
        )
      }
    }

    // 3. Location Scope Selector Pills Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      DiscoverScope.entries.forEach { scope ->
        val isSelected = discoverScope == scope
        FilterChip(
          selected = isSelected,
          onClick = { viewModel.setDiscoverScope(scope) },
          label = {
            Text(
              text = scope.label,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
          },
          leadingIcon = {
            Icon(
              imageVector = when (scope) {
                DiscoverScope.SAME_CAMPUS -> Icons.Default.Place
                DiscoverScope.SAME_INSTITUTION -> Icons.Default.School
                DiscoverScope.SAME_CITY -> Icons.Default.LocationCity
                DiscoverScope.SAME_STATE -> Icons.Default.Map
                DiscoverScope.ALL -> Icons.Default.Public
              },
              contentDescription = null,
              modifier = Modifier.size(14.dp)
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CampusPrimary.copy(alpha = 0.15f),
            selectedLabelColor = CampusPrimary,
            selectedLeadingIconColor = CampusPrimary
          )
        )
      }
    }

    // 4. Results Header & Count
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "${filteredStudents.size} students found",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      if (discoverSubTab == DiscoverSubTab.SUGGESTED) {
        Text(
          text = "⚡ Ranked by major & shared vibe",
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = CampusPrimary
        )
      }
    }

    // 5. Students Cards List
    if (filteredStudents.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(32.dp),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(text = "🔍", fontSize = 48.sp)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "No students match your discovery filter",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Try switching to 'All Campuses' or clear your search term.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = {
              viewModel.setDiscoverScope(DiscoverScope.ALL)
              viewModel.setSearchQuery("")
            }
          ) {
            Text("Reset Scope & Search")
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 90.dp)
      ) {
        items(
          items = filteredStudents,
          key = { it.id },
          contentType = { "student_card" }
        ) { student ->
          StudentCard(
            student = student,
            onConnectClick = {
              viewModel.toggleConnect(student.id)
              Toast.makeText(
                context,
                if (!student.isConnected) "Connection request sent to ${student.name}! 🤝" else "Disconnected from ${student.name}",
                Toast.LENGTH_SHORT
              ).show()
            },
            onFollowClick = {
              viewModel.toggleFollow(student.id)
              Toast.makeText(
                context,
                if (!student.isFollowed) "Following ${student.name} ⭐" else "Unfollowed ${student.name}",
                Toast.LENGTH_SHORT
              ).show()
            },
            onMessageClick = {
              viewModel.openChatWithStudent(student)
            }
          )
        }
      }
    }
  }
}
