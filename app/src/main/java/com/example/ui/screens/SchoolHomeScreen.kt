package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.*
import com.example.ui.components.DigitalSchoolHeaderBackground
import com.example.ui.components.MemberAvatar
import com.example.ui.components.Sdn4SchoolLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiStudioMode
import com.example.ui.viewmodel.GalleryViewModel
import com.example.ui.viewmodel.MainTab
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SchoolHomeScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allAnnouncements by viewModel.allAnnouncements.collectAsStateWithLifecycle()
    val allMaterials by viewModel.allMaterials.collectAsStateWithLifecycle()
    val allQuizzes by viewModel.allQuizzes.collectAsStateWithLifecycle()
    val allSubmissions by viewModel.allSubmissions.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()

    val user = currentUser
    val isTeacher = user?.role == UserRole.WALI_KELAS.name

    val daysOfWeek = remember { listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu") }
    val defaultDay = remember {
        val cal = Calendar.getInstance()
        when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            else -> "Senin"
        }
    }
    var selectedDay by remember { mutableStateOf(defaultDay) }

    val defaultGrade = remember(user) {
        val num = user?.studentNumber ?: ""
        if (num.startsWith("Kelas ", ignoreCase = true)) num else "Kelas 4"
    }
    var selectedGrade by remember(defaultGrade) { mutableStateOf(defaultGrade) }
    val grades = remember { listOf("Kelas 1", "Kelas 2", "Kelas 3", "Kelas 4", "Kelas 5", "Kelas 6") }

    val scheduleItems = remember(selectedDay, selectedGrade) {
        SchoolTimetableProvider.getScheduleForDay(selectedDay, selectedGrade)
    }

    val completedMaterialsCount = remember(allMaterials) { allMaterials.count { it.isCompleted } }
    val mySubmissions = remember(allSubmissions, user) {
        if (user == null) emptyList() else allSubmissions.filter { it.studentId == user.id }
    }
    val averageScore = remember(mySubmissions, allSubmissions, isTeacher) {
        val list = if (isTeacher) allSubmissions else mySubmissions
        if (list.isEmpty()) 0 else list.sumOf { it.score } / list.size
    }
    val pendingQuizCount = remember(allQuizzes, mySubmissions, isTeacher) {
        if (isTeacher) allQuizzes.size
        else {
            val doneIds = mySubmissions.map { it.quizId }.toSet()
            allQuizzes.count { it.id !in doneIds }
        }
    }

    val sortedAnnouncements = remember(allAnnouncements) {
        allAnnouncements.sortedWith(
            compareByDescending<SchoolAnnouncementEntity> { it.isPinned }
                .thenByDescending { it.createdAt }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FbCanvasBg),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Hero Campus School Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A2E5C))
            ) {
                DigitalSchoolHeaderBackground(
                    modifier = Modifier.matchParentSize(),
                    dimOverlayAlpha = 0.42f
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Sdn4SchoolLogo(size = 44.dp, showGlow = true)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SDN 4 PINTAR • v${com.example.BuildConfig.VERSION_NAME}",
                                    color = Color(0xFFFDE047),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "SDN 4 Putrajawa",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .size(40.dp)
                                    .clickable { viewModel.triggerManualSync() }
                                    .testTag("btn_sync_home")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Sync,
                                            contentDescription = "Sinkronkan Data",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            if (user != null) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .clickable { viewModel.setActiveTab(MainTab.PROFIL) }
                                ) {
                                    MemberAvatar(
                                        fullName = user.fullName,
                                        avatarColor = user.avatarColor,
                                        avatarIcon = user.avatarIcon,
                                        customPhotoUri = user.customPhotoUri,
                                        size = 40.dp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Greeting Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0F172A).copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (isTeacher) "Wilujeng Sumping, Guru Hebat" else "Semangat Belajar Hari Ini!",
                                color = Color(0xFF7DD3FC),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user?.fullName ?: "Warga SDN 4 Putrajawa",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isTeacher) SchoolEmerald else SchoolPrimaryBlue
                                ) {
                                    Text(
                                        text = if (isTeacher) "Guru / Wali Kelas" else (user?.studentNumber?.ifBlank { "Siswa SDN 4" } ?: "Siswa"),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "Kec. Selaawi, Kab. Garut",
                                    color = Color(0xFFCBD5E1),
                                    fontSize = 11.5.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Academic KPI Summary Cards
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AcademicKpiCard(
                    icon = Icons.Default.MenuBook,
                    value = "$completedMaterialsCount/${allMaterials.size}",
                    label = "Materi Selesai",
                    accentColor = SchoolEmerald,
                    bgColor = Color(0xFFD1FAE5),
                    onClick = { viewModel.setActiveTab(MainTab.BELAJAR) },
                    modifier = Modifier.weight(1f).testTag("kpi_materials")
                )
                AcademicKpiCard(
                    icon = Icons.Default.WorkspacePremium,
                    value = if (averageScore > 0) "$averageScore" else "-",
                    label = "Rata-rata Nilai",
                    accentColor = SchoolAmberGold,
                    bgColor = Color(0xFFFEF3C7),
                    onClick = { viewModel.setActiveTab(MainTab.TUGAS) },
                    modifier = Modifier.weight(1f).testTag("kpi_score")
                )
                AcademicKpiCard(
                    icon = Icons.Default.AssignmentTurnedIn,
                    value = "$pendingQuizCount",
                    label = if (isTeacher) "Total Kuis" else "Tugas Aktif",
                    accentColor = SchoolPrimaryBlue,
                    bgColor = FbBlueLight,
                    onClick = { viewModel.setActiveTab(MainTab.TUGAS) },
                    modifier = Modifier.weight(1f).testTag("kpi_tasks")
                )
            }
        }

        // 3. Quick Learning Action Banner
        item {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { viewModel.setActiveTab(MainTab.BELAJAR) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                border = BorderStroke(1.dp, FbBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFE0EEFF), Color(0xFFF0F9FF))
                            )
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SchoolPrimaryBlue,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ruang Belajar Digital Kelas 1 - 6",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                        Text(
                            text = "Baca modul pelajaran, tonton video edukasi, dan kerjakan kuis interaktif.",
                            fontSize = 12.sp,
                            color = FbTextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Buka Materi",
                        tint = SchoolPrimaryBlue
                    )
                }
            }
        }

        // 3b. Asisten Pintar AI & Pembuat Lirik Lagu (Gemini 3.8 Flash)
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("card_ai_assistant_home"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                border = BorderStroke(1.dp, SchoolIndigo.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFEEF2FF), Color(0xFFF5F3FF))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SchoolIndigo,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Asisten Pintar AI",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = FbTextPrimary
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = SchoolIndigo.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "Gemini 3.8 Flash",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SchoolIndigo,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Tanya PR, rangkum pelajaran, atau buat lirik lagu sekolah.",
                                fontSize = 12.sp,
                                color = FbTextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { viewModel.openAiAssistant(AiStudioMode.STUDY_ASSISTANT) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = SchoolIndigo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("btn_open_study_ai_home")
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Asisten Belajar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { viewModel.openAiAssistant(AiStudioMode.LYRIC_GENERATOR) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SchoolIndigo.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("btn_open_lyric_ai_home")
                        ) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = SchoolIndigo, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lirik Sekolah", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SchoolIndigo)
                        }
                    }
                }
            }
        }

        // 4. Jadwal Pelajaran Hari Ini
        item {
            Spacer(modifier = Modifier.height(18.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = SchoolPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Jadwal Pelajaran",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = FbBlueLight
                    ) {
                        Text(
                            text = selectedGrade,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SchoolPrimaryBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Grade selector row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(grades) { grade ->
                        FilterChip(
                            selected = selectedGrade == grade,
                            onClick = { selectedGrade = grade },
                            label = { Text(grade, fontSize = 11.5.sp) }
                        )
                    }
                }

                // Day selector row
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(daysOfWeek) { day ->
                        val isSelected = selectedDay == day
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedDay = day },
                            label = {
                                Text(
                                    text = day,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SchoolPrimaryBlue,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        scheduleItems.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(item.colorHex))
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.subject,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = FbTextPrimary
                                    )
                                    Text(
                                        text = item.roomOrNote,
                                        fontSize = 11.5.sp,
                                        color = FbTextSecondary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = FbSurfaceVariant
                                ) {
                                    Text(
                                        text = item.timeSlot,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = FbTextPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (index < scheduleItems.lastIndex) {
                                HorizontalDivider(color = FbBorder.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }

        // 5. Pengumuman Resmi Sekolah
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = SchoolRoseAlert,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pengumuman Sekolah",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FbTextPrimary
                    )
                }

                if (isTeacher) {
                    FilledTonalButton(
                        onClick = { viewModel.setShowCreateAnnouncementSheet(true) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("btn_add_announcement")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pengumuman", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (sortedAnnouncements.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsNone,
                            contentDescription = null,
                            tint = FbTextTertiary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Belum Ada Pengumuman Terbaru",
                            fontWeight = FontWeight.Bold,
                            color = FbTextPrimary
                        )
                        Text(
                            text = "Informasi resmi dari sekolah akan tampil di sini.",
                            fontSize = 12.sp,
                            color = FbTextSecondary
                        )
                    }
                }
            }
        } else {
            items(sortedAnnouncements, key = { it.id }) { ann ->
                AnnouncementCard(
                    announcement = ann,
                    isTeacher = isTeacher,
                    onDelete = { viewModel.deleteAnnouncement(ann.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun AcademicKpiCard(
    icon: ImageVector,
    value: String,
    label: String,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
        border = BorderStroke(1.dp, FbBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = bgColor,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = FbTextPrimary
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = FbTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnnouncementCard(
    announcement: SchoolAnnouncementEntity,
    isTeacher: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = AnnouncementCategory.entries.find { it.name == announcement.category }
        ?: AnnouncementCategory.UMUM
    val dateLabel = remember(announcement.createdAt) {
        SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(Date(announcement.createdAt))
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("announcement_card_${announcement.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
        border = BorderStroke(
            width = if (announcement.isPinned) 1.5.dp else 1.dp,
            color = if (announcement.isPinned) Color(category.colorHex).copy(alpha = 0.45f) else FbBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(category.bgHex)
                    ) {
                        Text(
                            text = category.label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(category.colorHex),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = FbSurfaceVariant
                    ) {
                        Text(
                            text = announcement.targetGrade,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FbTextSecondary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    if (announcement.isPinned) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Disematkan",
                            tint = SchoolAmberGold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (isTeacher) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus Pengumuman",
                            tint = SchoolRoseAlert,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = announcement.title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FbTextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = announcement.content,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = FbTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${announcement.authorName} • ${announcement.authorRole}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SchoolPrimaryBlue
                )
                Text(
                    text = dateLabel,
                    fontSize = 11.sp,
                    color = FbTextTertiary
                )
            }
        }
    }
}
