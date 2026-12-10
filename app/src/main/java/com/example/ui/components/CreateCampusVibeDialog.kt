package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.StudentProfile
import com.example.ui.screens.ImagePlaceholderData
import com.example.ui.screens.TrendingCategory
import com.example.ui.theme.CampusEmerald
import com.example.ui.theme.CampusPrimary
import com.example.ui.theme.CampusSecondary
import com.example.ui.theme.VerifiedBadgeColor

/**
 * Aesthetic visual presets for campus vibe posts
 */
data class CampusVibePreset(
  val id: String,
  val title: String,
  val subtitle: String,
  val tag: String,
  val colors: List<Color>,
  val icon: ImageVector
)

val campusVibePresets = listOf(
  CampusVibePreset(
    id = "sunset_quad",
    title = "Golden Hour on Main Quad",
    subtitle = "Sunset vibes across campus lawn",
    tag = "Campus Sunset 🌅",
    colors = listOf(Color(0xFFE65100), Color(0xFFF57C00), Color(0xFFFFB74D)),
    icon = Icons.Default.WbSunny
  ),
  CampusVibePreset(
    id = "tech_hackathon",
    title = "Innovation & Tech Lab",
    subtitle = "Late night hacking & code builds",
    tag = "Hackathon 💻",
    colors = listOf(Color(0xFF1A237E), Color(0xFF3949AB), Color(0xFF26C6DA)),
    icon = Icons.Default.Computer
  ),
  CampusVibePreset(
    id = "library_coffee",
    title = "24/7 Library & Matcha Chill",
    subtitle = "Study session productivity zone",
    tag = "Study Vibes ☕",
    colors = listOf(Color(0xFF4E342E), Color(0xFF8D6E63), Color(0xFFD7CCC8)),
    icon = Icons.Default.LocalCafe
  ),
  CampusVibePreset(
    id = "amphitheater_music",
    title = "Amphitheater Live Acoustics",
    subtitle = "Evening jam session with student artists",
    tag = "Live Music 🎸",
    colors = listOf(Color(0xFF4A148C), Color(0xFF7B1FA2), Color(0xFFBA68C8)),
    icon = Icons.Default.MusicNote
  ),
  CampusVibePreset(
    id = "campus_sports",
    title = "Varsity Field & Quad Games",
    subtitle = "Pickup soccer and athletics match",
    tag = "Sports ⚽",
    colors = listOf(Color(0xFF1B5E20), Color(0xFF2E7D32), Color(0xFF81C784)),
    icon = Icons.Default.SportsBasketball
  )
)

private val QUICK_VIBE_HASHTAGS = listOf(
  "#CampusVibe", "#Hackathon2026", "#QuadSunset", "#LibraryVibes", "#FoodAlert"
)

private val VIBE_CATEGORIES = listOf(
  TrendingCategory.PHOTOS_VIBES,
  TrendingCategory.TEXT_DISCUSSIONS,
  TrendingCategory.POLLS_QUESTIONS,
  TrendingCategory.CAMPUS_NEWS
)

/**
 * Dialog enabling students to create and publish new 'Campus Vibe' posts with text and images
 */
@Composable
fun CreateCampusVibeDialog(
  currentUser: StudentProfile,
  onDismiss: () -> Unit,
  onPublish: (text: String, category: TrendingCategory, imagePlaceholder: ImagePlaceholderData?) -> Unit
) {
  var vibeText by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf(TrendingCategory.PHOTOS_VIBES) }
  var selectedPreset by remember { mutableStateOf<CampusVibePreset?>(campusVibePresets.first()) }
  var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
  var isImageEnabled by remember { mutableStateOf(true) }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri: Uri? ->
    if (uri != null) {
      selectedImageUri = uri
      selectedPreset = null
      isImageEnabled = true
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth(0.94f)
        .widthIn(max = 560.dp)
        .heightIn(max = 720.dp)
        .fillMaxHeight(0.92f)
        .imePadding()
        .testTag("create_vibe_dialog"),
      shape = RoundedCornerShape(24.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 14.dp)
      ) {
        // 1. Header with Close Icon
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(CampusPrimary.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = CampusPrimary,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "New Campus Vibe ✨",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Share moments, buzz & photos with campus",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_vibe_dialog_button")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close dialog",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(12.dp))

        // Scrollable Body
        Column(
          modifier = Modifier
            .weight(1f)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // 2. Author Profile Snippet
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
          ) {
            StudentAvatar(name = currentUser.name, avatarKey = currentUser.avatarKey, size = 42.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = currentUser.name,
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
                if (currentUser.isVerified) {
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verified student",
                    tint = VerifiedBadgeColor,
                    modifier = Modifier.size(15.dp)
                  )
                }
              }
              Text(
                text = "${currentUser.department} • ${currentUser.level}",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          // 3. Post Text Field (Required)
          Column {
            OutlinedTextField(
              value = vibeText,
              onValueChange = { if (it.length <= 300) vibeText = it },
              placeholder = {
                Text(
                  text = "What's the campus vibe right now? Write about student events, study spots, cafeteria specials, or campus moments... #CampusVibe",
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 110.dp)
                .testTag("vibe_post_text_input"),
              shape = RoundedCornerShape(16.dp),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CampusPrimary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
              )
            )

            // Character counter & hashtag inserters
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Tap tag to add to post:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "${vibeText.length}/300",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (vibeText.length > 280) CampusSecondary else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Quick Hashtag Chips
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              QUICK_VIBE_HASHTAGS.forEach { tag ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(1.dp, CampusPrimary.copy(alpha = 0.25f)),
                  modifier = Modifier.clickable {
                    if (!vibeText.contains(tag, ignoreCase = true)) {
                      vibeText = if (vibeText.isBlank()) tag else "$vibeText $tag"
                    }
                  }
                ) {
                  Text(
                    text = tag,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CampusPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  )
                }
              }
            }
          }

          // 4. Category Selector
          Column {
            Text(
              text = "Category",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              VIBE_CATEGORIES.forEach { cat ->
                FilterChip(
                  selected = selectedCategory == cat,
                  onClick = { selectedCategory = cat },
                  label = { Text(cat.label, fontSize = 12.sp) },
                  shape = RoundedCornerShape(12.dp)
                )
              }
            }
          }

          // 5. Image & Visual Vibe Attachment (Requirement: "with text and images")
          Column(
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.PhotoCamera,
                  contentDescription = null,
                  tint = CampusSecondary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Attach Campus Image / Vibe Art",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              // Toggle to attach/detach image
              TextButton(
                onClick = {
                  isImageEnabled = !isImageEnabled
                  if (!isImageEnabled) {
                    selectedPreset = null
                    selectedImageUri = null
                  } else {
                    selectedPreset = campusVibePresets.first()
                  }
                }
              ) {
                Text(
                  text = if (isImageEnabled) "Remove Image" else "+ Add Image",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (isImageEnabled) MaterialTheme.colorScheme.error else CampusPrimary
                )
              }
            }

            if (isImageEnabled) {
              Spacer(modifier = Modifier.height(8.dp))

              // Option A: Pick Photo from Device Gallery
              OutlinedButton(
                onClick = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                  )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("pick_device_photo_button")
              ) {
                Icon(
                  imageVector = Icons.Default.AddPhotoAlternate,
                  contentDescription = null,
                  tint = CampusPrimary,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (selectedImageUri != null) "Change Selected Device Photo" else "Upload Photo from Device Gallery",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.SemiBold
                )
              }

              Spacer(modifier = Modifier.height(10.dp))

              // Option B: Or choose an aesthetic preset
              Text(
                text = "Or choose a Campus Aesthetic Vibe:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Spacer(modifier = Modifier.height(6.dp))

              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                campusVibePresets.forEach { preset ->
                  val isSelected = selectedPreset?.id == preset.id && selectedImageUri == null
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) CampusPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier
                      .clickable {
                        selectedPreset = preset
                        selectedImageUri = null
                      }
                      .testTag("preset_chip_${preset.id}")
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Box(
                        modifier = Modifier
                          .size(14.dp)
                          .clip(CircleShape)
                          .background(Brush.linearGradient(preset.colors))
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = preset.tag,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                      )
                    }
                  }
                }
              }

              // Visual Image Preview
              Spacer(modifier = Modifier.height(10.dp))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(130.dp)
                  .clip(RoundedCornerShape(16.dp))
                  .testTag("attached_image_preview")
              ) {
                if (selectedImageUri != null) {
                  AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Attached photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                  )
                } else if (selectedPreset != null) {
                  Box(
                    modifier = Modifier
                      .fillMaxSize()
                      .background(Brush.linearGradient(selectedPreset!!.colors)),
                    contentAlignment = Alignment.Center
                  ) {
                    Column(
                      horizontalAlignment = Alignment.CenterHorizontally,
                      modifier = Modifier.padding(12.dp)
                    ) {
                      Icon(
                        imageVector = selectedPreset!!.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                      )
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = selectedPreset!!.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                      )
                      Text(
                        text = selectedPreset!!.subtitle,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.85f)
                      )
                    }
                  }
                }

                // Remove preview overlay button
                IconButton(
                  onClick = {
                    selectedImageUri = null
                    selectedPreset = null
                    isImageEnabled = false
                  },
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(28.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                ) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove photo",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(12.dp))

        // 6. Action Buttons: Cancel and Publish
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          OutlinedButton(
            onClick = onDismiss,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 46.dp)
              .testTag("cancel_vibe_dialog_button")
          ) {
            Text("Cancel", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
          }

          Button(
            onClick = {
              if (vibeText.isNotBlank()) {
                val imagePlaceholder = if (isImageEnabled) {
                  if (selectedImageUri != null) {
                    ImagePlaceholderData(
                      title = "Campus Photo Moment",
                      subtitle = "Shared by ${currentUser.name}",
                      categoryTag = "Campus Life 📸",
                      gradientColors = listOf(CampusPrimary, CampusSecondary),
                      icon = Icons.Default.PhotoCamera,
                      imageUri = selectedImageUri
                    )
                  } else if (selectedPreset != null) {
                    ImagePlaceholderData(
                      title = selectedPreset!!.title,
                      subtitle = selectedPreset!!.subtitle,
                      categoryTag = selectedPreset!!.tag,
                      gradientColors = selectedPreset!!.colors,
                      icon = selectedPreset!!.icon
                    )
                  } else null
                } else null

                onPublish(vibeText.trim(), selectedCategory, imagePlaceholder)
              }
            },
            enabled = vibeText.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = CampusPrimary,
              disabledContainerColor = CampusPrimary.copy(alpha = 0.4f)
            ),
            modifier = Modifier
              .weight(1.3f)
              .defaultMinSize(minHeight = 46.dp)
              .testTag("publish_vibe_button")
          ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Publish Vibe ✨", fontSize = 14.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}
