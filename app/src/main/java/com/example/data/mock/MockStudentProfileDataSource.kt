package com.example.data.mock

/**
 * Data representation for a student profile item
 */
data class StudentProfileItem(
  val id: String,
  val name: String,
  val avatarKey: String,
  val universityMajor: String,
  val universityName: String,
  val academicLevel: String,
  val bio: String,
  val isVerified: Boolean = true,
  val gradYear: String = "Class of 2027",
  val interests: List<String> = emptyList(),
  val connectionsCount: Int = 120
)

/**
 * Mock data source providing rich sample student profiles with varied majors and bios
 */
object MockStudentProfileDataSource {

  val sampleStudent = StudentProfileItem(
    id = "mock_std_1",
    name = "Maya Lin",
    avatarKey = "avatar_2",
    universityMajor = "Computer Science & Artificial Intelligence",
    universityName = "State Metropolitan University",
    academicLevel = "Junior (300L)",
    bio = "Passionate about building ethical AI and campus robotics. Hackathon enthusiast, night-owl coffee drinker, and campus podcast host! 🚀✨",
    isVerified = true,
    gradYear = "Class of 2027",
    interests = listOf("Machine Learning", "Robotics", "Afrobeats", "Bouldering"),
    connectionsCount = 284
  )

  val mockStudents: List<StudentProfileItem> = listOf(
    sampleStudent,
    StudentProfileItem(
      id = "mock_std_2",
      name = "Devante Washington",
      avatarKey = "avatar_3",
      universityMajor = "Mechanical Engineering & Mechatronics",
      universityName = "Capital State Institute of Technology",
      academicLevel = "Senior (400L)",
      bio = "Designing autonomous solar rovers. Formula Student team captain, avid chess player, and 3D printing hobbyist. Always looking for team collaborators! ⚙️🏎️",
      isVerified = true,
      gradYear = "Class of 2026",
      interests = listOf("CAD", "Robotics", "Formula Racing", "Chess"),
      connectionsCount = 312
    ),
    StudentProfileItem(
      id = "mock_std_3",
      name = "Sophia Chen",
      avatarKey = "avatar_4",
      universityMajor = "Architecture & Urban Environmental Design",
      universityName = "State Metropolitan University",
      academicLevel = "Sophomore (200L)",
      bio = "Sketching campus architecture at sunset. Exploring sustainable wooden pavilions and bioclimatic campus dorm designs. Tea lover & cyclist 🌿🏛️",
      isVerified = true,
      gradYear = "Class of 2028",
      interests = listOf("Sustainable Design", "Urban Planning", "Photography", "Cycling"),
      connectionsCount = 195
    ),
    StudentProfileItem(
      id = "mock_std_4",
      name = "Amina Al-Mansoor",
      avatarKey = "avatar_6",
      universityMajor = "Biochemistry & Pre-Medicine",
      universityName = "Metro Health Sciences Academy",
      academicLevel = "Junior (300L)",
      bio = "Undergraduate oncology research assistant. Campus peer tutor for Organic Chemistry, marathon runner, and amateur violinist 🧬🎻",
      isVerified = true,
      gradYear = "Class of 2027",
      interests = listOf("Molecular Biology", "Pre-Med", "Running", "Classical Music"),
      connectionsCount = 240
    ),
    StudentProfileItem(
      id = "mock_std_5",
      name = "Liam O'Connor",
      avatarKey = "avatar_5",
      universityMajor = "Music Production & Sound Design",
      universityName = "Metropolis College of Fine Arts",
      academicLevel = "Freshman (100L)",
      bio = "Synthesizing lo-fi beats in the campus acoustic lab. Organizing Friday quad acoustic jam sessions and soundtracking student short films 🎧🎹",
      isVerified = true,
      gradYear = "Class of 2029",
      interests = listOf("Audio Engineering", "Synthesizers", "Jazz", "Film Scoring"),
      connectionsCount = 158
    )
  )
}
