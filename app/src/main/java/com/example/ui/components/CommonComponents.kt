package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Consistent color generator for avatars
val avatarGradients = listOf(
  Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))),
  Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFFB7185))),
  Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFF3B82F6))),
  Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF059669))),
  Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706))),
  Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E))),
  Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6366F1)))
)

@Composable
fun StudentAvatar(
  name: String,
  modifier: Modifier = Modifier,
  size: Dp = 44.dp,
  showOnline: Boolean = false,
  showVerified: Boolean = false,
  avatarKey: String = ""
) {
  val initial = name.firstOrNull()?.uppercase() ?: "S"
  val gradientIndex = (name.hashCode() and 0x7FFFFFFF) % avatarGradients.size
  val gradient = avatarGradients[gradientIndex]

  Box(modifier = modifier.size(size)) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .background(gradient),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = initial,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = (size.value * 0.42f).sp
      )
    }

    if (showOnline) {
      Box(
        modifier = Modifier
          .size(size * 0.28f)
          .align(Alignment.BottomEnd)
          .clip(CircleShape)
          .background(OnlineGreen)
          .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
      )
    }

    if (showVerified && !showOnline) {
      Icon(
        imageVector = Icons.Default.CheckCircle,
        contentDescription = "Verified Student",
        tint = VerifiedBadgeColor,
        modifier = Modifier
          .size(size * 0.35f)
          .align(Alignment.BottomEnd)
          .background(MaterialTheme.colorScheme.surface, CircleShape)
      )
    }
  }
}

private val VerifiedBadgeBackgroundColor = VerifiedBadgeColor.copy(alpha = 0.12f)
private val VerifiedBadgeBorder = androidx.compose.foundation.BorderStroke(1.dp, VerifiedBadgeColor.copy(alpha = 0.3f))

@Composable
fun VerifiedStudentBadge(
  modifier: Modifier = Modifier,
  compact: Boolean = false
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = VerifiedBadgeBackgroundColor,
    border = VerifiedBadgeBorder
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = Icons.Default.School,
        contentDescription = null,
        tint = VerifiedBadgeColor,
        modifier = Modifier.size(12.dp)
      )
      Text(
        text = if (compact) "Verified" else "Verified Student 🎓",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = VerifiedBadgeColor
      )
    }
  }
}

@Composable
fun CampusLocationPill(
  campus: String,
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null
) {
  Surface(
    modifier = modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Icon(
        imageVector = Icons.Default.LocationOn,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(14.dp)
      )
      Text(
        text = campus,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
fun VibeTagChip(
  text: String,
  modifier: Modifier = Modifier,
  isSelected: Boolean = false,
  onClick: (() -> Unit)? = null
) {
  Surface(
    modifier = modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
    shape = RoundedCornerShape(14.dp),
    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
  ) {
    Text(
      text = text,
      fontSize = 12.sp,
      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    )
  }
}
