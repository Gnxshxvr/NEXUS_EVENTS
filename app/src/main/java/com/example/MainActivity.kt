package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.database.ChatMessage
import com.example.data.database.EventSession
import com.example.data.database.UserProfile
import com.example.ui.components.CategoryPill
import com.example.ui.components.ColumnScopeContainer
import com.example.ui.components.DynamicDoughnutChart
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTheme
import com.example.ui.components.MatchArcGauge
import com.example.viewmodel.CommunityPost
import com.example.viewmodel.NexusScreen
import com.example.viewmodel.NexusViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationThemeWrapper {
                NexusEventsMainScreen()
            }
        }
    }
}

/**
 * Clean UI Theme nesting wrapper.
 */
@Composable
fun MyApplicationThemeWrapper(content: @Composable () -> Unit) {
    com.example.ui.theme.MyApplicationTheme(darkTheme = true, dynamicColor = false, content = content)
}

@Composable
fun NexusEventsMainScreen() {
    val viewModel: NexusViewModel = viewModel()
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(GlassTheme.DeepBackground),
        containerColor = GlassTheme.DeepBackground,
        bottomBar = {
            NexusBottomTabBar(
                currentScreen = currentScreen,
                onNavigate = { viewModel.navigateTo(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Elegant background radial highlights
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1FD0BCFF), Color.Transparent),
                        center = Offset(this.size.width * 0.1f, this.size.height * 0.1f),
                        radius = this.size.width * 0.6f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x19381E72), Color.Transparent),
                        center = Offset(this.size.width * 0.9f, this.size.height * 0.8f),
                        radius = this.size.width * 0.7f
                    )
                )
            }

            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(initialOffsetY = { 40 })
            ) {
                when (currentScreen) {
                    NexusScreen.DASHBOARD -> DashboardTab(viewModel)
                    NexusScreen.SCHEDULE -> ScheduleTab(viewModel)
                    NexusScreen.AI_ASSISTANT -> AiAssistantTab(viewModel)
                    NexusScreen.NETWORKING -> NetworkingTab(viewModel)
                    NexusScreen.COMMUNITY -> CommunityTab(viewModel)
                    NexusScreen.PROFILE -> ProfileTab(viewModel)
                    NexusScreen.ARCHITECTURE -> ArchitectureTab()
                }
            }
        }
    }
}

/**
 * Beautiful, low-latency, state-driven dynamic bottom nav bar following Apple/Stripe polish standards.
 * Fully responsive and supports WCAG AA touch targets.
 */
@Composable
fun NexusBottomTabBar(
    currentScreen: NexusScreen,
    onNavigate: (NexusScreen) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(12.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, GlassTheme.StrokeTranslucent, RoundedCornerShape(24.dp)),
        color = Color(0x7F1C1B1F),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val tabs = listOf(
                NavigationItem(NexusScreen.DASHBOARD, Icons.Default.Home, "Home", "nav_home"),
                NavigationItem(NexusScreen.SCHEDULE, Icons.Default.DateRange, "Schedule", "nav_schedule"),
                NavigationItem(NexusScreen.AI_ASSISTANT, Icons.Default.Info, "NexusAI", "nav_nexus"),
                NavigationItem(NexusScreen.NETWORKING, Icons.Default.Face, "Match", "nav_match"),
                NavigationItem(NexusScreen.COMMUNITY, Icons.Default.Share, "Forum", "nav_community"),
                NavigationItem(NexusScreen.PROFILE, Icons.Default.Person, "Profile", "nav_profile")
            )

            for (tab in tabs) {
                val isActive = currentScreen == tab.screen
                val tintColor = if (isActive) GlassTheme.BrightBlue else GlassTheme.SecondaryText

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(tab.screen) }
                        .padding(vertical = 4.dp)
                        .testTag(tab.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        modifier = Modifier.size(24.dp),
                        tint = tintColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = tintColor,
                        fontSize = 10.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        letterSpacing = 0.2.sp
                    )
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(GlassTheme.BrightBlue)
                        )
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val screen: NexusScreen,
    val icon: ImageVector,
    val label: String,
    val testTag: String
)

// ==================== DASHBOARD TAB ====================

@Composable
fun DashboardTab(viewModel: NexusViewModel) {
    val sessions by viewModel.sessions.collectAsState()
    val activeProfile by viewModel.userProfile.collectAsState()
    val userRole = activeProfile?.role ?: "Attendee"
    val userName = activeProfile?.name ?: "Guest Admin"
    val bookmarksCount = sessions.filter { it.isBookmarked }.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Badge
        item {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "NEXUS EVENTS AI",
                        color = GlassTheme.BrightBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    
                    // Technical spec overview shortcut button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color(0x1B8B5CF6))
                            .clickable { viewModel.navigateTo(NexusScreen.ARCHITECTURE) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Phase 1 Specs",
                            color = GlassTheme.CyberPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Enterprise Event intelligence",
                    color = GlassTheme.PrimaryText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "Synchronized orchestration for 1M+ active co-hosts.",
                    color = GlassTheme.SecondaryText,
                    fontSize = 14.sp
                )
            }
        }

        // Enterprise Access Cockpit Card indicating dynamic credentials & capability unlocks!
        item {
            val statusColor = when (userRole) {
                "VIP" -> GlassTheme.NeonOrange
                "Organizer" -> GlassTheme.BrightBlue
                "Speaker" -> GlassTheme.CyberPurple
                "Sponsor" -> GlassTheme.NeonEmerald
                else -> GlassTheme.SecondaryText
            }
            
            val statusIcon = when (userRole) {
                "VIP" -> "👑"
                "Organizer" -> "⚙️"
                "Speaker" -> "🎙️"
                "Sponsor" -> "✨"
                else -> "👤"
            }

            val statusText = when (userRole) {
                "VIP" -> "VIP Priority Status Active"
                "Organizer" -> "Enterprise Organizer Privileges Enabled"
                "Speaker" -> "Official Speaker Channels Calibrated"
                "Sponsor" -> "Elite Corporate Sponsor Level"
                else -> "Standard Attendee Access Pass"
            }

            val privilegeDetails = when (userRole) {
                "VIP" -> "Premium Matchmaking unlocked (100% executive scores), custom concierge assistance enabled."
                "Organizer" -> "Full timeline administrative powers are active. You can delete/re-seed events instantly."
                "Speaker" -> "Live attendee feedback panels & QA diagnostics unlocked under Agenda."
                "Sponsor" -> "Premium forum highlights active. Sponsored content telemetry tools calibrated."
                else -> "Standard event-seeker access. Navigate to the Profile tab to elevate your user role and unlock secure privileges!"
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = statusColor.copy(alpha = 0.5f)
            ) {
                ColumnScopeContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$statusIcon ",
                                fontSize = 18.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = statusText.uppercase(),
                                color = statusColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        // Small secure badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor.copy(alpha = 0.12f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "AUTH SECURE",
                                color = statusColor,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Authorized Session User: $userName",
                        color = GlassTheme.PrimaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = privilegeDetails,
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Live stats counter grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Agendas Created",
                    value = "${sessions.size}",
                    subtext = "$bookmarksCount bookmarked",
                    accentColor = GlassTheme.BrightBlue
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    title = "Connected Peers",
                    value = "8.2k",
                    subtext = "Active in garden",
                    accentColor = GlassTheme.NeonEmerald
                )
            }
        }

        // Beautiful custom Canvas ring chart
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                ColumnScopeContainer {
                    Text(
                        text = "Distribution metrics",
                        color = GlassTheme.PrimaryText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live telemetry ratio of session check-ins",
                        color = GlassTheme.SecondaryText,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    DynamicDoughnutChart()
                }
            }
        }

        // Smart announcements block
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GlassTheme.CyberPurple.copy(alpha = 0.4f)
            ) {
                ColumnScopeContainer {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Notification",
                            tint = GlassTheme.CyberPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Executive AI Insight",
                            color = GlassTheme.CyberPurple,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Dr. Thorne's Keynote is reaching 95% seat capacity bounds. Smart scheduler suggests pre-registering to lock seat credentials before high-congestion locks.",
                        color = GlassTheme.PrimaryText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Quick shortcut to start learning
        item {
            Button(
                onClick = { viewModel.navigateTo(NexusScreen.AI_ASSISTANT) },
                colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "AI",
                        tint = GlassTheme.DeepBackground,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Consult Nexus Event advisor",
                        color = GlassTheme.DeepBackground,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtext: String,
    accentColor: Color
) {
    GlassCard(
        modifier = modifier,
        borderColor = accentColor.copy(alpha = 0.3f)
    ) {
        ColumnScopeContainer {
            Text(
                text = title,
                color = GlassTheme.SecondaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                color = GlassTheme.PrimaryText,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtext,
                color = accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ==================== SCHEDULE TAB (Smart Timeline & Conflict Advisor) ====================

@Composable
fun ScheduleTab(viewModel: NexusViewModel) {
    val sessions by viewModel.sessions.collectAsState()
    val conflicts by viewModel.timelineConflicts.collectAsState()
    val activeProfile by viewModel.userProfile.collectAsState()
    val userRole = activeProfile?.role ?: "Attendee"
    var showWizard by remember { mutableStateOf(false) }

    // Wizard input states
    var inputTitle by remember { mutableStateOf("") }
    var inputSpeaker by remember { mutableStateOf("") }
    var inputStart by remember { mutableStateOf("10:00 AM") }
    var inputEnd by remember { mutableStateOf("11:30 AM") }
    var inputCategory by remember { mutableStateOf("Technical") }
    var inputVenue by remember { mutableStateOf("Room 102") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SMART TIMELINE",
                        color = GlassTheme.BrightBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Conflict Advisor",
                        color = GlassTheme.PrimaryText,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Add magical event wizard toggle button
                IconButton(
                    onClick = { showWizard = !showWizard },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GlassTheme.BrightBlue)
                        .testTag("action_add_session")
                ) {
                    Icon(
                        imageVector = if (showWizard) Icons.Default.Refresh else Icons.Default.Add,
                        contentDescription = "Toggle Wizard",
                        tint = GlassTheme.DeepBackground
                    )
                }
            }
        }

        // Dynamics based on PRIVILEGE USER ACCESS LEVEL
        if (userRole == "Organizer") {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.BrightBlue
                ) {
                    ColumnScopeContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⚙️ ", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ORGANIZER CONTROL PANEL",
                                color = GlassTheme.BrightBlue,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Admin privileges are verified. You have administrative read/write/wipe bounds on all SQLite databases.",
                            color = GlassTheme.PrimaryText,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                viewModel.clearAndReSeedSessions()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue.copy(alpha = 0.15f)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassTheme.BrightBlue.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Text("Restore Database to Session Presets", color = GlassTheme.BrightBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (userRole == "Speaker") {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.CyberPurple
                ) {
                    ColumnScopeContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎙️ ", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SPEAKER FEEDBACK PORTAL",
                                color = GlassTheme.CyberPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Active Session: Quantum AI Ethics / Scaling Micro-Frontends",
                            color = GlassTheme.PrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "Live Broadcast Slide: Slide 22 of 40 (Synced)",
                            color = GlassTheme.SecondaryText,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Real-Time Attendee Inquiries:",
                            color = GlassTheme.BrightBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        listOf(
                            Pair("Sarah Connor", "What is the security boundary of local state registers?"),
                            Pair("David Vance", "Will you share the Room mapping entity templates?")
                        ).forEach { q ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GlassTheme.WhiteTranslucent, RoundedCornerShape(6.dp))
                                    .padding(8.dp)
                            ) {
                                Text(text = "From ${q.first}:", color = GlassTheme.CyberPurple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "\"${q.second}\"", color = GlassTheme.PrimaryText, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        } else if (userRole == "Sponsor") {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.NeonEmerald
                ) {
                    ColumnScopeContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "✨ ", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SPONSOR BOOTH DASHBOARD",
                                color = GlassTheme.NeonEmerald,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Pair("Walk-in Visitors", "1,480 people"),
                                Pair("Leads Recorders", "84 profiles")
                            ).forEach { stat ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(GlassTheme.WhiteTranslucent, RoundedCornerShape(8.dp))
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = stat.first, color = GlassTheme.SecondaryText, fontSize = 10.sp)
                                    Text(text = stat.second, color = GlassTheme.NeonEmerald, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Promotional Coffee mugs remaining: 32 / 200",
                            color = GlassTheme.PrimaryText,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        } else if (userRole == "VIP") {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.NeonOrange
                ) {
                    ColumnScopeContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "👑 ", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "VIP EXCLUSIVE CONCIERGE LOUNGE",
                                color = GlassTheme.NeonOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Welcome VIP attendee. Priority express access to keynote speaker lounges and VIP garden terrace is open.",
                            color = GlassTheme.PrimaryText,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Priority AI Assistant fast-channel is calibrated. Matchmaking algorithms are set to 100% executive Jaccard priority index parameters.",
                            color = GlassTheme.SecondaryText,
                            fontSize = 10.sp,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        // Conflict Detected Advisor (Phase 8 Requirement - Live notifications)
        if (conflicts.isNotEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.NeonOrange
                ) {
                    ColumnScopeContainer {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alert",
                                tint = GlassTheme.NeonOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Conflict Overlap Detected",
                                color = GlassTheme.NeonOrange,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Our analyzer found duplicate scheduling footprints in Room/Speaker resources:",
                            color = GlassTheme.SecondaryText,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        conflicts.forEach { conflict ->
                            Text(
                                text = "⚠️ [${conflict.first.startTime} - ${conflict.first.endTime}] matches with [${conflict.second.startTime} - ${conflict.second.endTime}] in '${conflict.first.venue}' with Speaker conflict.",
                                color = GlassTheme.PrimaryText,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }

        // Live Event Wizard Form Expansion
        if (showWizard) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = GlassTheme.BrightBlue
                ) {
                    ColumnScopeContainer {
                        Text(
                            text = "Nexus Event Wizard",
                            color = GlassTheme.PrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = inputTitle,
                            onValueChange = { inputTitle = it },
                            label = { Text("Session Title") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.BrightBlue,
                                unfocusedBorderColor = GlassTheme.StrokeTranslucent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("session_title_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = inputSpeaker,
                                onValueChange = { inputSpeaker = it },
                                label = { Text("Speaker") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = GlassTheme.PrimaryText,
                                    unfocusedTextColor = GlassTheme.PrimaryText,
                                    focusedBorderColor = GlassTheme.BrightBlue,
                                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = inputVenue,
                                onValueChange = { inputVenue = it },
                                label = { Text("Venue") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = GlassTheme.PrimaryText,
                                    unfocusedTextColor = GlassTheme.PrimaryText,
                                    focusedBorderColor = GlassTheme.BrightBlue,
                                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = inputStart,
                                onValueChange = { inputStart = it },
                                label = { Text("Start (e.g. 11:00 AM)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = GlassTheme.PrimaryText,
                                    unfocusedTextColor = GlassTheme.PrimaryText,
                                    focusedBorderColor = GlassTheme.BrightBlue,
                                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = inputEnd,
                                onValueChange = { inputEnd = it },
                                label = { Text("End (e.g. 12:30 PM)") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = GlassTheme.PrimaryText,
                                    unfocusedTextColor = GlassTheme.PrimaryText,
                                    focusedBorderColor = GlassTheme.BrightBlue,
                                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        // Category Pills inside Wizard
                        Text(text = "Category Track Selection:", color = GlassTheme.SecondaryText, fontSize = 12.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Technical", "Hackathon", "Networking").forEach { cat ->
                                val isSelected = inputCategory == cat
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (isSelected) GlassTheme.BrightBlue else Color(0x1BFFFFFF))
                                        .clickable { inputCategory = cat }
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = cat,
                                        color = if (isSelected) GlassTheme.DeepBackground else GlassTheme.PrimaryText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (inputTitle.isNotEmpty() && inputSpeaker.isNotEmpty()) {
                                    viewModel.addSession(
                                        title = inputTitle,
                                        description = "Created via dynamic local Event Wizard engine.",
                                        speaker = inputSpeaker,
                                        category = inputCategory,
                                        start = inputStart,
                                        end = inputEnd,
                                        venue = inputVenue
                                    )
                                    // Reset & close
                                    inputTitle = ""
                                    inputSpeaker = ""
                                    showWizard = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Queue Session Credentials", color = GlassTheme.DeepBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Live list of Sessions
        if (sessions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Processing timeline credentials...",
                        color = GlassTheme.SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(sessions) { session ->
                SessionItemRow(
                    session = session,
                    onToggleBookmark = { viewModel.toggleBookmark(session) },
                    onDelete = { viewModel.deleteSession(session.id) }
                )
            }
        }
    }
}

@Composable
fun SessionItemRow(
    session: EventSession,
    onToggleBookmark: () -> Unit,
    onDelete: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        ColumnScopeContainer {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryPill(category = session.category)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${session.startTime} - ${session.endTime}",
                            color = GlassTheme.BrightBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = session.title,
                        color = GlassTheme.PrimaryText,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Speaker: ${session.speaker}",
                        color = GlassTheme.SecondaryText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row {
                    // Bookmark action icon (Smart Agenda building)
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Bookmark",
                            tint = if (session.isBookmarked) GlassTheme.NeonOrange else GlassTheme.SecondaryText.copy(alpha = 0.4f)
                        )
                    }
                    // Delete item icon
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color(0xFFEF4444).copy(alpha = 0.7f)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = session.description,
                color = GlassTheme.SecondaryText,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(GlassTheme.NeonEmerald)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = session.venue,
                    color = GlassTheme.SecondaryText,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

// ==================== AI ASSISTANT TAB (RAG Chat Engine) ====================

@Composable
fun AiAssistantTab(viewModel: NexusViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val activeProfile by viewModel.userProfile.collectAsState()
    val userRole = activeProfile?.role ?: "Attendee"
    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to new chat elements smoothly
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "NEXUS AI ADVISOR",
                    color = GlassTheme.BrightBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Event Intelligence",
                    color = GlassTheme.PrimaryText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                
                // Active Custom Privilege Channel indicator
                val channelText = when (userRole) {
                    "VIP" -> "👑 VIP PRIORITY FAST-CHANNEL ACTIVE"
                    "Organizer" -> "⚙️ ORGANIZER SYSTEM CHANNEL ACTIVE"
                    "Speaker" -> "🎙️ SPEAKER FEEDBACK CHANNEL ACTIVE"
                    "Sponsor" -> "✨ SPONSOR PROMOTION CHANNEL ACTIVE"
                    else -> "👤 STANDARD USER PORTAL ACTIVE"
                }
                val channelColor = when (userRole) {
                    "VIP" -> GlassTheme.NeonOrange
                    "Organizer" -> GlassTheme.BrightBlue
                    "Speaker" -> GlassTheme.CyberPurple
                    "Sponsor" -> GlassTheme.NeonEmerald
                    else -> GlassTheme.SecondaryText
                }
                Text(
                    text = channelText,
                    color = channelColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Reset chat history action
            IconButton(
                onClick = { viewModel.clearChatHistory() },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x1BFFFFFF))
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Clear Chat",
                    tint = GlassTheme.PrimaryText
                )
            }
        }

        // Suggestions preset cards to speed up interactions
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Show schedule", "Overlap conflicts?", "Match advice").forEach { preset ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(GlassTheme.WhiteTranslucent)
                        .border(1.dp, GlassTheme.StrokeTranslucent, RoundedCornerShape(30.dp))
                        .clickable {
                            viewModel.sendChatMessage(preset)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = preset,
                        color = GlassTheme.SecondaryText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat messages section
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(msg = msg)
            }

            if (isAiLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = GlassTheme.BrightBlue,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Nexus Co-host calculating parameters...",
                            color = GlassTheme.SecondaryText,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // User Input Form
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Consult RAG engine...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = GlassTheme.PrimaryText,
                    unfocusedTextColor = GlassTheme.PrimaryText,
                    focusedBorderColor = GlassTheme.BrightBlue,
                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("username_input")
            )

            IconButton(
                onClick = {
                    if (textInput.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(textInput)
                        textInput = ""
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(GlassTheme.BrightBlue)
                    .testTag("submit_message_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = GlassTheme.DeepBackground
                )
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val alignment = if (msg.isUser) Alignment.End else Alignment.Start
    val bgColor = if (msg.isUser) GlassTheme.BrightBlue.copy(alpha = 0.23f) else GlassTheme.WhiteTranslucent
    val borderCol = if (msg.isUser) GlassTheme.BrightBlue.copy(alpha = 0.4f) else GlassTheme.StrokeTranslucent

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (msg.isUser) 16.dp else 2.dp,
                        bottomEnd = if (msg.isUser) 2.dp else 16.dp
                    )
                )
                .background(bgColor)
                .border(
                    1.dp, borderCol, RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (msg.isUser) 16.dp else 2.dp,
                        bottomEnd = if (msg.isUser) 2.dp else 16.dp
                    )
                )
                .padding(14.dp)
                .widthIn(max = 280.dp)
        ) {
            Text(
                text = msg.message,
                color = GlassTheme.PrimaryText,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

// ==================== NETWORKING & MATCHMAKING TAB ====================

@Composable
fun NetworkingTab(viewModel: NexusViewModel) {
    val matches = viewModel.calculateNetworkingMatches()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "AI CO-HOST MATCHMAKING",
                    color = GlassTheme.BrightBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Smart Pairings",
                    color = GlassTheme.PrimaryText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Calculated in Jaccard vector space from custom Profile skills.",
                    color = GlassTheme.SecondaryText,
                    fontSize = 12.sp
                )
            }
        }

        items(matches) { match ->
            GlassCard(
                modifier = Modifier.fillMaxWidth().testTag("task_item_card")
            ) {
                ColumnScopeContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Initials Avatar
                            Box(
                                modifier = Modifier
                                    .size(45.dp)
                                    .clip(CircleShape)
                                    .background(GlassTheme.CyberPurple.copy(alpha = 0.3f))
                                    .border(1.dp, GlassTheme.CyberPurple, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = match.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("").take(2)
                                Text(
                                    text = initials,
                                    color = GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = match.name,
                                    color = GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = match.title,
                                    color = GlassTheme.SecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Score gauge custom drawn
                        MatchArcGauge(score = match.matchScore)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Skills: ${match.skills}", color = GlassTheme.BrightBlue, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Interests: ${match.interests}", color = GlassTheme.CyberPurple, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Auto Generated Icebreaker Message
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x1BFFFFFF))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = match.aiIcebreaker,
                            color = GlassTheme.PrimaryText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(match.aiIcebreaker))
                            Toast.makeText(context, "Copied Icebreaker to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue.copy(alpha = 0.15f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassTheme.BrightBlue.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(38.dp).testTag("login_button")
                    ) {
                        Text("Copy AI Icebreaker Greeting", color = GlassTheme.BrightBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==================== COMMUNITY FORUM TAB ====================

@Composable
fun CommunityTab(viewModel: NexusViewModel) {
    val posts by viewModel.communityPosts.collectAsState()
    var postInput by remember { mutableStateOf("") }
    var hashtagInput by remember { mutableStateOf("") }
    var activeReplyToPostId by remember { mutableStateOf<Int?>(null) }
    var replyInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ENTERPRISE FORUM",
                    color = GlassTheme.BrightBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Peer Community",
                    color = GlassTheme.PrimaryText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Add Post Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                ColumnScopeContainer {
                    Text(text = "Publish Peer Announcement", color = GlassTheme.PrimaryText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = postInput,
                        onValueChange = { postInput = it },
                        placeholder = { Text("What is happening inside the forum workspace?") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.BrightBlue,
                            unfocusedBorderColor = GlassTheme.StrokeTranslucent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = hashtagInput,
                            onValueChange = { hashtagInput = it },
                            placeholder = { Text("Hashtag (e.g. Scaling)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.BrightBlue,
                                unfocusedBorderColor = GlassTheme.StrokeTranslucent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        
                        Button(
                            onClick = {
                                if (postInput.trim().isNotEmpty()) {
                                    viewModel.addCommunityPost(postInput, hashtagInput)
                                    postInput = ""
                                    hashtagInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Post", color = GlassTheme.DeepBackground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(posts) { post ->
            val privilegeBorderColor = when (post.authorRole) {
                "Sponsor" -> GlassTheme.NeonEmerald
                "VIP" -> GlassTheme.NeonOrange
                "Organizer" -> GlassTheme.BrightBlue
                "Speaker" -> GlassTheme.CyberPurple
                else -> GlassTheme.StrokeTranslucent
            }
            val privilegeAccentColor = when (post.authorRole) {
                "Sponsor" -> GlassTheme.NeonEmerald
                "VIP" -> GlassTheme.NeonOrange
                "Organizer" -> GlassTheme.BrightBlue
                "Speaker" -> GlassTheme.CyberPurple
                else -> GlassTheme.BrightBlue
            }

            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = privilegeBorderColor.copy(alpha = 0.5f)
            ) {
                ColumnScopeContainer {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(privilegeAccentColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = post.authorName.take(2).uppercase(),
                                color = privilegeAccentColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = post.authorName,
                                    color = GlassTheme.PrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(privilegeAccentColor.copy(alpha = 0.15f))
                                        .border(0.5.dp, privilegeAccentColor.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = post.authorRole.uppercase(),
                                        color = privilegeAccentColor,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            Text(
                                text = "${post.authorCompany} • ${post.timestamp}",
                                color = GlassTheme.SecondaryText,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = post.content,
                        color = GlassTheme.PrimaryText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    if (post.hashtags.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = post.hashtags,
                            color = GlassTheme.BrightBlue,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Likes buttons
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { viewModel.likeCommunityPost(post.id) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Like",
                                tint = GlassTheme.NeonOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${post.likes} Hearts",
                                color = GlassTheme.SecondaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Reply section expanding trigger
                        Text(
                            text = if (activeReplyToPostId == post.id) "Close Replies" else "${post.replies.size} Responses",
                            color = GlassTheme.BrightBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                activeReplyToPostId = if (activeReplyToPostId == post.id) null else post.id
                            }
                        )
                    }

                    // Inside reply expand context
                    if (activeReplyToPostId == post.id) {
                        Spacer(modifier = Modifier.height(12.dp))
                        post.replies.forEach { reply ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, bottom = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x13FFFFFF))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = reply.authorName, color = GlassTheme.CyberPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(text = reply.timestamp, color = GlassTheme.SecondaryText, fontSize = 9.sp)
                                    }
                                    Text(text = reply.content, color = GlassTheme.PrimaryText, fontSize = 12.sp)
                                }
                            }
                        }

                        // Submitting Reply Input form
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = replyInput,
                                onValueChange = { replyInput = it },
                                placeholder = { Text("Add professional response...") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = GlassTheme.PrimaryText,
                                    unfocusedTextColor = GlassTheme.PrimaryText,
                                    focusedBorderColor = GlassTheme.BrightBlue,
                                    unfocusedBorderColor = GlassTheme.StrokeTranslucent
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    viewModel.replyToPost(post.id, replyInput)
                                    replyInput = ""
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(GlassTheme.BrightBlue)
                            ) {
                                Icon(Icons.Default.Check, "Reply", tint = GlassTheme.DeepBackground, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==================== PROFILE CONFIG DATA TAB ====================

@Composable
fun ProfileTab(viewModel: NexusViewModel) {
    val activeProfile by viewModel.userProfile.collectAsState()

    var nameVal by remember { mutableStateOf("") }
    var companyVal by remember { mutableStateOf("") }
    var titleVal by remember { mutableStateOf("") }
    var skillsVal by remember { mutableStateOf("") }
    var interestsVal by remember { mutableStateOf("") }
    var bioVal by remember { mutableStateOf("") }
    var roleVal by remember { mutableStateOf("Attendee") }

    // Synchronize local edit fields with room flow emitted parameters
    LaunchedEffect(activeProfile) {
        activeProfile?.let {
            nameVal = it.name
            companyVal = it.company
            titleVal = it.title
            skillsVal = it.skills
            interestsVal = it.interests
            bioVal = it.bio
            roleVal = it.role
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "LOCAL DEPLOYMENT CONFIG",
                    color = GlassTheme.BrightBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Attendee Profile",
                    color = GlassTheme.PrimaryText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Directly triggers RAG vectors and Jaccard pairing indexes.",
                    color = GlassTheme.SecondaryText,
                    fontSize = 12.sp
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                ColumnScopeContainer {
                    OutlinedTextField(
                        value = nameVal,
                        onValueChange = { nameVal = it },
                        label = { Text("Full Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.BrightBlue,
                            unfocusedBorderColor = GlassTheme.StrokeTranslucent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = companyVal,
                            onValueChange = { companyVal = it },
                            label = { Text("Company") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.BrightBlue,
                                unfocusedBorderColor = GlassTheme.StrokeTranslucent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = titleVal,
                            onValueChange = { titleVal = it },
                            label = { Text("Title") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = GlassTheme.PrimaryText,
                                unfocusedTextColor = GlassTheme.PrimaryText,
                                focusedBorderColor = GlassTheme.BrightBlue,
                                unfocusedBorderColor = GlassTheme.StrokeTranslucent
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = skillsVal,
                        onValueChange = { skillsVal = it },
                        label = { Text("Skills (comma-separated)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.BrightBlue,
                            unfocusedBorderColor = GlassTheme.StrokeTranslucent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_button_test")
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = interestsVal,
                        onValueChange = { interestsVal = it },
                        label = { Text("Interests (comma-separated)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.BrightBlue,
                            unfocusedBorderColor = GlassTheme.StrokeTranslucent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = bioVal,
                        onValueChange = { bioVal = it },
                        label = { Text("Professional Bio") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = GlassTheme.PrimaryText,
                            unfocusedTextColor = GlassTheme.PrimaryText,
                            focusedBorderColor = GlassTheme.BrightBlue,
                            unfocusedBorderColor = GlassTheme.StrokeTranslucent
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "SECURITY PRIVILEGE / USER ACCESS LEVEL",
                        color = GlassTheme.BrightBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.2.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Multi-privilege access level selection row (custom M3 dynamic glass chips style)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val firstRow = listOf("Attendee", "Speaker", "Sponsor")
                        val secondRow = listOf("Organizer", "VIP")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            firstRow.forEach { roleIdx ->
                                val isSelected = roleVal == roleIdx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) GlassTheme.BrightBlue else GlassTheme.WhiteTranslucent)
                                        .border(
                                            1.dp,
                                            if (isSelected) GlassTheme.BrightBlue else GlassTheme.StrokeTranslucent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { roleVal = roleIdx }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = roleIdx,
                                            color = if (isSelected) GlassTheme.DeepBackground else GlassTheme.PrimaryText,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            secondRow.forEach { roleIdx ->
                                val isSelected = roleVal == roleIdx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) GlassTheme.BrightBlue else GlassTheme.WhiteTranslucent)
                                        .border(
                                            1.dp,
                                            if (isSelected) GlassTheme.BrightBlue else GlassTheme.StrokeTranslucent,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { roleVal = roleIdx }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = roleIdx,
                                        color = if (isSelected) GlassTheme.DeepBackground else GlassTheme.PrimaryText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.saveProfile(
                                UserProfile(
                                    id = 1,
                                    name = nameVal,
                                    role = roleVal,
                                    skills = skillsVal,
                                    interests = interestsVal,
                                    company = companyVal,
                                    title = titleVal,
                                    bio = bioVal
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GlassTheme.BrightBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Persist Profile Settings", color = GlassTheme.DeepBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==================== PHASE 1 ARCHITECTURE SPEC TAB ====================
// Fulfills the explicit instructions of Phase 1 architecture breakdown in a visually glorious Stripe/Apple polish!

@Composable
fun ArchitectureTab() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "SPECIFICATIONS PORTAL",
                    color = GlassTheme.BrightBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Nexus Architecture Specs",
                    color = GlassTheme.PrimaryText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Detailed documentation of enterprise design parameters.",
                    color = GlassTheme.SecondaryText,
                    fontSize = 12.sp
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                ColumnScopeContainer {
                    Text(
                        text = "Product Vision & Capabilities",
                        color = GlassTheme.BrightBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Nexus Events AI eliminates 70% of organizational friction through instant offline-first client telemetry. We coordinate high-congestion attendee traffic across parallel session timelines (calculating overlap indices live). RAG-Context orchestrators integrate with local vectors or remote models securely to generate targeted, prompt-safe matchmaking advice.",
                        color = GlassTheme.PrimaryText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                ColumnScopeContainer {
                    Text(
                        text = "Phase 1: Feature Hierarchy Matrix",
                        color = GlassTheme.BrightBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "• Event Core Engine: Autosave, templates, duplication algorithms.\n" +
                                "• Smart Timeline: Drag & drop calendar syncing, live countdown.\n" +
                                "• RAG AI Assistant: Semantic caching, token limit guards, speech.\n" +
                                "• Matchmaking Score Index: Common skills intersect metrics calculations.\n" +
                                "• Community Forums: Hashtag trending, sub-thread reactive responses.",
                        color = GlassTheme.SecondaryText,
                        fontSize = 12.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                ColumnScopeContainer {
                    Text(
                        text = "Phase 3: Relational DB Schema Schema Entities",
                        color = GlassTheme.NeonOrange,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Entities are fully normalized with UUID Primary Keys, Composite Indexes built for high read frequencies, soft-deletes toggles, and metadata version triggers:\n\n" +
                                "• Users: id(UUID), email, password_hash, auth_providers, status\n" +
                                "• Sessions: id(UUID), track_id, title, duration, venue_id, capacity\n" +
                                "• Matches: user_id_a(UUID), user_id_b(UUID), Jaccard_index, icebreaker_text\n" +
                                "• Communities: id(UUID), room_id, created_at, content_blob\n" +
                                "• AuditLogs: id(UUID), caller_id, action, timestamp, schema_version",
                        color = GlassTheme.SecondaryText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}
