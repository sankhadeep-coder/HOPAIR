package com.example.hopair.ui.theme

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.hopair.ui.theme.*

@Composable
fun NeonButtonExample() {
    Button(
        onClick = { /* Action here */ },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CyberSurface
        ),
        modifier = Modifier
            // 1. Adds the blurry glowing background light
            .neonGlow(color = NeonCyan, blurRadius = 20.dp, borderRadius = 12.dp)
            // 2. Adds the sharp neon border line
            .border(width = 2.dp, color = NeonCyan, shape = RoundedCornerShape(12.dp))
            .padding(4.dp)
    ) {
        Text(text = "CYBERPUNK ACTION", color = TextPrimary)
    }
}


