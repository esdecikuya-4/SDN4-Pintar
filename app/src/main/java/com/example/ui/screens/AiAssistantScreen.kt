package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.ui.viewmodel.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    userDisplayName: String,
    userRoleLabel: String,
    initialMode: AiStudioMode = AiStudioMode.STUDY_ASSISTANT,
    onClose: () -> Unit,
    aiViewModel: AiAssistantViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    LaunchedEffect(initialMode) {
        aiViewModel.setActiveMode(initialMode)
    }

    val activeMode by aiViewModel.activeMode.collectAsStateWithLifecycle()
    val chatMessages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val chatState by aiViewModel.chatState.collectAsStateWithLifecycle()
    val lyricState by aiViewModel.lyricState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = FbCanvasBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                color = FbCardSurface,
                shadowElevation = 3.dp,
                border = BorderStroke(0.5.dp, FbBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_back_ai_assistant")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Kembali",
                                tint = FbTextPrimary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SchoolIndigo.copy(alpha = 0.12f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = SchoolIndigo,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Asisten Pintar AI",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = FbTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "SDN 4 Putrajawa • Gemini 3.8 Flash",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SchoolIndigo,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (activeMode == AiStudioMode.STUDY_ASSISTANT && chatMessages.isNotEmpty()) {
                            IconButton(
                                onClick = { aiViewModel.clearStudyChat() },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_reset_ai_chat")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Mulai Obrolan Baru",
                                    tint = FbTextSecondary
                                )
                            }
                        }
                    }

                    // Mode Switcher Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 10.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(FbSurfaceVariant)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AiModeTabButton(
                            selected = activeMode == AiStudioMode.STUDY_ASSISTANT,
                            icon = Icons.Default.School,
                            label = "Asisten Belajar",
                            onClick = { aiViewModel.setActiveMode(AiStudioMode.STUDY_ASSISTANT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_ai_study_assistant")
                        )
                        AiModeTabButton(
                            selected = activeMode == AiStudioMode.LYRIC_GENERATOR,
                            icon = Icons.Default.MusicNote,
                            label = "Lirik Lagu Sekolah",
                            onClick = { aiViewModel.setActiveMode(AiStudioMode.LYRIC_GENERATOR) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_ai_lyric_generator")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(FbCanvasBg)
        ) {
            when (activeMode) {
                AiStudioMode.STUDY_ASSISTANT -> {
                    StudyAssistantChatPane(
                        messages = chatMessages,
                        chatState = chatState,
                        userDisplayName = userDisplayName,
                        onSendPrompt = { prompt ->
                            aiViewModel.sendStudyMessage(
                                prompt = prompt,
                                userDisplayName = userDisplayName,
                                userRoleLabel = userRoleLabel
                            )
                        }
                    )
                }

                AiStudioMode.LYRIC_GENERATOR -> {
                    SchoolLyricGeneratorPane(
                        lyricState = lyricState,
                        onGenerate = { topic, style, grade, lang ->
                            aiViewModel.generateSchoolLyrics(topic, style, grade, lang)
                        },
                        onReset = { aiViewModel.resetLyricResult() }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiModeTabButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) FbCardSurface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) SchoolIndigo else FbTextSecondary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) FbTextPrimary else FbTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StudyAssistantChatPane(
    messages: List<AiChatBubble>,
    chatState: ChatUiState,
    userDisplayName: String,
    onSendPrompt: (String) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isBusy = chatState == ChatUiState.Loading || chatState == ChatUiState.Streaming

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, chatState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val quickPrompts = remember {
        listOf(
            "Jelaskan pecahan campuran dengan cara yang mudah untuk anak kelas 4 SD",
            "Rangkum materi proses fotosintesis tumbuhan pelajaran IPAS SD",
            "Buatkan 3 soal latihan Matematika SD beserta pembahasannya",
            "Buatkan pantun nasihat rajin membaca dan menjaga kebersihan kelas"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                        border = BorderStroke(1.dp, FbBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFEEF2FF), FbCardSurface)
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = SchoolIndigo,
                                    modifier = Modifier.size(40.dp)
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
                                Column {
                                    Text(
                                        text = "Halo, $userDisplayName!",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FbTextPrimary
                                    )
                                    Text(
                                        text = "Tanya PR, rangkuman pelajaran, atau ide soal latihan.",
                                        fontSize = 12.sp,
                                        color = FbTextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "Contoh Pertanyaan Cepat:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SchoolIndigo
                            )

                            quickPrompts.forEachIndexed { idx, sample ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = FbCardSurface,
                                    border = BorderStroke(1.dp, SchoolIndigo.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(enabled = !isBusy) { onSendPrompt(sample) }
                                        .testTag("quick_prompt_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TipsAndUpdates,
                                            contentDescription = null,
                                            tint = SchoolAmberGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = sample,
                                            fontSize = 13.sp,
                                            color = FbTextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = FbTextTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { bubble ->
                ChatBubbleItem(bubble = bubble)
            }

            if (chatState == ChatUiState.Loading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = FbCardSurface,
                            border = BorderStroke(1.dp, FbBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = SchoolIndigo
                                )
                                Text(
                                    text = "Sedang menyusun jawaban...",
                                    fontSize = 12.5.sp,
                                    color = FbTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (chatState is ChatUiState.Error) {
                item {
                    AiErrorCard(message = chatState.message)
                }
            }
        }

        // Composer Bar
        Surface(
            color = FbCardSurface,
            shadowElevation = 8.dp,
            border = BorderStroke(0.5.dp, FbBorder),
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = "Tulis pertanyaan pelajaran atau materi...",
                            fontSize = 13.5.sp
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FbCanvasBg,
                        unfocusedContainerColor = FbCanvasBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_ai_chat_prompt")
                )

                FilledIconButton(
                    onClick = {
                        val toSend = inputText
                        if (toSend.isNotBlank()) {
                            inputText = ""
                            onSendPrompt(toSend)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isBusy,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = SchoolIndigo,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_send_ai_chat")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Kirim Pertanyaan"
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(bubble: AiChatBubble) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (bubble.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (bubble.isUser) 16.dp else 4.dp,
                bottomEnd = if (bubble.isUser) 4.dp else 16.dp
            ),
            color = if (bubble.isUser) SchoolPrimaryBlue else FbCardSurface,
            border = if (bubble.isUser) null else BorderStroke(1.dp, FbBorder),
            shadowElevation = if (bubble.isUser) 1.dp else 1.5.dp,
            modifier = Modifier.widthIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (!bubble.isUser) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SchoolIndigo,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Asisten Gemini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SchoolIndigo
                            )
                        }
                        if (!bubble.isStreaming && bubble.text.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(bubble.text))
                                    copied = true
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(
                                    imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Salin Jawaban",
                                    tint = if (copied) SchoolEmerald else FbTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (copied) "Disalin" else "Salin",
                                    fontSize = 11.sp,
                                    color = if (copied) SchoolEmerald else FbTextSecondary
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = bubble.text,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = if (bubble.isUser) Color.White else FbTextPrimary
                )
            }
        }
    }
}

@Composable
private fun SchoolLyricGeneratorPane(
    lyricState: LyricUiState,
    onGenerate: (topic: String, style: String, grade: String, language: String) -> Unit,
    onReset: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var topic by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Ceria & Semangat") }
    var selectedGrade by remember { mutableStateOf("Semua Siswa SD (Kelas 1–6)") }
    var selectedLanguage by remember { mutableStateOf("Bahasa Indonesia") }
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    val presetTopics = remember {
        listOf(
            "Mars Semangat Belajar SDN 4 Putrajawa",
            "Jaga Kebersihan Kelas & Taman Sekolah",
            "Pramuka Siaga & Penggalang SDN 4",
            "Persahabatan & Anti Perundungan",
            "Cinta Alam Desa Putrajawa Selaawi"
        )
    }

    val styles = remember {
        listOf("Ceria & Semangat", "Mars Sekolah", "Akustik Santai", "Religi / Islami", "Nuansa Sunda")
    }

    val grades = remember {
        listOf("Semua Siswa SD (Kelas 1–6)", "Kelas 1–3", "Kelas 4–6")
    }

    val languages = remember {
        listOf("Bahasa Indonesia", "Bahasa Sunda", "Campuran Indonesia–Sunda")
    }

    val isGenerating = lyricState is LyricUiState.Loading || lyricState is LyricUiState.Streaming

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Studio Form Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FbCardSurface),
            border = BorderStroke(1.dp, FbBorder),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFEF3C7),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = SchoolAmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pembuat Lirik Lagu Sekolah",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                        Text(
                            text = "Cocok untuk lagu kelas, yel-yel lomba, atau upacara.",
                            fontSize = 11.5.sp,
                            color = FbTextSecondary
                        )
                    }
                }

                Text(
                    text = "Ide Tema Cepat:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextSecondary
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetTopics) { preset ->
                        FilterChip(
                            selected = topic == preset,
                            onClick = { topic = preset },
                            label = { Text(preset, fontSize = 11.5.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Tema / Pesan Lagu") },
                    placeholder = { Text("Contoh: Semangat menabung dan rajin membaca di SDN 4") },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_lyric_topic")
                )

                Text(
                    text = "Gaya & Irama Lagu:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(styles) { style ->
                        FilterChip(
                            selected = selectedStyle == style,
                            onClick = { selectedStyle = style },
                            label = { Text(style, fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SchoolIndigo,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Text(
                    text = "Target Kelas:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(grades) { grade ->
                        FilterChip(
                            selected = selectedGrade == grade,
                            onClick = { selectedGrade = grade },
                            label = { Text(grade, fontSize = 11.5.sp) }
                        )
                    }
                }

                Text(
                    text = "Bahasa Lirik:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(languages) { lang ->
                        FilterChip(
                            selected = selectedLanguage == lang,
                            onClick = { selectedLanguage = lang },
                            label = { Text(lang, fontSize = 11.5.sp) }
                        )
                    }
                }

                Button(
                    onClick = {
                        onGenerate(topic, selectedStyle, selectedGrade, selectedLanguage)
                    },
                    enabled = !isGenerating,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SchoolIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_generate_lyric")
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sedang Menulis Lirik...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buat Lirik Lagu Sekolah", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Result / Streaming / Error Area
        when (lyricState) {
            is LyricUiState.Idle -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FbBlueLight.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = SchoolPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pilih ide cepat atau tulis tema lagu sendiri, lalu tekan Buat Lirik Lagu Sekolah.",
                            fontSize = 12.5.sp,
                            color = FbTextPrimary
                        )
                    }
                }
            }

            is LyricUiState.Loading -> {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                    border = BorderStroke(1.dp, FbBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = SchoolIndigo,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Gemini 3.8 Flash sedang merangkai bait dan reff lagu...",
                            fontSize = 13.sp,
                            color = FbTextSecondary
                        )
                    }
                }
            }

            is LyricUiState.Streaming -> {
                LyricResultCard(
                    lyricText = lyricState.text,
                    isStreaming = true,
                    copied = false,
                    onCopy = {},
                    onReset = {}
                )
            }

            is LyricUiState.Success -> {
                LyricResultCard(
                    lyricText = lyricState.text,
                    isStreaming = false,
                    copied = copied,
                    onCopy = {
                        clipboard.setText(AnnotatedString(lyricState.text))
                        copied = true
                    },
                    onReset = onReset
                )
            }

            is LyricUiState.Error -> {
                AiErrorCard(message = lyricState.message)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun LyricResultCard(
    lyricText: String,
    isStreaming: Boolean,
    copied: Boolean,
    onCopy: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
        border = BorderStroke(1.dp, SchoolIndigo.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_lyric_result")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lyrics,
                        contentDescription = null,
                        tint = SchoolIndigo,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isStreaming) "Menulis Lirik..." else "Hasil Lirik Lagu",
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SchoolIndigo
                    )
                }

                if (!isStreaming) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton(
                            onClick = onCopy,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .height(36.dp)
                                .testTag("btn_copy_lyric")
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Salin Lirik",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (copied) "Disalin!" else "Salin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = onReset,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("btn_reset_lyric")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus Hasil",
                                tint = FbTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = FbBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = lyricText,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                color = FbTextPrimary
            )
        }
    }
}

@Composable
private fun AiErrorCard(message: String) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
        border = BorderStroke(1.dp, SchoolRoseAlert.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_error")
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "Error",
                tint = SchoolRoseAlert,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Permintaan AI Gagal",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SchoolRoseAlert
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    fontSize = 12.5.sp,
                    color = FbTextPrimary
                )
            }
        }
    }
}
