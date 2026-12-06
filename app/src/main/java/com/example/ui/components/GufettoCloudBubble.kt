package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MagicCoral
import com.example.ui.theme.MagicIndigo
import com.example.ui.theme.MagicTeal
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueContainer
import com.example.ui.theme.StarGold
import com.example.ui.theme.StarGoldContainer
import com.example.ui.theme.MagicTealContainer
import com.example.ui.theme.MagicIndigoContainer
import com.example.ui.theme.MagicCoralContainer
import com.example.ui.theme.GrapePurpleContainer
import kotlin.math.max
import kotlin.math.roundToInt

enum class GufettoCloudStyle {
    SKY_MAGIC,
    TEAL_MINT,
    SUNNY_GOLD
}

@Composable
fun GufettoCloudBubble(
    title: String,
    modifier: Modifier = Modifier,
    style: GufettoCloudStyle = GufettoCloudStyle.SKY_MAGIC,
    avatarSize: Dp = 60.dp,
    showAvatar: Boolean = true,
    content: @Composable ColumnScope.(textColor: Color, titleColor: Color) -> Unit
) {
    val isDark = LocalIsDarkTheme.current

    val (gradientColors, borderColor, shadowColor, titleColor, textColor) = when (style) {
        GufettoCloudStyle.SKY_MAGIC -> if (isDark) {
            CloudPalette(
                gradient = listOf(Color(0xFF1E3A5F), Color(0xFF312E81), Color(0xFF134E4A)),
                border = Color(0xFF7DD3FC),
                shadow = Color(0xFF0B1120),
                title = Color(0xFFBAE6FD),
                text = Color(0xFFF1F5F9)
            )
        } else {
            CloudPalette(
                gradient = listOf(SkyBlueContainer, MagicIndigoContainer, MagicTealContainer),
                border = SkyBlue,
                shadow = SkyBlue.copy(alpha = 0.25f),
                title = MagicIndigo,
                text = MaterialTheme.colorScheme.onSurface
            )
        }

        GufettoCloudStyle.TEAL_MINT -> if (isDark) {
            CloudPalette(
                gradient = listOf(Color(0xFF115E59), Color(0xFF1E3A5F), Color(0xFF3B0764)),
                border = Color(0xFF5EEAD4),
                shadow = Color(0xFF0B1120),
                title = Color(0xFF99F6E4),
                text = Color(0xFFF1F5F9)
            )
        } else {
            CloudPalette(
                gradient = listOf(MagicTealContainer, SkyBlueContainer, GrapePurpleContainer),
                border = MagicTeal,
                shadow = MagicTeal.copy(alpha = 0.24f),
                title = MagicTeal,
                text = MaterialTheme.colorScheme.onSurface
            )
        }

        GufettoCloudStyle.SUNNY_GOLD -> if (isDark) {
            CloudPalette(
                gradient = listOf(Color(0xFF78350F), Color(0xFF831843), Color(0xFF312E81)),
                border = Color(0xFFFCD34D),
                shadow = Color(0xFF0B1120),
                title = Color(0xFFFDE68A),
                text = Color(0xFFF1F5F9)
            )
        } else {
            CloudPalette(
                gradient = listOf(StarGoldContainer, MagicCoralContainer, SkyBlueContainer),
                border = StarGold,
                shadow = MagicCoral.copy(alpha = 0.22f),
                title = Color(0xFFB45309),
                text = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showAvatar) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(avatarSize + 6.dp)
                        .border(2.5.dp, borderColor, CircleShape)
                        .padding(3.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_gufetto),
                        contentDescription = "Gufetto consiglia",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(avatarSize)
                            .clip(CircleShape)
                    )
                }
            }

            // Little trailing cloud puffs connecting Gufetto to the main cloud
            Column(
                modifier = Modifier
                    .width(22.dp)
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .drawWithCache {
                            val brush = Brush.linearGradient(gradientColors)
                            onDrawBehind {
                                drawCircle(
                                    color = shadowColor,
                                    radius = size.minDimension / 2f,
                                    center = center + Offset(0f, 1.5.dp.toPx())
                                )
                                drawCircle(brush = brush)
                                drawCircle(color = borderColor, style = Stroke(width = 1.8.dp.toPx()))
                            }
                        }
                )
                Box(
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .size(8.dp)
                        .drawWithCache {
                            val brush = Brush.linearGradient(gradientColors)
                            onDrawBehind {
                                drawCircle(
                                    color = shadowColor,
                                    radius = size.minDimension / 2f,
                                    center = center + Offset(0f, 1.dp.toPx())
                                )
                                drawCircle(brush = brush)
                                drawCircle(color = borderColor, style = Stroke(width = 1.5.dp.toPx()))
                            }
                        }
                )
            }
        }

        // Main fluffy scalloped colorful cloud
        Box(
            modifier = Modifier
                .weight(1f)
                .drawWithCache {
                    val puffInset = 11.dp.toPx()
                    val strokePx = 2.4.dp.toPx()
                    val shadowOffsetPx = 4.dp.toPx()
                    val coreLeft = puffInset
                    val coreTop = puffInset
                    val coreRight = (size.width - puffInset).coerceAtLeast(coreLeft + 24f)
                    val coreBottom = (size.height - puffInset - shadowOffsetPx).coerceAtLeast(coreTop + 24f)
                    val coreWidth = coreRight - coreLeft
                    val coreHeight = coreBottom - coreTop

                    val cloudPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = coreLeft,
                                top = coreTop,
                                right = coreRight,
                                bottom = coreBottom,
                                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                            )
                        )
                    }

                    val tempPath = Path()
                    fun uniteOval(cx: Float, cy: Float, rx: Float, ry: Float) {
                        tempPath.reset()
                        tempPath.addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry))
                        cloudPath.op(cloudPath, tempPath, PathOperation.Union)
                    }

                    // Top & Bottom scalloped cloud puffs
                    val horizontalPuffCount = max(4, (coreWidth / 44.dp.toPx()).roundToInt())
                    val hStep = coreWidth / horizontalPuffCount
                    for (i in 0 until horizontalPuffCount) {
                        val cx = coreLeft + hStep * (i + 0.5f)
                        val rx = hStep * 0.68f
                        val ry = puffInset * 0.92f + if (i % 2 == 0) 2.5.dp.toPx() else 0.5.dp.toPx()
                        uniteOval(cx, coreTop + puffInset * 0.12f, rx, ry)
                        uniteOval(cx, coreBottom - puffInset * 0.12f, rx, ry)
                    }

                    // Left & Right scalloped cloud puffs
                    val verticalPuffCount = max(2, (coreHeight / 38.dp.toPx()).roundToInt())
                    val vStep = coreHeight / verticalPuffCount
                    for (i in 0 until verticalPuffCount) {
                        val cy = coreTop + vStep * (i + 0.5f)
                        val rx = puffInset * 0.95f
                        val ry = vStep * 0.68f
                        uniteOval(coreLeft + puffInset * 0.1f, cy, rx, ry)
                        uniteOval(coreRight - puffInset * 0.1f, cy, rx, ry)
                    }

                    // Corner puffs for full fluffy silhouette
                    val cornerRadiusPuff = puffInset * 1.05f
                    uniteOval(coreLeft + 4.dp.toPx(), coreTop + 4.dp.toPx(), cornerRadiusPuff, cornerRadiusPuff)
                    uniteOval(coreRight - 4.dp.toPx(), coreTop + 4.dp.toPx(), cornerRadiusPuff, cornerRadiusPuff)
                    uniteOval(coreLeft + 4.dp.toPx(), coreBottom - 4.dp.toPx(), cornerRadiusPuff, cornerRadiusPuff)
                    uniteOval(coreRight - 4.dp.toPx(), coreBottom - 4.dp.toPx(), cornerRadiusPuff, cornerRadiusPuff)

                    val fillBrush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                    val highlightBrush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isDark) 0.10f else 0.42f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.55f
                    )

                    onDrawBehind {
                        // Soft 3D cloud drop shadow
                        translate(left = 0f, top = shadowOffsetPx) {
                            drawPath(path = cloudPath, color = shadowColor)
                        }
                        // Colorful gradient cloud body
                        drawPath(path = cloudPath, brush = fillBrush)
                        // Subtle top puff highlight
                        drawPath(path = cloudPath, brush = highlightBrush)
                        // Crisp colorful outline
                        drawPath(
                            path = cloudPath,
                            color = borderColor,
                            style = Stroke(width = strokePx, join = StrokeJoin.Round)
                        )
                    }
                }
                .padding(
                    start = 22.dp,
                    end = 22.dp,
                    top = 18.dp,
                    bottom = 22.dp
                )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = titleColor
                )
                Spacer(modifier = Modifier.height(1.dp))
                content(textColor, titleColor)
            }
        }
    }
}

private data class CloudPalette(
    val gradient: List<Color>,
    val border: Color,
    val shadow: Color,
    val title: Color,
    val text: Color
)
