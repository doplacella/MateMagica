package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.StarGold

@Composable
fun ColoredOuterBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val gradientColors = if (isDark) {
        listOf(
            Color(0xFF1E1B4B),
            Color(0xFF15294A),
            Color(0xFF113B42)
        )
    } else {
        listOf(
            Color(0xFF5B57E8),
            Color(0xFF38BDF8),
            Color(0xFF2DD4BF)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                val bubbleAlpha = if (isDark) 0.06f else 0.14f
                drawCircle(
                    color = Color.White.copy(alpha = bubbleAlpha),
                    radius = size.minDimension * 0.28f,
                    center = Offset(size.width * 0.12f, size.height * 0.10f)
                )
                drawCircle(
                    color = StarGold.copy(alpha = if (isDark) 0.08f else 0.18f),
                    radius = size.minDimension * 0.20f,
                    center = Offset(size.width * 0.90f, size.height * 0.22f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = bubbleAlpha),
                    radius = size.minDimension * 0.34f,
                    center = Offset(size.width * 0.85f, size.height * 0.88f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = bubbleAlpha * 0.8f),
                    radius = size.minDimension * 0.16f,
                    center = Offset(size.width * 0.08f, size.height * 0.72f)
                )
            },
        content = content
    )
}

@Composable
fun WhitePageFrame(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val frameColor = if (isDark) MaterialTheme.colorScheme.background else Color.White
    val borderColor = if (isDark) {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    } else {
        Color.White
    }

    Surface(
        modifier = modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = frameColor,
        shadowElevation = if (isDark) 4.dp else 8.dp,
        border = BorderStroke(1.5.dp, borderColor),
        content = content
    )
}
