package com.example.hopair.ui.theme


import android.graphics.BlurMaskFilter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ==========================================
// 1. NEON / CYBERPUNK COLOR PALETTE
// ==========================================


// --- Neon and Cyberpunk Theme Palette ---
// Background & surfaces (Deep,rich, dark tones)
val CyberBackground = Color(0xFF0A0E17) //  Ultra dark navy black
val CyberSurface = Color(0xFF131A29) //  Slightly lighter dark blue-grey surface
val CyberCard = Color(0xFF1C2538) //  Card suface background

// Vibrant Neon Accents
val NeonCyan = Color(0xFF00F5FF)
val NeonPink = Color(0xFFFF007F)
val NeonPurple = Color(0xFFBF00FF)
val NeonLime = Color(0xFF39FF14)

//Text & States
val TextPrimary = Color(0xFFF0F6FC)
val TextSecondary = Color(0xFF8B949E)
val NeonRed = Color(0xFFFF2A6D)
// ==========================================
// 2. EASY NEON GLOW TOOL (HELPER FUNCTION)
// ==========================================
fun Modifier.neonGlow(
    color: Color,
    blurRadius: Dp = 16.dp,
    borderRadius: Dp = 12.dp
): Modifier = this.drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        paint.asFrameworkPaint().apply {
            this.color = color.toArgb()
            maskFilter = BlurMaskFilter(blurRadius.toPx(), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(
            left = 0f,
            top = 0f,
            right = size.width,
            bottom = size.height,
            rx = borderRadius.toPx(),
            ry = borderRadius.toPx(),
            paint = paint
        )
    }
}
