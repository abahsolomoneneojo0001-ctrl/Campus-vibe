package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.mock.MockStudentProfileDataSource
import com.example.data.mock.StudentProfileItem
import com.example.ui.theme.CampusAmber
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor

/**
 * A reusable Student Profile component that displays a student's name, profile picture,
 * university major, and a brief bio, using a mock data source initially.
 */
@Composable
fun StudentProfileComponent(
  modifier: Modifier = Modifier,
  initialStudent: StudentProfileItem = MockStudentProfileDataSource.sampleStudent,
  mockList: List<StudentProfileItem> = MockStudentProfileDataSource.mockStudents,
  allowSwitchingMock: Boolean = true,
  onConnectClick: ((StudentProfileItem) -> Unit)? = null,
  onMessageClick: ((StudentProfileItem) -> Unit)? = null
) {
  val context = LocalContext.current
  var currentStudentIndex by remember { mutableIntStateOf(mockList.indexOfFirst { it.id == initialStudent.id }.coerceAtLeast(0)) }
  val student = mockList.getOrElse(currentStudentIndex) { initialStudent }
  var isConnected by remember(student.id) { mutableStateOf(false) }

  Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("student_profile_component")
  ) {
    Column(
      modifier = Modifier.fillMaxWidth()
    ) {
      // 1. Header Banner Gradient with Mock Switcher
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(100.dp)
          .background(
            Brush.horizontalGradient(
              listOf(
                CampusPrimary,
                Color(0xFF6366F1),
                CampusSecondary
              )
            )
          )
      ) {
        // Tag indicating mock data source
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color.Black.copy(alpha = 0.35f),
          modifier = Modifier
            .padding(12.dp)
            .align(Alignment.TopStart)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(CampusEmerald)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Student Profile",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color.White
            )
          }
        }

        // Switch Mock Student Button (allows cycling through mock records)
        if (allowSwitchingMock && mockList.size > 1) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.Black.copy(alpha = 0.35f),
            modifier = Modifier
              .padding(12.dp)
              .align(Alignment.TopEnd)
              .clickable {
                currentStudentIndex = (currentStudentIndex + 1) % mockList.size
                isConnected = false
              }
              .testTag("switch_mock_profile_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Switch Mock Profile",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = "Next Student",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
            }
          }
        }
      }

      // 2. Main Profile Content with Animated Transitions
      AnimatedContent(
        targetState = student,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "studentProfileAnimation"
      ) { currentStudent ->
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          // Profile Picture / Avatar with Ring
          Box(
            modifier = Modifier
              .offset(y = (-44).dp)
              .size(92.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surface)
              .border(3.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
              .padding(4.dp)
              .testTag("profile_avatar_image"),
            contentAlignment = Alignment.Center
          ) {
            StudentAvatar(
              name = currentStudent.name,
              avatarKey = currentStudent.avatarKey,
              size = 80.dp,
              showVerified = currentStudent.isVerified
            )
          }

          Spacer(modifier = Modifier.height((-32).dp))

          // Student Name with Verified Badge
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = currentStudent.name,
              fontSize = 20.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("profile_student_name")
            )
            if (currentStudent.isVerified) {
              Spacer(modifier = Modifier.width(6.dp))
              Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Verified Student",
                tint = VerifiedBadgeColor,
                modifier = Modifier.size(18.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // University Major Pill (Primary Requirement)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = CampusPrimary.copy(alpha = 0.12f),
            modifier = Modifier.testTag("profile_university_major")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.School,
                contentDescription = null,
                tint = CampusPrimary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = currentStudent.universityMajor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CampusPrimary
              )
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // University Name & Academic Level
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
          ) {
            Icon(
              imageVector = Icons.Default.LocationOn,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "${currentStudent.universityName} • ${currentStudent.academicLevel}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Brief Bio Section (Primary Requirement)
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("profile_student_bio")
          ) {
            Column(
              modifier = Modifier.padding(14.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.FormatQuote,
                  contentDescription = null,
                  tint = CampusPrimary,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Bio",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = currentStudent.bio,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }

          // Interest Tags
          if (currentStudent.interests.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.Center
            ) {
              currentStudent.interests.take(3).forEach { interest ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                  modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                  Text(
                    text = "#$interest",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Action Buttons: Connect & Message
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = {
                isConnected = !isConnected
                onConnectClick?.invoke(currentStudent)
                Toast.makeText(
                  context,
                  if (isConnected) "Connected with ${currentStudent.name}! 🤝" else "Connection removed",
                  Toast.LENGTH_SHORT
                ).show()
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isConnected) CampusEmerald else CampusPrimary
              ),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 44.dp)
                .testTag("profile_connect_button")
            ) {
              Icon(
                imageVector = if (isConnected) Icons.Default.Check else Icons.Default.PersonAdd,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isConnected) "Connected" else "Connect",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
              )
            }

            OutlinedButton(
              onClick = {
                onMessageClick?.invoke(currentStudent)
                Toast.makeText(context, "Opening direct chat with ${currentStudent.name}", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 44.dp)
                .testTag("profile_message_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Chat,
                contentDescription = null,
                tint = CampusPrimary,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Message",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CampusPrimary
              )
            }
          }
        }
      }
    }
  }
}
