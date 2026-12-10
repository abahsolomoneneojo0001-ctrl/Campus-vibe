package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.NotificationType
import com.example.ui.CampusViewModel
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CampusAmber
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val notifications by viewModel.notifications.collectAsState()

  ModalBottomSheet(
    onDismissRequest = { viewModel.setShowNotificationsSheet(false) },
    modifier = modifier.testTag("notifications_sheet")
  ) {
    Box(
      modifier = Modifier.fillMaxWidth(),
      contentAlignment = Alignment.Center
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 600.dp)
          .padding(horizontal = 16.dp)
          .padding(bottom = 32.dp)
      ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("🔔 Campus Notifications", fontSize = 18.sp, fontWeight = FontWeight.Bold)
          Surface(
            shape = CircleShape,
            color = CampusPrimary.copy(alpha = 0.15f)
          ) {
            Text(
              text = "${notifications.size} new",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = CampusPrimary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
          }
        }
        IconButton(onClick = { viewModel.setShowNotificationsSheet(false) }) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(
          items = notifications,
          key = { it.id },
          contentType = { it.type }
        ) { notif ->
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
              containerColor = if (!notif.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface
            )
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              verticalAlignment = Alignment.Top
            ) {
              Box {
                StudentAvatar(name = notif.title, size = 42.dp)
                val badgeIcon = when (notif.type) {
                  NotificationType.CONNECTION_REQUEST, NotificationType.CONNECTION_ACCEPTED -> Icons.Default.PersonAdd
                  NotificationType.EVENT_REMINDER -> Icons.Default.Event
                  NotificationType.POLL_VOTE -> Icons.Default.Poll
                  else -> Icons.Default.Notifications
                }
                val badgeColor = when (notif.type) {
                  NotificationType.CONNECTION_REQUEST -> CampusEmerald
                  NotificationType.EVENT_REMINDER -> CampusSecondary
                  NotificationType.POLL_VOTE -> CampusAmber
                  else -> CampusPrimary
                }
                Box(
                  modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(badgeColor),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(imageVector = badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(10.dp))
                }
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = notif.title,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = notif.message,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = notif.timeAgo,
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              if (notif.actionLabel != null && !notif.isRead) {
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                  onClick = {
                    viewModel.markNotificationAsRead(notif.id)
                    Toast.makeText(context, "Connection accepted! 🎉", Toast.LENGTH_SHORT).show()
                  },
                  shape = RoundedCornerShape(10.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = CampusEmerald),
                  contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                  modifier = Modifier.height(34.dp)
                ) {
                  Text(notif.actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }
    }
  }
}
}
