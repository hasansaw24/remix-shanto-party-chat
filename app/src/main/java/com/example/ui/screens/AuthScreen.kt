package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.core.AppLanguage
import com.example.core.tr
import com.example.data.EarningTier
import com.example.data.attemptAutoSignIn
import com.example.data.onGoogleSignInClicked
import kotlinx.coroutines.Job
import com.example.ui.components.AmbientPartyBackground
import com.example.ui.components.PartyPrimaryGradient
import com.example.ui.components.VoxPartyHexEmblem
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DimText
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.MetallicGold
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.SnowText
import com.example.ui.theme.SurfaceHigh
import com.example.ui.theme.VoidObsidian
import com.example.ui.theme.tabular

@Composable
fun AuthScreen(
    language: AppLanguage,
    onCycleLanguage: () -> Unit,
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var diagnosticSha1 by remember { mutableStateOf<String?>(null) }
    var copiedSha1 by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }
    var signInJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(Unit) {
        autoSignInJob = attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
        )
    }

    val pulse = rememberInfiniteTransition(label = "heroGlow")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "glowAlpha",
    )

    AmbientPartyBackground(
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Surface(
                    color = ElevatedSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(NeonEmerald),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "LIVE EARNING PLATFORM",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonEmerald,
                        )
                    }
                }
                Surface(
                    color = ElevatedSurface,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CardBorder),
                ) {
                    IconButton(
                        onClick = onCycleLanguage,
                        modifier = Modifier.testTag("auth_language_button"),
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

            Spacer(Modifier.height(18.dp))

            // Bespoke Pure-Vector Beveled Hexagonal Gold Emblem Hero (Zero Raster / Zero AI)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = VoidObsidian,
                border = BorderStroke(
                    1.4.dp,
                    Brush.linearGradient(
                        listOf(
                            MetallicGold.copy(alpha = glowAlpha),
                            NeonEmerald.copy(alpha = 0.48f),
                            ElectricCyan.copy(alpha = 0.42f),
                            MetallicGold.copy(alpha = glowAlpha),
                        )
                    ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.5f),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    NeonEmerald.copy(alpha = 0.14f),
                                    MetallicGold.copy(alpha = 0.08f),
                                    VoidObsidian,
                                )
                            )
                        ),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
                    ) {
                        VoxPartyHexEmblem(size = 98.dp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "VOXPARTY",
                            style = MaterialTheme.typography.headlineLarge.merge(
                                TextStyle(
                                    brush = Brush.horizontalGradient(
                                        listOf(AmberHighlight, MetallicGold, AmberHighlight)
                                    ),
                                    letterSpacing = 3.2.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            ),
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(136.dp)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, NeonEmerald.copy(alpha = 0.85f), Color.Transparent)
                                    )
                                ),
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = "FINTECH SOCIAL EARNING",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                            color = MetallicGold.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Earning Tier Preview Card (Starter / Host / VIP Pro)
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text(
                                text = tr(language, "Earning Tier Preview"),
                                style = MaterialTheme.typography.titleMedium,
                                color = SnowText,
                            )
                            Text(
                                text = tr(language, "Start with 10,000 Coins • Upgrade as you host"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistText,
                            )
                        }
                        Surface(
                            color = MetallicGold.copy(alpha = 0.14f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "10K BONUS",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = MetallicGold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = CardBorder)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        TierPreviewColumn(
                            tier = EarningTier.STARTER,
                            accent = ElectricCyan,
                            modifier = Modifier.weight(1f),
                        )
                        TierPreviewColumn(
                            tier = EarningTier.HOST,
                            accent = NeonEmerald,
                            modifier = Modifier.weight(1f),
                        )
                        TierPreviewColumn(
                            tier = EarningTier.VIP_PRO,
                            accent = MetallicGold,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Quick Feature Badges: Voice, Video, Gifts, VIP
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FeaturePill(Icons.Filled.HeadsetMic, tr(language, "Voice"), NeonEmerald, Modifier.weight(1f))
                FeaturePill(Icons.Filled.Videocam, tr(language, "Video"), ElectricCyan, Modifier.weight(1f))
                FeaturePill(Icons.Filled.CardGiftcard, tr(language, "Gifts"), MetallicGold, Modifier.weight(1f))
                FeaturePill(Icons.Filled.Star, tr(language, "VIP"), AmberHighlight, Modifier.weight(1f))
            }

            Spacer(Modifier.height(22.dp))

            // Primary Metallic Gold Google Sign-In Button
            Button(
                onClick = {
                    autoSignInJob?.cancel()
                    autoSignInJob = null
                    signInJob?.cancel()
                    errorMsg = null
                    diagnosticSha1 = null
                    copiedSha1 = false
                    isLoading = true
                    signInJob = onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        scope = scope,
                        onAuthSuccess = {
                            isLoading = false
                            signInJob = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            signInJob = null
                            errorMsg = msg
                        },
                        onAuthCancelled = {
                            isLoading = false
                            signInJob = null
                        },
                        onDiagnosticSha1 = { sha1 ->
                            diagnosticSha1 = sha1
                        },
                    )
                },
                enabled = !isLoading,
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_sign_in_button"),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PartyPrimaryGradient, RoundedCornerShape(16.dp)),
                ) {
                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = VoidObsidian,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tr(language, "Signing in..."),
                                color = VoidObsidian,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = VoidObsidian,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = tr(language, "Sign in with Google"),
                                color = VoidObsidian,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            if (errorMsg != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = CoralAlert.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_error_card"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = Color(0xFFFFB5C0),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                        )
                        val sha1 = diagnosticSha1
                        if (!sha1.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = VoidObsidian.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Installed Build SHA-1",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MetallicGold,
                                        )
                                        Text(
                                            text = sha1,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 10.sp,
                                            ).tabular(),
                                            color = SnowText,
                                            maxLines = 2,
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("VoxParty SHA-1", sha1))
                                            copiedSha1 = true
                                        },
                                        modifier = Modifier.testTag("copy_sha1_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (copiedSha1) Icons.Filled.Check else Icons.Filled.ContentCopy,
                                            contentDescription = if (copiedSha1) "SHA-1 copied" else "Copy SHA-1 fingerprint",
                                            tint = if (copiedSha1) NeonEmerald else MetallicGold,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = tr(language, "Secured by Google Auth & Role-Based Cloud Rules"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Coins convert to Host Gems upon gifting • Payouts require KYC & hold review",
                style = MaterialTheme.typography.labelSmall,
                color = DimText,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TierPreviewColumn(
    tier: EarningTier,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
        ) {
            Text(
                text = tier.badge,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = tier.title,
                style = MaterialTheme.typography.titleSmall,
                color = SnowText,
                maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = tier.multiplierLabel,
                style = MaterialTheme.typography.titleLarge.tabular(),
                color = accent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${tier.coinToGemPercent}% Gems",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = SnowText,
                maxLines = 1,
            )
            Text(
                text = "${tier.platformFeePercent}% Fee",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = DimText,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FeaturePill(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SnowText,
                maxLines = 1,
            )
        }
    }
}
