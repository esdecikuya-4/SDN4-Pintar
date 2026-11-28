package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserRole
import com.example.ui.theme.*
import com.example.ui.viewmodel.GalleryViewModel

@Composable
fun TasksAndQuizScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allQuizzes by viewModel.allQuizzes.collectAsStateWithLifecycle()
    val allSubmissions by viewModel.allSubmissions.collectAsStateWithLifecycle()

    val isTeacher = currentUser?.role == UserRole.WALI_KELAS.name
    val userSubmissions = remember(allSubmissions, currentUser, isTeacher) {
        if (isTeacher) allSubmissions
        else allSubmissions.filter { it.studentId == (currentUser?.id ?: 0L) }
    }
    val avgScore = remember(userSubmissions) {
        if (userSubmissions.isEmpty()) 0 else userSubmissions.sumOf { it.score } / userSubmissions.size
    }
    val completedCount = remember(userSubmissions, isTeacher) {
        if (isTeacher) userSubmissions.size else userSubmissions.map { it.quizId }.distinct().size
    }
    val pendingCount = remember(allQuizzes, userSubmissions, isTeacher) {
        if (isTeacher) allQuizzes.size
        else {
            val doneIds = userSubmissions.map { it.quizId }.toSet()
            allQuizzes.count { it.id !in doneIds }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FbCanvasBg)
    ) {
        // Academic Tasks & Scores Header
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Tugas & Kuis Online",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = FbTextPrimary
                        )
                        Text(
                            text = "Evaluasi Belajar & Nilai Siswa SDN 4",
                            fontSize = 11.5.sp,
                            color = FbTextSecondary
                        )
                    }

                    if (isTeacher) {
                        Button(
                            onClick = { viewModel.setShowCreateQuizSheet(true) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SchoolPrimaryBlue),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(40.dp)
                                .testTag("btn_create_quiz_header")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Buat Kuis", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Summary Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskStatPill(
                        label = "Rata Nilai",
                        value = if (avgScore > 0) "$avgScore" else "-",
                        color = SchoolAmberGold,
                        bg = Color(0xFFFEF3C7),
                        modifier = Modifier.weight(1f)
                    )
                    TaskStatPill(
                        label = if (isTeacher) "Jawaban Masuk" else "Selesai",
                        value = "$completedCount",
                        color = SchoolEmerald,
                        bg = Color(0xFFD1FAE5),
                        modifier = Modifier.weight(1f)
                    )
                    TaskStatPill(
                        label = if (isTeacher) "Total Kuis" else "Belum Selesai",
                        value = "$pendingCount",
                        color = SchoolPrimaryBlue,
                        bg = FbBlueLight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Embed interactive QuizScreen directly below
        QuizScreen(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

@Composable
private fun TaskStatPill(
    label: String,
    value: String,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = FbTextSecondary
            )
        }
    }
}
