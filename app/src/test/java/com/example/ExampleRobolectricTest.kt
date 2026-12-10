package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("CampusVibe", appName)
  }

  @Test
  fun `verify repository poll voting and connect student`() {
    val repo = com.example.data.repository.CampusRepository()
    val initialPosts = repo.posts.value
    val pollPost = initialPosts.first { it.type == com.example.data.model.PostType.POLL }
    repo.votePoll(pollPost.id, 1)

    val updatedPost = repo.posts.value.first { it.id == pollPost.id }
    assertEquals(1, updatedPost.userVotedOptionId)

    val student = repo.discoverStudents.value.first()
    val initialConnected = student.isConnected
    repo.toggleConnect(student.id)
    val updatedStudent = repo.discoverStudents.value.first { it.id == student.id }
    assertEquals(!initialConnected, updatedStudent.isConnected)
  }
}
