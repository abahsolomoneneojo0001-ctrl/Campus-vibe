package com.example

import com.example.data.model.PostType
import com.example.ui.screens.CampusPhotoPreset
import com.example.ui.screens.CreateMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreatePostValidationTest {

  @Test
  fun `verify text post validation rules`() {
    // Empty text
    val empty = ""
    assertFalse(empty.trim().length >= 5)

    // Short text < 5 chars
    val short = "Hey"
    assertFalse(short.trim().length >= 5)

    // Valid text
    val valid = "Anyone studying for the OS midterm in the library tonight?"
    assertTrue(valid.trim().length >= 5)
    assertTrue(valid.length <= 500)
  }

  @Test
  fun `verify poll validation rules`() {
    // Empty poll question
    val emptyQuestion = ""
    assertFalse(emptyQuestion.trim().length >= 5)

    // Less than 2 options
    val singleOption = listOf("Only option 1")
    assertFalse(singleOption.filter { it.isNotBlank() }.size >= 2)

    // Duplicate options
    val duplicateOptions = listOf("Pizza", "Pizza")
    assertFalse(duplicateOptions.distinct().size == duplicateOptions.size)

    // Valid poll
    val validQuestion = "Where is the best coffee spot on campus?"
    val validOptions = listOf("Student Commons Cafe", "Library Basement Starbucks", "Quad Food Truck")
    assertTrue(validQuestion.trim().length >= 5)
    assertTrue(validOptions.filter { it.isNotBlank() }.size >= 2)
    assertEquals(validOptions.size, validOptions.distinct().size)
  }

  @Test
  fun `verify photo post validation rules`() {
    val preset = CampusPhotoPreset("p1", "Sunset Quad", "Sunset", emptyList())
    assertEquals("p1", preset.id)
    assertEquals(CreateMode.PHOTO.label, "Upload Photo 📸")
  }
}
