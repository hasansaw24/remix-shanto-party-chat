package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileGender
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderBright
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CosmicSeasonalBanner(
    themeIndex: Int,
    modifier: Modifier = Modifier,
) {
    val palette = when (themeIndex % 3) {
        1 -> Triple(Color(0xFF0B1E28), ElectricCyan, NeonEmerald)
        2 -> Triple(Color(0xFF1A1230), RoyalViolet, MetallicGold)
        else -> Triple(Color(0xFF1B160B), MetallicGold, ElectricCyan)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(palette.first, VoidObsidian.copy(alpha = 0.96f))
                )
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft radial celestial nebula glows
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.second.copy(alpha = 0.24f), Color.Transparent),
                    center = Offset(w * 0.78f, h * 0.24f),
                    radius = w * 0.45f,
                ),
                center = Offset(w * 0.78f, h * 0.24f),
                radius = w * 0.45f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.third.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * 0.18f, h * 0.18f),
                    radius = w * 0.36f,
                ),
                center = Offset(w * 0.18f, h * 0.18f),
                radius = w * 0.36f,
            )

            // Orbital constellation arcs
            val arc1 = Path().apply {
                moveTo(-w * 0.08f, h * 0.62f)
                quadraticTo(w * 0.46f, h * 0.02f, w * 1.08f, h * 0.44f)
            }
            drawPath(
                path = arc1,
                color = palette.second.copy(alpha = 0.22f),
                style = Stroke(width = 1.6f, cap = StrokeCap.Round),
            )
            val arc2 = Path().apply {
                moveTo(-w * 0.05f, h * 0.42f)
                quadraticTo(w * 0.56f, h * 0.85f, w * 1.06f, h * 0.18f)
            }
            drawPath(
                path = arc2,
                color = palette.third.copy(alpha = 0.18f),
                style = Stroke(width = 1.2f, cap = StrokeCap.Round),
            )

            // Subtle faceted geometric stars
            val stars = listOf(
                Triple(0.12f, 0.22f, 2.2f),
                Triple(0.27f, 0.42f, 1.5f),
                Triple(0.41f, 0.16f, 2.6f),
                Triple(0.58f, 0.31f, 1.8f),
                Triple(0.71f, 0.12f, 2.2f),
                Triple(0.84f, 0.36f, 2.8f),
                Triple(0.91f, 0.20f, 1.6f),
                Triple(0.19f, 0.60f, 1.4f),
                Triple(0.66f, 0.54f, 1.5f),
            )
            stars.forEachIndexed { idx, (fx, fy, r) ->
                val cx = w * fx
                val cy = h * fy
                val color = if (idx % 2 == 0) palette.second else SnowText
                drawCircle(color = color.copy(alpha = 0.55f), radius = r, center = Offset(cx, cy))
                if (r >= 2.2f) {
                    drawLine(
                        color = color.copy(alpha = 0.35f),
                        start = Offset(cx - r * 3f, cy),
                        end = Offset(cx + r * 3f, cy),
                        strokeWidth = 1f,
                    )
                    drawLine(
                        color = color.copy(alpha = 0.35f),
                        start = Offset(cx, cy - r * 3f),
                        end = Offset(cx, cy + r * 3f),
                        strokeWidth = 1f,
                    )
                }
            }
        }
    }
}

@Composable
fun MetallicCubeLevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceHigh.copy(alpha = 0.92f),
        shape = CircleShape,
        border = BorderStroke(1.dp, CardBorderBright),
        modifier = modifier.height(34.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, end = 12.dp),
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.44f

                val topFace = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.88f, cy - r * 0.42f)
                    lineTo(cx, cy + r * 0.14f)
                    lineTo(cx - r * 0.88f, cy - r * 0.42f)
                    close()
                }
                val leftFace = Path().apply {
                    moveTo(cx - r * 0.88f, cy - r * 0.42f)
                    lineTo(cx, cy + r * 0.14f)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.88f, cy + r * 0.46f)
                    close()
                }
                val rightFace = Path().apply {
                    moveTo(cx + r * 0.88f, cy - r * 0.42f)
                    lineTo(cx, cy + r * 0.14f)
                    lineTo(cx, cy + r)
                    lineTo(cx + r * 0.88f, cy + r * 0.46f)
                    close()
                }

                drawPath(
                    topFace,
                    Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))),
                )
                drawPath(
                    leftFace,
                    Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFF334155))),
                )
                drawPath(
                    rightFace,
                    Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))),
                )
                drawPath(topFace, SnowText.copy(alpha = 0.6f), style = Stroke(width = 0.8f))
                drawPath(leftFace, Color(0xFFCBD5E1).copy(alpha = 0.35f), style = Stroke(width = 0.7f))
                drawPath(rightFace, Color(0xFFCBD5E1).copy(alpha = 0.35f), style = Stroke(width = 0.7f))
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Lv.$level",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = SnowText,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun CircularEmblemLevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceHigh.copy(alpha = 0.92f),
        shape = CircleShape,
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.48f)),
        modifier = modifier.height(34.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 6.dp, end = 12.dp),
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.44f
                val innerR = size.minDimension * 0.28f

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmberHighlight, MetallicGold, Color(0xFF7C5A14)),
                        center = Offset(cx - 2f, cy - 2f),
                        radius = outerR * 1.4f,
                    ),
                    radius = outerR,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = VoidObsidian,
                    radius = innerR,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = NeonEmerald,
                    radius = innerR * 0.55f,
                    center = Offset(cx, cy),
                )
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * PI / 180.0
                    val sx = cx + (outerR * 0.76f) * cos(angle).toFloat()
                    val sy = cy + (outerR * 0.76f) * sin(angle).toFloat()
                    drawCircle(color = VoidObsidian.copy(alpha = 0.75f), radius = 1.2f, center = Offset(sx, sy))
                }
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "Lv.$level",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = MetallicGold,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun GenderRegionBadge(
    gender: ProfileGender,
    regionCode: String,
    modifier: Modifier = Modifier,
) {
    val genderAccent = when (gender) {
        ProfileGender.FEMALE -> Color(0xFFF472B6)
        ProfileGender.MALE -> ElectricCyan
        ProfileGender.NON_BINARY -> MetallicGold
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Surface(
            color = genderAccent.copy(alpha = 0.16f),
            shape = CircleShape,
            border = BorderStroke(1.dp, genderAccent.copy(alpha = 0.5f)),
        ) {
            Text(
                text = gender.symbol,
                color = genderAccent,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
        Surface(
            color = SurfaceHigh,
            shape = CircleShape,
            border = BorderStroke(1.dp, CardBorderBright),
        ) {
            Text(
                text = regionCode.uppercase().take(2).ifBlank { "FR" },
                color = SnowText,
                style = MaterialTheme.typography.labelSmall.tabular(),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
fun CurvedSegmentedShowcaseBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, CardBorderBright),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            listOf("Wall of Fame" to "showcase_tab_wall", "Album" to "showcase_tab_album").forEachIndexed { idx, (label, tag) ->
                val active = selectedTab == idx
                val bg by animateColorAsState(
                    if (active) MetallicGold else Color.Transparent,
                    label = "seg_bg_$idx",
                )
                val fg by animateColorAsState(
                    if (active) VoidObsidian else MistText,
                    label = "seg_fg_$idx",
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg)
                        .clickable(role = Role.Tab) { onSelectTab(idx) }
                        .testTag(tag),
                ) {
                    Text(
                        text = label,
                        color = fg,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
fun VoxVipPromoBanner(
    vipLevel: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, MetallicGold.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("vip_promo_banner"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2B1F06), Color(0xFF1A1610), Color(0xFF121C22))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(AmberHighlight, MetallicGold))
                    ),
            ) {
                Icon(
                    imageVector = Icons.Filled.Diamond,
                    contentDescription = null,
                    tint = VoidObsidian,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VoxParty VIP Membership",
                    color = AmberHighlight,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Active Lv.$vipLevel • Exclusive frames, shields & multipliers",
                    color = MistText,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Surface(
                color = MetallicGold,
                shape = CircleShape,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "Explore",
                        color = VoidObsidian,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = VoidObsidian,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun AnchorPolicyFloatingBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ElevatedSurface.copy(alpha = 0.96f),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 10.dp,
        border = BorderStroke(1.2.dp, MetallicGold.copy(alpha = 0.72f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("anchor_policy_floating_badge"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(NeonEmerald.copy(alpha = 0.18f)),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = NeonEmerald,
                    modifier = Modifier.size(14.dp),
                )
            }
            Spacer(Modifier.width(7.dp))
            Text(
                text = "Anchor Policy",
                color = AmberHighlight,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun CustomStyledSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val trackColor by animateColorAsState(
        if (checked) MetallicGold else SurfaceHigh,
        label = "sw_track",
    )
    val borderColor by animateColorAsState(
        if (checked) AmberHighlight else CardBorderBright,
        label = "sw_border",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 3.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sw_thumb",
    )
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 50.dp, height = 48.dp)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(28.dp)
                .clip(CircleShape)
                .background(trackColor)
                .border(1.dp, borderColor, CircleShape),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (checked) VoidObsidian else SnowText),
            )
        }
    }
}

@Composable
fun BespokeSettingIcon(
    icon: ImageVector,
    accent: Color,
    size: Dp = 40.dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.24f), accent.copy(alpha = 0.08f))
                )
            )
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(13.dp)),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}
