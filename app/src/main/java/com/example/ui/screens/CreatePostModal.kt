package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.CampusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostModal(
  viewModel: CampusViewModel,
  modifier: Modifier = Modifier
) {
  ModalBottomSheet(
    onDismissRequest = { viewModel.setShowCreateModal(false) },
    modifier = modifier.testTag("create_post_modal"),
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  ) {
    CreatePostScreen(
      viewModel = viewModel,
      onPostCreated = { viewModel.setShowCreateModal(false) },
      onCancel = { viewModel.setShowCreateModal(false) },
      modifier = Modifier.fillMaxHeight(0.92f)
    )
  }
}
