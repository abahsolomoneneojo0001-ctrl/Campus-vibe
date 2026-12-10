package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudentProfile
import com.example.ui.CampusViewModel
import com.example.ui.components.StudentAvatar
import com.example.ui.components.StudentProfileComponent
import com.example.ui.components.VerifiedStudentBadge
import com.example.ui.theme.CampusAmber
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

@Composable
fun ProfileScreen(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val user by viewModel.currentUser.collectAsState()
  val showEditDialog by viewModel.showEditProfileDialog.collectAsState()
  var selectedTab by remember { mutableStateOf(0) } // 0: Info & Bio, 1: Privacy & Settings, 2: Badges

  Column(
    modifier = modifier
      .fillMaxSize()
      .testTag("profile_screen")
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      // 1. Profile Header with Banner
      item {
        Box(modifier = Modifier.fillMaxWidth()) {
          // Banner Gradient
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(130.dp)
              .background(
                Brush.horizontalGradient(
                  listOf(CampusPrimary, Color(0xFF8B5CF6), CampusSecondary)
                )
              )
          )

          // Avatar overlapping banner
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
              .padding(top = 80.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Bottom
            ) {
              StudentAvatar(
                name = user.name,
                size = 84.dp,
                showVerified = user.isVerified
              )

              Button(
                onClick = { viewModel.setShowEditProfileDialog(true) },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CampusPrimary),
                modifier = Modifier.testTag("edit_profile_button")
              ) {
                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Edit Profile", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name + Handle + Verification
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = user.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              if (user.isVerified) {
                Spacer(modifier = Modifier.width(8.dp))
                VerifiedStudentBadge()
              }
            }

            Text(
              text = user.handle,
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Institution & Department
            Text(
              text = "${user.department} • ${user.level}",
              fontSize = 14.sp,
              fontWeight = FontWeight.SemiBold,
              color = CampusPrimary
            )
            Text(
              text = "${user.institution} (${user.campus})",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "📍 ${user.city}, ${user.state}",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Bio
            Text(
              text = user.bio,
              fontSize = 14.sp,
              lineHeight = 20.sp,
              color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Vibe Stats Card
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceAround
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = user.connectionsCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CampusPrimary)
                  Text(text = "Connections", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = user.postsCount.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CampusSecondary)
                  Text(text = "Campus Posts", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(text = "${user.vibePoints} pts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CampusEmerald)
                  Text(text = "Vibe Score ⚡", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        }
      }

      // 2. Profile Tabs (About & Interests, Privacy & Visibility, Badges)
      item {
        Spacer(modifier = Modifier.height(16.dp))
        TabRow(
          selectedTabIndex = selectedTab,
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = CampusPrimary
        ) {
          Tab(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            text = { Text("About & Vibe", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
          )
          Tab(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            text = { Text("Student Card", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
          )
          Tab(
            selected = selectedTab == 2,
            onClick = { selectedTab = 2 },
            text = { Text("Privacy Controls", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
          )
          Tab(
            selected = selectedTab == 3,
            onClick = { selectedTab = 3 },
            text = { Text("Campus Badges", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
          )
        }
      }

      // 3. Tab Contents
      when (selectedTab) {
        0 -> {
          // About & Vibe Tab
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              // Friendship Goal
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(text = "🤝 Looking For on Campus", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CampusPrimary)
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(text = user.friendshipPreference, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                }
              }

              // Interests
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Text(text = "✨ Interests & Passions", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CampusPrimary)
                  Spacer(modifier = Modifier.height(8.dp))
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    user.interests.forEach { tag ->
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                      ) {
                        Text(
                          text = tag,
                          fontSize = 12.sp,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                      }
                    }
                  }
                }
              }

              // Music & Sports
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎵 Favorite Music: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = user.favoriteMusic, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏀 Favorite Sports: ", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = user.favoriteSports, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  }
                }
              }
            }
          }
        }

        1 -> {
          // Student Card Profile Component Tab
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Text(
                text = "Interactive Student Profile Component",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Displays student name, profile picture, university major, and brief bio. Powered by mock student data source.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              StudentProfileComponent(
                modifier = Modifier.padding(top = 4.dp)
              )
            }
          }
        }

        2 -> {
          // Privacy Controls Tab (as explicitly requested: "Allow users to control what information is public")
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Text(
                text = "Student Privacy & Visibility Controls",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Control what information is visible to students in your institution and nearby campuses.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                  // Show department toggle
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(text = "Show Department & Major", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                      Text(text = "Visible on your public student card in Discover", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                      checked = user.showDepartment,
                      onCheckedChange = { viewModel.updateProfile(user.copy(showDepartment = it)) }
                    )
                  }

                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                  // Show level toggle
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(text = "Show Level / Academic Year", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                      Text(text = "E.g. 100L / Freshers, 300L, Postgrad", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                      checked = user.showLevel,
                      onCheckedChange = { viewModel.updateProfile(user.copy(showLevel = it)) }
                    )
                  }

                  HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                  // Show broad distance toggle
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(text = "Show Broad Campus Proximity", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                      Text(text = "Only shows approximate radius ('On Campus · 0.5 km'), never precise GPS", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                      checked = user.showDistance,
                      onCheckedChange = { viewModel.updateProfile(user.copy(showDistance = it)) }
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Text(text = "Account & Authentication", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                  Text(text = "Signed in with Google & verified institutional student ID.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                  val scope = rememberCoroutineScope()
                  val credentialManager = remember { androidx.credentials.CredentialManager.create(context) }
                  OutlinedButton(
                    onClick = {
                      signOutUser(context, credentialManager, scope) {
                        Toast.makeText(context, "Signed out successfully", Toast.LENGTH_SHORT).show()
                      }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                  ) {
                    Icon(Icons.Default.Logout, contentDescription = "Sign out", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out of CampusVibe")
                  }
                }
              }
            }
          }
        }

        3 -> {
          // Badges Tab
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              val badges = listOf(
                Triple("🎓 Verified Student", "Verified via Institutional Email (.edu)", CampusPrimary),
                Triple("🔥 Campus Spark", "Active in 10+ campus discussions", CampusSecondary),
                Triple("🤝 Networker", "Connected with 100+ institution peers", CampusEmerald),
                Triple("🏆 Event Enthusiast", "RSVP'd to 5+ campus events", CampusAmber)
              )

              badges.forEach { (title, desc, color) ->
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.15f)),
                      contentAlignment = Alignment.Center
                    ) {
                      Text(text = title.take(2), fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                      Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
                      Text(text = desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

  // Edit Profile Dialog
  if (showEditDialog) {
    var editName by remember { mutableStateOf(user.name) }
    var editBio by remember { mutableStateOf(user.bio) }
    var editDepartment by remember { mutableStateOf(user.department) }
    var editLevel by remember { mutableStateOf(user.level) }
    var editFriendship by remember { mutableStateOf(user.friendshipPreference) }

    AlertDialog(
      onDismissRequest = { viewModel.setShowEditProfileDialog(false) },
      title = { Text("Edit Student Profile") },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .heightIn(max = 480.dp)
            .imePadding()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedTextField(
            value = editName,
            onValueChange = { editName = it },
            label = { Text("Display Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editDepartment,
            onValueChange = { editDepartment = it },
            label = { Text("Department / Major") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editLevel,
            onValueChange = { editLevel = it },
            label = { Text("Level / Year") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editBio,
            onValueChange = { editBio = it },
            label = { Text("Bio") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = editFriendship,
            onValueChange = { editFriendship = it },
            label = { Text("Looking for (Friendship/Study)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            viewModel.updateProfile(
              user.copy(
                name = editName,
                bio = editBio,
                department = editDepartment,
                level = editLevel,
                friendshipPreference = editFriendship
              )
            )
            viewModel.setShowEditProfileDialog(false)
            Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
          }
        ) {
          Text("Save Changes")
        }
      },
      dismissButton = {
        TextButton(onClick = { viewModel.setShowEditProfileDialog(false) }) {
          Text("Cancel")
        }
      }
    )
  }
}
