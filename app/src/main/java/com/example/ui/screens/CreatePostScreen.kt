package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.PostType
import com.example.ui.CampusViewModel
import com.example.ui.components.StudentAvatar
import com.example.ui.components.VerifiedStudentBadge
import com.example.ui.theme.CampusAmber
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary

enum class CreateMode(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
  TEXT("Text Post ✍️", Icons.Default.Edit),
  PHOTO("Upload Photo 📸", Icons.Default.PhotoCamera),
  POLL("Create Poll 📊", Icons.Default.Poll)
}

/**
 * Aesthetic presets for quick photo selection on emulators
 */
data class CampusPhotoPreset(
  val id: String,
  val title: String,
  val tag: String,
  val colors: List<Color>
)

private val QUICK_POST_TAGS = listOf(
  "#CampusLife", "#Academics", "#Hackathon", "#StudyGroup",
  "#LostAndFound", "#CampusEvents", "#FoodAlert", "#Housing"
)

private val SAMPLE_PHOTO_PRESETS = listOf(
  CampusPhotoPreset("preset_1", "Sunset over Main Quad 🌇", "Campus Sunset", listOf(Color(0xFFE65100), Color(0xFFF57C00))),
  CampusPhotoPreset("preset_2", "Tech Lab Demo Session 💻", "Innovation", listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6))),
  CampusPhotoPreset("preset_3", "Late Night Study Room 📚", "Library Vibe", listOf(Color(0xFF4A148C), Color(0xFF7B1FA2))),
  CampusPhotoPreset("preset_4", "Quad Food Festival 🍕", "Food & Vibes", listOf(Color(0xFF004D40), Color(0xFF00796B)))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
  viewModel: CampusViewModel,
  onPostCreated: () -> Unit,
  onCancel: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val currentUser by viewModel.currentUser.collectAsState()
  val selectedCampus by viewModel.selectedCampus.collectAsState()

  // Handle system back navigation
  BackHandler(onBack = onCancel)

  var currentMode by remember { mutableStateOf(CreateMode.TEXT) }
  var selectedAudience by remember { mutableStateOf("North Lake Main Campus") }
  var showAudienceMenu by remember { mutableStateOf(false) }

  // --- Text Post State ---
  var textContent by remember { mutableStateOf("") }
  var selectedTags by remember { mutableStateOf(setOf("#CampusLife")) }

  // --- Photo State ---
  var photoCaption by remember { mutableStateOf("") }
  var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
  var selectedPreset by remember { mutableStateOf<CampusPhotoPreset?>(null) }

  // --- Poll State ---
  var pollQuestion by remember { mutableStateOf("") }
  var pollOptions by remember { mutableStateOf(listOf("", "")) }
  var pollDuration by remember { mutableStateOf("24 Hours") }

  // --- Validation State ---
  var validationError by remember { mutableStateOf<String?>(null) }
  var isSubmitting by remember { mutableStateOf(false) }

  // Zero-permission Android Photo Picker
  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      selectedImageUri = uri
      selectedPreset = null
      validationError = null
    }
  }

  val quickTags = QUICK_POST_TAGS
  val samplePresets = SAMPLE_PHOTO_PRESETS

  // Validation function
  fun validateForm(): Boolean {
    validationError = null
    return when (currentMode) {
      CreateMode.TEXT -> {
        val trimmed = textContent.trim()
        when {
          trimmed.isEmpty() -> {
            validationError = "Please write something for your campus post."
            false
          }
          trimmed.length < 5 -> {
            validationError = "Post must be at least 5 characters long."
            false
          }
          trimmed.length > 500 -> {
            validationError = "Post cannot exceed 500 characters."
            false
          }
          else -> true
        }
      }

      CreateMode.PHOTO -> {
        val trimmed = photoCaption.trim()
        when {
          selectedImageUri == null && selectedPreset == null -> {
            validationError = "Please select a photo or choose a campus photo preset to upload."
            false
          }
          trimmed.isEmpty() -> {
            validationError = "Please add a caption for your photo."
            false
          }
          trimmed.length < 3 -> {
            validationError = "Caption must be at least 3 characters."
            false
          }
          else -> true
        }
      }

      CreateMode.POLL -> {
        val trimmedQuestion = pollQuestion.trim()
        val filledOptions = pollOptions.map { it.trim() }.filter { it.isNotEmpty() }
        when {
          trimmedQuestion.isEmpty() -> {
            validationError = "Please enter a question for your poll."
            false
          }
          trimmedQuestion.length < 5 -> {
            validationError = "Poll question must be at least 5 characters long."
            false
          }
          filledOptions.size < 2 -> {
            validationError = "Polls require at least 2 distinct options."
            false
          }
          filledOptions.distinct().size != filledOptions.size -> {
            validationError = "Poll options must be unique."
            false
          }
          else -> true
        }
      }
    }
  }

  // Submission handler
  fun handleSubmit() {
    if (!validateForm()) return

    isSubmitting = true
    when (currentMode) {
      CreateMode.TEXT -> {
        viewModel.createPost(
          type = PostType.TEXT,
          content = textContent.trim(),
          tags = selectedTags.toList()
        )
      }

      CreateMode.PHOTO -> {
        val photoRef = selectedImageUri?.toString() ?: selectedPreset?.title ?: "Campus Photo"
        viewModel.createPost(
          type = PostType.PHOTO,
          content = photoCaption.trim(),
          tags = selectedTags.toList(),
          imageUri = photoRef
        )
      }

      CreateMode.POLL -> {
        val validOptions = pollOptions.map { it.trim() }.filter { it.isNotEmpty() }
        viewModel.createPost(
          type = PostType.POLL,
          content = pollQuestion.trim(),
          pollOptions = validOptions,
          tags = selectedTags.toList()
        )
      }
    }

    isSubmitting = false
    Toast.makeText(context, "🎉 Your campus post has been published!", Toast.LENGTH_SHORT).show()
    onPostCreated()
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .testTag("create_post_screen"),
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "Create Content",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
          )
        },
        navigationIcon = {
          IconButton(onClick = onCancel) {
            Icon(Icons.Default.Close, contentDescription = "Cancel")
          }
        },
        actions = {
          Button(
            onClick = { handleSubmit() },
            enabled = !isSubmitting,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .padding(end = 8.dp)
              .testTag("submit_post_button"),
            colors = ButtonDefaults.buttonColors(
              containerColor = CampusPrimary
            )
          ) {
            if (isSubmitting) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color.White,
                strokeWidth = 2.dp
              )
            } else {
              Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Publish", fontWeight = FontWeight.Bold)
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 600.dp)
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
      // 1. Author Info & Audience Selector
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        StudentAvatar(
          name = currentUser.name,
          avatarKey = currentUser.avatarKey,
          size = 46.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = currentUser.name,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
            if (currentUser.isVerified) {
              Spacer(modifier = Modifier.width(4.dp))
              VerifiedStudentBadge()
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          // Audience selector chip
          Box {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
              modifier = Modifier.clickable { showAudienceMenu = true }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.Public,
                  contentDescription = null,
                  tint = CampusPrimary,
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = selectedAudience,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = CampusPrimary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Icon(
                  imageVector = Icons.Default.ArrowDropDown,
                  contentDescription = null,
                  tint = CampusPrimary,
                  modifier = Modifier.size(15.dp)
                )
              }
            }

            DropdownMenu(
              expanded = showAudienceMenu,
              onDismissRequest = { showAudienceMenu = false }
            ) {
              listOf(
                selectedCampus,
                "Entire University (${currentUser.institution})",
                "Only ${currentUser.department} Department",
                "Class of ${currentUser.level}"
              ).forEach { option ->
                DropdownMenuItem(
                  text = { Text(option, fontSize = 13.sp) },
                  onClick = {
                    selectedAudience = option
                    showAudienceMenu = false
                  }
                )
              }
            }
          }
        }
      }

      // 2. Post Mode Selector Tabs
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        CreateMode.entries.forEach { mode ->
          val isSelected = currentMode == mode
          val buttonTag = when (mode) {
            CreateMode.TEXT -> "post_type_text"
            CreateMode.PHOTO -> "post_type_photo"
            CreateMode.POLL -> "post_type_poll"
          }

          Button(
            onClick = {
              currentMode = mode
              validationError = null
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .weight(1f)
              .testTag(buttonTag),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
          ) {
            Text(
              text = mode.label,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // 3. Validation Error Banner
      AnimatedVisibility(visible = validationError != null) {
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
          modifier = Modifier.fillMaxWidth()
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
              text = validationError ?: "",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f)
            )
            IconButton(
              onClick = { validationError = null },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Dismiss",
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      // 4. Form Content Based on Selected Mode
      when (currentMode) {
        CreateMode.TEXT -> {
          // --- Text Post Form ---
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
              value = textContent,
              onValueChange = {
                if (it.length <= 500) {
                  textContent = it
                  if (validationError != null) validationError = null
                }
              },
              placeholder = { Text("What's on your mind? Share campus news, questions, or general vibes...") },
              minLines = 6,
              maxLines = 10,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("post_content_input"),
              isError = validationError != null && textContent.trim().length < 5
            )

            // Character count & validation hint
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = if (textContent.trim().isNotEmpty() && textContent.trim().length < 5)
                  "Min 5 characters required" else "Public to verified students",
                fontSize = 11.sp,
                color = if (textContent.trim().isNotEmpty() && textContent.trim().length < 5)
                  MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "${textContent.length}/500",
                fontSize = 11.sp,
                color = if (textContent.length >= 480) CampusAmber else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        CreateMode.PHOTO -> {
          // --- Photo Upload Form ---
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
              value = photoCaption,
              onValueChange = {
                if (it.length <= 300) {
                  photoCaption = it
                  if (validationError != null) validationError = null
                }
              },
              placeholder = { Text("Add an engaging caption for your photo...") },
              minLines = 2,
              maxLines = 4,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("photo_caption_input")
            )

            // Photo Preview or Picker Area
            if (selectedImageUri != null) {
              // Selected Gallery Photo Preview
              Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(220.dp)
              ) {
                Box(modifier = Modifier.fillMaxSize()) {
                  AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Selected photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                  )
                  IconButton(
                    onClick = { selectedImageUri = null },
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove photo", tint = Color.White)
                  }
                }
              }
            } else if (selectedPreset != null) {
              // Selected Campus Preset Preview
              Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(200.dp)
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(selectedPreset!!.colors)),
                  contentAlignment = Alignment.Center
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(selectedPreset!!.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Category: ${selectedPreset!!.tag}", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                  }
                  IconButton(
                    onClick = { selectedPreset = null },
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(8.dp)
                      .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove preset", tint = Color.White)
                  }
                }
              }
            } else {
              // Picker Button
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable {
                    photoPickerLauncher.launch(
                      PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                  }
                  .testTag("photo_upload_button")
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.Center
                ) {
                  Box(
                    modifier = Modifier
                      .size(54.dp)
                      .clip(CircleShape)
                      .background(CampusPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Default.AddPhotoAlternate,
                      contentDescription = "Upload photo",
                      tint = CampusPrimary,
                      modifier = Modifier.size(28.dp)
                    )
                  }
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "Tap to Select Photo from Device",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                  )
                  Text(
                    text = "Supports JPEG, PNG, WebP · Max 10MB",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              // Quick Campus Aesthetic Presets (Ideal for testing on emulator)
              Column(modifier = Modifier.padding(top = 4.dp)) {
                Text(
                  text = "Or choose a campus photo preset:",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  samplePresets.forEach { preset ->
                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = MaterialTheme.colorScheme.surface,
                      border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                      ),
                      modifier = Modifier.clickable {
                        selectedPreset = preset
                        selectedImageUri = null
                        if (photoCaption.isBlank()) {
                          photoCaption = preset.title
                        }
                        validationError = null
                      }
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Box(
                          modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(preset.colors))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(preset.title, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                      }
                    }
                  }
                }
              }
            }
          }
        }

        CreateMode.POLL -> {
          // --- Create Poll Form ---
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(
              value = pollQuestion,
              onValueChange = {
                if (it.length <= 150) {
                  pollQuestion = it
                  if (validationError != null) validationError = null
                }
              },
              label = { Text("Poll Question") },
              placeholder = { Text("e.g. Best quiet library floor during midterms?") },
              shape = RoundedCornerShape(12.dp),
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("poll_question_input")
            )

            Text(
              text = "Poll Options (At least 2 required):",
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )

            // Dynamic Options List
            pollOptions.forEachIndexed { index, optionText ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                OutlinedTextField(
                  value = optionText,
                  onValueChange = { newText ->
                    if (newText.length <= 60) {
                      pollOptions = pollOptions.toMutableList().apply {
                        this[index] = newText
                      }
                      if (validationError != null) validationError = null
                    }
                  },
                  label = { Text("Option ${index + 1}") },
                  placeholder = { Text("e.g. Option ${index + 1}") },
                  singleLine = true,
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier
                    .weight(1f)
                    .testTag("poll_option_input_$index")
                )

                if (pollOptions.size > 2) {
                  IconButton(
                    onClick = {
                      pollOptions = pollOptions.toMutableList().apply { removeAt(index) }
                    }
                  ) {
                    Icon(
                      imageVector = Icons.Default.RemoveCircleOutline,
                      contentDescription = "Remove option",
                      tint = MaterialTheme.colorScheme.error
                    )
                  }
                }
              }
            }

            // Add Option Button (Up to 5 options)
            if (pollOptions.size < 5) {
              OutlinedButton(
                onClick = {
                  pollOptions = pollOptions + ""
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("add_poll_option_button")
              ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Poll Option (${pollOptions.size}/5)")
              }
            }

            // Poll Duration Selector
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Poll Duration:",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )

              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("24 Hours", "3 Days", "1 Week").forEach { duration ->
                  FilterChip(
                    selected = pollDuration == duration,
                    onClick = { pollDuration = duration },
                    label = { Text(duration, fontSize = 11.sp) }
                  )
                }
              }
            }
          }
        }
      }

      // 5. Campus Hashtag Chips Section
      Column(modifier = Modifier.fillMaxWidth()) {
        Text(
          text = "Add Trending Campus Topics:",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          quickTags.forEach { tag ->
            val isSelected = selectedTags.contains(tag)
            FilterChip(
              selected = isSelected,
              onClick = {
                selectedTags = if (isSelected) {
                  selectedTags - tag
                } else {
                  selectedTags + tag
                }
              },
              label = { Text(tag, fontSize = 11.sp) },
              shape = RoundedCornerShape(8.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 6. Primary Publish Button
      Button(
        onClick = { handleSubmit() },
        enabled = !isSubmitting,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("primary_submit_post_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = CampusPrimary
        )
      ) {
        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = when (currentMode) {
            CreateMode.TEXT -> "Publish Text Post"
            CreateMode.PHOTO -> "Share Photo with Campus"
            CreateMode.POLL -> "Launch Campus Poll"
          },
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp
        )
      }
    }
  }
}
}
