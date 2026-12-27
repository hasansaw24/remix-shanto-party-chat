package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.SvipSpec
import com.example.data.VoxRoleTier
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated dual-layer avatar frame matching each of the 9 VoxParty role tiers,
 * plus an optional stackable molten-gold radiating SVIP halo.
 */
@Composable
fun VoxFramedAvatar(
    displayName: String,
    photoUrl: String,
    tier: VoxRoleTier,
    isSvip: Boolean = false,
    size: Dp = 68.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "vox_role_frame")
    val pulse by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val spinAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "spin",
    )

    val outerSize = size + 16.dp
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(outerSize),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val outerR = minOf(w, h) * 0.48f
            val innerR = outerR * 0.88f

            fun hexPath(radius: Float): Path = Path().apply {
                for (k in 0..5) {
                    val a = (-90.0 + k * 60.0) * PI / 180.0
                    val x = cx + (radius * cos(a)).toFloat()
                    val y = cy + (radius * sin(a)).toFloat()
                    if (k == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }

            // Stackable radiating molten-gold SVIP outer aura
            if (isSvip) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SvipSpec.MoltenGold.copy(alpha = 0.30f * pulse),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = outerR * 1.08f,
                    ),
                    radius = outerR * 1.08f,
                    center = Offset(cx, cy),
                )
                rotate(degrees = spinAngle, pivot = Offset(cx, cy)) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                SvipSpec.MoltenGold,
                                Color.Transparent,
                                SvipSpec.ImperialAmber,
                                Color.Transparent,
                                SvipSpec.MoltenGold,
                            )
                        ),
                        radius = outerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.6.dp.toPx()),
                    )
                }
            }

            val borderBrush = Brush.linearGradient(
                colors = listOf(tier.primaryColor, tier.secondaryColor, tier.primaryColor),
                start = Offset(0f, 0f),
                end = Offset(w, h),
            )

            when {
                tier.isHexFrame -> {
                    // Double-bevel hex frame (Country Manager / Admin)
                    drawPath(
                        hexPath(outerR),
                        brush = borderBrush,
                        style = Stroke(width = 2.4.dp.toPx(), join = StrokeJoin.Round),
                    )
                    drawPath(
                        hexPath(innerR),
                        color = tier.secondaryColor.copy(alpha = if (tier.isAnimatedFrame) 0.5f * pulse + 0.35f else 0.5f),
                        style = Stroke(width = 1.2.dp.toPx(), join = StrokeJoin.Round),
                    )
                    if (tier == VoxRoleTier.COUNTRY_MANAGER) {
                        // Subtle crown filigree ticks at top apex
                        val crown = Path().apply {
                            moveTo(cx - 8.dp.toPx(), cy - outerR + 1.dp.toPx())
                            lineTo(cx - 5.dp.toPx(), cy - outerR - 4.dp.toPx())
                            lineTo(cx, cy - outerR - 1.dp.toPx())
                            lineTo(cx + 5.dp.toPx(), cy - outerR - 4.dp.toPx())
                            lineTo(cx + 8.dp.toPx(), cy - outerR + 1.dp.toPx())
                        }
                        drawPath(
                            crown,
                            color = tier.primaryColor,
                            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
                tier.isCoinEdge -> {
                    // Coin-Seller notched emerald-gold coin-edge border
                    drawCircle(
                        brush = borderBrush,
                        radius = outerR - 1.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), spinAngle * 0.1f),
                        ),
                    )
                    drawCircle(
                        color = tier.primaryColor.copy(alpha = 0.55f),
                        radius = innerR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.dp.toPx()),
                    )
                }
                else -> {
                    // Animated pulse (Super Admin) or sleek metallic bevel ring
                    if (tier.isAnimatedFrame) {
                        drawCircle(
                            color = tier.primaryColor.copy(alpha = 0.24f * pulse),
                            radius = outerR + 2.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                    drawCircle(
                        brush = borderBrush,
                        radius = outerR - 1.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.4.dp.toPx()),
                    )
                    drawCircle(
                        color = VoidObsidian,
                        radius = innerR + 1.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
            }
        }

        UserAvatar(
            displayName = displayName,
            photoUrl = photoUrl,
            size = size,
            accentBrush = Brush.linearGradient(listOf(tier.primaryColor, tier.secondaryColor)),
        )
    }
}

/**
 * Pure Compose vector badge unique to each of the 9 VoxParty roles.
 */
@Composable
fun VoxRoleBadgeVector(
    tier: VoxRoleTier,
    modifier: Modifier = Modifier,
    multiplierTag: String? = null,
) {
    val shimmerAnim = rememberInfiniteTransition(label = "badge_shimmer_${tier.badgeCode}")
    val shimmer by shimmerAnim.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer",
    )
    Surface(
        color = tier.surfaceTint,
        shape = CircleShape,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    tier.primaryColor.copy(alpha = 0.45f + shimmer * 0.45f),
                    tier.secondaryColor.copy(alpha = 0.4f + (1f - shimmer) * 0.5f),
                    tier.primaryColor.copy(alpha = 0.45f + shimmer * 0.45f),
                )
            ),
        ),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            VoxRoleGlyph(tier = tier, size = 14.dp)
            Spacer(Modifier.width(5.dp))
            Text(
                text = buildString {
                    append(tier.badgeCode)
                    if (!multiplierTag.isNullOrBlank()) {
                        append(" • ")
                        append(multiplierTag)
                    }
                },
                color = tier.primaryColor,
                style = MaterialTheme.typography.labelSmall.tabular(),
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}

@Composable
private fun VoxRoleGlyph(tier: VoxRoleTier, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val primary = tier.primaryColor
        val secondary = tier.secondaryColor

        when (tier) {
            VoxRoleTier.COUNTRY_MANAGER -> {
                // Gold shield with mini flag bar
                val shield = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(w * 0.92f, h * 0.2f)
                    lineTo(w * 0.85f, h * 0.68f)
                    lineTo(cx, h)
                    lineTo(w * 0.15f, h * 0.68f)
                    lineTo(w * 0.08f, h * 0.2f)
                    close()
                }
                drawPath(shield, color = primary)
                drawCircle(color = Color(0xFF006A4E), radius = w * 0.25f, center = Offset(cx, cy * 0.92f))
                drawCircle(color = Color(0xFFF42A41), radius = w * 0.11f, center = Offset(cx, cy * 0.92f))
            }
            VoxRoleTier.ASSISTANT -> {
                // Gold-outlined diamond
                val diamond = Path().apply {
                    moveTo(cx, h * 0.06f)
                    lineTo(w * 0.94f, cy)
                    lineTo(cx, h * 0.94f)
                    lineTo(w * 0.06f, cy)
                    close()
                }
                drawPath(diamond, color = primary, style = Stroke(width = 1.6.dp.toPx()))
                drawCircle(color = secondary, radius = w * 0.15f, center = Offset(cx, cy))
            }
            VoxRoleTier.SUPER_ADMIN -> {
                // Platinum-gold chevron shield
                val shield = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(w * 0.92f, h * 0.18f)
                    lineTo(w * 0.82f, h * 0.72f)
                    lineTo(cx, h)
                    lineTo(w * 0.18f, h * 0.72f)
                    lineTo(w * 0.08f, h * 0.18f)
                    close()
                }
                drawPath(shield, color = primary.copy(alpha = 0.25f))
                drawPath(shield, color = primary, style = Stroke(width = 1.3.dp.toPx()))
                val chev = Path().apply {
                    moveTo(w * 0.28f, h * 0.56f)
                    lineTo(cx, h * 0.34f)
                    lineTo(w * 0.72f, h * 0.56f)
                }
                drawPath(chev, color = secondary, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            VoxRoleTier.ADMIN -> {
                // Silver-steel hex
                val hex = Path().apply {
                    for (k in 0..5) {
                        val a = (-90.0 + k * 60.0) * PI / 180.0
                        val x = cx + (w * 0.45f * cos(a)).toFloat()
                        val y = cy + (h * 0.45f * sin(a)).toFloat()
                        if (k == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    close()
                }
                drawPath(hex, color = primary, style = Stroke(width = 1.5.dp.toPx(), join = StrokeJoin.Round))
                drawCircle(color = secondary, radius = w * 0.16f, center = Offset(cx, cy))
            }
            VoxRoleTier.BD_LEADER -> {
                // Bronze-gold wing crest
                val wings = Path().apply {
                    moveTo(0f, h * 0.28f)
                    lineTo(cx, h * 0.46f)
                    lineTo(w, h * 0.28f)
                    lineTo(w * 0.78f, h * 0.68f)
                    lineTo(cx, h * 0.88f)
                    lineTo(w * 0.22f, h * 0.68f)
                    close()
                }
                drawPath(wings, brush = Brush.horizontalGradient(listOf(primary, secondary)))
            }
            VoxRoleTier.BD -> {
                // Minimalist matte bronze circle
                drawCircle(color = primary, radius = w * 0.42f, center = Offset(cx, cy), style = Stroke(width = 1.8.dp.toPx()))
                drawCircle(color = primary, radius = w * 0.16f, center = Offset(cx, cy))
            }
            VoxRoleTier.COIN_SELLER -> {
                // Verified emerald-gold coin
                drawCircle(color = primary, radius = w * 0.44f, center = Offset(cx, cy), style = Stroke(width = 1.6.dp.toPx()))
                drawCircle(color = secondary, radius = w * 0.24f, center = Offset(cx, cy))
            }
            VoxRoleTier.AGENCY -> {
                // Slate-teal emblem
                val badge = Path().apply {
                    moveTo(cx, h * 0.08f)
                    lineTo(w * 0.9f, h * 0.35f)
                    lineTo(w * 0.74f, h * 0.9f)
                    lineTo(w * 0.26f, h * 0.9f)
                    lineTo(w * 0.1f, h * 0.35f)
                    close()
                }
                drawPath(badge, color = primary.copy(alpha = 0.25f))
                drawPath(badge, color = primary, style = Stroke(width = 1.4.dp.toPx(), join = StrokeJoin.Round))
            }
            VoxRoleTier.HOST -> {
                // Gold mic badge
                drawCircle(color = primary, radius = w * 0.24f, center = Offset(cx, h * 0.32f))
                drawLine(color = primary, start = Offset(cx, h * 0.56f), end = Offset(cx, h * 0.88f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color = primary, start = Offset(w * 0.28f, h * 0.88f), end = Offset(w * 0.72f, h * 0.88f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

/**
 * Tier-colored ID pill (e.g., VP-CM-BD-001, VP-SA-0001, VP-CS-0001).
 */
@Composable
fun VoxRoleIdPill(
    idCode: String,
    tier: VoxRoleTier,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = tier.surfaceTint,
        shape = CircleShape,
        border = BorderStroke(1.dp, tier.primaryColor.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = idCode,
            color = tier.primaryColor,
            style = MaterialTheme.typography.labelSmall.tabular(),
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

/**
 * Animated imperial obsidian & molten-gold winged diamond crest (pure vector).
 */
@Composable
fun SvipWingedCrest(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "svip_crest")
    val glow by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "svip_glow",
    )
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val goldBrush = Brush.linearGradient(
            listOf(SvipSpec.MoltenGold, SvipSpec.ImperialAmber, SvipSpec.MoltenGold),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        )

        // Subtle radiating halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(SvipSpec.MoltenGold.copy(alpha = 0.28f * glow), Color.Transparent),
                center = Offset(cx, cy),
                radius = w * 0.52f,
            ),
            radius = w * 0.52f,
            center = Offset(cx, cy),
        )

        // Left & Right sweeping molten-gold wings
        val leftWing = Path().apply {
            moveTo(cx - w * 0.14f, cy - h * 0.04f)
            lineTo(w * 0.02f, h * 0.20f)
            lineTo(w * 0.12f, h * 0.44f)
            lineTo(w * 0.06f, h * 0.58f)
            lineTo(cx - w * 0.14f, cy + h * 0.18f)
            close()
        }
        val rightWing = Path().apply {
            moveTo(cx + w * 0.14f, cy - h * 0.04f)
            lineTo(w * 0.98f, h * 0.20f)
            lineTo(w * 0.88f, h * 0.44f)
            lineTo(w * 0.94f, h * 0.58f)
            lineTo(cx + w * 0.14f, cy + h * 0.18f)
            close()
        }
        drawPath(leftWing, brush = goldBrush)
        drawPath(rightWing, brush = goldBrush)

        // Center imperial obsidian & molten-gold faceted diamond
        val diamond = Path().apply {
            moveTo(cx, h * 0.12f)
            lineTo(cx + w * 0.22f, cy)
            lineTo(cx, h * 0.88f)
            lineTo(cx - w * 0.22f, cy)
            close()
        }
        drawPath(diamond, color = SvipSpec.ObsidianCore)
        drawPath(diamond, brush = goldBrush, style = Stroke(width = w * 0.055f, join = StrokeJoin.Round))

        // Inner radiant gem spark
        val core = Path().apply {
            moveTo(cx, h * 0.30f)
            lineTo(cx + w * 0.10f, cy)
            lineTo(cx, h * 0.70f)
            lineTo(cx - w * 0.10f, cy)
            close()
        }
        drawPath(core, color = SvipSpec.MoltenGold.copy(alpha = glow))
    }
}

@Composable
fun SvipBadgePill(modifier: Modifier = Modifier) {
    Surface(
        color = SvipSpec.ObsidianCore,
        shape = CircleShape,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(listOf(SvipSpec.MoltenGold, SvipSpec.ImperialAmber)),
        ),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            SvipWingedCrest(size = 16.dp)
            Spacer(Modifier.width(4.dp))
            Text(
                text = SvipSpec.BADGE_CODE,
                color = SvipSpec.MoltenGold,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
