package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.ui.EventFilter
import com.example.ui.components.EventCard
import com.example.ui.theme.CampusPrimary

@Composable
fun EventsScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val events by viewModel.events.collectAsState()
  val eventFilter by viewModel.eventFilter.collectAsState()

  val filteredEvents = remember(events, eventFilter) {
    when (eventFilter) {
      EventFilter.ALL -> events
      EventFilter.PARTIES -> events.filter { it.category.contains("Party", ignoreCase = true) || it.category.contains("Parties", ignoreCase = true) }
      EventFilter.TECH -> events.filter { it.category.contains("Tech", ignoreCase = true) || it.category.contains("Hackathon", ignoreCase = true) }
      EventFilter.SPORTS -> events.filter { it.category.contains("Sports", ignoreCase = true) || it.category.contains("Derby", ignoreCase = true) }
      EventFilter.MUSIC -> events.filter { it.category.contains("Music", ignoreCase = true) || it.category.contains("Acoustic", ignoreCase = true) }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .testTag("events_screen")
  ) {
    // Top Event Category Pills
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      EventFilter.entries.forEach { filter ->
        val isSelected = eventFilter == filter
        FilterChip(
          selected = isSelected,
          onClick = { viewModel.setEventFilter(filter) },
          label = {
            Text(
              text = filter.label,
              fontSize = 12.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
          },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CampusPrimary,
            selectedLabelColor = Color.White
          )
        )
      }
    }

    // Events List
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      items(
        items = filteredEvents,
        key = { it.id },
        contentType = { if (it.imageRes != null) "event_with_image" else "event_text" }
      ) { event ->
        EventCard(
          event = event,
          onRsvpClick = {
            viewModel.toggleEventAttendance(event.id)
            Toast.makeText(
              context,
              if (!event.isAttending) "RSVP confirmed! Added to your campus schedule." else "RSVP cancelled.",
              Toast.LENGTH_SHORT
            ).show()
          },
          onShareClick = {
            Toast.makeText(context, "Event link copied! Invite your friends.", Toast.LENGTH_SHORT).show()
          }
        )
      }
    }
  }
}
