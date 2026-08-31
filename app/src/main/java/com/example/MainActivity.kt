package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.localization.AppLanguage
import com.example.ui.localization.AppStrings
import com.example.ui.screens.AnalyticsAdherenceScreen
import com.example.ui.screens.BreathAnalysisScreen
import com.example.ui.screens.CadViewerScreen
import com.example.ui.screens.FixedVsAdaptiveScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.LiveSessionScreen
import com.example.ui.screens.MachineLearningScreen
import com.example.ui.screens.OnboardingConsentScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ResearcherHubScreen
import com.example.ui.screens.RmtTrainingScreen
import com.example.ui.theme.BentoBg
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoDarkForest
import com.example.ui.theme.BentoForestGreen
import com.example.ui.theme.BentoOliveContainer
import com.example.ui.theme.BentoSageContainer
import com.example.ui.theme.BentoSurface
import com.example.ui.theme.BentoTextDark
import com.example.ui.theme.BentoTextMuted
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val lang by viewModel.language.collectAsState()
                val hasConsented by viewModel.hasConsented.collectAsState()

                // Support Arabic RTL & English LTR
                val layoutDirection = if (lang == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    if (!hasConsented) {
                        OnboardingConsentScreen(
                            lang = lang,
                            onLanguageToggle = { viewModel.setLanguage(it) },
                            onConsentComplete = { uid, alias, devId ->
                                viewModel.setConsentComplete(uid, alias, devId)
                            }
                        )
                    } else {
                        MainAppContent(viewModel = viewModel, lang = lang)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContent(viewModel: MainViewModel, lang: AppLanguage) {
    var currentScreen by remember { mutableStateOf("home") }

    val isResearcherMode by viewModel.isResearcherMode.collectAsState()
    val batteryLevel by viewModel.batteryLevel.collectAsState()
    val currentPacket by viewModel.currentPacket.collectAsState()
    val pressureHistory by viewModel.pressureHistory.collectAsState()
    val flowHistory by viewModel.flowHistory.collectAsState()
    val valveHistory by viewModel.valveHistory.collectAsState()
    val oscHistory by viewModel.oscillationHistory.collectAsState()
    val recentPackets by viewModel.recentPackets.collectAsState()

    val isSessionActive by viewModel.isSessionActive.collectAsState()
    val isAdaptive by viewModel.isAdaptive.collectAsState()
    val durationSeconds by viewModel.sessionDurationSeconds.collectAsState()
    val breathCount by viewModel.breathCount.collectAsState()
    val targetMin by viewModel.targetMin.collectAsState()
    val targetMax by viewModel.targetMax.collectAsState()

    val sessions by viewModel.allSessions.collectAsState()
    val breaths by viewModel.allBreaths.collectAsState()
    val experiments by viewModel.allExperiments.collectAsState()
    val calibrations by viewModel.allCalibrations.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (lang == AppLanguage.ENGLISH) "RESPIRATORY WELLNESS" else "أبحاث الزفير والرئة",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoTextMuted,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = AppStrings.appTitle(lang),
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = BentoTextDark,
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.setLanguage(
                                if (lang == AppLanguage.ENGLISH) AppLanguage.ARABIC else AppLanguage.ENGLISH
                            )
                        },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("top_bar_language_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BentoOliveContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = BentoForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Bento Avatar Badge
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BentoSageContainer)
                            .border(1.5.dp, Color.White, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "AR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoDarkForest
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BentoBg
                )
            )
        },
        bottomBar = {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BentoBorder)
                )
                NavigationBar(
                    containerColor = BentoSurface,
                    contentColor = BentoTextSecondary,
                    modifier = Modifier.testTag("main_bottom_nav")
                ) {
                    NavigationBarItem(
                        selected = currentScreen == "home",
                        onClick = { currentScreen = "home" },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == "live",
                        onClick = { currentScreen = "live" },
                        icon = { Icon(Icons.Default.PlayCircle, contentDescription = "Live") },
                        label = { Text("Live", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == "breaths",
                        onClick = { currentScreen = "breaths" },
                        icon = { Icon(Icons.Default.Analytics, contentDescription = "Breaths") },
                        label = { Text("Breaths", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == "cad",
                        onClick = { currentScreen = "cad" },
                        icon = { Icon(Icons.Default.ViewInAr, contentDescription = "CAD") },
                        label = { Text("3D CAD", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen == "rmt",
                        onClick = { currentScreen = "rmt" },
                        icon = { Icon(Icons.Default.FitnessCenter, contentDescription = "RMT") },
                        label = { Text("RMT", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentScreen in listOf("research", "comparison", "calibration", "reports", "ml"),
                        onClick = { currentScreen = "research" },
                        icon = { Icon(Icons.Default.Science, contentDescription = "Research") },
                        label = { Text("Research", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BentoDarkForest,
                            selectedTextColor = BentoDarkForest,
                            indicatorColor = BentoSageContainer,
                            unselectedIconColor = BentoTextSecondary.copy(alpha = 0.7f),
                            unselectedTextColor = BentoTextSecondary.copy(alpha = 0.7f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BentoBg)
        ) {
            when (currentScreen) {
                "home" -> HomeDashboardScreen(
                    lang = lang,
                    isResearcherMode = isResearcherMode,
                    onModeChange = { viewModel.setResearcherMode(it) },
                    batteryLevel = batteryLevel,
                    recentSessions = sessions,
                    onStartSession = { isAdapt ->
                        viewModel.startSession(isAdapt)
                        currentScreen = "live"
                    },
                    onNavigateTo = { currentScreen = it }
                )

                "live" -> LiveSessionScreen(
                    lang = lang,
                    currentPacket = currentPacket,
                    pressureHistory = pressureHistory,
                    flowHistory = flowHistory,
                    valveHistory = valveHistory,
                    oscillationHistory = oscHistory,
                    isSessionActive = isSessionActive,
                    isAdaptive = isAdaptive,
                    targetMin = targetMin,
                    targetMax = targetMax,
                    sessionDurationSeconds = durationSeconds,
                    breathCount = breathCount,
                    onStartSession = { viewModel.startSession(it) },
                    onPauseSession = { viewModel.pauseSession() },
                    onStopSession = {
                        viewModel.stopSession()
                        currentScreen = "breaths"
                    },
                    onInjectFault = { viewModel.injectFault(it) }
                )

                "breaths" -> BreathAnalysisScreen(
                    lang = lang,
                    breaths = breaths,
                    targetPressure = (targetMin + targetMax) / 2f
                )

                "cad" -> CadViewerScreen(lang = lang)

                "rmt" -> RmtTrainingScreen(
                    lang = lang,
                    onSaveRmtSession = { type, dur, cycles, rpe ->
                        viewModel.saveRmtSession(type, dur, cycles, rpe)
                        currentScreen = "home"
                    }
                )

                "research" -> ResearcherHubScreen(
                    lang = lang,
                    experiments = experiments,
                    calibrations = calibrations,
                    recentPackets = recentPackets,
                    onSaveExperiment = { viewModel.saveExperiment(it) },
                    onSaveCalibration = { viewModel.saveCalibration(it) }
                )

                "comparison" -> FixedVsAdaptiveScreen(
                    lang = lang,
                    fixedBreaths = breaths.filter { it.valveResponsePercent == 45f },
                    adaptiveBreaths = breaths.filter { it.valveResponsePercent != 45f }
                )

                "analytics" -> AnalyticsAdherenceScreen(lang = lang)

                "reports" -> ReportsScreen(
                    lang = lang,
                    breaths = breaths,
                    session = sessions.firstOrNull()
                )

                "ml" -> MachineLearningScreen(lang = lang)
            }
        }
    }
}
