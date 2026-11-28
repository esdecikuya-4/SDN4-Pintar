package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AnnouncementCategory
import com.example.data.model.SchoolSubject
import com.example.ui.theme.*
import com.example.ui.viewmodel.GalleryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAnnouncementSheet(
    viewModel: GalleryViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AnnouncementCategory.UMUM) }
    var targetGrade by remember { mutableStateOf("Semua Kelas") }
    var isPinned by remember { mutableStateOf(false) }

    val gradeOptions = listOf("Semua Kelas", "Kelas 1", "Kelas 2", "Kelas 3", "Kelas 4", "Kelas 5", "Kelas 6")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = FbCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = SchoolPrimaryBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Buat Pengumuman Sekolah",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FbTextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Pengumuman *") },
                placeholder = { Text("Contoh: Jadwal Penilaian Tengah Semester") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_announcement_title")
            )

            Text(
                text = "Kategori Pengumuman",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FbTextSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AnnouncementCategory.entries) { cat ->
                    val selected = selectedCategory == cat
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(cat.bgHex),
                            selectedLabelColor = Color(cat.colorHex)
                        )
                    )
                }
            }

            Text(
                text = "Sasaran Kelas",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FbTextSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(gradeOptions) { grade ->
                    FilterChip(
                        selected = targetGrade == grade,
                        onClick = { targetGrade = grade },
                        label = { Text(grade, fontSize = 12.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Isi Pengumuman *") },
                placeholder = { Text("Tuliskan informasi lengkap untuk siswa dan orang tua...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_announcement_content")
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FbSurfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, FbBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = null,
                            tint = SchoolAmberGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sematkan di Atas (Penting)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = FbTextPrimary
                        )
                    }
                    Switch(
                        checked = isPinned,
                        onCheckedChange = { isPinned = it }
                    )
                }
            }

            Button(
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        Toast.makeText(context, "Judul dan isi pengumuman wajib diisi", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    viewModel.addAnnouncement(
                        title = title,
                        content = content,
                        category = selectedCategory,
                        targetGrade = targetGrade,
                        isPinned = isPinned
                    ) {
                        Toast.makeText(context, "Pengumuman diterbitkan!", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_submit_announcement")
            ) {
                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Terbitkan Pengumuman", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateMaterialSheet(
    viewModel: GalleryViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(SchoolSubject.IPAS) }
    var gradeLevel by remember { mutableStateOf("Kelas 4") }
    var summary by remember { mutableStateOf("") }
    var contentBody by remember { mutableStateOf("") }
    var keyPoints by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("10") }

    val gradeOptions = listOf("Kelas 1", "Kelas 2", "Kelas 3", "Kelas 4", "Kelas 5", "Kelas 6")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = FbCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = SchoolEmerald
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tambah Materi Belajar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FbTextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup")
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Materi / Bab *") },
                placeholder = { Text("Contoh: Pecahan Senilai & Desimal") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_material_title")
            )

            Text(
                text = "Mata Pelajaran",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FbTextSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SchoolSubject.entries) { subj ->
                    val selected = selectedSubject == subj
                    FilterChip(
                        selected = selected,
                        onClick = { selectedSubject = subj },
                        label = { Text(subj.title, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(subj.bgHex),
                            selectedLabelColor = Color(subj.colorHex)
                        )
                    )
                }
            }

            Text(
                text = "Tingkat Kelas",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = FbTextSecondary
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(gradeOptions) { grade ->
                    FilterChip(
                        selected = gradeLevel == grade,
                        onClick = { gradeLevel = grade },
                        label = { Text(grade, fontSize = 12.sp) }
                    )
                }
            }

            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Ringkasan Singkat *") },
                placeholder = { Text("Penjelasan 1-2 kalimat tentang materi ini") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_material_summary")
            )

            OutlinedTextField(
                value = contentBody,
                onValueChange = { contentBody = it },
                label = { Text("Uraian Materi Lengkap *") },
                placeholder = { Text("Tuliskan materi pembelajaran yang mudah dipahami siswa SD...") },
                minLines = 4,
                maxLines = 8,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_material_content")
            )

            OutlinedTextField(
                value = keyPoints,
                onValueChange = { keyPoints = it },
                label = { Text("Poin Penting (pisahkan dengan ;)") },
                placeholder = { Text("Poin pertama; Poin kedua; Poin ketiga") },
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text("Link Video YouTube (Opsional)") },
                    placeholder = { Text("https://youtu.be/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(2f)
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Menit") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    if (title.isBlank() || summary.isBlank() || contentBody.isBlank()) {
                        Toast.makeText(context, "Judul, ringkasan, dan isi materi wajib diisi", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    viewModel.addLearningMaterial(
                        title = title,
                        subject = selectedSubject.title,
                        gradeLevel = gradeLevel,
                        summary = summary,
                        contentBody = contentBody,
                        keyPoints = keyPoints,
                        mediaUrl = mediaUrl,
                        estimatedMinutes = durationText.toIntOrNull() ?: 10
                    ) {
                        Toast.makeText(context, "Materi belajar berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SchoolEmerald),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("btn_submit_material")
            ) {
                Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simpan & Terbitkan Materi", fontWeight = FontWeight.Bold)
            }
        }
    }
}
