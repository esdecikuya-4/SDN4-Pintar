package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.Coil
import coil.ImageLoader
import com.example.data.remote.FourbookApiClient
import com.example.ui.components.AppUpdateHost
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.GalleryViewModel
import com.example.ui.viewmodel.MainTab
import com.example.util.AppUpdateManager
import com.example.util.configureAppCheck

class MainActivity : ComponentActivity() {
    private val viewModel: GalleryViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)
        Coil.setImageLoader {
            ImageLoader.Builder(applicationContext)
                .okHttpClient { FourbookApiClient.okHttpClient }
                .build()
        }
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GalleryApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        AppUpdateManager.checkForUpdate(context, isManual = false)
    }

    val currentUser by viewModel.currentUser.collectAsState()
    val activeTab by viewModel.activeTab.collectAsState()
    val showQuickSwitchSheet by viewModel.showQuickSwitchSheet.collectAsState()
    val showCreateAnnouncementSheet by viewModel.showCreateAnnouncementSheet.collectAsState()
    val showCreateMaterialSheet by viewModel.showCreateMaterialSheet.collectAsState()
    val showCreateQuizSheet by viewModel.showCreateQuizSheet.collectAsState()
    val showCreateJournalSheet by viewModel.showCreateJournalSheet.collectAsState()
    val activeQuizToTake by viewModel.activeQuizToTake.collectAsState()
    val showAdminQuizManager by viewModel.showAdminQuizManager.collectAsState()
    val showAdminJournalManager by viewModel.showAdminJournalManager.collectAsState()
    val showAiAssistant by viewModel.showAiAssistant.collectAsState()
    val aiAssistantInitialMode by viewModel.aiAssistantInitialMode.collectAsState()

    val allQuizzes by viewModel.allQuizzes.collectAsState()
    val allSubmissions by viewModel.allSubmissions.collectAsState()

    val pendingQuizCount = remember(allQuizzes, allSubmissions, currentUser) {
        val user = currentUser ?: return@remember 0
        if (user.role == com.example.data.model.UserRole.WALI_KELAS.name) 0
        else {
            val doneIds = allSubmissions.filter { it.studentId == user.id }.map { it.quizId }.toSet()
            allQuizzes.count { it.id !in doneIds }
        }
    }

    BackHandler(
        enabled = showAiAssistant ||
            showAdminQuizManager ||
            showAdminJournalManager ||
            showCreateAnnouncementSheet ||
            showCreateMaterialSheet ||
            activeTab != MainTab.BERANDA
    ) {
        when {
            showAiAssistant -> viewModel.closeAiAssistant()
            showCreateAnnouncementSheet -> viewModel.setShowCreateAnnouncementSheet(false)
            showCreateMaterialSheet -> viewModel.setShowCreateMaterialSheet(false)
            showAdminQuizManager -> viewModel.setShowAdminQuizManager(false)
            showAdminJournalManager -> viewModel.setShowAdminJournalManager(false)
            activeTab != MainTab.BERANDA -> viewModel.setActiveTab(MainTab.BERANDA)
        }
    }

    if (currentUser == null) {
        AuthScreen(
            viewModel = viewModel,
            modifier = modifier
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = FbCanvasBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Surface(
                    color = FbCardSurface,
                    tonalElevation = 6.dp,
                    shadowElevation = 10.dp,
                    border = BorderStroke(0.5.dp, FbBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    NavigationBar(
                        containerColor = FbCardSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .padding(top = 2.dp, bottom = 4.dp)
                    ) {
                        // 1. BERANDA SEKOLAH
                        NavigationBarItem(
                            selected = activeTab == MainTab.BERANDA,
                            onClick = { viewModel.setActiveTab(MainTab.BERANDA) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == MainTab.BERANDA) Icons.Filled.School else Icons.Outlined.School,
                                    contentDescription = "Beranda Sekolah"
                                )
                            },
                            label = {
                                Text(
                                    "Beranda",
                                    fontWeight = if (activeTab == MainTab.BERANDA) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SchoolPrimaryBlue,
                                selectedTextColor = SchoolPrimaryBlue,
                                indicatorColor = SchoolPrimaryBlue.copy(alpha = 0.12f),
                                unselectedIconColor = FbTextSecondary,
                                unselectedTextColor = FbTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_beranda")
                        )

                        // 2. BELAJAR / MATERI
                        NavigationBarItem(
                            selected = activeTab == MainTab.BELAJAR,
                            onClick = { viewModel.setActiveTab(MainTab.BELAJAR) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == MainTab.BELAJAR) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                                    contentDescription = "Belajar Materi"
                                )
                            },
                            label = {
                                Text(
                                    "Belajar",
                                    fontWeight = if (activeTab == MainTab.BELAJAR) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SchoolPrimaryBlue,
                                selectedTextColor = SchoolPrimaryBlue,
                                indicatorColor = SchoolPrimaryBlue.copy(alpha = 0.12f),
                                unselectedIconColor = FbTextSecondary,
                                unselectedTextColor = FbTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_belajar")
                        )

                        // 3. TUGAS & KUIS
                        NavigationBarItem(
                            selected = activeTab == MainTab.TUGAS,
                            onClick = { viewModel.setActiveTab(MainTab.TUGAS) },
                            icon = {
                                BadgedBox(badge = {
                                    if (pendingQuizCount > 0) {
                                        Badge(containerColor = SchoolRoseAlert) {
                                            Text("$pendingQuizCount", fontSize = 9.sp, color = Color.White)
                                        }
                                    }
                                }) {
                                    Icon(
                                        imageVector = if (activeTab == MainTab.TUGAS) Icons.Filled.Quiz else Icons.Outlined.Quiz,
                                        contentDescription = "Tugas & Kuis"
                                    )
                                }
                            },
                            label = {
                                Text(
                                    "Tugas",
                                    fontWeight = if (activeTab == MainTab.TUGAS) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SchoolPrimaryBlue,
                                selectedTextColor = SchoolPrimaryBlue,
                                indicatorColor = SchoolPrimaryBlue.copy(alpha = 0.12f),
                                unselectedIconColor = FbTextSecondary,
                                unselectedTextColor = FbTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_tugas")
                        )

                        // 4. ABSENSI & BUKU PENGHUBUNG
                        NavigationBarItem(
                            selected = activeTab == MainTab.ABSENSI,
                            onClick = { viewModel.setActiveTab(MainTab.ABSENSI) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == MainTab.ABSENSI) Icons.Filled.FactCheck else Icons.Outlined.FactCheck,
                                    contentDescription = "Absensi & Buku Penghubung"
                                )
                            },
                            label = {
                                Text(
                                    "Absensi",
                                    fontWeight = if (activeTab == MainTab.ABSENSI) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SchoolPrimaryBlue,
                                selectedTextColor = SchoolPrimaryBlue,
                                indicatorColor = SchoolPrimaryBlue.copy(alpha = 0.12f),
                                unselectedIconColor = FbTextSecondary,
                                unselectedTextColor = FbTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_absensi")
                        )

                        // 5. PROFIL & PRESTASI
                        NavigationBarItem(
                            selected = activeTab == MainTab.PROFIL,
                            onClick = { viewModel.setActiveTab(MainTab.PROFIL) },
                            icon = {
                                Icon(
                                    imageVector = if (activeTab == MainTab.PROFIL) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle,
                                    contentDescription = "Profil & Prestasi"
                                )
                            },
                            label = {
                                Text(
                                    "Profil",
                                    fontWeight = if (activeTab == MainTab.PROFIL) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 10.sp
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SchoolPrimaryBlue,
                                selectedTextColor = SchoolPrimaryBlue,
                                indicatorColor = SchoolPrimaryBlue.copy(alpha = 0.12f),
                                unselectedIconColor = FbTextSecondary,
                                unselectedTextColor = FbTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_profil")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FbCanvasBg)
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    MainTab.BERANDA -> SchoolHomeScreen(viewModel = viewModel)
                    MainTab.BELAJAR -> LearningMaterialsScreen(viewModel = viewModel)
                    MainTab.TUGAS -> TasksAndQuizScreen(viewModel = viewModel)
                    MainTab.ABSENSI -> AttendanceAndBookScreen(viewModel = viewModel)
                    MainTab.PROFIL -> StudentProfileScreen(viewModel = viewModel)
                }
            }
        }

        // Fullscreen Admin Quiz Manager
        if (showAdminQuizManager) {
            Dialog(
                onDismissRequest = { viewModel.setShowAdminQuizManager(false) },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Kelola Kuis & Ulangan (Guru)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.setShowAdminQuizManager(false) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = FbCardSurface,
                                titleContentColor = FbTextPrimary
                            )
                        )
                    }
                ) { pad ->
                    QuizScreen(
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad)
                    )
                }
            }
        }

        // Fullscreen Admin Journal Manager
        if (showAdminJournalManager) {
            Dialog(
                onDismissRequest = { viewModel.setShowAdminJournalManager(false) },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = { Text("Jurnal Pembinaan Siswa (Guru)", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
                            navigationIcon = {
                                IconButton(onClick = { viewModel.setShowAdminJournalManager(false) }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tutup")
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = FbCardSurface,
                                titleContentColor = FbTextPrimary
                            )
                        )
                    }
                ) { pad ->
                    JournalScreen(
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad)
                    )
                }
            }
        }

        if (showQuickSwitchSheet) {
            QuickSwitchUserSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowQuickSwitchSheet(false) },
                onNavigateToAuth = { viewModel.logout() }
            )
        }

        if (showCreateAnnouncementSheet) {
            CreateAnnouncementSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowCreateAnnouncementSheet(false) }
            )
        }

        if (showCreateMaterialSheet) {
            CreateMaterialSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowCreateMaterialSheet(false) }
            )
        }

        if (showCreateQuizSheet) {
            CreateQuizSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowCreateQuizSheet(false) }
            )
        }

        if (showCreateJournalSheet) {
            CreateJournalSheet(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowCreateJournalSheet(false) }
            )
        }

        activeQuizToTake?.let { quiz ->
            QuizRunnerDialog(
                quiz = quiz,
                viewModel = viewModel,
                onDismiss = { viewModel.setActiveQuizToTake(null) }
            )
        }

        if (showAiAssistant) {
            val user = currentUser
            val roleLabel = if (user?.role == com.example.data.model.UserRole.WALI_KELAS.name) {
                "Guru / Wali Kelas"
            } else {
                user?.studentNumber?.ifBlank { "Siswa SDN 4" } ?: "Siswa"
            }
            Dialog(
                onDismissRequest = { viewModel.closeAiAssistant() },
                properties = DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = false
                )
            ) {
                AiAssistantScreen(
                    userDisplayName = user?.fullName ?: "Warga SDN 4",
                    userRoleLabel = roleLabel,
                    initialMode = aiAssistantInitialMode,
                    onClose = { viewModel.closeAiAssistant() }
                )
            }
        }

        AppUpdateHost()
    }
}
