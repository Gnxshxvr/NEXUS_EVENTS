package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.api.GeminiClient
import com.example.data.database.ChatMessage
import com.example.data.database.EventDatabase
import com.example.data.database.EventSession
import com.example.data.database.UserProfile
import com.example.data.repository.EventRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen identifiers for our beautiful single-activity custom navigation.
 */
enum class NexusScreen {
    DASHBOARD,
    SCHEDULE,
    AI_ASSISTANT,
    NETWORKING,
    COMMUNITY,
    PROFILE,
    ARCHITECTURE // Displays Phase 1 definitions directly in a Stripe/Apple-grade readable design specs tab!
}

class NexusViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        EventDatabase::class.java,
        "nexus_events_db"
    ).build()

    private val repository = EventRepository(db.eventDao())

    // UI Screen state
    private val _currentScreen = MutableStateFlow(NexusScreen.DASHBOARD)
    val currentScreen: StateFlow<NexusScreen> = _currentScreen.asStateFlow()

    // Loading indicator for AI
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading: StateFlow<Boolean> = _isAiLoading.asStateFlow()

    // Flow streams from Room
    val sessions: StateFlow<List<EventSession>> = repository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Derived states (e.g. Schedule conflicts detection)
    val timelineConflicts: StateFlow<List<Pair<EventSession, EventSession>>> = sessions
        .combine(sessions) { list1, list2 ->
            val conflicts = mutableListOf<Pair<EventSession, EventSession>>()
            val processed = mutableSetOf<String>()

            for (i in list1.indices) {
                for (j in list2.indices) {
                    if (i < j) {
                        val s1 = list1[i]
                        val s2 = list2[j]
                        if (checkOverlap(s1, s2)) {
                            val key = "${s1.id}-${s2.id}"
                            if (key !in processed) {
                                conflicts.add(Pair(s1, s2))
                                processed.add(key)
                                processed.add("${s2.id}-${s1.id}")
                            }
                        }
                    }
                }
            }
            conflicts
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Community local simulated posts state
    private val _communityPosts = MutableStateFlow(getSeedCommunityPosts())
    val communityPosts = _communityPosts.asStateFlow()

    init {
        // Seed Database with amazing sample data if empty
        viewModelScope.launch(Dispatchers.IO) {
            val currentSessions = repository.allSessions.first()
            if (currentSessions.isEmpty()) {
                seedInitialData()
            }
        }
    }

    fun navigateTo(screen: NexusScreen) {
        _currentScreen.value = screen
    }

    // --- Database CRUD operations ---

    fun addSession(title: String, description: String, speaker: String, category: String, start: String, end: String, venue: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val session = EventSession(
                title = title,
                description = description,
                speaker = speaker,
                category = category,
                startTime = start,
                endTime = end,
                venue = venue,
                isBookmarked = false
            )
            repository.insertSession(session)
        }
    }

    fun toggleBookmark(session: EventSession) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateBookmark(session.id, !session.isBookmarked)
        }
    }

    fun deleteSession(sessionId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSession(sessionId)
        }
    }

    fun clearAndReSeedSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentSessions = repository.allSessions.first()
            currentSessions.forEach {
                repository.deleteSession(it.id)
            }
            val initialSessions = listOf(
                EventSession(
                    title = "Quantum AI Ethics keynote",
                    description = "Critical ethical paradigms of deploying serverless cognitive frameworks for 100M+ global users.",
                    speaker = "Dr. Aris Thorne",
                    category = "Keynote",
                    startTime = "09:00 AM",
                    endTime = "10:00 AM",
                    venue = "Hall A Enterprise Auditorium",
                    isBookmarked = true
                ),
                EventSession(
                    title = "Scaling Micro-Frontends",
                    description = "Architecture deep-dive into code splitting, lazy loading, and sub-30ms viewport rendering on tablets.",
                    speaker = "Sarah Jenkins",
                    category = "Technical",
                    startTime = "10:15 AM",
                    endTime = "11:30 AM",
                    venue = "Room 102 Technical Amphitheater",
                    isBookmarked = false
                ),
                EventSession(
                    title = "AI-Native Architecture roundtable",
                    description = "Dynamic group panel discussing secure LLM + RAG orchestrations, database vector stores, and prompt engineering safety.",
                    speaker = "Sarah Connor & Priya Mehta",
                    category = "Technical",
                    startTime = "11:00 AM",
                    endTime = "12:30 PM",
                    venue = "Room 102 Technical Amphitheater",
                    isBookmarked = false
                ),
                EventSession(
                    title = "Enterprise Networking block",
                    description = "Facilitated matchmaking lounge incorporating fast executive meetups and AI-powered icebreaker greetings.",
                    speaker = "Nexus Matchmaker team",
                    category = "Networking",
                    startTime = "01:00 PM",
                    endTime = "02:30 PM",
                    venue = "Garden Terrace",
                    isBookmarked = true
                ),
                EventSession(
                    title = "Nexus Hackathon: Live demos",
                    description = "Showcase and judging of top innovative corporate AI micro-engines developed on top of cloud clusters.",
                    speaker = "Judging panel",
                    category = "Hackathon",
                    startTime = "03:00 PM",
                    endTime = "05:00 PM",
                    venue = "Grand Ballroom",
                    isBookmarked = false
                )
            )

            for (session in initialSessions) {
                repository.insertSession(session)
            }
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateProfile(profile)
        }
    }

    // --- AI Assistant Operations ---

    fun sendChatMessage(messageContent: String) {
        if (messageContent.trim().isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            // Save User message immediately
            val userMsg = ChatMessage(message = messageContent, isUser = true)
            repository.insertMessage(userMsg)

            _isAiLoading.value = true

            // Gather context to pass as System Instruction
            val activeProfile = repository.profile.first()
            val activeSessions = repository.allSessions.first()
            
            val sessionsJson = activeSessions.joinToString("\n") { 
                "• [${it.startTime} - ${it.endTime}] ${it.title} by ${it.speaker} in ${it.venue} (${it.category})"
            }
            
            val systemInstruction = """
                You are Nexus AI, the elite Enterprise intelligence assistant of the platform Nexus Events AI.
                Context of user profile:
                - Name: ${activeProfile?.name ?: "Guest Admin"}
                - Role: ${activeProfile?.role ?: "Attendee"}
                - Skills: ${activeProfile?.skills ?: "Not set"}
                - Interests: ${activeProfile?.interests ?: "Not set"}
                
                Active official event schedule:
                $sessionsJson
                
                Rule: Guide the user with absolute business professionalism, keep answers elegant, structured, clear and prioritize user schedule suggestions, potential conflicts, and smart icebreaker match hints. Address them as an elite co-host.
            """.trimIndent()

            val aiResponse = GeminiClient.askGemini(messageContent, systemInstruction)
            
            val responseMsg = ChatMessage(message = aiResponse, isUser = false)
            repository.insertMessage(responseMsg)
            _isAiLoading.value = false
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearChat()
            // Add custom fresh welcome message from AI
            repository.insertMessage(ChatMessage(
                message = "Welcome to Nexus Events AI! I am your Enterprise Assistant. I can help with:\n\n1. Custom agenda planning & session suggestions\n2. Dynamic schedule conflict alerts\n3. Matchmaking partner advice based on shared skills\n4. Synthesized event announcements.\n\nWhat details would you like to explore?",
                isUser = false
            ))
        }
    }

    // --- Community simulated forum interactions ---

    fun addCommunityPost(content: String, hashtags: String = "") {
        val currentProfile = userProfile.value
        val formattedHashtags = if (hashtags.startsWith("#") || hashtags.isEmpty()) hashtags else "#$hashtags"
        val newPost = CommunityPost(
            id = (communityPosts.value.size + 1),
            authorName = currentProfile?.name ?: "Nexus Innovator",
            authorRole = currentProfile?.role ?: "Attendee",
            authorCompany = currentProfile?.company ?: "TechCorp",
            content = content,
            hashtags = formattedHashtags,
            timestamp = "Just now",
            likes = 0,
            replies = mutableListOf()
        )
        _communityPosts.value = listOf(newPost) + _communityPosts.value
    }

    fun likeCommunityPost(postId: Int) {
        _communityPosts.value = _communityPosts.value.map {
            if (it.id == postId) it.copy(likes = it.likes + 1) else it
        }
    }

    fun replyToPost(postId: Int, replyText: String) {
        if (replyText.trim().isEmpty()) return
        val currentProfile = userProfile.value
        _communityPosts.value = _communityPosts.value.map { post ->
            if (post.id == postId) {
                val updatedReplies = post.replies.toMutableList().apply {
                    add(PostReply(
                        authorName = currentProfile?.name ?: "Nexus Innovator",
                        authorRole = currentProfile?.role ?: "Attendee",
                        content = replyText,
                        timestamp = "Just now"
                    ))
                }
                post.copy(replies = updatedReplies)
            } else post
        }
    }

    // --- Matchmaking Score Algorithm (Real algorithmic calculations) ---

    fun calculateNetworkingMatches(): List<NetworkMatch> {
        val profile = userProfile.value ?: return emptyList()
        val userSkills = profile.skills.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val userInterests = profile.interests.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

        val mockExecutives = listOf(
            MockAttendee("David Vance", "Chief Architect at Stripe", "Kotlin, Compose, AI, Scaling, gRPC, PostgreSQL", "Fintech, SaaS, Performance, RAG, Web3", "david@vance.io", "https://i.pravatar.cc/150?img=11"),
            MockAttendee("Priya Mehta", "VP AI Platform at Vertex AI", "Python, TensorFlow, RAG, LLMs, PyTorch, PySpark", "Generative AI, Ethics, Analytics, Cloud, MLOps", "priya@vertex.ai", "https://i.pravatar.cc/150?img=47"),
            MockAttendee("Chloe Dubois", "Principal UX Designer at Linear", "Framer, Figma, Design Systems, Typography, Glassmorphic", "Product Polish, Simplicity, UX Motion, Frontend", "chloe@linear.app", "https://i.pravatar.cc/150?img=5"),
            MockAttendee("Marcus Cheng", "Head of Scale at Snowflake", "PostgreSQL, Databricks, Spark, SQL, BigData, AWS", "SaaS, Security, Microservices, Cloud SQL, Spanner", "m.cheng@snowflake.com", "https://i.pravatar.cc/150?img=12"),
            MockAttendee("Amina Al-Mansoor", "Founder at QuantumLabs", "Quantum Compute, Python, Qiskit, AI Ethics, Physics", "Next-gen Paradigms, Startups, Seed Funding, Cryptography", "amina@quantumlabs.ai", "https://i.pravatar.cc/150?img=33")
        )

        val matches = mutableListOf<NetworkMatch>()

        for (exec in mockExecutives) {
            val execSkills = exec.skills.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
            val execInterests = exec.interests.lowercase().split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

            // Calculate Jaccard indices or overlap scores
            val skillOverlaps = userSkills.intersect(execSkills).size
            val interestOverlaps = userInterests.intersect(execInterests).size

            // Weighing skills higher (60%) than interests (40%), with base minimum score of 45% for relevance
            val baseScore = 50
            val overlapBonus = (skillOverlaps * 15) + (interestOverlaps * 10)
            val score = (baseScore + overlapBonus).coerceAtMost(100)

            // Generate customized dynamic AI Introduction Icebreaker
            val commonSkill = userSkills.intersect(execSkills).firstOrNull()?.uppercase()
            val commonInterest = userInterests.intersect(execInterests).firstOrNull()?.replaceFirstChar { it.uppercase() }
            
            val icebreaker = when {
                commonSkill != null && commonInterest != null -> {
                    "Hello ${exec.name}, I noticed we both excel in $commonSkill and share a deep interest in $commonInterest. Let's exchange thoughts at the garden terrace networking session today!"
                }
                commonSkill != null -> {
                    "Hi ${exec.name}, as a fellow specialist in $commonSkill, I would love to connect and talk about your architectural experiences."
                }
                commonInterest != null -> {
                    "Greeting ${exec.name}! Your achievements in $commonInterest are impressive. Let's grab high-potency espresso at Hall B!"
                }
                else -> {
                    "Respected ${exec.name}, as an active peer in the enterprise forum, let's explore collaborative opportunities in modern engineering ecosystems."
                }
            }

            matches.add(NetworkMatch(
                name = exec.name,
                title = exec.title,
                skills = exec.skills,
                interests = exec.interests,
                matchScore = score,
                avatarUrl = exec.avatarUrl,
                aiIcebreaker = icebreaker
            ))
        }

        return matches.sortedByDescending { it.matchScore }
    }

    // --- Private Helper Methods ---

    private fun checkOverlap(s1: EventSession, s2: EventSession): Boolean {
        // Simple overlap check parsing hh:mm AM/PM
        val format = SimpleDateFormat("hh:mm a", Locale.US)
        return try {
            val s1StartObj = format.parse(s1.startTime) ?: return false
            val s1EndObj = format.parse(s1.endTime) ?: return false
            val s2StartObj = format.parse(s2.startTime) ?: return false
            val s2EndObj = format.parse(s2.endTime) ?: return false

            val start1 = s1StartObj.time
            val end1 = s1EndObj.time
            val start2 = s2StartObj.time
            val end2 = s2EndObj.time

            // s1 overlaps s2 if.
            (start1 < end2 && start2 < end1)
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun seedInitialData() {
        // Initial profile
        repository.updateProfile(UserProfile(
            id = 1,
            name = "Sarah Connor",
            role = "Attendee",
            skills = "Kotlin, Compose, AI, UI/UX, REST",
            interests = "Generative AI, Product Polish, Fintech, Scaling",
            company = "Cyberdyne Systems",
            title = "Principal Engineer",
            bio = "Building resilient event telemetry and smart architectural pipelines. Specialized in high-performance client endpoints."
        ))

        // Initial standard event sessions
        val initialSessions = listOf(
            EventSession(
                title = "Quantum AI Ethics keynote",
                description = "Critical ethical paradigms of deploying serverless cognitive frameworks for 100M+ global users.",
                speaker = "Dr. Aris Thorne",
                category = "Keynote",
                startTime = "09:00 AM",
                endTime = "10:00 AM",
                venue = "Hall A Enterprise Auditorium",
                isBookmarked = true
            ),
            EventSession(
                title = "Scaling Micro-Frontends",
                description = "Architecture deep-dive into code splitting, lazy loading, and sub-30ms viewport rendering on tablets.",
                speaker = "Sarah Jenkins",
                category = "Technical",
                startTime = "10:15 AM",
                endTime = "11:30 AM",
                venue = "Room 102 Technical Amphitheater",
                isBookmarked = false
            ),
            EventSession(
                title = "AI-Native Architecture roundtable",
                description = "Dynamic group panel discussing secure LLM + RAG orchestrations, database vector stores, and prompt engineering safety.",
                speaker = "Sarah Connor & Priya Mehta",
                category = "Technical",
                startTime = "11:00 AM",
                endTime = "12:30 PM",
                venue = "Room 102 Technical Amphitheater",
                isBookmarked = false
            ),
            EventSession(
                title = "Enterprise Networking block",
                description = "Facilitated matchmaking lounge incorporating fast executive meetups and AI-powered icebreaker greetings.",
                speaker = "Nexus Matchmaker team",
                category = "Networking",
                startTime = "01:00 PM",
                endTime = "02:30 PM",
                venue = "Garden Terrace",
                isBookmarked = true
            ),
            EventSession(
                title = "Nexus Hackathon: Live demos",
                description = "Showcase and judging of top innovative corporate AI micro-engines developed on top of cloud clusters.",
                speaker = "Judging panel",
                category = "Hackathon",
                startTime = "03:00 PM",
                endTime = "05:00 PM",
                venue = "Grand Ballroom",
                isBookmarked = false
            )
        )

        for (session in initialSessions) {
            repository.insertSession(session)
        }

        // Fresh initial AI Assistant welcome message
        repository.insertMessage(ChatMessage(
            message = "Welcome to Nexus Events AI! I am your Enterprise Assistant. I can help with:\n\n1. Custom agenda planning & session suggestions\n2. Dynamic schedule conflict alerts\n3. Matchmaking partner advice based on shared skills\n4. Synthesized event announcements.\n\nWhat details would you like to explore?",
            isUser = false
        ))
    }

    private fun getSeedCommunityPosts(): List<CommunityPost> {
        return listOf(
            CommunityPost(
                id = 101,
                authorName = "Aris Thorne",
                authorRole = "Keynote Speaker",
                authorCompany = "Cognitive Research",
                content = "Fascinated by the interaction in Hall A during the opening keynote. To everyone asking about Spanner database horizontal auto-sharding schemas, I am publishing resources shortly!",
                hashtags = "#QuantumAI #Ethics",
                timestamp = "2 hours ago",
                likes = 18,
                replies = mutableListOf(
                    PostReply("Emily Watson", "Attendee", "Would love to check out your PostgreSQL and Room schema paradigms as well!", "1h ago"),
                    PostReply("Sarah Connor", "Principal Engineer", "Brilliant session Dr. Thorne. Really highlighted key AI orchestration safety rules.", "45m ago")
                )
            ),
            CommunityPost(
                id = 102,
                authorName = "David Vance",
                authorRole = "Sponsor",
                authorCompany = "Stripe",
                content = "We are demoing the new Slate Glassmorphic Payment UI flow on Booth 14! Stop by for live dynamic card render demonstrations and premium dynamic SDK coffee cups.",
                hashtags = "#Fintech #StripePolish",
                timestamp = "3 hours ago",
                likes = 12,
                replies = mutableListOf()
            ),
            CommunityPost(
                id = 103,
                authorName = "Chloe Dubois",
                authorRole = "UX Designer",
                authorCompany = "Linear",
                content = "A clean app is about margins, negative space, and typographic flow. Don't crowd your cards! Adhere strictly to the Material 3 8dp grids. Simplicity is elite power.",
                hashtags = "#FigmaLayouts #AppSimplification",
                timestamp = "5 hours ago",
                likes = 34,
                replies = mutableListOf(
                    PostReply("Kevin Patel", "Volunteer", "The layout and contrast ratios are extremely WCAG AAA compliant!", "4h ago")
                )
            )
        )
    }
}

// --- Local Structs ---

data class MockAttendee(
    val name: String,
    val title: String,
    val skills: String,
    val interests: String,
    val email: String,
    val avatarUrl: String
)

data class NetworkMatch(
    val name: String,
    val title: String,
    val skills: String,
    val interests: String,
    val matchScore: Int,
    val avatarUrl: String,
    val aiIcebreaker: String
)

data class CommunityPost(
    val id: Int,
    val authorName: String,
    val authorRole: String,
    val authorCompany: String,
    val content: String,
    val hashtags: String,
    val timestamp: String,
    val likes: Int,
    val replies: List<PostReply>
)

data class PostReply(
    val authorName: String,
    val authorRole: String,
    val content: String,
    val timestamp: String
)
