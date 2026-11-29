package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.ui.viewmodel.GeneratedMusicTrack
import com.example.ui.viewmodel.LyriaModelMode
import com.example.ui.viewmodel.MusicGenUiState
import com.example.ui.viewmodel.MusicGeneratorViewModel
import com.example.ui.viewmodel.MusicPlayerState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicGeneratorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    musicViewModel: MusicGeneratorViewModel = viewModel()
) {
    val context = LocalContext.current
    val selectedMode by musicViewModel.selectedMode.collectAsStateWithLifecycle()
    val uiState by musicViewModel.uiState.collectAsStateWithLifecycle()
    val savedTracks by musicViewModel.savedTracks.collectAsStateWithLifecycle()
    val playerState by musicViewModel.playerState.collectAsStateWithLifecycle()

    var titleInput by remember { mutableStateOf("") }
    var promptInput by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Pop Anak Ceria") }
    var selectedTempo by remember { mutableStateOf("Sedang (110 BPM)") }
    var instrumentalOnly by remember { mutableStateOf(false) }

    val styleOptions = remember {
        listOf(
            "Pop Anak Ceria",
            "Akustik Santai",
            "Tradisional Sunda",
            "Orkestra Mars",
            "Lo-Fi Fokus",
            "Upbeat Senam"
        )
    }
    val tempoOptions = remember {
        listOf("Lambat (80 BPM)", "Sedang (110 BPM)", "Cepat (130 BPM)")
    }

    val activeTrack = remember(playerState.activeTrackId, savedTracks, uiState) {
        savedTracks.find { it.id == playerState.activeTrackId }
            ?: (uiState as? MusicGenUiState.Success)?.track
    }

    val isGenerating = uiState is MusicGenUiState.Loading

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
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            musicViewModel.stopPlayback()
                            onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("music_studio_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = FbTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Studio Musik AI",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = FbTextPrimary
                        )
                        Text(
                            text = "SDN 4 Pintar • Musik & Lagu Edukasi",
                            fontSize = 11.5.sp,
                            color = FbTextSecondary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedMode == LyriaModelMode.PRO) Color(0xFFEDE9FE) else FbBlueLight
                    ) {
                        Text(
                            text = selectedMode.badge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selectedMode == LyriaModelMode.PRO) CatArtColor else SchoolPrimaryBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 1. Hero Studio Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 3.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF1E3A8A),
                                            SchoolPrimaryBlue,
                                            Color(0xFF6D28D9)
                                        )
                                    )
                                )
                                .padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.MusicNote,
                                            contentDescription = "Studio Musik AI",
                                            tint = Color(0xFFFDE047),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ciptakan Lagu & Musik Sekolah",
                                        color = Color.White,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Pilih klip cepat 30 detik (Lyria 3 Clip) atau lagu penuh (Lyria 3 Pro) dari deskripsi teks.",
                                        color = Color(0xFFE0F2FE),
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Model Selector (Clip vs Pro)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih Mode Generasi Musik",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LyriaModelMode.entries.forEach { mode ->
                                val isSelected = selectedMode == mode
                                val accentColor = if (mode == LyriaModelMode.PRO) CatArtColor else SchoolPrimaryBlue
                                val bgTint = if (isSelected) {
                                    if (mode == LyriaModelMode.PRO) Color(0xFFF5F3FF) else FbBlueLight
                                } else {
                                    FbCardSurface
                                }

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = !isGenerating) { musicViewModel.selectMode(mode) }
                                        .testTag(
                                            if (mode == LyriaModelMode.CLIP) "model_chip_clip" else "model_chip_pro"
                                        ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = bgTint),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) accentColor else FbBorder
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(
                                                imageVector = if (mode == LyriaModelMode.PRO) Icons.Default.Album else Icons.Default.GraphicEq,
                                                contentDescription = null,
                                                tint = if (isSelected) accentColor else FbTextSecondary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Dipilih",
                                                    tint = accentColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = mode.label,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isSelected) accentColor else FbTextPrimary
                                        )
                                        Text(
                                            text = mode.modelId,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = FbTextTertiary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = mode.description,
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = FbTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. School Prompt Presets
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ide Cepat Lagu Sekolah",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(musicViewModel.presets, key = { it.id }) { preset ->
                                AssistChip(
                                    onClick = {
                                        if (!isGenerating) {
                                            titleInput = preset.title
                                            promptInput = preset.prompt
                                            selectedStyle = preset.style
                                            selectedTempo = preset.tempoLabel
                                            instrumentalOnly = preset.instrumentalOnly
                                            musicViewModel.resetError()
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                            tint = SchoolAmberGold
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = preset.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }
                }

                // 4. Prompt & Musical Controls Card
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = FbCardSurface),
                        border = BorderStroke(1.dp, FbBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = titleInput,
                                onValueChange = { titleInput = it },
                                label = { Text("Judul Lagu (Opsional)") },
                                placeholder = { Text("Contoh: Mars Kelas 4 Ceria") },
                                singleLine = true,
                                enabled = !isGenerating,
                                leadingIcon = {
                                    Icon(Icons.Default.Title, contentDescription = null)
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("music_title_input")
                            )

                            OutlinedTextField(
                                value = promptInput,
                                onValueChange = {
                                    promptInput = it
                                    musicViewModel.resetError()
                                },
                                label = { Text("Deskripsi Musik / Tema / Lirik") },
                                placeholder = {
                                    Text("Ceritakan suasana, alat musik, atau pesan lagu yang ingin dibuat...")
                                },
                                minLines = 3,
                                maxLines = 5,
                                enabled = !isGenerating,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("music_prompt_input")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Gaya & Nuansa",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FbTextPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(styleOptions) { style ->
                                        FilterChip(
                                            selected = selectedStyle == style,
                                            onClick = { if (!isGenerating) selectedStyle = style },
                                            label = { Text(style, fontSize = 11.5.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SchoolPrimaryBlue,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Kecepatan Tempo",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = FbTextPrimary
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(tempoOptions) { tempo ->
                                        FilterChip(
                                            selected = selectedTempo == tempo,
                                            onClick = { if (!isGenerating) selectedTempo = tempo },
                                            label = { Text(tempo, fontSize = 11.5.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = SchoolEmerald,
                                                selectedLabelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(FbSurfaceVariant.copy(alpha = 0.65f))
                                    .clickable(enabled = !isGenerating) {
                                        instrumentalOnly = !instrumentalOnly
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Piano,
                                        contentDescription = null,
                                        tint = SchoolPrimaryBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Instrumental Saja (Tanpa Vokal)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = FbTextPrimary
                                        )
                                        Text(
                                            text = if (instrumentalOnly) "Musik pengiring murni tanpa nyanyian" else "Dapat menyertakan vokal & lirik otomatis",
                                            fontSize = 11.sp,
                                            color = FbTextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = instrumentalOnly,
                                    onCheckedChange = { if (!isGenerating) instrumentalOnly = it },
                                    modifier = Modifier.testTag("switch_instrumental_only")
                                )
                            }

                            Button(
                                onClick = {
                                    musicViewModel.generateMusic(
                                        titleInput = titleInput,
                                        promptInput = promptInput,
                                        styleTag = selectedStyle,
                                        tempoTag = selectedTempo,
                                        instrumentalOnly = instrumentalOnly
                                    )
                                },
                                enabled = !isGenerating,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedMode == LyriaModelMode.PRO) CatArtColor else SchoolPrimaryBlue
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("btn_generate_music")
                            ) {
                                if (isGenerating) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Sedang Membuat Musik...",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Buat Musik (${selectedMode.badge})",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Loading / Error Banner
                item {
                    AnimatedVisibility(visible = uiState is MusicGenUiState.Loading) {
                        val loadingState = uiState as? MusicGenUiState.Loading
                        if (loadingState != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = FbBlueLight),
                                border = BorderStroke(1.dp, SchoolPrimaryBlue.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = SchoolPrimaryBlue,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Meracik musik (${loadingState.modelLabel})...",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp,
                                            color = FbTextPrimary
                                        )
                                        Text(
                                            text = "Waktu berjalan: ${loadingState.elapsedSeconds} detik. Mohon tunggu hingga audio siap diputar.",
                                            fontSize = 12.sp,
                                            color = FbTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = uiState is MusicGenUiState.Error) {
                        val errState = uiState as? MusicGenUiState.Error
                        if (errState != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                                border = BorderStroke(1.dp, SchoolRoseAlert.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("music_error_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = SchoolRoseAlert
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Gagal Membuat Musik",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = SchoolRoseAlert
                                        )
                                    }
                                    Text(
                                        text = errState.message,
                                        fontSize = 12.5.sp,
                                        color = FbTextPrimary
                                    )
                                    TextButton(
                                        onClick = { musicViewModel.resetError() },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Tutup")
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. Active Audio Player
                if (activeTrack != null) {
                    item {
                        ActiveMusicPlayerCard(
                            track = activeTrack,
                            playerState = playerState,
                            onPlayPause = { musicViewModel.playTrack(activeTrack) },
                            onSeek = { musicViewModel.seekTo(it) },
                            onShare = {
                                musicViewModel.createShareIntent(activeTrack)?.let { shareIntent ->
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Bagikan Musik AI")
                                    )
                                }
                            }
                        )
                    }
                }

                // 7. Saved Tracks History
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Koleksi Musik AI (${savedTracks.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = FbTextPrimary
                        )
                    }
                }

                if (savedTracks.isEmpty()) {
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
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LibraryMusic,
                                    contentDescription = null,
                                    tint = FbTextTertiary,
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Belum Ada Karya Musik",
                                    fontWeight = FontWeight.Bold,
                                    color = FbTextPrimary
                                )
                                Text(
                                    text = "Pilih ide lagu di atas atau tulis deskripsi sendiri lalu tekan Buat Musik.",
                                    fontSize = 12.sp,
                                    color = FbTextSecondary
                                )
                            }
                        }
                    }
                } else {
                    items(savedTracks, key = { it.id }) { track ->
                        val isThisActive = playerState.activeTrackId == track.id
                        val isThisPlaying = isThisActive && playerState.isPlaying
                        SavedTrackRowCard(
                            track = track,
                            isActive = isThisActive,
                            isPlaying = isThisPlaying,
                            onPlayClick = { musicViewModel.playTrack(track) },
                            onShareClick = {
                                musicViewModel.createShareIntent(track)?.let { shareIntent ->
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Bagikan Musik AI")
                                    )
                                }
                            },
                            onDeleteClick = { musicViewModel.deleteTrack(track) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveMusicPlayerCard(
    track: GeneratedMusicTrack,
    playerState: MusicPlayerState,
    onPlayPause: () -> Unit,
    onSeek: (Int) -> Unit,
    onShare: () -> Unit
) {
    val isThisActive = playerState.activeTrackId == track.id
    val isPlaying = isThisActive && playerState.isPlaying
    val currentPos = if (isThisActive) playerState.currentPositionMs else 0
    val duration = if (isThisActive && playerState.durationMs > 0) playerState.durationMs else 1

    val infiniteTransition = rememberInfiniteTransition(label = "wavePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseVal"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("active_music_player_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = SchoolPrimaryBlue,
                    modifier = Modifier
                        .size(50.dp)
                        .clickable(onClick = onPlayPause)
                        .testTag("btn_play_pause_music")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Jeda Musik" else "Putar Musik",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = Color.White,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (track.modelId == LyriaModelMode.PRO.modelId) "Lyria 3 Pro • Full Track" else "Lyria 3 Clip • 30s",
                        color = Color(0xFF7DD3FC),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                IconButton(
                    onClick = onShare,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("btn_share_music")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Bagikan Musik",
                        tint = Color.White
                    )
                }
            }

            // Animated audio equalizer bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom
            ) {
                val baseBars = listOf(0.4f, 0.75f, 0.55f, 0.9f, 0.65f, 1.0f, 0.7f, 0.85f, 0.5f, 0.95f, 0.6f, 0.8f, 0.45f, 0.7f)
                baseBars.forEachIndexed { idx, base ->
                    val factor = if (isPlaying) {
                        if (idx % 2 == 0) pulse else (1.35f - pulse).coerceIn(0.3f, 1f)
                    } else {
                        0.28f
                    }
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .fillMaxHeight((base * factor).coerceIn(0.2f, 1f))
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isPlaying) Color(0xFF38BDF8) else Color(0xFF475569))
                    )
                }
            }

            Column {
                Slider(
                    value = currentPos.toFloat(),
                    onValueChange = { onSeek(it.toInt()) },
                    valueRange = 0f..duration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFDE047),
                        activeTrackColor = Color(0xFF38BDF8),
                        inactiveTrackColor = Color(0xFF334155)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatMs(currentPos),
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (isThisActive && playerState.durationMs > 1) formatMs(duration) else "--:--",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp
                    )
                }
            }

            if (track.lyricsOrNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Lirik / Catatan Musik AI",
                            color = Color(0xFFFDE047),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = track.lyricsOrNotes,
                            color = Color(0xFFE2E8F0),
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedTrackRowCard(
    track: GeneratedMusicTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onPlayClick: () -> Unit,
    onShareClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateLabel = remember(track.createdAt) {
        SimpleDateFormat("d MMM, HH:mm", Locale("id", "ID")).format(Date(track.createdAt))
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) FbBlueLight.copy(alpha = 0.45f) else FbCardSurface
        ),
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) SchoolPrimaryBlue else FbBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (isPlaying) SchoolEmerald else SchoolPrimaryBlue,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Jeda" else "Putar",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = FbTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (track.modelId == LyriaModelMode.PRO.modelId) "Pro Track" else "30s Clip",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (track.modelId == LyriaModelMode.PRO.modelId) CatArtColor else SchoolPrimaryBlue
                    )
                    Text(
                        text = "• $dateLabel",
                        fontSize = 11.sp,
                        color = FbTextTertiary
                    )
                }
            }

            IconButton(
                onClick = onShareClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Bagikan",
                    tint = SchoolPrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Hapus Musik",
                    tint = SchoolRoseAlert,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val mins = totalSec / 60
    val secs = totalSec % 60
    return "%02d:%02d".format(mins, secs)
}
