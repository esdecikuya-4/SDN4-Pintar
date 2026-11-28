package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.DailyHabitEntity
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.GalleryViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AttendanceAndBookScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0 = Kehadiran Kelas, 1 = Buku Penghubung

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FbCanvasBg)
    ) {
        // Top Header + Segmented Toggle
        Surface(
            color = PolishHeaderSurface,
            shadowElevation = 2.dp,
            border = BorderStroke(0.5.dp, FbBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Absensi & Buku Penghubung",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = FbTextPrimary
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FbSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SubTabButton(
                            title = "Kehadiran Kelas",
                            selected = selectedSubTab == 0,
                            onClick = { selectedSubTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_attendance")
                        )
                        SubTabButton(
                            title = "Buku Penghubung",
                            selected = selectedSubTab == 1,
                            onClick = { selectedSubTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("subtab_liaison_book")
                        )
                    }
                }
            }
        }

        if (selectedSubTab == 0) {
            AttendanceScreen(
                viewModel = viewModel,
                showHeader = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        } else {
            LiaisonBookAndHabitsContent(
                viewModel = viewModel,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

@Composable
private fun SubTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) FbCardSurface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SchoolPrimaryBlue else FbTextSecondary
            )
        }
    }
}

@Composable
private fun LiaisonBookAndHabitsContent(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allHabits by viewModel.allHabits.collectAsStateWithLifecycle()
    val allJournals by viewModel.allJournals.collectAsStateWithLifecycle()

    val isTeacher = currentUser?.role == UserRole.WALI_KELAS.name
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val todayDisplay = remember { SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date()) }

    val existingTodayHabit = remember(allHabits, currentUser, todayDate) {
        allHabits.find { it.studentId == (currentUser?.id ?: 0L) && it.date == todayDate }
    }

    var readBook15Min by remember(existingTodayHabit) { mutableStateOf(existingTodayHabit?.readBook15Min ?: false) }
    var prayersOrWorship by remember(existingTodayHabit) { mutableStateOf(existingTodayHabit?.prayersOrWorship ?: false) }
    var homeworkDone by remember(existingTodayHabit) { mutableStateOf(existingTodayHabit?.homeworkDone ?: false) }
    var helpedParents by remember(existingTodayHabit) { mutableStateOf(existingTodayHabit?.helpedParents ?: false) }
    var noteText by remember(existingTodayHabit) { mutableStateOf(existingTodayHabit?.parentOrTeacherNote ?: "") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FbCanvasBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Daily Good-Habit Checklist Card
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                border = BorderStroke(1.dp, FbBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Pembiasaan Baik Harian",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FbTextPrimary
                            )
                            Text(
                                text = todayDisplay,
                                fontSize = 11.5.sp,
                                color = SchoolPrimaryBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(shape = CircleShape, color = Color(0xFFD1FAE5), modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = SchoolEmerald)
                            }
                        }
                    }

                    HabitCheckboxRow(
                        label = "Membaca Buku 15 Menit",
                        checked = readBook15Min,
                        onCheckedChange = { readBook15Min = it },
                        testTag = "chk_habit_read"
                    )
                    HabitCheckboxRow(
                        label = "Sholat / Beribadah Tepat Waktu",
                        checked = prayersOrWorship,
                        onCheckedChange = { prayersOrWorship = it },
                        testTag = "chk_habit_worship"
                    )
                    HabitCheckboxRow(
                        label = "Mengerjakan PR & Tugas Sekolah",
                        checked = homeworkDone,
                        onCheckedChange = { homeworkDone = it },
                        testTag = "chk_habit_homework"
                    )
                    HabitCheckboxRow(
                        label = "Membantu Orang Tua di Rumah",
                        checked = helpedParents,
                        onCheckedChange = { helpedParents = it },
                        testTag = "chk_habit_parents"
                    )

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Catatan Orang Tua / Guru") },
                        placeholder = { Text("Tulis pesan singkat atau perkembangan belajar di rumah...") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_habit_note")
                    )

                    Button(
                        onClick = {
                            viewModel.saveDailyHabit(
                                date = todayDate,
                                readBook15Min = readBook15Min,
                                prayersOrWorship = prayersOrWorship,
                                homeworkDone = homeworkDone,
                                helpedParents = helpedParents,
                                note = noteText
                            ) {
                                Toast.makeText(context, "Buku Penghubung berhasil disimpan!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SchoolEmerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("btn_save_habit")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Simpan Buku Penghubung", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Teacher Journal / Liaison Notes Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Catatan Guru & Prestasi (${allJournals.size})",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FbTextPrimary
                )
                if (isTeacher) {
                    FilledTonalButton(
                        onClick = { viewModel.setShowCreateJournalSheet(true) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.PostAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah Catatan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        items(allJournals, key = { it.id }) { entry ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                border = BorderStroke(1.dp, FbBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.studentName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = SchoolPrimaryBlue
                        )
                        Text(
                            text = entry.date,
                            fontSize = 11.sp,
                            color = FbTextTertiary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = entry.title,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FbTextPrimary
                    )
                    Text(
                        text = entry.description,
                        fontSize = 12.5.sp,
                        color = FbTextSecondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (entry.followUpAction.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Arahan Guru: ${entry.followUpAction}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SchoolAmberGold
                        )
                    }
                }
            }
        }

        // 3. Recent Daily Habits Log
        if (allHabits.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Riwayat Pembiasaan Terbaru (${allHabits.size})",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = FbTextPrimary
                )
            }

            items(allHabits.take(10), key = { "${it.id}_${it.date}_${it.studentId}" }) { habit ->
                HabitHistoryCard(habit = habit)
            }
        }
    }
}

@Composable
private fun HabitCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (checked) Color(0xFFECFDF5) else FbSurfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (checked) SchoolEmerald.copy(alpha = 0.4f) else FbBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = SchoolEmerald)
            )
            Text(
                text = label,
                fontSize = 13.5.sp,
                fontWeight = if (checked) FontWeight.Bold else FontWeight.Medium,
                color = FbTextPrimary
            )
        }
    }
}

@Composable
private fun HabitHistoryCard(habit: DailyHabitEntity) {
    val completedCount = listOf(
        habit.readBook15Min,
        habit.prayersOrWorship,
        habit.homeworkDone,
        habit.helpedParents
    ).count { it }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
        border = BorderStroke(1.dp, FbBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${habit.studentName} (${habit.gradeLevel})",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextPrimary
                )
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFD1FAE5)) {
                    Text(
                        text = "$completedCount/4 Baik",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SchoolEmerald,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "Tanggal: ${habit.date}",
                fontSize = 11.sp,
                color = FbTextTertiary
            )
            if (habit.parentOrTeacherNote.isNotBlank()) {
                Text(
                    text = "\"${habit.parentOrTeacherNote}\"",
                    fontSize = 12.sp,
                    color = FbTextSecondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
