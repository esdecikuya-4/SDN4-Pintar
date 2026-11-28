package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AchievementBadge
import com.example.data.model.AttendanceStatus
import com.example.data.model.UserRole
import com.example.ui.components.MemberAvatar
import com.example.ui.components.RoleBadge
import com.example.ui.components.Sdn4SchoolLogo
import com.example.ui.theme.*
import com.example.ui.viewmodel.GalleryViewModel
import com.example.util.AppUpdateManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentProfileScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allMaterials by viewModel.allMaterials.collectAsStateWithLifecycle()
    val allSubmissions by viewModel.allSubmissions.collectAsStateWithLifecycle()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val attendanceToday by viewModel.attendanceForSelectedDate.collectAsStateWithLifecycle()

    var showEditDialog by remember { mutableStateOf(false) }

    val user = currentUser
    if (user == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Silakan masuk terlebih dahulu.")
        }
        return
    }

    val isTeacher = user.role == UserRole.WALI_KELAS.name
    val completedMaterials = remember(allMaterials) { allMaterials.count { it.isCompleted } }
    val mySubmissions = remember(allSubmissions, user) { allSubmissions.filter { it.studentId == user.id } }
    val myHabits = remember(allHabits, user) { allHabits.filter { it.studentId == user.id } }
    val isPresentToday = remember(attendanceToday, user) {
        attendanceToday.find { it.studentId == user.id }?.status == AttendanceStatus.HADIR.name
    }

    val badges = remember(completedMaterials, mySubmissions, myHabits, isPresentToday, isTeacher) {
        listOf(
            AchievementBadge(
                id = "reader",
                title = "Pembaca Rajin",
                description = "Menyelesaikan minimal 1 modul belajar",
                isUnlocked = completedMaterials >= 1 || isTeacher,
                accentColorHex = 0xFF059669
            ),
            AchievementBadge(
                id = "quiz_star",
                title = "Bintang Kuis",
                description = "Meraih nilai >= 80 pada kuis sekolah",
                isUnlocked = mySubmissions.any { it.score >= 80 } || isTeacher,
                accentColorHex = 0xFFD97706
            ),
            AchievementBadge(
                id = "habit_hero",
                title = "Anak Berkarakter",
                description = "Mengisi pembiasaan baik Buku Penghubung",
                isUnlocked = myHabits.isNotEmpty() || isTeacher,
                accentColorHex = 0xFF0B63CE
            ),
            AchievementBadge(
                id = "present",
                title = "Disiplin Hadir",
                description = "Tercatat hadir di kelas hari ini",
                isUnlocked = isPresentToday || isTeacher,
                accentColorHex = 0xFF7C3AED
            )
        )
    }

    if (showEditDialog) {
        EditProfileDialog(
            user = user,
            viewModel = viewModel,
            onDismiss = { showEditDialog = false },
            onSave = { name, username, password, number, color, icon, bio, customPhoto ->
                viewModel.updateProfile(
                    fullName = name,
                    username = username,
                    password = password,
                    studentNumber = number,
                    avatarColor = color,
                    avatarIcon = icon,
                    bio = bio,
                    customPhotoUri = customPhoto
                )
                showEditDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FbCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = PolishHeaderSurface,
                shadowElevation = 2.dp,
                border = BorderStroke(0.5.dp, FbBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Sdn4SchoolLogo(size = 38.dp, showGlow = true)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Profil & Prestasi",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = FbTextPrimary
                            )
                            Text(
                                text = "SDN 4 Pintar • Putrajawa",
                                fontSize = 11.sp,
                                color = SchoolPrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalButton(
                            onClick = { viewModel.setShowQuickSwitchSheet(true) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("profile_switch_account_btn")
                        ) {
                            Icon(Icons.Default.SwitchAccount, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ganti Akun", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = { viewModel.logout() },
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("profile_logout_btn")
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "Keluar", tint = SchoolRoseAlert)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(FbCanvasBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Academic Identity Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(82.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SchoolPrimaryBlue, SchoolSkyAccent, SchoolEmerald)
                                    )
                                )
                                .padding(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = "KARTU PELAJAR / GURU DIGITAL",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .offset(y = (-42).dp)
                                    .clickable { showEditDialog = true },
                                contentAlignment = Alignment.BottomEnd
                            ) {
                                MemberAvatar(
                                    fullName = user.fullName,
                                    avatarColor = user.avatarColor,
                                    avatarIcon = user.avatarIcon,
                                    customPhotoUri = user.customPhotoUri,
                                    size = 84.dp
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(SchoolPrimaryBlue)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Ubah Foto",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height((-30).dp))

                            Text(
                                text = user.fullName,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = FbTextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoleBadge(user.role)
                                if (user.studentNumber.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = FbSurfaceVariant) {
                                        Text(
                                            text = user.studentNumber,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = FbTextSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "@${user.username}",
                                fontSize = 12.sp,
                                color = FbTextTertiary
                            )

                            if (user.bio.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "\"${user.bio}\"",
                                    fontSize = 12.5.sp,
                                    color = FbTextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { showEditDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_edit_profile")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Edit Profil & Foto", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 2. Achievement Badges Section
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SchoolAmberGold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Lencana Prestasi",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FbTextPrimary
                            )
                        }

                        badges.chunked(2).forEach { rowBadges ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowBadges.forEach { badge ->
                                    BadgeCard(badge = badge, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 3. Teacher / Admin Quick Panel
            if (isTeacher) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = SchoolEmerald)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Panel Pengelola Guru",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF065F46)
                                )
                            }

                            TeacherActionRow(
                                icon = Icons.Default.Campaign,
                                title = "Terbitkan Pengumuman Sekolah",
                                onClick = { viewModel.setShowCreateAnnouncementSheet(true) }
                            )
                            TeacherActionRow(
                                icon = Icons.Default.MenuBook,
                                title = "Tambah Materi Belajar Baru",
                                onClick = { viewModel.setShowCreateMaterialSheet(true) }
                            )
                            TeacherActionRow(
                                icon = Icons.Default.Quiz,
                                title = "Kelola Kuis & Rekap Nilai",
                                onClick = { viewModel.setShowAdminQuizManager(true) }
                            )
                            TeacherActionRow(
                                icon = Icons.Default.AutoStories,
                                title = "Jurnal Pembinaan Siswa",
                                onClick = { viewModel.setShowAdminJournalManager(true) }
                            )
                        }
                    }
                }
            }

            // 4. App Update Check Bar
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { AppUpdateManager.checkForUpdate(context, isManual = true) }
                        .testTag("btn_check_app_update")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = SchoolPrimaryBlue)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Versi Aplikasi: v${AppUpdateManager.getCurrentVersionName(context)}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = FbTextPrimary
                            )
                            Text(
                                text = "Terhubung ke sdn4putrajawa.my.id",
                                fontSize = 11.sp,
                                color = FbTextSecondary
                            )
                        }
                        Text(
                            text = "Cek Update",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SchoolPrimaryBlue
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(
    badge: AchievementBadge,
    modifier: Modifier = Modifier
) {
    val accent = Color(badge.accentColorHex)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (badge.isUnlocked) accent.copy(alpha = 0.1f) else FbSurfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, if (badge.isUnlocked) accent.copy(alpha = 0.4f) else FbBorder)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (badge.isUnlocked) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                contentDescription = badge.title,
                tint = if (badge.isUnlocked) accent else FbTextTertiary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge.title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) FbTextPrimary else FbTextTertiary,
                textAlign = TextAlign.Center
            )
            Text(
                text = badge.description,
                fontSize = 10.5.sp,
                color = FbTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun TeacherActionRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, FbBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = SchoolPrimaryBlue, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = FbTextPrimary,
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = FbTextTertiary)
        }
    }
}
