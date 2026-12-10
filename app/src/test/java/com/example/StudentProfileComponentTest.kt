package com.example

import com.example.data.mock.MockStudentProfileDataSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentProfileComponentTest {

  @Test
  fun `verify mock student profile data source defaults`() {
    val sample = MockStudentProfileDataSource.sampleStudent
    assertNotNull(sample)
    assertEquals("Maya Lin", sample.name)
    assertEquals("avatar_2", sample.avatarKey)
    assertEquals("Computer Science & Artificial Intelligence", sample.universityMajor)
    assertTrue(sample.bio.contains("ethical AI"))
    assertTrue(sample.isVerified)
  }

  @Test
  fun `verify mock students list contains diverse university majors`() {
    val students = MockStudentProfileDataSource.mockStudents
    assertTrue("Mock students list should have multiple entries", students.size >= 4)

    val majors = students.map { it.universityMajor }
    assertTrue(majors.any { it.contains("Computer Science") })
    assertTrue(majors.any { it.contains("Mechanical Engineering") })
    assertTrue(majors.any { it.contains("Architecture") })
    assertTrue(majors.any { it.contains("Biochemistry") })

    // Verify all students have non-empty bios and names
    students.forEach { student ->
      assertTrue("Student name should not be blank", student.name.isNotBlank())
      assertTrue("Student major should not be blank", student.universityMajor.isNotBlank())
      assertTrue("Student bio should not be blank", student.bio.isNotBlank())
      assertNotNull("Student avatar should not be null", student.avatarKey)
    }
  }
}
