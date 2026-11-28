package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R

/**
 * Realistic front-view photograph header background of SDN 4 Putrajawa
 * taken from the flag-ceremony courtyard showing 3 classrooms, doors, glass windows,
 * veranda support pillars, and Merah Putih flagpole.
 */
@Composable
fun DigitalSchoolHeaderBackground(
    modifier: Modifier = Modifier,
    dimOverlayAlpha: Float = 0.0f
) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.img_sdn4_school_header),
            contentDescription = "Foto Sekolah SDN 4 Putrajawa dari Halaman Upacara",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Subtle dark-navy gradient scrim so white header text stays sharp over morning daylight
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF071936).copy(alpha = 0.44f),
                            Color(0xFF0A2E5C).copy(alpha = 0.24f),
                            Color(0xFF071936).copy(alpha = 0.56f)
                        )
                    )
                )
        )

        if (dimOverlayAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF071936).copy(alpha = dimOverlayAlpha))
            )
        }
    }
}
