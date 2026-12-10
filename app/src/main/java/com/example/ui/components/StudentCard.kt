package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiscoverStudent
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor

@Composable
fun StudentCard(
  student: DiscoverStudent,
  onConnectClick: () -> Unit,
  onFollowClick: () -> Unit,
  onMessageClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .testTag("student_card_${student.id}"),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      // Top row: Avatar, Info, Match Score Badge
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
      ) {
        StudentAvatar(
          name = student.name,
          size = 56.dp,
          showOnline = true,
          showVerified = student.isVerified
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Text(
                text = student.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              if (student.isVerified) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Verified",
                  tint = VerifiedBadgeColor,
                  modifier = Modifier.size(16.dp)
                )
              }
            }

            // Match pill
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = CampusEmerald.copy(alpha = 0.12f)
            ) {
              Text(
                text = "${student.matchPercentage}% Vibe Match",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CampusEmerald,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          Text(
            text = student.handle,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(3.dp))

          Text(
            text = "${student.department} • ${student.level}",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
          )

          Text(
            text = student.institution,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Vibe status pill / quote
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(text = "✨", fontSize = 12.sp)
          Text(
            text = student.vibeStatus,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Distance & Mutual Friends
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Icon(
            imageVector = Icons.Default.NearMe,
            contentDescription = null,
            tint = CampusSecondary,
            modifier = Modifier.size(13.dp)
          )
          Text(
            text = student.distanceDesc,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = CampusSecondary
          )
        }

        if (student.mutualFriendsCount > 0) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = Icons.Default.PeopleOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(14.dp)
            )
            Text(
              text = "${student.mutualFriendsCount} mutuals",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // Interests Chips
      if (student.interests.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
        ) {
          student.interests.take(4).forEach { interest ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            ) {
              Text(
                text = interest,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
      Spacer(modifier = Modifier.height(10.dp))

      // Action Buttons: Connect, Follow, Message
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Connect Button (Primary)
        Button(
          onClick = onConnectClick,
          modifier = Modifier
            .weight(1.2f)
            .height(40.dp)
            .testTag("connect_student_${student.id}"),
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (student.isConnected) CampusEmerald else CampusPrimary
          )
        ) {
          Icon(
            imageVector = if (student.isConnected) Icons.Default.Check else Icons.Outlined.PersonAdd,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (student.isConnected) "Connected" else "Connect",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
        }

        // Message Button
        OutlinedButton(
          onClick = onMessageClick,
          modifier = Modifier
            .weight(1f)
            .height(40.dp)
            .testTag("message_student_${student.id}"),
          shape = RoundedCornerShape(12.dp)
        ) {
          Icon(
            imageVector = Icons.Outlined.ChatBubbleOutline,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text("Message", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        // Follow Button
        IconButton(
          onClick = onFollowClick,
          modifier = Modifier.size(40.dp)
        ) {
          Icon(
            imageVector = if (student.isFollowed) Icons.Default.Star else Icons.Default.StarBorder,
            contentDescription = "Follow",
            tint = if (student.isFollowed) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}
