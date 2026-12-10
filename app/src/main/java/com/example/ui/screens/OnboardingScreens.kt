package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.StudentProfile
import com.example.ui.CampusViewModel
import com.example.ui.OnboardingStep
import com.example.ui.components.StudentAvatar
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor

@Composable
fun OnboardingScreens(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  val step by viewModel.onboardingStep.collectAsState()
  val context = LocalContext.current

  // State shared during onboarding
  var email by remember { mutableStateOf("alex.rivera@metrouniv.edu") }
  var phone by remember { mutableStateOf("+1 555-0199") }
  var password by remember { mutableStateOf("CampusVibe2026!") }
  var verificationMethod by remember { mutableStateOf("Institutional Email (.edu)") }

  // Profile fields
  var displayName by remember { mutableStateOf("Alex Rivera") }
  var country by remember { mutableStateOf("United States") }
  var stateRegion by remember { mutableStateOf("Capital State") }
  var city by remember { mutableStateOf("Metropolis") }
  var institution by remember { mutableStateOf("State Metropolitan University") }
  var faculty by remember { mutableStateOf("Science & Technology") }
  var department by remember { mutableStateOf("Computer Science") }
  var level by remember { mutableStateOf("300 Level (Junior)") }
  var gender by remember { mutableStateOf("Prefer not to say") }
  var bio by remember { mutableStateOf("Coding, coffee, and discovering campus hidden spots! Looking for study buddies 📚☕") }
  var friendshipPreference by remember { mutableStateOf("Make new friends & Study buddy") }
  var favoriteMusic by remember { mutableStateOf("Afrobeats & Electronic") }
  var favoriteSports by remember { mutableStateOf("Basketball & Table Tennis") }

  val availableInterests = listOf(
    "Coding 💻", "Campus Parties 🎉", "Gaming 🎮", "Anime 🌸", "House Music 🎧",
    "Sports & Fitness 🏋️‍♂️", "Photography 📸", "Debate & Politics ⚖️", "Fashion & Thrifting 👗",
    "Late Night Study 🌙", "Entrepreneurship 🚀", "Foodies 🍔"
  )
  var selectedInterests by remember { mutableStateOf(setOf("Coding 💻", "House Music 🎧", "Campus Parties 🎉", "Foodies 🍔")) }

  // Privacy toggles
  var showDeptPublic by remember { mutableStateOf(true) }
  var showLevelPublic by remember { mutableStateOf(true) }
  var showDistancePublic by remember { mutableStateOf(true) }

  AnimatedContent(targetState = step, label = "OnboardingTransition") { currentStep ->
    when (currentStep) {
      OnboardingStep.WELCOME -> {
        // SCREEN 1: Welcome Screen
        Box(
          modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("onboarding_welcome_screen")
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .statusBarsPadding()
              .navigationBarsPadding()
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
          ) {
            // Header Logo & Branding
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Spacer(modifier = Modifier.height(12.dp))
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = CampusPrimary.copy(alpha = 0.12f),
                modifier = Modifier.padding(bottom = 8.dp)
              ) {
                Text(
                  text = "🎓 CAMPUS VIBE",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 1.5.sp,
                  color = CampusPrimary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
              }
            }

            // Hero Image
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 11f)
                .heightIn(min = 160.dp, max = 260.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(2.dp, CampusPrimary.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
            ) {
              Image(
                painter = painterResource(id = R.drawable.campus_hero),
                contentDescription = "Students enjoying campus life",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
              )
            }

            // Headlines & Subtext (exact prompt copy)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Text(
                text = "Your Campus.\nYour People.\nYour Vibe.",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                lineHeight = 38.sp,
                color = MaterialTheme.colorScheme.onBackground
              )

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = "Connect with students around you, discover what's happening, make friends and have fun.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            // Buttons
            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Button(
                onClick = { viewModel.setOnboardingStep(OnboardingStep.CREATE_ACCOUNT) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(54.dp)
                  .testTag("get_started_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CampusPrimary)
              ) {
                Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
              }

              OutlinedButton(
                onClick = {
                  viewModel.setOnboardingStep(OnboardingStep.BUILD_PROFILE)
                  Toast.makeText(context, "Welcome back, student!", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(54.dp)
                  .testTag("login_button")
              ) {
                Text("Log In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      OnboardingStep.CREATE_ACCOUNT -> {
        // SCREEN 2: Create Account Screen
        LazyColumn(
          modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(24.dp)
            .testTag("onboarding_create_account_screen"),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            IconButton(
              onClick = { viewModel.setOnboardingStep(OnboardingStep.WELCOME) },
              modifier = Modifier.size(36.dp)
            ) {
              Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "Create Account 🎒",
              fontSize = 26.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            Text(
              text = "Join your institution's verified student network.",
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Quick OAuth button
          item {
            OutlinedButton(
              onClick = {
                Toast.makeText(context, "Google Student Single Sign-on connected!", Toast.LENGTH_SHORT).show()
              },
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
            ) {
              Text("Continue with Google / Apple ID", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically
            ) {
              HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
              Text("  or email/phone  ", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            }
          }

          // Email
          item {
            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("Student or Personal Email") },
              placeholder = { Text("you@institution.edu") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Phone
          item {
            OutlinedTextField(
              value = phone,
              onValueChange = { phone = it },
              label = { Text("Phone Number") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Password
          item {
            OutlinedTextField(
              value = password,
              onValueChange = { password = it },
              label = { Text("Password") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Student Verification banner
          item {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = VerifiedBadgeColor.copy(alpha = 0.08f)),
              border = androidx.compose.foundation.BorderStroke(1.dp, VerifiedBadgeColor.copy(alpha = 0.25f))
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.School, contentDescription = null, tint = VerifiedBadgeColor, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Encouraged: Student Verification 🎓", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = VerifiedBadgeColor)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Verify using your institution email (.edu) or Student ID card. Verification earns you the Verified Student badge and full campus access, but won't block you from browsing!",
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }

          item {
            Button(
              onClick = { viewModel.setOnboardingStep(OnboardingStep.BUILD_PROFILE) },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("continue_to_profile_button"),
              colors = ButtonDefaults.buttonColors(containerColor = CampusPrimary)
            ) {
              Text("Continue to Build Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      OnboardingStep.BUILD_PROFILE -> {
        // SCREEN 3: Build Your Profile
        LazyColumn(
          modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .testTag("onboarding_build_profile_screen"),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            IconButton(
              onClick = { viewModel.setOnboardingStep(OnboardingStep.CREATE_ACCOUNT) },
              modifier = Modifier.size(36.dp)
            ) {
              Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Build Your Student Vibe ⚡",
              fontSize = 24.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            Text(
              text = "Set up your student identity, interests, and campus preferences.",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Avatar Selector
          item {
            Column(
              modifier = Modifier.fillMaxWidth(),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              StudentAvatar(name = displayName, size = 80.dp, showVerified = true)
              Spacer(modifier = Modifier.height(8.dp))
              TextButton(onClick = { Toast.makeText(context, "Avatar updated!", Toast.LENGTH_SHORT).show() }) {
                Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Change Photo or Avatar", fontSize = 12.sp)
              }
            }
          }

          // Display Name
          item {
            OutlinedTextField(
              value = displayName,
              onValueChange = { displayName = it },
              label = { Text("Full / Display Name") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Location details (Country, State/Region, City)
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedTextField(
                value = country,
                onValueChange = { country = it },
                label = { Text("Country") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = stateRegion,
                onValueChange = { stateRegion = it },
                label = { Text("State / Region") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
            }
          }

          item {
            OutlinedTextField(
              value = city,
              onValueChange = { city = it },
              label = { Text("City") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Institution & Campus
          item {
            OutlinedTextField(
              value = institution,
              onValueChange = { institution = it },
              label = { Text("Institution / University / Polytechnic") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Faculty & Department
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedTextField(
                value = faculty,
                onValueChange = { faculty = it },
                label = { Text("Faculty / School") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = department,
                onValueChange = { department = it },
                label = { Text("Department") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
            }
          }

          // Level / Academic Year & Gender
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedTextField(
                value = level,
                onValueChange = { level = it },
                label = { Text("Level (e.g. 300L)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
              )
            }
          }

          // Interests Multi-selector
          item {
            Text(
              text = "Select Your Campus Interests & Hobbies",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              availableInterests.chunked(3).forEach { chunk ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  chunk.forEach { tag ->
                    val isSelected = selectedInterests.contains(tag)
                    FilterChip(
                      selected = isSelected,
                      onClick = {
                        selectedInterests = if (isSelected) selectedInterests - tag else selectedInterests + tag
                      },
                      label = { Text(text = tag, fontSize = 11.sp) },
                      colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CampusPrimary,
                        selectedLabelColor = Color.White
                      )
                    )
                  }
                }
              }
            }
          }

          // Friendship Goal
          item {
            OutlinedTextField(
              value = friendshipPreference,
              onValueChange = { friendshipPreference = it },
              label = { Text("Relationship / Friendship Preference") },
              placeholder = { Text("e.g. Study buddy, Party squad, Networking") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Favorite Music & Sports
          item {
            OutlinedTextField(
              value = favoriteMusic,
              onValueChange = { favoriteMusic = it },
              label = { Text("Favorite Music Genres / Artists") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          item {
            OutlinedTextField(
              value = favoriteSports,
              onValueChange = { favoriteSports = it },
              label = { Text("Favorite Sports & Fitness") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Bio
          item {
            OutlinedTextField(
              value = bio,
              onValueChange = { bio = it },
              label = { Text("Short Bio / Campus Vibe") },
              maxLines = 3,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          // Privacy Controls
          item {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Privacy & Visibility Controls", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Publicly show department & faculty", fontSize = 12.sp)
                  Switch(checked = showDeptPublic, onCheckedChange = { showDeptPublic = it })
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Publicly show academic level", fontSize = 12.sp)
                  Switch(checked = showLevelPublic, onCheckedChange = { showLevelPublic = it })
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Show broad proximity to nearby students", fontSize = 12.sp)
                  Switch(checked = showDistancePublic, onCheckedChange = { showDistancePublic = it })
                }
              }
            }
          }

          // Final Finish Button
          item {
            Button(
              onClick = {
                val profile = StudentProfile(
                  name = displayName,
                  handle = "@${displayName.lowercase().replace(" ", "_")}",
                  email = email,
                  phone = phone,
                  country = country,
                  state = stateRegion,
                  city = city,
                  institution = institution,
                  faculty = faculty,
                  department = department,
                  level = level,
                  gender = gender,
                  bio = bio,
                  interests = selectedInterests.toList(),
                  friendshipPreference = friendshipPreference,
                  favoriteMusic = favoriteMusic,
                  favoriteSports = favoriteSports,
                  showDepartment = showDeptPublic,
                  showLevel = showLevelPublic,
                  showDistance = showDistancePublic,
                  isVerified = true,
                  isOnboarded = true
                )
                viewModel.completeOnboarding(profile)
                Toast.makeText(context, "🎉 Welcome to CampusVibe, $displayName!", Toast.LENGTH_LONG).show()
              },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("finish_onboarding_button"),
              colors = ButtonDefaults.buttonColors(containerColor = CampusEmerald)
            ) {
              Text("Enter Campus & Start Vibeing! 🚀", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
          }
        }
      }

      OnboardingStep.COMPLETED -> {
        // Handled in main navigation
      }
    }
  }
}
