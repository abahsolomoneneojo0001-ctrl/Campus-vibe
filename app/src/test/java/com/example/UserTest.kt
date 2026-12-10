package com.example

import com.example.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserTest {

  @Test
  fun `verify user default constructor and properties`() {
    val defaultUser = User()
    assertEquals("", defaultUser.userId)
    assertEquals("", defaultUser.displayName)
    assertEquals("", defaultUser.university)
    assertEquals("", defaultUser.department)
    assertTrue(defaultUser.interests.isEmpty())

    val user = User(
      userId = "student_123",
      displayName = "Alex Rivera",
      university = "State Metropolitan University",
      department = "Computer Science",
      faculty = "Science & Tech",
      level = "300L",
      interests = listOf("Coding", "Parties", "Gaming"),
      bio = "Passionate developer on campus"
    )

    assertEquals("student_123", user.userId)
    assertEquals("Alex Rivera", user.displayName)
    assertEquals("State Metropolitan University", user.university)
    assertEquals("Computer Science", user.department)
    assertEquals(3, user.interests.size)
    assertTrue(user.interests.contains("Coding"))
  }
}
