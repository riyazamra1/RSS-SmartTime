package com.riyaz.rsssmarttime.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class TourChapter(
    val title: String,
    val subtitle: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun WelcomeScreen(onStartTour: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF261E0F), Color(0xFF080808))))
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = Color(0xFFD8B15A),
                    modifier = Modifier.size(96.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = Color.Black, modifier = Modifier.size(52.dp))
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text("Welcome to SmartTime", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Time. Triggers. Intelligence.", color = Color(0xFFD8B15A), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Your advanced time intelligence center, automated routines, animated widgets, and offline sleep studio.",
                    color = Color(0xFF9E9E9E),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(40.dp))
                Button(
                    onClick = onStartTour,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD8B15A), contentColor = Color.Black)
                ) {
                    Text("Explore Feature Tour", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeatureTourScreen(onTourFinished: () -> Unit) {
    val chapters = listOf(
        TourChapter(
            "AI Clock & Time Assistant",
            "Natural-Language Time Intelligence",
            "Understand natural language time requests, resolve world time zones, schedule alarms intelligently, and summarize your daily schedule effortlessly.",
            Icons.Default.Star
        ),
        TourChapter(
            "Smart Actions & Automation",
            "WHEN • REPEAT • DO THIS",
            "Build automated routines with multi-step action sequences, conditional checks, execution history, and pre-alarm reminders.",
            Icons.Default.List
        ),
        TourChapter(
            "Animated Clock Faces & Widgets",
            "Dynamic & Luxury Aesthetics",
            "Customize classic analog, minimal digital, flip, neon, and dot-matrix faces with smooth sweep seconds and battery-conscious animated home widgets.",
            Icons.Default.Refresh
        ),
        TourChapter(
            "Alarms, Timers & World Clock",
            "Precise Time Control",
            "Configure robust alarms with repeat rules, multi-stage countdown timers, precision stopwatch laps, and side-by-side world clocks.",
            Icons.Default.Check
        ),
        TourChapter(
            "Sleep & Meditation Studio",
            "Offline Generated Ambience",
            "Wind down with synthesized ambient audio, fade-in/out timers, guided relaxation modes, and sleep-cycle estimation.",
            Icons.Default.Favorite
        )
    )

    val pagerState = rememberPagerState(pageCount = { chapters.size })
    var userInteracting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Automatic feature-tour slide transition every 5 seconds
    LaunchedEffect(pagerState.currentPage, userInteracting) {
        if (!userInteracting) {
            delay(5000)
            val nextPage = (pagerState.currentPage + 1) % chapters.size
            pagerState.animateScrollToPage(nextPage)
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF080808)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar with Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Feature Tour (${pagerState.currentPage + 1}/${chapters.size})",
                    color = Color(0xFF8F8F8F),
                    style = MaterialTheme.typography.labelMedium
                )
                TextButton(onClick = onTourFinished) {
                    Text("Skip Tour", color = Color(0xFFD8B15A))
                }
            }

            // Pager Content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                val chapter = chapters[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = Color(0xFF1C1A14),
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(chapter.icon, contentDescription = null, tint = Color(0xFFD8B15A), modifier = Modifier.size(54.dp))
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                    Text(chapter.subtitle, color = Color(0xFFD8B15A), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(chapter.title, color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Text(chapter.description, color = Color(0xFF9E9E9E), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }

            // Bottom Indicators & Navigation
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(chapters.size) { index ->
                        Box(
                            modifier = Modifier
                                .padding(4.dp)
                                .size(if (pagerState.currentPage == index) 12.dp else 8.dp)
                                .background(
                                    color = if (pagerState.currentPage == index) Color(0xFFD8B15A) else Color(0xFF333333),
                                    shape = CircleShape
                                )
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            userInteracting = true
                            if (pagerState.currentPage > 0) {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        Text("Previous")
                    }

                    Button(
                        onClick = {
                            userInteracting = true
                            if (pagerState.currentPage < chapters.size - 1) {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            } else {
                                onTourFinished()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD8B15A), contentColor = Color.Black)
                    ) {
                        Text(if (pagerState.currentPage == chapters.size - 1) "Get Started" else "Next")
                    }
                }
            }
        }
    }
}
