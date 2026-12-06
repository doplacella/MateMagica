package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class HairStyle {
    SPIKY,
    TWIN_BUNS,
    AFRO_PUFFS,
    WAVY_SIDE,
    STRAIGHT_BOB,
    BRAIDS,
    CURLY_TOP,
    CAP_CURLS
}

data class KidAvatarSpec(
    val id: String,
    val label: String,
    val bgTop: Color,
    val bgBottom: Color,
    val skinColor: Color,
    val cheekColor: Color,
    val hairColor: Color,
    val hairStyle: HairStyle,
    val eyeColor: Color,
    val shirtColor: Color,
    val hasGlasses: Boolean = false,
    val hasFreckles: Boolean = false,
    val accessoryColor: Color? = null
)

object StudentAvatarCatalog {
    val avatars: List<KidAvatarSpec> = listOf(
        KidAvatarSpec(
            id = "avatar_leo",
            label = "Leo",
            bgTop = Color(0xFF38BDF8),
            bgBottom = Color(0xFF0284C7),
            skinColor = Color(0xFFF3C6A5),
            cheekColor = Color(0xFFF48FB1),
            hairColor = Color(0xFF4A2C1D),
            hairStyle = HairStyle.SPIKY,
            eyeColor = Color(0xFF2D1E12),
            shirtColor = Color(0xFFF59E0B)
        ),
        KidAvatarSpec(
            id = "avatar_sofia",
            label = "Sofia",
            bgTop = Color(0xFFFB7185),
            bgBottom = Color(0xFFE11D48),
            skinColor = Color(0xFFFFDFC8),
            cheekColor = Color(0xFFFF8A9B),
            hairColor = Color(0xFF7B3F1D),
            hairStyle = HairStyle.TWIN_BUNS,
            eyeColor = Color(0xFF1D4ED8),
            shirtColor = Color(0xFF6366F1),
            accessoryColor = Color(0xFFFDE047)
        ),
        KidAvatarSpec(
            id = "avatar_maya",
            label = "Maya",
            bgTop = Color(0xFFFBBF24),
            bgBottom = Color(0xFFD97706),
            skinColor = Color(0xFF8D5524),
            cheekColor = Color(0xFFE07A5F),
            hairColor = Color(0xFF1F1614),
            hairStyle = HairStyle.AFRO_PUFFS,
            eyeColor = Color(0xFF1A120B),
            shirtColor = Color(0xFF10B981),
            accessoryColor = Color(0xFFF43F5E)
        ),
        KidAvatarSpec(
            id = "avatar_luca",
            label = "Luca",
            bgTop = Color(0xFF34D399),
            bgBottom = Color(0xFF059669),
            skinColor = Color(0xFFF7D5BA),
            cheekColor = Color(0xFFF48FB1),
            hairColor = Color(0xFFEAB308),
            hairStyle = HairStyle.WAVY_SIDE,
            eyeColor = Color(0xFF0F766E),
            shirtColor = Color(0xFF4F46E5),
            hasGlasses = true
        ),
        KidAvatarSpec(
            id = "avatar_hiro",
            label = "Hiro",
            bgTop = Color(0xFF818CF8),
            bgBottom = Color(0xFF4F46E5),
            skinColor = Color(0xFFF6D5B0),
            cheekColor = Color(0xFFF4978E),
            hairColor = Color(0xFF1E293B),
            hairStyle = HairStyle.STRAIGHT_BOB,
            eyeColor = Color(0xFF0F172A),
            shirtColor = Color(0xFF14B8A6)
        ),
        KidAvatarSpec(
            id = "avatar_amara",
            label = "Amara",
            bgTop = Color(0xFFC084FC),
            bgBottom = Color(0xFF7E22CE),
            skinColor = Color(0xFF6F3E22),
            cheekColor = Color(0xFFD96B6B),
            hairColor = Color(0xFF181210),
            hairStyle = HairStyle.BRAIDS,
            eyeColor = Color(0xFF1E130C),
            shirtColor = Color(0xFFF97316),
            accessoryColor = Color(0xFF38BDF8)
        ),
        KidAvatarSpec(
            id = "avatar_chloe",
            label = "Chloe",
            bgTop = Color(0xFF2DD4BF),
            bgBottom = Color(0xFF0D9488),
            skinColor = Color(0xFFFFE5D4),
            cheekColor = Color(0xFFFF9AA2),
            hairColor = Color(0xFFEA580C),
            hairStyle = HairStyle.CURLY_TOP,
            eyeColor = Color(0xFF15803D),
            shirtColor = Color(0xFFEC4899),
            hasFreckles = true
        ),
        KidAvatarSpec(
            id = "avatar_noah",
            label = "Noah",
            bgTop = Color(0xFFFB923C),
            bgBottom = Color(0xFFEA580C),
            skinColor = Color(0xFFC68642),
            cheekColor = Color(0xFFE07A5F),
            hairColor = Color(0xFF2C1B12),
            hairStyle = HairStyle.CAP_CURLS,
            eyeColor = Color(0xFF24170E),
            shirtColor = Color(0xFF0EA5E9),
            accessoryColor = Color(0xFF4F46E5)
        )
    )

    val defaultId: String = avatars.first().id

    fun byId(avatarId: String?): KidAvatarSpec =
        avatars.firstOrNull { it.id == avatarId } ?: avatars.first()
}

@Composable
fun KidAvatarView(
    avatarId: String?,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    borderColor: Color = Color.White,
    borderWidth: Dp = 2.5.dp
) {
    val spec = StudentAvatarCatalog.byId(avatarId)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(borderWidth, borderColor, CircleShape)
            .semantics {
                contentDescription = "Avatar ${spec.label}"
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawKidAvatar(spec)
        }
    }
}

private fun DrawScope.drawKidAvatar(spec: KidAvatarSpec) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // Vibrant colorful backdrop
    drawRect(
        brush = Brush.verticalGradient(listOf(spec.bgTop, spec.bgBottom))
    )
    // Soft glossy highlight bubble at top-left
    drawCircle(
        color = Color.White.copy(alpha = 0.22f),
        radius = w * 0.34f,
        center = Offset(w * 0.28f, h * 0.22f)
    )

    // Back hair layer (behind head/ears)
    when (spec.hairStyle) {
        HairStyle.TWIN_BUNS -> {
            drawCircle(spec.hairColor, radius = w * 0.145f, center = Offset(w * 0.21f, h * 0.25f))
            drawCircle(spec.hairColor, radius = w * 0.145f, center = Offset(w * 0.79f, h * 0.25f))
            spec.accessoryColor?.let { acc ->
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.27f, h * 0.30f))
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.73f, h * 0.30f))
            }
        }
        HairStyle.AFRO_PUFFS -> {
            drawCircle(spec.hairColor, radius = w * 0.17f, center = Offset(w * 0.20f, h * 0.27f))
            drawCircle(spec.hairColor, radius = w * 0.17f, center = Offset(w * 0.80f, h * 0.27f))
            drawCircle(spec.hairColor, radius = w * 0.26f, center = Offset(cx, h * 0.34f))
            spec.accessoryColor?.let { acc ->
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.29f, h * 0.33f))
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.71f, h * 0.33f))
            }
        }
        HairStyle.STRAIGHT_BOB -> {
            drawRoundRect(
                color = spec.hairColor,
                topLeft = Offset(w * 0.22f, h * 0.22f),
                size = Size(w * 0.56f, h * 0.50f),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )
        }
        HairStyle.BRAIDS -> {
            drawCircle(spec.hairColor, radius = w * 0.27f, center = Offset(cx, h * 0.38f))
            drawRoundRect(
                color = spec.hairColor,
                topLeft = Offset(w * 0.19f, h * 0.44f),
                size = Size(w * 0.13f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
            )
            drawRoundRect(
                color = spec.hairColor,
                topLeft = Offset(w * 0.68f, h * 0.44f),
                size = Size(w * 0.13f, h * 0.36f),
                cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
            )
            spec.accessoryColor?.let { acc ->
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.255f, h * 0.76f))
                drawCircle(acc, radius = w * 0.045f, center = Offset(w * 0.745f, h * 0.76f))
            }
        }
        HairStyle.CURLY_TOP -> {
            val curls = listOf(
                Offset(w * 0.23f, h * 0.34f),
                Offset(w * 0.77f, h * 0.34f),
                Offset(w * 0.25f, h * 0.49f),
                Offset(w * 0.75f, h * 0.49f)
            )
            curls.forEach { pos ->
                drawCircle(spec.hairColor, radius = w * 0.13f, center = pos)
            }
        }
        else -> Unit
    }

    // Shoulders / colorful shirt at the bottom
    drawOval(
        color = spec.shirtColor,
        topLeft = Offset(w * 0.16f, h * 0.72f),
        size = Size(w * 0.68f, h * 0.42f)
    )
    // Neck
    drawRoundRect(
        color = spec.skinColor,
        topLeft = Offset(cx - w * 0.085f, h * 0.64f),
        size = Size(w * 0.17f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )

    // Ears
    drawCircle(spec.skinColor, radius = w * 0.075f, center = Offset(w * 0.24f, h * 0.51f))
    drawCircle(spec.skinColor, radius = w * 0.075f, center = Offset(w * 0.76f, h * 0.51f))

    // Head (soft rounded oval)
    drawOval(
        color = spec.skinColor,
        topLeft = Offset(w * 0.25f, h * 0.25f),
        size = Size(w * 0.50f, h * 0.47f)
    )

    // Rosy cheeks
    drawOval(
        color = spec.cheekColor.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.30f, h * 0.53f),
        size = Size(w * 0.11f, h * 0.065f)
    )
    drawOval(
        color = spec.cheekColor.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.59f, h * 0.53f),
        size = Size(w * 0.11f, h * 0.065f)
    )

    // Optional freckles
    if (spec.hasFreckles) {
        val freckleColor = Color(0xFFB45309).copy(alpha = 0.55f)
        listOf(
            Offset(w * 0.33f, h * 0.54f),
            Offset(w * 0.37f, h * 0.555f),
            Offset(w * 0.63f, h * 0.555f),
            Offset(w * 0.67f, h * 0.54f)
        ).forEach { pos ->
            drawCircle(freckleColor, radius = w * 0.014f, center = pos)
        }
    }

    // Eyes with cheerful white catchlight
    val leftEye = Offset(w * 0.405f, h * 0.485f)
    val rightEye = Offset(w * 0.595f, h * 0.485f)
    val eyeRadius = w * 0.044f
    drawCircle(spec.eyeColor, radius = eyeRadius, center = leftEye)
    drawCircle(spec.eyeColor, radius = eyeRadius, center = rightEye)
    drawCircle(Color.White, radius = eyeRadius * 0.38f, center = leftEye + Offset(-eyeRadius * 0.28f, -eyeRadius * 0.28f))
    drawCircle(Color.White, radius = eyeRadius * 0.38f, center = rightEye + Offset(-eyeRadius * 0.28f, -eyeRadius * 0.28f))

    // Cute eyebrows
    drawLine(
        color = spec.hairColor,
        start = Offset(w * 0.355f, h * 0.415f),
        end = Offset(w * 0.445f, h * 0.405f),
        strokeWidth = w * 0.025f,
        cap = StrokeCap.Round
    )
    drawLine(
        color = spec.hairColor,
        start = Offset(w * 0.555f, h * 0.405f),
        end = Offset(w * 0.645f, h * 0.415f),
        strokeWidth = w * 0.025f,
        cap = StrokeCap.Round
    )

    // Optional stylized round glasses
    if (spec.hasGlasses) {
        val glassStroke = Stroke(width = w * 0.028f)
        val frameColor = Color(0xFF1E293B)
        drawCircle(color = frameColor, radius = w * 0.088f, center = leftEye, style = glassStroke)
        drawCircle(color = frameColor, radius = w * 0.088f, center = rightEye, style = glassStroke)
        drawLine(
            color = frameColor,
            start = Offset(leftEye.x + w * 0.088f, leftEye.y),
            end = Offset(rightEye.x - w * 0.088f, rightEye.y),
            strokeWidth = w * 0.026f
        )
    }

    // Happy smile
    val smilePath = Path().apply {
        moveTo(w * 0.42f, h * 0.585f)
        quadraticTo(cx, h * 0.665f, w * 0.58f, h * 0.585f)
    }
    drawPath(
        path = smilePath,
        color = Color(0xFF7C2D12),
        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
    )

    // Front hair layer
    when (spec.hairStyle) {
        HairStyle.SPIKY -> {
            val hairPath = Path().apply {
                moveTo(w * 0.24f, h * 0.38f)
                lineTo(w * 0.22f, h * 0.23f)
                lineTo(w * 0.35f, h * 0.27f)
                lineTo(w * 0.44f, h * 0.16f)
                lineTo(w * 0.53f, h * 0.26f)
                lineTo(w * 0.65f, h * 0.17f)
                lineTo(w * 0.72f, h * 0.27f)
                lineTo(w * 0.78f, h * 0.24f)
                lineTo(w * 0.75f, h * 0.38f)
                quadraticTo(cx, h * 0.30f, w * 0.24f, h * 0.38f)
                close()
            }
            drawPath(hairPath, spec.hairColor)
        }
        HairStyle.TWIN_BUNS -> {
            val bangs = Path().apply {
                moveTo(w * 0.24f, h * 0.39f)
                quadraticTo(w * 0.28f, h * 0.20f, cx, h * 0.22f)
                quadraticTo(w * 0.72f, h * 0.20f, w * 0.76f, h * 0.39f)
                quadraticTo(w * 0.60f, h * 0.31f, cx, h * 0.36f)
                quadraticTo(w * 0.40f, h * 0.31f, w * 0.24f, h * 0.39f)
                close()
            }
            drawPath(bangs, spec.hairColor)
        }
        HairStyle.AFRO_PUFFS -> {
            val frontHair = Path().apply {
                moveTo(w * 0.25f, h * 0.38f)
                quadraticTo(cx, h * 0.22f, w * 0.75f, h * 0.38f)
                quadraticTo(cx, h * 0.32f, w * 0.25f, h * 0.38f)
                close()
            }
            drawPath(frontHair, spec.hairColor)
        }
        HairStyle.WAVY_SIDE -> {
            drawOval(
                color = spec.hairColor,
                topLeft = Offset(w * 0.23f, h * 0.19f),
                size = Size(w * 0.54f, h * 0.20f)
            )
            drawOval(
                color = spec.hairColor,
                topLeft = Offset(w * 0.22f, h * 0.24f),
                size = Size(w * 0.24f, h * 0.16f)
            )
        }
        HairStyle.STRAIGHT_BOB -> {
            val bangs = Path().apply {
                moveTo(w * 0.24f, h * 0.39f)
                quadraticTo(cx, h * 0.18f, w * 0.76f, h * 0.39f)
                lineTo(w * 0.68f, h * 0.36f)
                lineTo(w * 0.32f, h * 0.36f)
                close()
            }
            drawPath(bangs, spec.hairColor)
        }
        HairStyle.BRAIDS -> {
            val top = Path().apply {
                moveTo(w * 0.24f, h * 0.39f)
                quadraticTo(cx, h * 0.19f, w * 0.76f, h * 0.39f)
                quadraticTo(w * 0.58f, h * 0.32f, cx, h * 0.36f)
                quadraticTo(w * 0.42f, h * 0.32f, w * 0.24f, h * 0.39f)
                close()
            }
            drawPath(top, spec.hairColor)
        }
        HairStyle.CURLY_TOP -> {
            val topCurls = listOf(
                Offset(w * 0.30f, h * 0.27f),
                Offset(w * 0.43f, h * 0.22f),
                Offset(w * 0.57f, h * 0.22f),
                Offset(w * 0.70f, h * 0.27f)
            )
            topCurls.forEach { pos ->
                drawCircle(spec.hairColor, radius = w * 0.115f, center = pos)
            }
        }
        HairStyle.CAP_CURLS -> {
            // Curly bangs peeking under cap
            drawCircle(spec.hairColor, radius = w * 0.085f, center = Offset(w * 0.30f, h * 0.34f))
            drawCircle(spec.hairColor, radius = w * 0.085f, center = Offset(w * 0.70f, h * 0.34f))
            val capColor = spec.accessoryColor ?: Color(0xFF4F46E5)
            // Cap dome
            drawArc(
                color = capColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.22f, h * 0.13f),
                size = Size(w * 0.56f, h * 0.36f)
            )
            // Cap visor
            drawRoundRect(
                color = capColor.copy(alpha = 0.85f),
                topLeft = Offset(w * 0.26f, h * 0.29f),
                size = Size(w * 0.56f, h * 0.075f),
                cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
            )
        }
    }
}

@Composable
fun AvatarPickerGrid(
    selectedAvatarId: String,
    onSelectAvatar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = StudentAvatarCatalog.avatars.chunked(4)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowAvatars ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowAvatars.forEach { avatar ->
                    val isSelected = avatar.id == selectedAvatarId
                    val ringColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        label = "avatar_ring"
                    )
                    val bgHighlight by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            Color.Transparent
                        },
                        label = "avatar_bg"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(bgHighlight)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) ringColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                                shape = MaterialTheme.shapes.medium
                            )
                            .clickable(role = Role.RadioButton) { onSelectAvatar(avatar.id) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("avatar_option_${avatar.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            KidAvatarView(
                                avatarId = avatar.id,
                                size = 50.dp,
                                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                                borderWidth = if (isSelected) 3.dp else 2.dp
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .border(1.5.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selezionato",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = avatar.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
