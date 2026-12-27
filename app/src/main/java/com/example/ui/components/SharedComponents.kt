package com.example.ui.components

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.core.LocalAppLanguage
import com.example.data.ShantoDefaults
import com.example.data.UserRole
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.StageGlowGold
import com.example.ui.theme.StageGlowMagenta
import com.example.ui.theme.StageGlowViolet
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun formatCoins(coins: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(coins)

val PartyPrimaryGradient = Brush.horizontalGradient(
    listOf(MetallicGold, AmberHighlight)
)

val GoldVipGradient = Brush.horizontalGradient(
    listOf(MetallicGold, AmberHighlight)
)

val EmeraldCyanGradient = Brush.horizontalGradient(
    listOf(NeonEmerald, ElectricCyan)
)

/**
 * Full-bleed Void Obsidian (#090A0F) backdrop featuring a subtle diamond-grid lattice
 * and delicate metallic gold / electric cyan / neon emerald ambient light pools.
 */
@Composable
fun AmbientPartyBackground(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
            .drawBehind {
                // Soft ambient radial depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StageGlowGold, Color.Transparent),
                        center = Offset(size.width * 0.50f, size.height * 0.08f),
                        radius = size.maxDimension * 0.50f,
                    ),
                    radius = size.maxDimension * 0.50f,
                    center = Offset(size.width * 0.50f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StageGlowViolet, Color.Transparent),
                        center = Offset(size.width * 0.12f, size.height * 0.34f),
                        radius = size.maxDimension * 0.42f,
                    ),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.12f, size.height * 0.34f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StageGlowMagenta, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.82f),
                        radius = size.maxDimension * 0.46f,
                    ),
                    radius = size.maxDimension * 0.46f,
                    center = Offset(size.width * 0.88f, size.height * 0.82f),
                )

                // Subtle obsidian diamond-grid pattern matching the VoxParty emblem
                val step = 68.dp.toPx()
                val goldLine = MetallicGold.copy(alpha = 0.045f)
                val cyanLine = ElectricCyan.copy(alpha = 0.032f)
                val totalSpan = size.width + size.height
                var i = -size.height
                var toggle = false
                while (i < totalSpan) {
                    drawLine(
                        color = if (toggle) goldLine else cyanLine,
                        start = Offset(i, 0f),
                        end = Offset(i + size.height, size.height),
                        strokeWidth = 1f,
                    )
                    drawLine(
                        color = if (toggle) cyanLine else goldLine,
                        start = Offset(i, size.height),
                        end = Offset(i + size.height, 0f),
                        strokeWidth = 1f,
                    )
                    i += step
                    toggle = !toggle
                }
            },
    ) {
        content()
    }
}

/**
 * Beveled hexagonal metallic gold vector emblem combining a crown, live soundwave,
 * and upward wealth arrow over Void Obsidian with a crisp Neon Emerald inner bevel.
 */
@Composable
fun VoxPartyHexEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerR = minOf(w, h) * 0.46f
        val innerR = outerR * 0.82f

        fun hexPath(radius: Float): Path = Path().apply {
            for (k in 0..5) {
                val angle = (-90.0 + k * 60.0) * PI / 180.0
                val x = cx + (radius * cos(angle)).toFloat()
                val y = cy + (radius * sin(angle)).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }

        val goldBrush = Brush.linearGradient(
            colors = listOf(AmberHighlight, MetallicGold, Color(0xFFB3830C), AmberHighlight),
            start = Offset(0f, 0f),
            end = Offset(w, h),
        )
        val emeraldGlow = Brush.linearGradient(
            colors = listOf(NeonEmerald, ElectricCyan, NeonEmerald),
            start = Offset(0f, h),
            end = Offset(w, 0f),
        )

        // Inner obsidian fill
        drawPath(hexPath(outerR), color = VoidObsidian)
        // Outer metallic gold bevel
        drawPath(hexPath(outerR), brush = goldBrush, style = Stroke(width = w * 0.065f, join = StrokeJoin.Round))
        // Inner glowing emerald/cyan rim
        drawPath(hexPath(innerR), brush = emeraldGlow, style = Stroke(width = w * 0.025f, join = StrokeJoin.Round))

        // Crown (top)
        val crown = Path().apply {
            moveTo(cx - w * 0.16f, cy - h * 0.12f)
            lineTo(cx - w * 0.18f, cy - h * 0.25f)
            lineTo(cx - w * 0.07f, cy - h * 0.18f)
            lineTo(cx, cy - h * 0.30f)
            lineTo(cx + w * 0.07f, cy - h * 0.18f)
            lineTo(cx + w * 0.18f, cy - h * 0.25f)
            lineTo(cx + w * 0.16f, cy - h * 0.12f)
            close()
        }
        drawPath(crown, brush = goldBrush)

        // Soundwave (center)
        val wave = Path().apply {
            moveTo(cx - w * 0.34f, cy + h * 0.02f)
            lineTo(cx - w * 0.22f, cy + h * 0.02f)
            lineTo(cx - w * 0.15f, cy - h * 0.10f)
            lineTo(cx - w * 0.08f, cy + h * 0.12f)
            lineTo(cx, cy - h * 0.08f)
            lineTo(cx + w * 0.08f, cy + h * 0.11f)
            lineTo(cx + w * 0.15f, cy - h * 0.10f)
            lineTo(cx + w * 0.22f, cy + h * 0.02f)
            lineTo(cx + w * 0.34f, cy + h * 0.02f)
        }
        drawPath(
            wave,
            brush = goldBrush,
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )

        // Upward wealth arrow (bottom)
        val arrowLine = Path().apply {
            moveTo(cx - w * 0.17f, cy + h * 0.26f)
            lineTo(cx - w * 0.04f, cy + h * 0.16f)
            lineTo(cx + w * 0.04f, cy + h * 0.22f)
            lineTo(cx + w * 0.17f, cy + h * 0.10f)
        }
        drawPath(
            arrowLine,
            color = NeonEmerald,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        val arrowHead = Path().apply {
            moveTo(cx + w * 0.09f, cy + h * 0.10f)
            lineTo(cx + w * 0.18f, cy + h * 0.09f)
            lineTo(cx + w * 0.16f, cy + h * 0.18f)
        }
        drawPath(
            arrowHead,
            color = NeonEmerald,
            style = Stroke(width = w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
fun LiveWaveIndicator(
    color: Color = NeonEmerald,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "live_wave")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3",
    )
    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.height(12.dp),
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((12f * fraction).dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun UserAvatar(
    displayName: String,
    photoUrl: String,
    size: Dp = 48.dp,
    accentBrush: Brush = PartyPrimaryGradient,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accentBrush),
    ) {
        val cleanUrl = photoUrl.trim()
        if (cleanUrl.startsWith("https://") && !LocalInspectionMode.current) {
            AsyncImage(
                model = cleanUrl,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Text(
                text = displayName.ifBlank { "V" }.take(1).uppercase(),
                color = VoidObsidian,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.38f).sp,
            )
        }
    }
}

@Composable
fun PartyAsyncImage(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun PrimaryGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String = "primary_button",
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = PlumContainerHigh,
        ),
        modifier = modifier
            .height(52.dp)
            .testTag(testTag),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (enabled) PartyPrimaryGradient else Brush.horizontalGradient(listOf(PlumContainerHigh, PlumContainerHigh)),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 20.dp),
        ) {
            val contentTint = if (enabled) VoidObsidian else MistText
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = contentTint, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = contentTint,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun CoinPill(coins: Long, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Surface(
        color = DeepGold.copy(alpha = 0.92f),
        shape = CircleShape,
        border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.65f)),
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
        ) {
            Icon(
                Icons.Filled.MonetizationOn,
                contentDescription = "Coins Balance",
                tint = MetallicGold,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = formatCoins(coins),
                color = AmberHighlight,
                style = MaterialTheme.typography.labelMedium.tabular(),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun VipBadge(level: Long, modifier: Modifier = Modifier) {
    VipBeveledShieldTag(level = level, modifier = modifier)
}

@Composable
fun RoleBadge(role: UserRole, modifier: Modifier = Modifier) {
    VoxRoleBadgeVector(
        tier = com.example.data.VoxRoleTier.fromUserRole(role),
        modifier = modifier,
    )
}

@Composable
fun ShantoTopHeader(
    title: String,
    coins: Long,
    onCycleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
    onCoinClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        VoxPartyHexEmblem(size = 38.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = SnowText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "VoxParty • Social Earning",
                style = MaterialTheme.typography.labelSmall,
                color = MetallicGold,
            )
        }
        CoinPill(coins = coins, onClick = onCoinClick)
        IconButton(
            onClick = onCycleLanguage,
            modifier = Modifier.testTag("language_toggle_button"),
        ) {
            Icon(
                Icons.Filled.Translate,
                contentDescription = "Language",
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
fun EmptyPartyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(ElevatedSurface)
                .border(1.5.dp, CardBorder, CircleShape),
        ) {
            Icon(icon, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(34.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = SnowText,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MistText,
            textAlign = TextAlign.Center,
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeEmbedPlayer(
    rawVideoId: String,
    modifier: Modifier = Modifier,
) {
    val safeId = remember(rawVideoId) { ShantoDefaults.extractSafeYoutubeId(rawVideoId) }
    if (safeId.isBlank()) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .clip(RoundedCornerShape(18.dp))
                .background(PlumContainerHigh),
        ) {
            Text(
                text = "Invalid YouTube ID",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        return
    }
    val embedUrl = "https://www.youtube-nocookie.com/embed/$safeId?rel=0&modestbranding=1&playsinline=1"
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.cacheMode = WebSettings.LOAD_DEFAULT
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?,
                    ): Boolean {
                        val host = request?.url?.host.orEmpty().lowercase()
                        val scheme = request?.url?.scheme.orEmpty().lowercase()
                        return !(scheme == "https" && (host == "www.youtube-nocookie.com" || host == "www.youtube.com" || host == "m.youtube.com"))
                    }
                }
                tag = safeId
                loadUrl(embedUrl)
            }
        },
        update = { webView ->
            if (webView.tag != safeId) {
                webView.tag = safeId
                webView.loadUrl(embedUrl)
            }
        },
        modifier = modifier.clip(RoundedCornerShape(18.dp)),
    )
}

@Composable
fun ReportDialog(
    targetType: String,
    targetLabel: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, details: String) -> Unit,
) {
    val lang = LocalAppLanguage.current
    var reason by remember { mutableStateOf("Harassment / Spam") }
    var details by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Report, contentDescription = null, tint = MetallicGold) },
        title = { Text("Report $targetType") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(targetLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Details (Optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(reason, details) },
                enabled = reason.trim().length >= 2,
                modifier = Modifier.testTag("submit_report_button"),
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
