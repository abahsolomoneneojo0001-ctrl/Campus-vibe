package com.example.data.repository

import com.example.R
import com.example.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CampusRepository {

  // Current logged in user profile
  private val _currentUser = MutableStateFlow(
    StudentProfile(
      id = "user_me",
      name = "Alex Rivera",
      handle = "@alex_vibe",
      institution = "State Metropolitan University",
      faculty = "Science & Computing",
      department = "Computer Science",
      level = "300 Level (Junior)",
      campus = "North Lake Main Campus",
      city = "Metropolis",
      state = "Capital State",
      country = "United States",
      avatarKey = "avatar_1",
      bio = "CS 300L | Full-stack coder & campus DJ 🎧 | Coffee & hackathons addict. Looking for study buddies!",
      interests = listOf("Coding", "House Music", "Anime", "Campus Parties", "Basketball", "Foodie"),
      isVerified = true,
      isOnboarded = true
    )
  )
  val currentUser: StateFlow<StudentProfile> = _currentUser.asStateFlow()

  fun setCurrentUser(profile: StudentProfile) {
    _currentUser.value = profile
  }

  // Feed posts
  private val _posts = MutableStateFlow<List<Post>>(emptyList())
  val posts: StateFlow<List<Post>> = _posts.asStateFlow()

  // Comments for posts
  private val _comments = MutableStateFlow<Map<String, List<PostComment>>>(emptyMap())
  val comments: StateFlow<Map<String, List<PostComment>>> = _comments.asStateFlow()

  // Discover students
  private val _discoverStudents = MutableStateFlow<List<DiscoverStudent>>(emptyList())
  val discoverStudents: StateFlow<List<DiscoverStudent>> = _discoverStudents.asStateFlow()

  // Campus events
  private val _events = MutableStateFlow<List<CampusEvent>>(emptyList())
  val events: StateFlow<List<CampusEvent>> = _events.asStateFlow()

  // Conversations
  private val _conversations = MutableStateFlow<List<Conversation>>(emptyList())
  val conversations: StateFlow<List<Conversation>> = _conversations.asStateFlow()

  // Notifications
  private val _notifications = MutableStateFlow<List<CampusNotification>>(emptyList())
  val notifications: StateFlow<List<CampusNotification>> = _notifications.asStateFlow()

  // Active filter location
  private val _selectedCampus = MutableStateFlow("North Lake Main Campus")
  val selectedCampus: StateFlow<String> = _selectedCampus.asStateFlow()

  init {
    loadSeedData()
  }

  private fun loadSeedData() {
    // Seed posts
    _posts.value = listOf(
      Post(
        id = "p1",
        authorId = "s1",
        authorName = "Zara Chen",
        authorHandle = "@zarachen",
        authorAvatarKey = "avatar_2",
        authorInstitution = "State Metropolitan University",
        authorDepartment = "Architecture",
        authorLevel = "400L",
        isAuthorVerified = true,
        type = PostType.PHOTO,
        content = "Golden hour vibes right after submitting our studio 4 model! Who else survived submission week? 🏛️✨ We definitely earned the weekend off!",
        imageRes = R.drawable.campus_hero,
        timeAgo = "18m ago",
        likesCount = 142,
        isLiked = false,
        commentsCount = 28,
        campusTag = "North Lake Main Campus",
        tags = listOf("#ArchitectureStudio", "#CampusLife", "#SubmissionWeek")
      ),
      Post(
        id = "p2",
        authorId = "s2",
        authorName = "Jordan Hayes",
        authorHandle = "@jordanh",
        authorAvatarKey = "avatar_3",
        authorInstitution = "State Metropolitan University",
        authorDepartment = "Economics",
        authorLevel = "200L",
        isAuthorVerified = true,
        type = PostType.POLL,
        content = "Quick settlement before dinner: Where is the undisputed best food spot around campus?",
        timeAgo = "45m ago",
        likesCount = 89,
        isLiked = true,
        commentsCount = 42,
        campusTag = "North Lake Main Campus",
        tags = listOf("#CampusFood", "#FoodieVibes"),
        pollQuestion = "Best food spot around campus?",
        pollOptions = listOf(
          PollOption(1, "Mama's Kitchen (Behind Gate 2)", 184),
          PollOption(2, "Campus Cafeteria Grill", 52),
          PollOption(3, "Chicken Republic & Boba", 215),
          PollOption(4, "Late-night Shawarma Spot", 143)
        ),
        userVotedOptionId = 3
      ),
      Post(
        id = "p3",
        authorId = "s3",
        authorName = "Marcus Adebayo",
        authorHandle = "@marcus_tech",
        authorAvatarKey = "avatar_4",
        authorInstitution = "Tech Polytechnic Institute",
        authorDepartment = "Computer Engineering",
        authorLevel = "Final Year (500L)",
        isAuthorVerified = true,
        type = PostType.QUESTION,
        content = "Any final-year student here studying Computer Science or Comp Eng working on distributed systems or mobile apps for their capstone? Looking to form a study sprint group this Saturday!",
        timeAgo = "1h ago",
        likesCount = 63,
        commentsCount = 19,
        campusTag = "Tech Poly Central",
        tags = listOf("#TechStudents", "#FinalYear", "#StudySquad"),
        questionTopic = "Final Year Capstone Collaboration",
        answers = listOf(
          QuestionAnswer("a1", "Alex Rivera (You)", "Computer Science", "avatar_1", "I'm building an Android real-time platform! Let's definitely collaborate on campus at the innovation lab.", "30m ago", 8),
          QuestionAnswer("a2", "Elena Rostova", "Software Engineering", "avatar_5", "Working on microservices. Count me in for the sprint!", "45m ago", 5)
        )
      ),
      Post(
        id = "p4",
        authorId = "s4",
        authorName = "Freshers Union",
        authorHandle = "@freshers_committee",
        authorAvatarKey = "avatar_6",
        authorInstitution = "State Metropolitan University",
        authorDepartment = "Student Union",
        authorLevel = "Campus Org",
        isAuthorVerified = true,
        type = PostType.PHOTO,
        content = "WHO IS READY? Tonight is the Neon Welcome Party at the Student Union Quad! Glow sticks, campus DJs, and free pizza for all verified students! 🍕🎉 Bring your student ID!",
        imageRes = R.drawable.campus_event,
        timeAgo = "2h ago",
        likesCount = 389,
        commentsCount = 94,
        campusTag = "North Lake Main Campus",
        tags = listOf("#NeonNight", "#FreshersParty", "#SUGParty")
      ),
      Post(
        id = "p5",
        authorId = "s5",
        authorName = "Kavita Patel",
        authorHandle = "@kavitap_bio",
        authorAvatarKey = "avatar_7",
        authorInstitution = "City College of Arts",
        authorDepartment = "Biochemistry",
        authorLevel = "300L",
        isAuthorVerified = true,
        type = PostType.TEXT,
        content = "Friendly reminder: Organic Chemistry midterms are in 2 weeks. Group study session at the 4th floor quiet pods today at 4 PM. We have previous exam past questions and matcha cookies! 🍪🧪",
        timeAgo = "3h ago",
        likesCount = 54,
        commentsCount = 12,
        campusTag = "City Campus East",
        tags = listOf("#Biochem", "#StudyGroup", "#MidtermPrep")
      )
    )

    // Seed Discover Students
    _discoverStudents.value = listOf(
      DiscoverStudent(
        id = "s1",
        name = "Zara Chen",
        handle = "@zarachen",
        avatarKey = "avatar_2",
        institution = "State Metropolitan University",
        faculty = "Environmental Sciences",
        department = "Architecture",
        level = "400L (Senior)",
        distanceDesc = "0.2 km away · Architecture Studio",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Making models, drinking iced coffee, and sketching campus facades 📐☕",
        interests = listOf("Architecture", "Photography", "Anime", "Thrifting"),
        mutualFriendsCount = 7,
        mutualNames = listOf("Jordan H.", "Elena R.", "Leo T."),
        vibeStatus = "Finishing model renderings 🏛️",
        matchPercentage = 94,
        isConnected = false,
        isFollowed = false,
        isVerified = true,
        friendshipGoal = "Hang out & coffee walks"
      ),
      DiscoverStudent(
        id = "s2",
        name = "Jordan Hayes",
        handle = "@jordanh",
        avatarKey = "avatar_3",
        institution = "State Metropolitan University",
        faculty = "Social Sciences",
        department = "Economics",
        level = "200L (Sophomore)",
        distanceDesc = "0.5 km away · Cafeteria Lounge",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Campus debater, thrift enthusiast, basketball guard 🏀 Let's grab lunch!",
        interests = listOf("Basketball", "Debate & Politics", "Foodie", "Sneakers"),
        mutualFriendsCount = 12,
        mutualNames = listOf("Marcus A.", "Alex Rivera"),
        vibeStatus = "Hunting for best burger 🍔",
        matchPercentage = 88,
        isConnected = true,
        isFollowed = true,
        isVerified = true,
        friendshipGoal = "Campus hangout & sports"
      ),
      DiscoverStudent(
        id = "s3",
        name = "Marcus Adebayo",
        handle = "@marcus_tech",
        avatarKey = "avatar_4",
        institution = "Tech Polytechnic Institute",
        faculty = "Engineering",
        department = "Computer Engineering",
        level = "Final Year (500L)",
        distanceDesc = "1.8 km away · Robotics Workshop",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Robotics & IoT nerd 🤖 Hardware hacker. Organizing the regional hackathon!",
        interests = listOf("Coding", "Robotics", "Gaming", "Afrobeats"),
        mutualFriendsCount = 9,
        mutualNames = listOf("Alex Rivera", "Kavita P."),
        vibeStatus = "Debugging firmware late night 💻",
        matchPercentage = 96,
        isConnected = true,
        isFollowed = true,
        isVerified = true,
        friendshipGoal = "Hackathon team & Coding buddy"
      ),
      DiscoverStudent(
        id = "s5",
        name = "Kavita Patel",
        handle = "@kavitap_bio",
        avatarKey = "avatar_7",
        institution = "City College of Arts",
        faculty = "Biological Sciences",
        department = "Biochemistry",
        level = "300L (Junior)",
        distanceDesc = "0.8 km away · Main Science Library",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Pre-med life 🧬 Marathon runner 🏃‍♀️ Always in search of quiet campus study nooks.",
        interests = listOf("Running", "Late Night Study", "Indie Rock", "Foodie"),
        mutualFriendsCount = 4,
        mutualNames = listOf("Zara Chen"),
        vibeStatus = "Studying organic chemistry 📚",
        matchPercentage = 82,
        isConnected = false,
        isFollowed = false,
        isVerified = true,
        friendshipGoal = "Study buddy & library partner"
      ),
      DiscoverStudent(
        id = "s6",
        name = "Liam O'Connor",
        handle = "@liam_music",
        avatarKey = "avatar_8",
        institution = "State Metropolitan University",
        faculty = "Arts & Humanities",
        department = "Music & Sound Design",
        level = "100L (Freshman)",
        distanceDesc = "0.3 km away · Music Hall Quad",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Guitarist, lo-fi producer, newcomer on campus! Show me around? 🎸🎶",
        interests = listOf("House Music", "Guitar", "Campus Parties", "Skateboarding"),
        mutualFriendsCount = 3,
        mutualNames = listOf("Jordan H."),
        vibeStatus = "Jamming on the quad lawn 🎵",
        matchPercentage = 91,
        isConnected = false,
        isFollowed = false,
        isVerified = true,
        friendshipGoal = "Music jam & make campus friends"
      ),
      DiscoverStudent(
        id = "s7",
        name = "Amina Bello",
        handle = "@amina_law",
        avatarKey = "avatar_9",
        institution = "State Metropolitan University",
        faculty = "Faculty of Law",
        department = "Public Law",
        level = "400L (Senior)",
        distanceDesc = "1.2 km away · Moot Court Hall",
        city = "Metropolis",
        state = "Capital State",
        country = "United States",
        bio = "Moot court advocate ⚖️ Student council leader. Avid reader & hot tea enthusiast.",
        interests = listOf("Debate & Politics", "Podcasts", "Fashion & Thrifting", "Coffee"),
        mutualFriendsCount = 15,
        mutualNames = listOf("Zara Chen", "Jordan Hayes", "Marcus A."),
        vibeStatus = "Preparing moot court brief 📝",
        matchPercentage = 85,
        isConnected = false,
        isFollowed = false,
        isVerified = true,
        friendshipGoal = "Networking & good conversations"
      )
    )

    // Seed Events
    _events.value = listOf(
      CampusEvent(
        id = "e1",
        title = "Neon Freshers Welcome Bash 2026",
        organizer = "Campus Student Union",
        organizerAvatarKey = "avatar_6",
        category = "Parties",
        dateDisplay = "Tonight, 8:00 PM",
        timeDisplay = "8:00 PM - 2:00 AM",
        venue = "Student Union Central Quad",
        campus = "North Lake Main Campus",
        institution = "State Metropolitan University",
        description = "Kick off the semester with neon lights, campus DJs, dance battles, and free food! All colleges and universities welcome with student ID.",
        attendeeCount = 482,
        isAttending = true,
        imageRes = R.drawable.campus_event,
        priceTag = "Free Entry w/ Student ID",
        tags = listOf("Party", "DJs", "Freshers", "Free Food")
      ),
      CampusEvent(
        id = "e2",
        title = "Inter-University Hackathon: VibeHacks",
        organizer = "Metropolitan Tech Society",
        organizerAvatarKey = "avatar_4",
        category = "Tech",
        dateDisplay = "Sat, Oct 11 • 9:00 AM",
        timeDisplay = "36-Hour Sprint",
        venue = "Engineering & Tech Atrium",
        campus = "Tech Poly Central",
        institution = "Tech Polytechnic Institute",
        description = "Build cutting-edge web, mobile, and AI solutions with students from 8 institutions in our state. Mentorship, swag, and $5,000 prizes!",
        attendeeCount = 210,
        isAttending = false,
        priceTag = "Free • Meals Provided",
        tags = listOf("Hackathon", "Coding", "Prizes", "Teams")
      ),
      CampusEvent(
        id = "e3",
        title = "Midnight Bonfire & Acoustic Jam",
        organizer = "Campus Acoustic Club",
        organizerAvatarKey = "avatar_8",
        category = "Music",
        dateDisplay = "Wed, Oct 15 • 9:30 PM",
        timeDisplay = "9:30 PM - Midnight",
        venue = "Lakeside Amphitheater",
        campus = "North Lake Main Campus",
        institution = "State Metropolitan University",
        description = "S'mores, cozy fire pits, acoustic guitars, and open mic. Relax after midterms under the campus stars.",
        attendeeCount = 135,
        isAttending = true,
        priceTag = "Free",
        tags = listOf("Acoustic", "Campfire", "Open Mic")
      ),
      CampusEvent(
        id = "e4",
        title = "Varsity Derby: Metro Univ vs City Poly",
        organizer = "University Athletics Board",
        organizerAvatarKey = "avatar_3",
        category = "Sports",
        dateDisplay = "Sat, Oct 18 • 4:00 PM",
        timeDisplay = "4:00 PM - 7:00 PM",
        venue = "Olympic Stadium Arena",
        campus = "North Lake Main Campus",
        institution = "State Metropolitan University",
        description = "The biggest football match of the semester! Wear your institution colors. Pep rally starts 1 hour before kickoff.",
        attendeeCount = 890,
        isAttending = false,
        priceTag = "$3 Students",
        tags = listOf("Football", "Derby", "Tailgate")
      )
    )

    // Seed Conversations (Direct Chats with Connected Peers + Study & Social Group Chats)
    val me = _currentUser.value
    _conversations.value = listOf(
      Conversation(
        studentId = "s2",
        studentName = "Jordan Hayes",
        studentHandle = "@jordanh",
        studentAvatarKey = "avatar_3",
        studentInstitution = "State Metropolitan University",
        studentDept = "Economics",
        isOnline = true,
        isConnectedPeer = true,
        conversationType = ConversationType.DIRECT,
        memberIds = listOf(me.id, "s2"),
        lastMessage = "Are you coming through the SU quad before the party?",
        lastTime = "12:15 PM",
        unreadCount = 1,
        messages = listOf(
          ChatMessage(
            id = "m1",
            senderId = "s2",
            text = "Hey Alex! You seeing the crowd at the quad right now?",
            timestamp = "12:05 PM",
            isFromMe = false,
            senderName = "Jordan Hayes",
            senderAvatarKey = "avatar_3",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s2", me.id),
            readByNames = listOf("Alex Rivera"),
            readAtDisplay = "12:08 PM"
          ),
          ChatMessage(
            id = "m2",
            senderId = me.id,
            text = "Yeah just walked past! Line for free merch is moving fast.",
            timestamp = "12:10 PM",
            isFromMe = true,
            senderName = me.name,
            senderAvatarKey = me.avatarKey,
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf(me.id, "s2"),
            readByNames = listOf("Jordan Hayes"),
            readAtDisplay = "12:12 PM"
          ),
          ChatMessage(
            id = "m3",
            senderId = "s2",
            text = "Are you coming through the SU quad before the party?",
            timestamp = "12:15 PM",
            isFromMe = false,
            senderName = "Jordan Hayes",
            senderAvatarKey = "avatar_3",
            deliveryStatus = MessageDeliveryStatus.DELIVERED,
            readBy = listOf("s2")
          )
        )
      ),
      Conversation(
        studentId = "grp_study_cs300",
        studentName = "CS 300L Study & Algo Squad",
        studentHandle = "Study Group",
        studentAvatarKey = "avatar_4",
        studentInstitution = "State Metropolitan University",
        studentDept = "Computer Science & Eng",
        isOnline = true,
        conversationType = ConversationType.STUDY_GROUP,
        groupTopic = "Distributed Systems & Midterms",
        groupDescription = "Prep pod for 300L algorithms, Android labs, and Saturday sprint.",
        memberIds = listOf(me.id, "s3", "s5", "s1"),
        members = listOf(
          GroupMember(me.id, me.name, me.handle, me.avatarKey, me.department, true),
          GroupMember("s3", "Marcus Adebayo", "@marcus_tech", "avatar_4", "Computer Engineering", true),
          GroupMember("s5", "Kavita Patel", "@kavitap_bio", "avatar_7", "Biochemistry", true),
          GroupMember("s1", "Zara Chen", "@zarachen", "avatar_2", "Architecture", false)
        ),
        lastMessage = "Marcus: Uploaded our consensus slides to the lab folder!",
        lastTime = "11:42 AM",
        unreadCount = 2,
        messages = listOf(
          ChatMessage(
            id = "gm1",
            senderId = me.id,
            text = "Are we still meeting on the 3rd floor Innovation Lab at 4 PM?",
            timestamp = "11:20 AM",
            isFromMe = true,
            senderName = me.name,
            senderAvatarKey = me.avatarKey,
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf(me.id, "s3", "s5"),
            readByNames = listOf("Marcus Adebayo", "Kavita Patel"),
            readAtDisplay = "11:24 AM"
          ),
          ChatMessage(
            id = "gm2",
            senderId = "s5",
            text = "Yes! Bringing extra whiteboard markers and iced matcha.",
            timestamp = "11:35 AM",
            isFromMe = false,
            senderName = "Kavita Patel",
            senderAvatarKey = "avatar_7",
            deliveryStatus = MessageDeliveryStatus.DELIVERED,
            readBy = listOf("s5", "s3")
          ),
          ChatMessage(
            id = "gm3",
            senderId = "s3",
            text = "Uploaded our consensus slides to the lab folder!",
            timestamp = "11:42 AM",
            isFromMe = false,
            senderName = "Marcus Adebayo",
            senderAvatarKey = "avatar_4",
            deliveryStatus = MessageDeliveryStatus.DELIVERED,
            readBy = listOf("s3")
          )
        )
      ),
      Conversation(
        studentId = "grp_social_quad",
        studentName = "North Lake Quad & Party Crew 🎉",
        studentHandle = "Social Group",
        studentAvatarKey = "avatar_6",
        studentInstitution = "State Metropolitan University",
        studentDept = "Campus Socials",
        isOnline = true,
        conversationType = ConversationType.SOCIAL_GROUP,
        groupTopic = "Weekend Hangouts & Campus Events",
        groupDescription = "Meetups before concerts, food runs, and Neon Welcome Bash squad.",
        memberIds = listOf(me.id, "s2", "s6", "s7"),
        members = listOf(
          GroupMember(me.id, me.name, me.handle, me.avatarKey, me.department, true),
          GroupMember("s2", "Jordan Hayes", "@jordanh", "avatar_3", "Economics", true),
          GroupMember("s6", "Liam O'Connor", "@liam_music", "avatar_8", "Music & Sound Design", true),
          GroupMember("s7", "Amina Bello", "@amina_law", "avatar_9", "Public Law", false)
        ),
        lastMessage = "Liam: Bringing my acoustic guitar for the after-party bonfire!",
        lastTime = "10:15 AM",
        unreadCount = 0,
        messages = listOf(
          ChatMessage(
            id = "sm1",
            senderId = "s2",
            text = "Who is down for burgers at Mama's Kitchen at 6 PM before the bash?",
            timestamp = "9:50 AM",
            isFromMe = false,
            senderName = "Jordan Hayes",
            senderAvatarKey = "avatar_3",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s2", me.id, "s6"),
            readByNames = listOf("Alex Rivera", "Liam O'Connor"),
            readAtDisplay = "9:58 AM"
          ),
          ChatMessage(
            id = "sm2",
            senderId = me.id,
            text = "Count me in! Let's meet by the Student Union fountain.",
            timestamp = "10:02 AM",
            isFromMe = true,
            senderName = me.name,
            senderAvatarKey = me.avatarKey,
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf(me.id, "s2", "s6", "s7"),
            readByNames = listOf("Jordan Hayes", "Liam O'Connor", "Amina Bello"),
            readAtDisplay = "10:09 AM"
          ),
          ChatMessage(
            id = "sm3",
            senderId = "s6",
            text = "Bringing my acoustic guitar for the after-party bonfire!",
            timestamp = "10:15 AM",
            isFromMe = false,
            senderName = "Liam O'Connor",
            senderAvatarKey = "avatar_8",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s6", me.id),
            readByNames = listOf("Alex Rivera"),
            readAtDisplay = "10:18 AM"
          )
        )
      ),
      Conversation(
        studentId = "s3",
        studentName = "Marcus Adebayo",
        studentHandle = "@marcus_tech",
        studentAvatarKey = "avatar_4",
        studentInstitution = "Tech Polytechnic Institute",
        studentDept = "Comp Engineering",
        isOnline = true,
        isConnectedPeer = true,
        conversationType = ConversationType.DIRECT,
        memberIds = listOf(me.id, "s3"),
        lastMessage = "Let's lock in our hackathon squad by Friday bro!",
        lastTime = "Yesterday",
        unreadCount = 0,
        messages = listOf(
          ChatMessage(
            id = "m4",
            senderId = me.id,
            text = "Yo Marcus, loved your post on distributed systems.",
            timestamp = "Yesterday",
            isFromMe = true,
            senderName = me.name,
            senderAvatarKey = me.avatarKey,
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf(me.id, "s3"),
            readByNames = listOf("Marcus Adebayo"),
            readAtDisplay = "Yesterday"
          ),
          ChatMessage(
            id = "m5",
            senderId = "s3",
            text = "Thanks man! We should definitely team up for VibeHacks.",
            timestamp = "Yesterday",
            isFromMe = false,
            senderName = "Marcus Adebayo",
            senderAvatarKey = "avatar_4",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s3", me.id),
            readByNames = listOf("Alex Rivera")
          ),
          ChatMessage(
            id = "m6",
            senderId = "s3",
            text = "Let's lock in our hackathon squad by Friday bro!",
            timestamp = "Yesterday",
            isFromMe = false,
            senderName = "Marcus Adebayo",
            senderAvatarKey = "avatar_4",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s3", me.id),
            readByNames = listOf("Alex Rivera")
          )
        )
      ),
      Conversation(
        studentId = "grp_study_bio",
        studentName = "Pre-Med & Biochem Notes Lab",
        studentHandle = "Study Group",
        studentAvatarKey = "avatar_7",
        studentInstitution = "City College of Arts",
        studentDept = "Biochemistry",
        isOnline = true,
        conversationType = ConversationType.STUDY_GROUP,
        groupTopic = "Midterm Past Questions",
        groupDescription = "Sharing flashcards and quiet library pod bookings.",
        memberIds = listOf(me.id, "s5", "s7"),
        members = listOf(
          GroupMember(me.id, me.name, me.handle, me.avatarKey, me.department, true),
          GroupMember("s5", "Kavita Patel", "@kavitap_bio", "avatar_7", "Biochemistry", true),
          GroupMember("s7", "Amina Bello", "@amina_law", "avatar_9", "Public Law", false)
        ),
        lastMessage = "Kavita: 4th floor quiet pod #4 is booked for 4 PM today.",
        lastTime = "Yesterday",
        unreadCount = 0,
        messages = listOf(
          ChatMessage(
            id = "bm1",
            senderId = "s5",
            text = "4th floor quiet pod #4 is booked for 4 PM today.",
            timestamp = "Yesterday",
            isFromMe = false,
            senderName = "Kavita Patel",
            senderAvatarKey = "avatar_7",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s5", me.id),
            readByNames = listOf("Alex Rivera"),
            readAtDisplay = "Yesterday"
          )
        )
      ),
      Conversation(
        studentId = "s1",
        studentName = "Zara Chen",
        studentHandle = "@zarachen",
        studentAvatarKey = "avatar_2",
        studentInstitution = "State Metropolitan University",
        studentDept = "Architecture",
        isOnline = false,
        isConnectedPeer = false,
        conversationType = ConversationType.DIRECT,
        memberIds = listOf(me.id, "s1"),
        lastMessage = "Thanks for the notes! You saved my life haha",
        lastTime = "2d ago",
        unreadCount = 0,
        messages = listOf(
          ChatMessage(
            id = "m7",
            senderId = me.id,
            text = "Here are the photos of the lecture slides!",
            timestamp = "2d ago",
            isFromMe = true,
            senderName = me.name,
            senderAvatarKey = me.avatarKey,
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf(me.id, "s1"),
            readByNames = listOf("Zara Chen"),
            readAtDisplay = "2d ago"
          ),
          ChatMessage(
            id = "m8",
            senderId = "s1",
            text = "Thanks for the notes! You saved my life haha",
            timestamp = "2d ago",
            isFromMe = false,
            senderName = "Zara Chen",
            senderAvatarKey = "avatar_2",
            deliveryStatus = MessageDeliveryStatus.READ,
            readBy = listOf("s1", me.id),
            readByNames = listOf("Alex Rivera")
          )
        )
      )
    )

    // Seed Notifications
    _notifications.value = listOf(
      CampusNotification(
        id = "n1",
        title = "New Connection Request",
        message = "Liam O'Connor (Music 100L) wants to connect with you.",
        timeAgo = "10m ago",
        type = NotificationType.CONNECTION_REQUEST,
        senderAvatarKey = "avatar_8",
        actionLabel = "Accept"
      ),
      CampusNotification(
        id = "n2",
        title = "Poll Result",
        message = "The poll 'Best food spot around campus?' has reached over 500 student votes!",
        timeAgo = "1h ago",
        type = NotificationType.POLL_VOTE,
        senderAvatarKey = "avatar_3"
      ),
      CampusNotification(
        id = "n3",
        title = "Event Reminder",
        message = "Neon Freshers Welcome Bash starts in 4 hours at the Quad. 482 students attending.",
        timeAgo = "3h ago",
        type = NotificationType.EVENT_REMINDER,
        senderAvatarKey = "avatar_6"
      ),
      CampusNotification(
        id = "n4",
        title = "Connection Accepted",
        message = "Marcus Adebayo accepted your connection request.",
        timeAgo = "Yesterday",
        type = NotificationType.CONNECTION_ACCEPTED,
        senderAvatarKey = "avatar_4"
      )
    )

    // Seed Threaded Comments for Posts
    _comments.value = mapOf(
      "feed_1" to listOf(
        PostComment(
          id = "c_f1_1",
          postId = "feed_1",
          authorName = "Elena Rostova",
          authorAvatarKey = "avatar_1",
          authorDept = "Computer Science · 300L",
          text = "The view from the Architecture building is honestly unmatched! Did you take this with a telephoto lens or just your phone?",
          timeAgo = "14m ago",
          likes = 12,
          isLiked = false,
          replies = listOf(
            PostComment(
              id = "c_f1_1_r1",
              postId = "feed_1",
              authorName = "Zara Chen",
              authorAvatarKey = "avatar_2",
              authorDept = "Architecture · 400L",
              text = "Just my Pixel phone with portrait mode! Golden hour lighting did all the magic ✨",
              timeAgo = "11m ago",
              likes = 8,
              isLiked = true,
              parentId = "c_f1_1",
              replyToAuthor = "Elena Rostova"
            ),
            PostComment(
              id = "c_f1_1_r2",
              postId = "feed_1",
              authorName = "Marcus Adebayo",
              authorAvatarKey = "avatar_3",
              authorDept = "Robotics & AI · 500L",
              text = "Can confirm, the 7th floor patio is the best quiet study spot on North Lake campus!",
              timeAgo = "6m ago",
              likes = 5,
              isLiked = false,
              parentId = "c_f1_1",
              replyToAuthor = "Zara Chen"
            )
          )
        ),
        PostComment(
          id = "c_f1_2",
          postId = "feed_1",
          authorName = "Jordan Taylor",
          authorAvatarKey = "avatar_4",
          authorDept = "Economics · 200L",
          text = "Can non-architecture students access the 7th floor studio or is it keycard locked?",
          timeAgo = "8m ago",
          likes = 4,
          isLiked = false,
          replies = listOf(
            PostComment(
              id = "c_f1_2_r1",
              postId = "feed_1",
              authorName = "Zara Chen",
              authorAvatarKey = "avatar_2",
              authorDept = "Architecture · 400L",
              text = "Open until 8 PM on weekdays with any valid student ID! Just tap at the front desk 🎓",
              timeAgo = "4m ago",
              likes = 6,
              isLiked = false,
              parentId = "c_f1_2",
              replyToAuthor = "Jordan Taylor"
            )
          )
        )
      ),
      "feed_2" to listOf(
        PostComment(
          id = "c_f2_1",
          postId = "feed_2",
          authorName = "Alex Rivera",
          authorAvatarKey = "avatar_1",
          authorDept = "Computer Science · 300L",
          text = "Looking for 1 frontend dev and 1 designer for an AI campus map project! DM me or reply here 🚀",
          timeAgo = "32m ago",
          likes = 19,
          isLiked = true,
          replies = listOf(
            PostComment(
              id = "c_f2_1_r1",
              postId = "feed_2",
              authorName = "Liam Vance",
              authorAvatarKey = "avatar_5",
              authorDept = "Music Production · 100L",
              text = "I do UI/UX and audio design! Would love to team up, pinged you!",
              timeAgo = "20m ago",
              likes = 7,
              isLiked = false,
              parentId = "c_f2_1",
              replyToAuthor = "Alex Rivera"
            )
          )
        ),
        PostComment(
          id = "c_f2_2",
          postId = "feed_2",
          authorName = "Amina Bello",
          authorAvatarKey = "avatar_6",
          authorDept = "Law & Public Policy · 400L",
          text = "Are there tracks for policy / legal-tech projects as well?",
          timeAgo = "25m ago",
          likes = 9,
          isLiked = false,
          replies = listOf(
            PostComment(
              id = "c_f2_2_r1",
              postId = "feed_2",
              authorName = "Dev Marcus",
              authorAvatarKey = "avatar_3",
              authorDept = "Robotics & AI · 500L",
              text = "Yes! Track 3 is 'Civic & Campus Governance Tech'. You should definitely submit!",
              timeAgo = "15m ago",
              likes = 11,
              isLiked = true,
              parentId = "c_f2_2",
              replyToAuthor = "Amina Bello"
            )
          )
        )
      ),
      "p1" to listOf(
        PostComment(
          id = "c_p1_1",
          postId = "p1",
          authorName = "Elena Rostova",
          authorAvatarKey = "avatar_1",
          authorDept = "Software · 300L",
          text = "Golden hour vibes are immaculate! Great capture 🙌",
          timeAgo = "1h ago",
          likes = 3,
          isLiked = false
        )
      )
    )
  }

  // Actions
  fun toggleLike(postId: String) {
    _posts.update { list ->
      list.map { post ->
        if (post.id == postId) {
          val newLiked = !post.isLiked
          val newCount = if (newLiked) post.likesCount + 1 else post.likesCount - 1
          post.copy(isLiked = newLiked, likesCount = newCount)
        } else post
      }
    }
  }

  fun toggleBookmark(postId: String) {
    _posts.update { list ->
      list.map { post ->
        if (post.id == postId) post.copy(isBookmarked = !post.isBookmarked) else post
      }
    }
  }

  fun votePoll(postId: String, optionId: Int) {
    _posts.update { list ->
      list.map { post ->
        if (post.id == postId && post.pollOptions != null) {
          val previousVote = post.userVotedOptionId
          val updatedOptions = post.pollOptions.map { opt ->
            when (opt.id) {
              optionId -> opt.copy(votes = opt.votes + 1)
              previousVote -> opt.copy(votes = maxOf(0, opt.votes - 1))
              else -> opt
            }
          }
          post.copy(pollOptions = updatedOptions, userVotedOptionId = optionId)
        } else post
      }
    }
  }

  fun answerQuestion(postId: String, answerText: String) {
    val user = _currentUser.value
    val newAnswer = QuestionAnswer(
      id = "ans_${System.currentTimeMillis()}",
      authorName = user.name,
      authorDepartment = user.department,
      authorAvatarKey = user.avatarKey,
      text = answerText,
      timeAgo = "Just now",
      upvotes = 1
    )
    _posts.update { list ->
      list.map { post ->
        if (post.id == postId) {
          post.copy(
            answers = listOf(newAnswer) + post.answers,
            commentsCount = post.commentsCount + 1
          )
        } else post
      }
    }
  }

  fun addComment(
    postId: String,
    commentText: String,
    parentCommentId: String? = null,
    replyToAuthor: String? = null
  ) {
    val user = _currentUser.value
    val newComment = PostComment(
      id = "c_${System.currentTimeMillis()}",
      postId = postId,
      authorName = user.name,
      authorAvatarKey = user.avatarKey,
      authorDept = user.department,
      text = commentText,
      timeAgo = "Just now",
      parentId = parentCommentId,
      replyToAuthor = replyToAuthor
    )
    _comments.update { map ->
      val currentList = map[postId] ?: emptyList()
      if (parentCommentId != null) {
        val updated = currentList.map { parent ->
          if (parent.id == parentCommentId) {
            parent.copy(replies = parent.replies + newComment)
          } else {
            parent.copy(
              replies = parent.replies.map { sub ->
                if (sub.id == parentCommentId) sub.copy(replies = sub.replies + newComment) else sub
              }
            )
          }
        }
        map + (postId to updated)
      } else {
        map + (postId to (currentList + newComment))
      }
    }
    _posts.update { list ->
      list.map { if (it.id == postId) it.copy(commentsCount = it.commentsCount + 1) else it }
    }
  }

  fun toggleLikeComment(postId: String, commentId: String) {
    _comments.update { map ->
      val currentList = map[postId] ?: return@update map
      val updated = currentList.map { parent ->
        if (parent.id == commentId) {
          val liked = !parent.isLiked
          val diff = if (liked) 1 else -1
          parent.copy(isLiked = liked, likes = (parent.likes + diff).coerceAtLeast(0))
        } else {
          parent.copy(
            replies = parent.replies.map { sub ->
              if (sub.id == commentId) {
                val liked = !sub.isLiked
                val diff = if (liked) 1 else -1
                sub.copy(isLiked = liked, likes = (sub.likes + diff).coerceAtLeast(0))
              } else sub
            }
          )
        }
      }
      map + (postId to updated)
    }
  }

  fun createPost(
    type: PostType,
    content: String,
    pollOptions: List<String> = emptyList(),
    questionTopic: String? = null,
    tags: List<String> = emptyList(),
    imageUri: String? = null
  ) {
    val user = _currentUser.value
    val newPost = Post(
      id = "p_${System.currentTimeMillis()}",
      authorId = user.id,
      authorName = user.name,
      authorHandle = user.handle,
      authorAvatarKey = user.avatarKey,
      authorInstitution = user.institution,
      authorDepartment = user.department,
      authorLevel = user.level,
      isAuthorVerified = user.isVerified,
      type = type,
      content = content,
      imageUri = imageUri,
      timeAgo = "Just now",
      likesCount = 0,
      commentsCount = 0,
      campusTag = user.campus,
      tags = tags,
      pollQuestion = if (type == PostType.POLL) content else null,
      pollOptions = if (type == PostType.POLL && pollOptions.isNotEmpty()) {
        pollOptions.mapIndexed { idx, opt -> PollOption(idx + 1, opt, 0) }
      } else null,
      questionTopic = if (type == PostType.QUESTION) questionTopic ?: content else null
    )
    _posts.update { listOf(newPost) + it }
    _currentUser.update { it.copy(postsCount = it.postsCount + 1, vibePoints = it.vibePoints + 25) }
  }

  fun toggleConnect(studentId: String) {
    var updatedConnectedState = false
    _discoverStudents.update { list ->
      list.map { student ->
        if (student.id == studentId) {
          val newConnected = !student.isConnected
          updatedConnectedState = newConnected
          student.copy(isConnected = newConnected)
        } else student
      }
    }
    _conversations.update { convs ->
      convs.map { conv ->
        if (!conv.isGroupChat && conv.studentId == studentId) {
          conv.copy(isConnectedPeer = updatedConnectedState)
        } else conv
      }
    }
  }

  fun toggleFollow(studentId: String) {
    _discoverStudents.update { list ->
      list.map { student ->
        if (student.id == studentId) student.copy(isFollowed = !student.isFollowed) else student
      }
    }
  }

  fun toggleEventAttendance(eventId: String) {
    _events.update { list ->
      list.map { event ->
        if (event.id == eventId) {
          val newAttending = !event.isAttending
          val newCount = if (newAttending) event.attendeeCount + 1 else event.attendeeCount - 1
          event.copy(isAttending = newAttending, attendeeCount = newCount)
        } else event
      }
    }
  }

  fun openOrCreateDirectConversation(student: DiscoverStudent): Conversation {
    val existing = _conversations.value.find { !it.isGroupChat && it.studentId == student.id }
    if (existing != null) {
      return existing
    }
    val me = _currentUser.value
    val newConv = Conversation(
      studentId = student.id,
      studentName = student.name,
      studentHandle = student.handle,
      studentAvatarKey = student.avatarKey,
      studentInstitution = student.institution,
      studentDept = student.department,
      isOnline = true,
      isConnectedPeer = student.isConnected,
      conversationType = ConversationType.DIRECT,
      memberIds = listOf(me.id, student.id),
      lastMessage = "Connected on CampusVibe — say hello!",
      lastTime = "Now",
      unreadCount = 0,
      messages = emptyList(),
      updatedAtMillis = System.currentTimeMillis()
    )
    _conversations.update { listOf(newConv) + it }
    return newConv
  }

  fun createGroupConversation(
    title: String,
    groupType: ConversationType,
    description: String,
    topic: String,
    selectedMembers: List<DiscoverStudent>,
    customId: String? = null,
    isFirestoreSynced: Boolean = false
  ): Conversation {
    require(groupType != ConversationType.DIRECT) { "Group conversation requires STUDY_GROUP or SOCIAL_GROUP" }
    val me = _currentUser.value
    val convId = customId ?: "grp_${groupType.name.lowercase()}_${System.currentTimeMillis()}"
    val groupMembers = listOf(
      GroupMember(me.id, me.name, me.handle, me.avatarKey, me.department, true)
    ) + selectedMembers.map {
      GroupMember(it.id, it.name, it.handle, it.avatarKey, it.department, true)
    }
    val welcomeMessage = ChatMessage(
      id = "m_${System.currentTimeMillis()}",
      senderId = me.id,
      text = "Created ${groupType.label.lowercase()} \"$title\" — welcome everyone!",
      timestamp = "Just now",
      isFromMe = true,
      senderName = me.name,
      senderAvatarKey = me.avatarKey,
      deliveryStatus = MessageDeliveryStatus.SENT,
      readBy = listOf(me.id),
      readByNames = emptyList()
    )
    val newGroup = Conversation(
      studentId = convId,
      studentName = title.trim(),
      studentHandle = groupType.label,
      studentAvatarKey = selectedMembers.firstOrNull()?.avatarKey ?: me.avatarKey,
      studentInstitution = me.institution,
      studentDept = topic.ifBlank { groupType.label },
      isOnline = true,
      lastMessage = "${me.name}: ${welcomeMessage.text}",
      lastTime = "Just now",
      unreadCount = 0,
      messages = listOf(welcomeMessage),
      conversationType = groupType,
      groupDescription = description.trim(),
      groupTopic = topic.trim(),
      members = groupMembers,
      memberIds = groupMembers.map { it.id },
      isConnectedPeer = true,
      updatedAtMillis = System.currentTimeMillis(),
      isFirestoreSynced = isFirestoreSynced
    )
    _conversations.update { listOf(newGroup) + it.filterNot { existing -> existing.studentId == convId } }
    return newGroup
  }

  fun addMembersToGroup(conversationId: String, newMembers: List<DiscoverStudent>) {
    if (newMembers.isEmpty()) return
    _conversations.update { list ->
      list.map { conv ->
        if (conv.studentId == conversationId && conv.isGroupChat) {
          val existingIds = conv.members.map { it.id }.toSet()
          val additions = newMembers
            .filter { it.id !in existingIds }
            .map { GroupMember(it.id, it.name, it.handle, it.avatarKey, it.department, true) }
          val mergedMembers = conv.members + additions
          conv.copy(
            members = mergedMembers,
            memberIds = mergedMembers.map { it.id }
          )
        } else conv
      }
    }
  }

  fun sendMessage(studentId: String, text: String) {
    sendMessageAndReturn(studentId, text)
  }

  fun sendMessageAndReturn(conversationId: String, text: String): ChatMessage? {
    val trimmed = text.trim()
    if (trimmed.isBlank()) return null
    val me = _currentUser.value
    val timestamp = "Just now"
    val myMsg = ChatMessage(
      id = "m_${System.currentTimeMillis()}_${(100..999).random()}",
      senderId = me.id,
      text = trimmed,
      timestamp = timestamp,
      isFromMe = true,
      senderName = me.name,
      senderAvatarKey = me.avatarKey,
      sentAtMillis = System.currentTimeMillis(),
      deliveryStatus = MessageDeliveryStatus.SENT,
      readBy = listOf(me.id),
      readByNames = emptyList()
    )

    _conversations.update { list ->
      val existing = list.find { it.studentId == conversationId }
      if (existing != null) {
        val preview = if (existing.isGroupChat) "You: $trimmed" else trimmed
        val updatedConv = existing.copy(
          lastMessage = preview,
          lastTime = timestamp,
          messages = existing.messages + myMsg,
          updatedAtMillis = System.currentTimeMillis()
        )
        listOf(updatedConv) + list.filterNot { it.studentId == conversationId }
      } else {
        val student = _discoverStudents.value.find { it.id == conversationId }
        val newConv = Conversation(
          studentId = conversationId,
          studentName = student?.name ?: "Student",
          studentHandle = student?.handle ?: "@student",
          studentAvatarKey = student?.avatarKey ?: "avatar_2",
          studentInstitution = student?.institution ?: "Campus",
          studentDept = student?.department ?: "General",
          isOnline = true,
          isConnectedPeer = student?.isConnected ?: false,
          conversationType = ConversationType.DIRECT,
          memberIds = listOf(me.id, conversationId),
          lastMessage = trimmed,
          lastTime = timestamp,
          messages = listOf(myMsg),
          updatedAtMillis = System.currentTimeMillis()
        )
        listOf(newConv) + list
      }
    }
    return myMsg
  }

  fun receiveIncomingMessage(
    conversationId: String,
    senderId: String,
    senderName: String,
    senderAvatarKey: String,
    text: String,
    markImmediatelyRead: Boolean = false
  ): ChatMessage {
    val me = _currentUser.value
    val timestamp = "Just now"
    val msg = ChatMessage(
      id = "m_in_${System.currentTimeMillis()}_${(100..999).random()}",
      senderId = senderId,
      text = text,
      timestamp = timestamp,
      isFromMe = false,
      senderName = senderName,
      senderAvatarKey = senderAvatarKey,
      sentAtMillis = System.currentTimeMillis(),
      deliveryStatus = if (markImmediatelyRead) MessageDeliveryStatus.READ else MessageDeliveryStatus.DELIVERED,
      readBy = if (markImmediatelyRead) listOf(senderId, me.id) else listOf(senderId),
      readByNames = if (markImmediatelyRead) listOf(me.name) else emptyList(),
      readAtDisplay = if (markImmediatelyRead) timestamp else null
    )
    _conversations.update { list ->
      list.map { conv ->
        if (conv.studentId == conversationId) {
          val preview = if (conv.isGroupChat) "${senderName.substringBefore(" ")}: $text" else text
          conv.copy(
            lastMessage = preview,
            lastTime = timestamp,
            unreadCount = if (markImmediatelyRead) 0 else conv.unreadCount + 1,
            messages = conv.messages + msg,
            updatedAtMillis = System.currentTimeMillis()
          )
        } else conv
      }
    }
    return msg
  }

  fun updateMessageReceipt(
    conversationId: String,
    messageId: String,
    status: MessageDeliveryStatus,
    readerId: String? = null,
    readerName: String? = null,
    readAtDisplay: String? = null
  ) {
    _conversations.update { list ->
      list.map { conv ->
        if (conv.studentId == conversationId) {
          val updatedMessages = conv.messages.map { msg ->
            if (msg.id == messageId) {
              val nextReadBy = if (readerId != null && readerId !in msg.readBy) msg.readBy + readerId else msg.readBy
              val nextReaderNames = if (readerName != null && readerName !in msg.readByNames) msg.readByNames + readerName else msg.readByNames
              msg.copy(
                deliveryStatus = status,
                readBy = nextReadBy,
                readByNames = nextReaderNames,
                readAtDisplay = readAtDisplay ?: msg.readAtDisplay
              )
            } else msg
          }
          conv.copy(messages = updatedMessages)
        } else conv
      }
    }
  }

  fun markConversationAsRead(conversationId: String): List<String> {
    val me = _currentUser.value
    val newlyReadIds = mutableListOf<String>()
    _conversations.update { list ->
      list.map { conv ->
        if (conv.studentId == conversationId) {
          val updatedMessages = conv.messages.map { msg ->
            if (!msg.isFromMe && (msg.deliveryStatus != MessageDeliveryStatus.READ || me.id !in msg.readBy)) {
              newlyReadIds.add(msg.id)
              msg.copy(
                deliveryStatus = MessageDeliveryStatus.READ,
                readBy = (msg.readBy + me.id).distinct(),
                readByNames = (msg.readByNames + me.name).distinct(),
                readAtDisplay = msg.readAtDisplay ?: "Just now"
              )
            } else msg
          }
          conv.copy(unreadCount = 0, messages = updatedMessages)
        } else conv
      }
    }
    return newlyReadIds
  }

  fun mergeRemoteConversations(remoteConversations: List<Conversation>) {
    if (remoteConversations.isEmpty()) return
    _conversations.update { localList ->
      val byId = localList.associateBy { it.studentId }.toMutableMap()
      remoteConversations.forEach { remote ->
        val existing = byId[remote.studentId]
        if (existing != null) {
          byId[remote.studentId] = existing.copy(
            studentName = remote.studentName,
            lastMessage = remote.lastMessage.ifBlank { existing.lastMessage },
            lastTime = remote.lastTime.ifBlank { existing.lastTime },
            unreadCount = remote.unreadCount,
            members = remote.members.ifEmpty { existing.members },
            memberIds = remote.memberIds.ifEmpty { existing.memberIds },
            updatedAtMillis = maxOf(existing.updatedAtMillis, remote.updatedAtMillis),
            isFirestoreSynced = true
          )
        } else {
          byId[remote.studentId] = remote
        }
      }
      byId.values.sortedByDescending { it.updatedAtMillis }
    }
  }

  fun mergeRemoteMessages(conversationId: String, remoteMessages: List<ChatMessage>) {
    if (remoteMessages.isEmpty()) return
    val me = _currentUser.value
    _conversations.update { list ->
      list.map { conv ->
        if (conv.studentId == conversationId) {
          val unread = remoteMessages.count { !it.isFromMe && me.id !in it.readBy }
          val latest = remoteMessages.last()
          val preview = if (conv.isGroupChat) {
            if (latest.isFromMe) "You: ${latest.text}" else "${latest.senderName.substringBefore(" ")}: ${latest.text}"
          } else latest.text
          conv.copy(
            messages = remoteMessages,
            lastMessage = preview,
            lastTime = latest.timestamp,
            unreadCount = unread,
            isFirestoreSynced = true
          )
        } else conv
      }
    }
  }

  fun updateProfile(profile: StudentProfile) {
    _currentUser.value = profile
  }

  fun setCampus(campus: String) {
    _selectedCampus.value = campus
  }

  fun markNotificationAsRead(id: String) {
    _notifications.update { list ->
      list.map { if (it.id == id) it.copy(isRead = true) else it }
    }
  }
}
