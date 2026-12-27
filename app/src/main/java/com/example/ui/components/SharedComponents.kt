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
import com.example.core.AppLanguage
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.ShantoDefaults
import com.example.data.UserRole
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.StageGlowMagenta
import com.example.ui.theme.StageGlowViolet
import com.example.ui.theme.WarmAmber
import java.text.NumberFormat
import java.util.Locale

fun formatCoins(coins: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(coins)

val PartyPrimaryGradient = Brush.horizontalGradient(
    listOf(ElectricMagenta, RoyalViolet)
)

val GoldVipGradient = Brush.horizontalGradient(
    listOf(ChampagneGold, WarmAmber)
)

/**
 * Full-bleed midnight party stage backdrop with subtle radial neon glows
 * so cards and typography sit on a rich, cohesive atmospheric canvas.
 */
@Composable
fun AmbientPartyBackground(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StageGlowViolet, Color.Transparent),
                        center = Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.maxDimension * 0.48f,
                    ),
                    radius = size.maxDimension * 0.48f,
                    center = Offset(size.width * 0.15f, size.height * 0.08f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(StageGlowMagenta, Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.24f),
                        radius = size.maxDimension * 0.42f,
                    ),
                    radius = size.maxDimension * 0.42f,
                    center = Offset(size.width * 0.92f, size.height * 0.24f),
                )
            },
    ) {
        content()
    }
}

@Composable
fun LiveWaveIndicator(
    color: Color = LiveEmerald,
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
                text = displayName.ifBlank { "S" }.take(1).uppercase(),
                color = SnowText,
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge,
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
        color = DeepGold.copy(alpha = 0.85f),
        shape = CircleShape,
        border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
        modifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Icon(
                Icons.Filled.MonetizationOn,
                contentDescription = "Free Coins",
                tint = ChampagneGold,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = formatCoins(coins),
                color = ChampagneGold,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun VipBadge(level: Long, modifier: Modifier = Modifier) {
    val bg = when {
        level >= 4 -> Brush.horizontalGradient(listOf(ElectricMagenta, ChampagneGold))
        level >= 3 -> Brush.horizontalGradient(listOf(RoyalViolet, ElectricMagenta))
        level >= 2 -> Brush.horizontalGradient(listOf(NeonCyan, RoyalViolet))
        else -> GoldVipGradient
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = "VIP $level",
            color = Color(0xFF140D24),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun RoleBadge(role: UserRole, modifier: Modifier = Modifier) {
    val tint = when (role) {
        UserRole.SUPER_ADMIN -> ChampagneGold
        UserRole.ADMIN -> ElectricMagenta
        UserRole.BD_MANAGER -> LiveEmerald
        UserRole.VD_MANAGER -> NeonCyan
        UserRole.AGENCY_MANAGER -> RoyalViolet
        UserRole.HOST -> Color(0xFFFF9F1C)
        UserRole.USER -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = tint.copy(alpha = 0.16f),
        shape = CircleShape,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = "${role.badgeEmoji} ${role.titleEn}",
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
fun ShantoTopHeader(
    title: String,
    coins: Long,
    onCycleLanguage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "VoxParty • Free Coins",
                style = MaterialTheme.typography.bodySmall,
                color = MistText,
            )
        }
        CoinPill(coins = coins)
        IconButton(
            onClick = onCycleLanguage,
            modifier = Modifier.testTag("language_toggle_button"),
        ) {
            Icon(
                Icons.Filled.Translate,
                contentDescription = "Quick Action",
                tint = NeonCyan,
                modifier = Modifier.size(22.dp),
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
                .background(PlumContainerHigh)
                .border(1.5.dp, PlumOutline, CircleShape),
        ) {
            Icon(icon, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(34.dp))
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
        icon = { Icon(Icons.Filled.Report, contentDescription = null, tint = ElectricMagenta) },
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
