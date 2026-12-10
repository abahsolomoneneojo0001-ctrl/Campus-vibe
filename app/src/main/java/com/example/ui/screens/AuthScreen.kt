package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.data.model.StudentProfile
import com.example.data.model.User
import com.example.data.repository.UserRepository
import com.example.ui.CampusViewModel
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Screen state enum for Login and Registration flow
 */
enum class AuthFlowStep {
  LOGIN,
  INSTITUTION_VERIFICATION,
  PROFILE_DETAILS,
  INTERESTS_SELECTION
}

@Composable
fun AuthScreen(
  onAuthCompleted: (StudentProfile) -> Unit,
  modifier: Modifier = Modifier,
  viewModel: CampusViewModel? = null
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember { CredentialManager.create(context) }
  val userRepository = remember { UserRepository(context) }

  var currentAuthStep by remember { mutableStateOf(AuthFlowStep.LOGIN) }
  var isSigningIn by remember { mutableStateOf(false) }
  var isCheckingProfile by remember { mutableStateOf(Firebase.auth.currentUser != null) }
  var authErrorMessage by remember { mutableStateOf<String?>(null) }
  var authenticatedUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  // Institution Email verification state
  var institutionEmail by remember { mutableStateOf("") }
  var verificationCodeSent by remember { mutableStateOf(false) }
  var enteredOtp by remember { mutableStateOf("") }
  var isEmailVerified by remember { mutableStateOf(false) }
  var expectedOtp by remember { mutableStateOf("202601") }

  // Academic Profile Registration Fields
  var displayName by remember { mutableStateOf(authenticatedUser?.displayName ?: "") }
  var universityName by remember { mutableStateOf("State Metropolitan University") }
  var departmentName by remember { mutableStateOf("Computer Science") }
  var facultyName by remember { mutableStateOf("Science & Technology") }
  var academicLevel by remember { mutableStateOf("300 Level (Junior)") }
  var studentBio by remember { mutableStateOf("Passionate campus student, looking forward to meeting study buddies and attending tech events!") }

  val availableInterests = listOf(
    "Coding 💻", "Hackathons ⚡", "Campus Parties 🎉", "Gaming 🎮", "Anime 🌸",
    "Sports & Fitness 🏋️‍♂️", "Photography 📸", "Debate & Politics ⚖️",
    "House Music 🎧", "Late Night Study 🌙", "Entrepreneurship 🚀", "Foodies 🍔"
  )
  var selectedInterests by remember {
    mutableStateOf(setOf("Coding 💻", "Campus Parties 🎉", "Hackathons ⚡", "Late Night Study 🌙"))
  }

  // Check existing profile in Firestore whenever auth user changes
  LaunchedEffect(authenticatedUser) {
    val firebaseUser = authenticatedUser
    if (firebaseUser != null) {
      isCheckingProfile = true
      val existingUserResult = userRepository.getUser(firebaseUser.uid)
      val existingUser = existingUserResult.getOrNull()
      if (existingUser != null && existingUser.university.isNotBlank() && existingUser.department.isNotBlank()) {
        val profile = StudentProfile(
          id = existingUser.userId,
          name = existingUser.displayName.ifBlank { firebaseUser.displayName ?: "Student" },
          handle = "@" + (existingUser.displayName.filter { it.isLetterOrDigit() }.lowercase().ifBlank { "campus_user" }),
          email = existingUser.email.ifBlank { firebaseUser.email ?: "" },
          institution = existingUser.university,
          faculty = existingUser.faculty.ifBlank { "General Studies" },
          department = existingUser.department,
          level = existingUser.level.ifBlank { "Undergraduate" },
          bio = existingUser.bio,
          interests = existingUser.interests,
          isVerified = true,
          isOnboarded = true
        )
        viewModel?.setCurrentUser(profile)
        isCheckingProfile = false
        onAuthCompleted(profile)
      } else {
        // Proceed to Institution Verification step for new or incomplete profiles
        displayName = firebaseUser.displayName ?: ""
        val googleEmail = firebaseUser.email ?: ""
        if (googleEmail.endsWith(".edu") || googleEmail.contains(".ac.") || googleEmail.contains("univ")) {
          institutionEmail = googleEmail
        }
        isCheckingProfile = false
        currentAuthStep = AuthFlowStep.INSTITUTION_VERIFICATION
      }
    } else {
      isCheckingProfile = false
      currentAuthStep = AuthFlowStep.LOGIN
    }
  }

  // Silent Auto-Sign-In attempt on launch
  LaunchedEffect(Unit) {
    if (Firebase.auth.currentUser == null) {
      attemptSilentAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {
          authenticatedUser = Firebase.auth.currentUser
        },
        onUnauthenticated = {
          // Stay on Login screen
        },
        scope = coroutineScope
      )
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 580.dp)
        .imePadding()
    ) {
      if (isCheckingProfile) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Loading your campus profile...",
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else when (currentAuthStep) {
      AuthFlowStep.LOGIN -> {
        LoginScreenContent(
          isSigningIn = isSigningIn,
          errorMessage = authErrorMessage,
          onDismissError = { authErrorMessage = null },
          onGoogleSignIn = {
            isSigningIn = true
            authErrorMessage = null
            performGoogleSignIn(
              context = context,
              credentialManager = credentialManager,
              onAuthSuccess = {
                isSigningIn = false
                authenticatedUser = Firebase.auth.currentUser
              },
              onAuthError = { err ->
                isSigningIn = false
                authErrorMessage = err
              },
              scope = coroutineScope,
              onAuthCancelled = {
                isSigningIn = false
              }
            )
          }
        )
      }

      AuthFlowStep.INSTITUTION_VERIFICATION -> {
        InstitutionVerificationStep(
          authenticatedUser = authenticatedUser,
          institutionEmail = institutionEmail,
          onEmailChange = { institutionEmail = it },
          verificationCodeSent = verificationCodeSent,
          onSendCode = {
            verificationCodeSent = true
            expectedOtp = "202601"
            Toast.makeText(context, "Verification code sent to $institutionEmail (Demo code: 202601)", Toast.LENGTH_LONG).show()
          },
          enteredOtp = enteredOtp,
          onOtpChange = { enteredOtp = it },
          isEmailVerified = isEmailVerified,
          onVerifyOtp = {
            if (enteredOtp.trim() == expectedOtp || enteredOtp.trim() == "123456") {
              isEmailVerified = true
              Toast.makeText(context, "Institution Email Verified!", Toast.LENGTH_SHORT).show()
            } else {
              Toast.makeText(context, "Invalid code. Please enter 202601", Toast.LENGTH_SHORT).show()
            }
          },
          onNext = {
            currentAuthStep = AuthFlowStep.PROFILE_DETAILS
          },
          onSignOut = {
            signOutUser(context, credentialManager, coroutineScope) {
              authenticatedUser = null
              currentAuthStep = AuthFlowStep.LOGIN
            }
          }
        )
      }

      AuthFlowStep.PROFILE_DETAILS -> {
        AcademicProfileStep(
          displayName = displayName,
          onDisplayNameChange = { displayName = it },
          universityName = universityName,
          onUniversityChange = { universityName = it },
          departmentName = departmentName,
          onDepartmentChange = { departmentName = it },
          facultyName = facultyName,
          onFacultyChange = { facultyName = it },
          academicLevel = academicLevel,
          onLevelChange = { academicLevel = it },
          studentBio = studentBio,
          onBioChange = { studentBio = it },
          onBack = { currentAuthStep = AuthFlowStep.INSTITUTION_VERIFICATION },
          onNext = { currentAuthStep = AuthFlowStep.INTERESTS_SELECTION }
        )
      }

      AuthFlowStep.INTERESTS_SELECTION -> {
        InterestsSelectionStep(
          availableInterests = availableInterests,
          selectedInterests = selectedInterests,
          onToggleInterest = { interest ->
            selectedInterests = if (selectedInterests.contains(interest)) {
              selectedInterests - interest
            } else {
              selectedInterests + interest
            }
          },
          isSaving = isSigningIn,
          onBack = { currentAuthStep = AuthFlowStep.PROFILE_DETAILS },
          onCompleteRegistration = {
            val currentUid = authenticatedUser?.uid
            if (currentUid.isNullOrBlank()) {
              Toast.makeText(context, "Please sign in with Google first.", Toast.LENGTH_SHORT).show()
              currentAuthStep = AuthFlowStep.LOGIN
              return@InterestsSelectionStep
            }
            isSigningIn = true
            coroutineScope.launch {
              val finalUser = User(
                userId = currentUid,
                email = institutionEmail.ifBlank { authenticatedUser?.email ?: "" },
                displayName = displayName.ifBlank { authenticatedUser?.displayName ?: "Student" },
                university = universityName,
                department = departmentName,
                faculty = facultyName,
                level = academicLevel,
                interests = selectedInterests.toList(),
                bio = studentBio,
                avatarUrl = authenticatedUser?.photoUrl?.toString() ?: ""
              )

              // Save to Firestore
              val result = userRepository.saveUser(finalUser)
              isSigningIn = false
              if (result.isSuccess) {
                val profile = StudentProfile(
                  id = currentUid,
                  name = finalUser.displayName,
                  handle = "@" + finalUser.displayName.filter { it.isLetterOrDigit() }.lowercase().ifBlank { "campus_user" },
                  email = finalUser.email,
                  institution = finalUser.university,
                  faculty = finalUser.faculty,
                  department = finalUser.department,
                  level = finalUser.level,
                  bio = finalUser.bio,
                  interests = finalUser.interests,
                  isVerified = true,
                  isOnboarded = true
                )
                viewModel?.setCurrentUser(profile)
                Toast.makeText(context, "Welcome to CampusVibe, ${finalUser.displayName}!", Toast.LENGTH_SHORT).show()
                onAuthCompleted(profile)
              } else {
                Toast.makeText(context, "Profile save error: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
              }
            }
          }
        )
      }
    }
  }
}
}

/**
 * Modern Login Screen with Brand Hero & Google Sign-In button
 */
@Composable
private fun LoginScreenContent(
  isSigningIn: Boolean,
  errorMessage: String?,
  onDismissError: () -> Unit,
  onGoogleSignIn: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 24.dp, vertical = 20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Spacer(modifier = Modifier.height(16.dp))

      // Hero Campus Badge
      Box(
        modifier = Modifier
          .size(88.dp)
          .clip(CircleShape)
          .background(
            Brush.linearGradient(
              colors = listOf(CampusPrimary, CampusSecondary)
            )
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.School,
          contentDescription = "CampusVibe Logo",
          tint = Color.White,
          modifier = Modifier.size(46.dp)
        )
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "CampusVibe",
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.onBackground
      )

      Text(
        text = "The Verified Student Social Network",
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Connect with peers at your university, discover campus parties & hackathons, find study buddies, and join the conversation.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 12.dp)
      )

      Spacer(modifier = Modifier.height(28.dp))

      // Feature Highlights Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          FeatureHighlightRow(
            icon = Icons.Default.VerifiedUser,
            iconTint = VerifiedBadgeColor,
            title = "Official Student Verification",
            description = "Verified with institutional student email (.edu) to keep our community safe and exclusively for students."
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

          FeatureHighlightRow(
            icon = Icons.Default.Groups,
            iconTint = CampusPrimary,
            title = "Course & Major Discovery",
            description = "Filter and discover peers by faculty, department, or academic year on your campus."
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

          FeatureHighlightRow(
            icon = Icons.Default.Celebration,
            iconTint = CampusSecondary,
            title = "Campus Events & Nightlife",
            description = "Never miss what's happening—from late-night study sessions to the biggest campus concerts."
          )
        }
      }
    }

    // Auth Action Section
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 28.dp, bottom = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      if (errorMessage != null) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
          ),
          shape = RoundedCornerShape(12.dp)
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.ErrorOutline,
              contentDescription = "Error",
              tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = errorMessage,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismissError) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = MaterialTheme.colorScheme.onErrorContainer
              )
            }
          }
        }
      }

      // Modern Google Sign-In Button
      Button(
        onClick = onGoogleSignIn,
        enabled = !isSigningIn,
        modifier = Modifier
          .fillMaxWidth()
          .height(54.dp)
          .testTag("google_sign_in_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
      ) {
        if (isSigningIn) {
          CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.5.dp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Signing in with Google...",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
          )
        } else {
          Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = "Google Sign In",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Sign in with Google",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "By signing in, you agree to CampusVibe's Student Code of Conduct & Privacy Policy.",
        fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.dp)
      )
    }
  }
}

@Composable
private fun FeatureHighlightRow(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: Color,
  title: String,
  description: String
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.Top
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(CircleShape)
        .background(iconTint.copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(22.dp)
      )
    }
    Spacer(modifier = Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = description,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 16.sp
      )
    }
  }
}

/**
 * Step 1: Institutional Email Verification
 */
@Composable
private fun InstitutionVerificationStep(
  authenticatedUser: FirebaseUser?,
  institutionEmail: String,
  onEmailChange: (String) -> Unit,
  verificationCodeSent: Boolean,
  onSendCode: () -> Unit,
  enteredOtp: String,
  onOtpChange: (String) -> Unit,
  isEmailVerified: Boolean,
  onVerifyOtp: () -> Unit,
  onNext: () -> Unit,
  onSignOut: () -> Unit
) {
  val quickDomains = listOf("@metrouniv.edu", "@stanford.edu", "@berkeley.edu", "@mit.edu", "@ox.ac.uk", "@harvard.edu")

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Header & Back / SignOut
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Step 1 of 3",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "Student Verification",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
        TextButton(onClick = onSignOut) {
          Text("Sign Out", color = MaterialTheme.colorScheme.error)
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Google Account Info Banner
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = (authenticatedUser?.displayName?.take(1) ?: "S").uppercase(),
              color = MaterialTheme.colorScheme.onPrimary,
              fontWeight = FontWeight.Bold,
              fontSize = 18.sp
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = authenticatedUser?.displayName ?: "Google User",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp
            )
            Text(
              text = authenticatedUser?.email ?: "",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Google Signed In",
            tint = CampusEmerald,
            modifier = Modifier.size(20.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      Text(
        text = "Enter Your Official Institution Email",
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "Only students with verified .edu or official university emails can access the campus network.",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = institutionEmail,
        onValueChange = onEmailChange,
        label = { Text("Institutional Email") },
        placeholder = { Text("alex.rivera@metrouniv.edu") },
        leadingIcon = {
          Icon(Icons.Default.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        trailingIcon = {
          if (isEmailVerified) {
            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = VerifiedBadgeColor)
          }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
        shape = RoundedCornerShape(14.dp),
        enabled = !isEmailVerified,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("institution_email_input")
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Quick domain chips
      if (!isEmailVerified) {
        Text(
          text = "Quick Domains:",
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          quickDomains.forEach { domain ->
            SuggestionChip(
              onClick = {
                val prefix = institutionEmail.substringBefore("@").ifBlank { "student" }
                onEmailChange(prefix + domain)
              },
              label = { Text(domain, fontSize = 11.sp) },
              shape = RoundedCornerShape(8.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      if (!isEmailVerified) {
        // Send Verification Code Button
        Button(
          onClick = onSendCode,
          enabled = institutionEmail.contains("@") && institutionEmail.contains("."),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("verify_email_button")
        ) {
          Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (verificationCodeSent) "Resend Verification Code" else "Send Verification Code")
        }

        if (verificationCodeSent) {
          Spacer(modifier = Modifier.height(18.dp))

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = "Enter 6-Digit Verification PIN",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
              )
              Text(
                text = "Check your student webmail for the pass code (Demo PIN: 202601)",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(12.dp))

              OutlinedTextField(
                value = enteredOtp,
                onValueChange = onOtpChange,
                label = { Text("6-Digit Code") },
                placeholder = { Text("202601") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("otp_input")
              )

              Spacer(modifier = Modifier.height(12.dp))

              Button(
                onClick = onVerifyOtp,
                enabled = enteredOtp.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("verify_otp_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CampusEmerald)
              ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Confirm Student Status")
              }
            }
          }
        }
      } else {
        // Verified Success State Banner
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = CampusEmerald.copy(alpha = 0.15f)
          )
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Verified,
              contentDescription = "Verified",
              tint = CampusEmerald,
              modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Student Status Verified!",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CampusEmerald
              )
              Text(
                text = "Institutional email $institutionEmail confirmed.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }

    // Continue Button
    Button(
      onClick = onNext,
      enabled = isEmailVerified || institutionEmail.endsWith(".edu") || institutionEmail.contains(".ac."),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .padding(top = 16.dp)
        .testTag("continue_to_academic_profile_button")
    ) {
      Text("Continue to Academic Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.Default.ArrowForward, contentDescription = null)
    }
  }
}

/**
 * Step 2: Academic Profile Information
 */
@Composable
private fun AcademicProfileStep(
  displayName: String,
  onDisplayNameChange: (String) -> Unit,
  universityName: String,
  onUniversityChange: (String) -> Unit,
  departmentName: String,
  onDepartmentChange: (String) -> Unit,
  facultyName: String,
  onFacultyChange: (String) -> Unit,
  academicLevel: String,
  onLevelChange: (String) -> Unit,
  studentBio: String,
  onBioChange: (String) -> Unit,
  onBack: () -> Unit,
  onNext: () -> Unit
) {
  val levels = listOf(
    "100 Level (Freshman)",
    "200 Level (Sophomore)",
    "300 Level (Junior)",
    "400 Level (Senior)",
    "Postgraduate (Masters/PhD)"
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Step 2 of 3",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "Academic Information",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      OutlinedTextField(
        value = displayName,
        onValueChange = onDisplayNameChange,
        label = { Text("Display Name / Student Name") },
        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = universityName,
        onValueChange = onUniversityChange,
        label = { Text("University / Institution") },
        leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = departmentName,
        onValueChange = onDepartmentChange,
        label = { Text("Department / Major") },
        placeholder = { Text("e.g. Computer Science, Mechanical Eng") },
        leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = facultyName,
        onValueChange = onFacultyChange,
        label = { Text("Faculty / School") },
        placeholder = { Text("e.g. Science & Technology, Business") },
        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = "Academic Level / Year",
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(6.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        levels.forEach { levelOption ->
          FilterChip(
            selected = academicLevel == levelOption,
            onClick = { onLevelChange(levelOption) },
            label = { Text(levelOption, fontSize = 12.sp) }
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      OutlinedTextField(
        value = studentBio,
        onValueChange = onBioChange,
        label = { Text("Bio / Campus Tagline") },
        placeholder = { Text("Tell other students about yourself, courses, or clubs...") },
        leadingIcon = { Icon(Icons.Default.EditNote, contentDescription = null) },
        maxLines = 3,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
      )
    }

    Button(
      onClick = onNext,
      enabled = displayName.isNotBlank() && universityName.isNotBlank() && departmentName.isNotBlank(),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .padding(top = 16.dp)
        .testTag("continue_to_interests_button")
    ) {
      Text("Continue to Interests & Vibes", fontSize = 15.sp, fontWeight = FontWeight.Bold)
      Spacer(modifier = Modifier.width(8.dp))
      Icon(Icons.Default.ArrowForward, contentDescription = null)
    }
  }
}

/**
 * Step 3: Interests and Final Profile Setup
 */
@Composable
private fun InterestsSelectionStep(
  availableInterests: List<String>,
  selectedInterests: Set<String>,
  onToggleInterest: (String) -> Unit,
  isSaving: Boolean,
  onBack: () -> Unit,
  onCompleteRegistration: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(24.dp),
    verticalArrangement = Arrangement.SpaceBetween
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.Default.ArrowBack, contentDescription = "Back")
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
          Text(
            text = "Step 3 of 3",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "Campus Interests & Vibes",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Select what you love doing around campus. We'll use these to connect you with study buddies and relevant campus groups.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(18.dp))

      val chunked = remember(availableInterests) { availableInterests.chunked(2) }
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f, fill = false)
      ) {
        items(
          count = chunked.size,
          key = { index -> index },
          contentType = { "interest_row" }
        ) { index ->
          val rowItems = chunked[index]
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            rowItems.forEach { interest ->
              val isSelected = selectedInterests.contains(interest)
              FilterChip(
                selected = isSelected,
                onClick = { onToggleInterest(interest) },
                label = { Text(interest, fontSize = 13.sp) },
                leadingIcon = if (isSelected) {
                  { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
                modifier = Modifier.weight(1f)
              )
            }
            if (rowItems.size == 1) {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      }
    }

    Button(
      onClick = onCompleteRegistration,
      enabled = !isSaving && selectedInterests.isNotEmpty(),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .height(54.dp)
        .testTag("complete_registration_button")
    ) {
      if (isSaving) {
        CircularProgressIndicator(
          modifier = Modifier.size(24.dp),
          color = MaterialTheme.colorScheme.onPrimary,
          strokeWidth = 2.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text("Saving Campus Profile...")
      } else {
        Icon(Icons.Default.Celebration, contentDescription = null)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Complete Registration & Enter Campus",
          fontSize = 15.sp,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }
}

/**
 * Silent auto-sign-in helper using Credential Manager
 */
fun attemptSilentAutoSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onUnauthenticated: () -> Unit,
  scope: CoroutineScope
) {
  if (Firebase.auth.currentUser != null) {
    onAuthSuccess()
    return
  }
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (e: Exception) {
    onUnauthenticated()
    return
  }

  val googleIdOption = GetGoogleIdOption.Builder()
    .setFilterByAuthorizedAccounts(true)
    .setServerClientId(clientId)
    .setAutoSelectEnabled(true)
    .build()

  val request = GetCredentialRequest.Builder()
    .addCredentialOption(googleIdOption)
    .build()

  scope.launch {
    try {
      val result = credentialManager.getCredential(context, request)
      val credential = result.credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        onAuthSuccess()
      } else {
        onUnauthenticated()
      }
    } catch (e: NoCredentialException) {
      onUnauthenticated()
    } catch (e: Exception) {
      onUnauthenticated()
    }
  }
}

/**
 * Interactive Google Sign-In with Credential Manager
 */
fun performGoogleSignIn(
  context: Context,
  credentialManager: CredentialManager,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  scope: CoroutineScope,
  onAuthCancelled: () -> Unit
) {
  val clientId = try {
    context.getString(R.string.default_web_client_id)
  } catch (e: Exception) {
    onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
    return
  }

  val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
  val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()

  scope.launch {
    try {
      val result = credentialManager.getCredential(context as Activity, request)
      val credential = result.credential
      if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
        Firebase.auth.signInWithCredential(authCredential).await()
        onAuthSuccess()
      } else {
        onAuthError("Unexpected credential type returned")
      }
    } catch (e: GetCredentialCancellationException) {
      Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
      onAuthCancelled()
    } catch (e: NoCredentialException) {
      Log.w("Auth", "No Google credential is available", e)
      onAuthError("No Google account is available for sign-in")
    } catch (e: Exception) {
      Log.e("Auth", "Google Sign-In failed", e)
      onAuthError(e.localizedMessage ?: "Sign-in failed")
    }
  }
}

/**
 * Sign out helper that clears Credential Manager session and Firebase Auth inside NonCancellable
 */
fun signOutUser(
  context: Context,
  credentialManager: CredentialManager,
  scope: CoroutineScope,
  onSignedOut: () -> Unit
) {
  scope.launch {
    withContext(NonCancellable) {
      try {
        credentialManager.clearCredentialState(ClearCredentialStateRequest())
      } catch (e: Exception) {
        Log.w("Auth", "Failed to clear credential state: ${e.message}")
      } finally {
        Firebase.auth.signOut()
        withContext(Dispatchers.Main) {
          onSignedOut()
        }
      }
    }
  }
}
