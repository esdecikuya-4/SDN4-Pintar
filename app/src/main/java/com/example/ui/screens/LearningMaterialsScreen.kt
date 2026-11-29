package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.LearningMaterialEntity
import com.example.data.model.SchoolSubject
import com.example.data.model.UserRole
import com.example.ui.components.YouTubePlayerCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiStudioMode
import com.example.ui.viewmodel.GalleryViewModel
import com.example.util.YouTubeHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningMaterialsScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allMaterials by viewModel.allMaterials.collectAsStateWithLifecycle()

    val isTeacher = currentUser?.role == UserRole.WALI_KELAS.name

    var searchQuery by remember { mutableStateOf("") }
    var selectedGrade by remember { mutableStateOf("Semua") }
    var selectedSubject by remember { mutableStateOf("Semua") }
    var activeMaterial by remember { mutableStateOf<LearningMaterialEntity?>(null) }

    val grades = remember { listOf("Semua", "Kelas 1", "Kelas 2", "Kelas 3", "Kelas 4", "Kelas 5", "Kelas 6") }

    val filteredMaterials = remember(allMaterials, searchQuery, selectedGrade, selectedSubject) {
        allMaterials.filter { mat ->
            val matchGrade = selectedGrade == "Semua" || mat.gradeLevel.equals(selectedGrade, ignoreCase = true)
            val matchSubject = selectedSubject == "Semua" || mat.subject.equals(selectedSubject, ignoreCase = true)
            val matchSearch = searchQuery.isBlank() ||
                    mat.title.contains(searchQuery, ignoreCase = true) ||
                    mat.summary.contains(searchQuery, ignoreCase = true) ||
                    mat.subject.contains(searchQuery, ignoreCase = true)
            matchGrade && matchSubject && matchSearch
        }
    }

    val completedCount = remember(allMaterials) { allMaterials.count { it.isCompleted } }
    val progressFraction = if (allMaterials.isEmpty()) 0f else completedCount.toFloat() / allMaterials.size.toFloat()

    // Keep dialog updated if material completion status changes
    val currentOpenedMaterial = remember(activeMaterial, allMaterials) {
        activeMaterial?.let { opened -> allMaterials.find { it.id == opened.id } ?: opened }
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ruang Belajar Digital",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black,
                                color = FbTextPrimary
                            )
                            Text(
                                text = "Modul Pelajaran SDN 4 Putrajawa",
                                fontSize = 11.5.sp,
                                color = FbTextSecondary
                            )
                        }

                        if (isTeacher) {
                            Button(
                                onClick = { viewModel.setShowCreateMaterialSheet(true) },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SchoolEmerald),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("btn_add_material")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Materi", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                            }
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progres Belajar Kamu",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = FbTextPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFD1FAE5)
                            ) {
                                Text(
                                    text = "$completedCount / ${allMaterials.size} Selesai",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SchoolEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SchoolEmerald,
                            trackColor = FbSurfaceVariant
                        )
                    }
                }
            }

            // Quick AI Assistant Banner
            item {
                Card(
                    onClick = { viewModel.openAiAssistant(AiStudioMode.STUDY_ASSISTANT) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEEF2FF)),
                    border = BorderStroke(1.dp, SchoolIndigo.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_ai_assistant_materials")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SchoolIndigo,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Asisten Belajar & Lirik AI",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FbTextPrimary
                            )
                            Text(
                                text = "Tanya penjelasan materi atau buat lagu edukasi dengan Gemini 3.8 Flash",
                                fontSize = 11.5.sp,
                                color = FbTextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Buka Asisten AI",
                            tint = SchoolIndigo
                        )
                    }
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari judul materi atau pelajaran...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus Pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FbCardSurface,
                        unfocusedContainerColor = FbCardSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_search_materials")
                )
            }

            // Grade + Subject Filters
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(grades) { grade ->
                            FilterChip(
                                selected = selectedGrade == grade,
                                onClick = { selectedGrade = grade },
                                label = { Text(grade, fontSize = 12.sp) }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedSubject == "Semua",
                                onClick = { selectedSubject = "Semua" },
                                label = { Text("Semua Mapel", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SchoolPrimaryBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                        items(SchoolSubject.entries) { subj ->
                            val selected = selectedSubject == subj.title
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSubject = subj.title },
                                label = { Text(subj.title, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(subj.bgHex),
                                    selectedLabelColor = Color(subj.colorHex)
                                )
                            )
                        }
                    }
                }
            }

            // Material Cards List
            if (filteredMaterials.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                        border = BorderStroke(1.dp, FbBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = FbTextTertiary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Materi Tidak Ditemukan",
                                fontWeight = FontWeight.Bold,
                                color = FbTextPrimary
                            )
                            Text(
                                text = "Coba pilih kelas atau mata pelajaran lain.",
                                fontSize = 12.sp,
                                color = FbTextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredMaterials, key = { it.id }) { mat ->
                    MaterialLessonCard(
                        material = mat,
                        isTeacher = isTeacher,
                        onOpen = { activeMaterial = mat },
                        onToggleComplete = { viewModel.toggleMaterialCompleted(mat) },
                        onDelete = { viewModel.deleteLearningMaterial(mat.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    currentOpenedMaterial?.let { mat ->
        MaterialReaderDialog(
            material = mat,
            onDismiss = { activeMaterial = null },
            onToggleComplete = { viewModel.toggleMaterialCompleted(mat) }
        )
    }
}

@Composable
private fun MaterialLessonCard(
    material: LearningMaterialEntity,
    isTeacher: Boolean,
    onOpen: () -> Unit,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val subjectMeta = SchoolSubject.entries.find {
        it.title.equals(material.subject, ignoreCase = true)
    }
    val accentColor = subjectMeta?.let { Color(it.colorHex) } ?: SchoolPrimaryBlue
    val bgColor = subjectMeta?.let { Color(it.bgHex) } ?: FbBlueLight

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("material_card_${material.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (material.isCompleted) SchoolEmerald.copy(alpha = 0.45f) else FbBorder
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
                    Surface(shape = RoundedCornerShape(6.dp), color = bgColor) {
                        Text(
                            text = material.subject,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = FbSurfaceVariant) {
                        Text(
                            text = material.gradeLevel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FbTextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (material.isCompleted) {
                        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFD1FAE5)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Selesai",
                                    tint = SchoolEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Selesai",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SchoolEmerald
                                )
                            }
                        }
                    }
                    if (isTeacher) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Hapus Materi",
                                tint = SchoolRoseAlert,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = material.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = FbTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = material.summary,
                fontSize = 13.sp,
                color = FbTextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = FbTextTertiary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${material.estimatedMinutes} menit", fontSize = 11.5.sp, color = FbTextTertiary)
                    }
                    if (material.mediaUrl.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayCircleOutline, contentDescription = null, tint = SchoolRoseAlert, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Video", fontSize = 11.5.sp, color = SchoolRoseAlert, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                FilledTonalButton(
                    onClick = onOpen,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = if (material.isCompleted) "Baca Lagi" else "Pelajari",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MaterialReaderDialog(
    material: LearningMaterialEntity,
    onDismiss: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val ytVideoId = remember(material.mediaUrl) {
        if (material.mediaUrl.isNotBlank()) YouTubeHelper.extractVideoId(material.mediaUrl) else null
    }
    val keyPointList = remember(material.keyPoints) {
        material.keyPoints.split(";").map { it.trim() }.filter { it.isNotBlank() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = material.subject,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = SchoolPrimaryBlue
                            )
                            Text(
                                text = material.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = FbCardSurface)
                )
            },
            bottomBar = {
                Surface(
                    color = FbCardSurface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(0.5.dp, FbBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                ) {
                    Button(
                        onClick = onToggleComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (material.isCompleted) FbSurfaceVariant else SchoolEmerald,
                            contentColor = if (material.isCompleted) FbTextPrimary else Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .height(48.dp)
                            .testTag("btn_toggle_material_complete")
                    ) {
                        Icon(
                            imageVector = if (material.isCompleted) Icons.Default.CheckCircle else Icons.Default.DoneAll,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (material.isCompleted) "Sudah Selesai Dipelajari ✓" else "Tandai Sudah Selesai",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        ) { pad ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FbCanvasBg)
                    .padding(pad)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FbBlueLight,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${material.gradeLevel} • Guru: ${material.teacherName} • Estimasi ${material.estimatedMinutes} menit",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = SchoolPrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = material.summary,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = FbTextPrimary
                        )
                    }
                }

                if (ytVideoId != null) {
                    YouTubePlayerCard(
                        videoId = ytVideoId,
                        title = material.title
                    )
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Penjelasan Materi",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = material.contentBody,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = FbTextPrimary
                        )
                    }
                }

                if (keyPointList.isNotEmpty()) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFCE8)),
                        border = BorderStroke(1.dp, Color(0xFFFDE047)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = SchoolAmberGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Poin Penting untuk Diingat",
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF92400E)
                                )
                            }
                            keyPointList.forEach { point ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(SchoolAmberGold)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = point,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = FbTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
