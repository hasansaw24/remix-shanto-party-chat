package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EntryEffectKind
import com.example.data.SvipSpec
import com.example.data.VipSpec
import com.example.data.VoxRoleTier
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SnowText
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

/** Plays a brief, gentle audio chime for SVIP arrival banners (zero extra permissions). */
fun playSubtleSvipChime() {
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 35)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 180)
        tone.release()
    }
}

/**
 * Pure vector animated entrance effect overlay enforcing VoxParty policy:
 * - COUNTRY_MANAGER: Custom animated imperial gold entrance banner
 * - ASSISTANT: Executive animated champagne-gold entrance toast
 * - SVIP: Full-screen bespoke vector arrival banner with golden particle ripple + chime
 * - VIP: Compact animated horizontal entrance ribbon with soft gold shimmer
 */
@Composable
fun VoxEntryEffectOverlay(
    kind: EntryEffectKind?,
    displayName: String,
    idCode: String,
    vipLevel: Long,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(kind) {
        if (kind != null) {
            if (kind == EntryEffectKind.SVIP) playSubtleSvipChime()
            val durationMs = if (kind == EntryEffectKind.SVIP) 4200L else 3400L
            delay(durationMs)
            onDismiss()
        }
    }

    if (kind == null) return

    when (kind) {
        EntryEffectKind.SVIP -> SvipFullScreenArrival(
            displayName = displayName,
            idCode = idCode,
            onDismiss = onDismiss,
            modifier = modifier,
        )
        EntryEffectKind.COUNTRY_MANAGER -> CountryManagerGoldBanner(
            displayName = displayName,
            idCode = idCode,
            onDismiss = onDismiss,
            modifier = modifier,
        )
        EntryEffectKind.ASSISTANT -> AssistantExecutiveToast(
            displayName = displayName,
            idCode = idCode,
            onDismiss = onDismiss,
            modifier = modifier,
        )
        EntryEffectKind.VIP -> VipEntranceRibbon(
            displayName = displayName,
            vipLevel = vipLevel,
            onDismiss = onDismiss,
            modifier = modifier,
        )
    }
}

@Composable
private fun SvipFullScreenArrival(
    displayName: String,
    idCode: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val anim = rememberInfiniteTransition(label = "svip_arrival")
    val ripple by anim.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "ripple",
    )
    val shimmer by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
        label = "shimmer",
    )

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(220)) + scaleIn(spring(), initialScale = 0.92f),
        exit = fadeOut(tween(260)),
        modifier = modifier.fillMaxSize().testTag("entry_effect_svip"),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(VoidObsidian.copy(alpha = 0.78f))
                .clickable(onClick = onDismiss),
        ) {
            // Golden particle ripple & concentric vector rings
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = size.minDimension * 0.62f

                // Expanding particle rings
                listOf(0f, 0.33f, 0.66f).forEach { offset ->
                    val phase = (ripple + offset) % 1f
                    drawCircle(
                        color = SvipSpec.MoltenGold.copy(alpha = (1f - phase) * 0.45f),
                        radius = maxR * phase,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }

                // Radiating golden particles
                val count = 16
                for (i in 0 until count) {
                    val angle = (i * (360.0 / count) + ripple * 24.0) * PI / 180.0
                    val dist = maxR * (0.28f + 0.56f * ((ripple + i * 0.11f) % 1f))
                    val px = cx + (dist * cos(angle)).toFloat()
                    val py = cy + (dist * sin(angle)).toFloat()
                    drawCircle(
                        color = if (i % 2 == 0) SvipSpec.MoltenGold.copy(alpha = 0.85f) else AmberHighlight.copy(alpha = 0.7f),
                        radius = if (i % 3 == 0) 4.dp.toPx() else 2.5.dp.toPx(),
                        center = Offset(px, py),
                    )
                }
            }

            // Center imperial obsidian & molten-gold arrival card
            Surface(
                color = SvipSpec.ObsidianCore,
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(
                    2.dp,
                    Brush.linearGradient(
                        listOf(SvipSpec.MoltenGold, SvipSpec.ImperialAmber.copy(alpha = 0.4f + shimmer * 0.6f), SvipSpec.MoltenGold)
                    ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
            ) {
                Box(modifier = Modifier.padding(22.dp)) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.TopEnd),
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = MetallicGold)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SvipWingedCrest(size = 86.dp)
                        Spacer(Modifier.height(10.dp))
                        SvipBadgePill()
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineMedium.merge(
                                TextStyle(
                                    brush = Brush.horizontalGradient(
                                        listOf(SvipSpec.MoltenGold, AmberHighlight, SvipSpec.MoltenGold)
                                    ),
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Entered the stage with SVIP Honor",
                            style = MaterialTheme.typography.bodySmall,
                            color = SnowText.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = idCode,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = SvipSpec.MoltenGold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountryManagerGoldBanner(
    displayName: String,
    idCode: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val anim = rememberInfiniteTransition(label = "cm_banner")
    val sheen by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "sheen",
    )

    AnimatedVisibility(
        visible = true,
        enter = slideInHorizontally(spring()) { -it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("entry_effect_cm"),
    ) {
        Surface(
            color = Color(0xFF141005),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(
                1.8.dp,
                Brush.linearGradient(
                    listOf(MetallicGold, AmberHighlight, Color(0xFFB3830C), MetallicGold)
                ),
            ),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss),
        ) {
            Box {
                // Animated gold diagonal sheen
                Canvas(modifier = Modifier.matchParentSize()) {
                    val x = size.width * (sheen * 1.4f - 0.2f)
                    val path = Path().apply {
                        moveTo(x, 0f)
                        lineTo(x + 36.dp.toPx(), 0f)
                        lineTo(x + 12.dp.toPx(), size.height)
                        lineTo(x - 24.dp.toPx(), size.height)
                        close()
                    }
                    drawPath(path, color = MetallicGold.copy(alpha = 0.14f))
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    VoxFramedAvatar(
                        displayName = displayName,
                        photoUrl = "",
                        tier = VoxRoleTier.COUNTRY_MANAGER,
                        size = 42.dp,
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        VoxRoleBadgeVector(tier = VoxRoleTier.COUNTRY_MANAGER)
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberHighlight,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Official Country Manager arrived • $idCode",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = SnowText.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantExecutiveToast(
    displayName: String,
    idCode: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = true,
        enter = slideInHorizontally(spring()) { it } + fadeIn(),
        exit = slideOutHorizontally { it } + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("entry_effect_assistant"),
    ) {
        Surface(
            color = Color(0xFF19150B),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.3.dp, VoxRoleTier.ASSISTANT.primaryColor.copy(alpha = 0.72f)),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                VoxRoleBadgeVector(tier = VoxRoleTier.ASSISTANT)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$displayName joined (Executive Entry)",
                        style = MaterialTheme.typography.titleSmall,
                        color = SnowText,
                    )
                    Text(
                        text = "Discreet ops check • $idCode",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = VoxRoleTier.ASSISTANT.primaryColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun VipEntranceRibbon(
    displayName: String,
    vipLevel: Long,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val anim = rememberInfiniteTransition(label = "vip_ribbon")
    val shimmer by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "ribbon_shimmer",
    )

    AnimatedVisibility(
        visible = true,
        enter = slideInHorizontally(spring()) { -it } + fadeIn(),
        exit = slideOutHorizontally { -it } + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("entry_effect_vip"),
    ) {
        Surface(
            color = VipSpec.ObsidianDeep,
            shape = CircleShape,
            border = BorderStroke(
                1.2.dp,
                Brush.horizontalGradient(
                    listOf(
                        VipSpec.ChampagneGold.copy(alpha = 0.5f),
                        VipSpec.SoftGold.copy(alpha = 0.4f + shimmer * 0.6f),
                        VipSpec.ChampagneGold.copy(alpha = 0.5f),
                    )
                ),
            ),
            modifier = Modifier.fillMaxWidth().clickable(onClick = onDismiss),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                VipBeveledShieldTag(level = vipLevel)
                Text(
                    text = "$displayName entered the room",
                    style = MaterialTheme.typography.labelLarge,
                    color = SnowText,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(NeonEmerald.copy(alpha = 0.5f + shimmer * 0.5f)),
                )
            }
        }
    }
}

/**
 * Animated brushed gold beveled shield/gem tag with VIP tier numeral (pure vector).
 */
@Composable
fun VipBeveledShieldTag(
    level: Long,
    modifier: Modifier = Modifier,
) {
    val anim = rememberInfiniteTransition(label = "vip_shield")
    val glow by anim.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
        label = "glow",
    )
    Surface(
        color = VipSpec.ObsidianDeep,
        shape = CircleShape,
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(VipSpec.ChampagneGold.copy(alpha = glow), VipSpec.SoftGold, VipSpec.ChampagneGold.copy(alpha = glow))
            ),
        ),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Canvas(modifier = Modifier.size(13.dp)) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w / 2f, 0f)
                    lineTo(w * 0.94f, h * 0.22f)
                    lineTo(w * 0.80f, h * 0.76f)
                    lineTo(w / 2f, h)
                    lineTo(w * 0.20f, h * 0.76f)
                    lineTo(w * 0.06f, h * 0.22f)
                    close()
                }
                drawPath(
                    shield,
                    brush = Brush.linearGradient(listOf(VipSpec.SoftGold, VipSpec.ChampagneGold)),
                )
                drawPath(
                    shield,
                    color = VoidObsidian.copy(alpha = 0.6f),
                    style = Stroke(width = 0.8.dp.toPx(), join = StrokeJoin.Round),
                )
                val gem = Path().apply {
                    moveTo(w / 2f, h * 0.28f)
                    lineTo(w * 0.68f, h * 0.52f)
                    lineTo(w / 2f, h * 0.76f)
                    lineTo(w * 0.32f, h * 0.52f)
                    close()
                }
                drawPath(gem, color = VoidObsidian)
            }
            Spacer(Modifier.width(4.dp))
            Text(
                text = "VIP $level",
                color = VipSpec.SoftGold,
                style = MaterialTheme.typography.labelSmall.tabular(),
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
