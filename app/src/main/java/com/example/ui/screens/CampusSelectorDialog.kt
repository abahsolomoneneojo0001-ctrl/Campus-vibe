package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CampusViewModel
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary

private val CAMPUS_OPTIONS = listOf(
  Triple("North Lake Main Campus", "State Metropolitan University", "Metropolis · Capital State"),
  Triple("Tech Poly Central Campus", "Tech Polytechnic Institute", "Metropolis · Capital State"),
  Triple("City Arts Quad Campus", "City College of Arts", "Metro East · Capital State"),
  Triple("Oceanfront Campus", "Coastal University", "Seaside City · Coastal State"),
  Triple("Medical Sciences Annex", "Metropolitan Health Institute", "Central Metro · Capital State")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusSelectorDialog(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val currentCampus by viewModel.selectedCampus.collectAsState()

  ModalBottomSheet(
    onDismissRequest = { viewModel.setShowCampusPicker(false) },
    modifier = modifier
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 600.dp)
          .padding(horizontal = 20.dp)
          .padding(bottom = 32.dp)
      ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Switch Campus / Location 📍", fontSize = 18.sp, fontWeight = FontWeight.Bold)
          Text("Explore what's happening at other institutions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = { viewModel.setShowCampusPicker(false) }) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(
          items = CAMPUS_OPTIONS,
          key = { it.first },
          contentType = { "campus_option" }
        ) { (campusName, instName, locationDesc) ->
          val isSelected = campusName == currentCampus
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .clickable {
                viewModel.setCampus(campusName)
                viewModel.setShowCampusPicker(false)
                Toast.makeText(context, "Browsing $campusName!", Toast.LENGTH_SHORT).show()
              },
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (isSelected) CampusPrimary.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
            ),
            border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, CampusPrimary) else null
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Place,
                contentDescription = null,
                tint = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = campusName,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = instName,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = locationDesc,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
              }

              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.Check,
                  contentDescription = "Selected",
                  tint = CampusPrimary,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
}
