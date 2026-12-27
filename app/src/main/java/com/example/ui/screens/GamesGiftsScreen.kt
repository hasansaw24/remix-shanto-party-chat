package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.UserProfile
import com.example.data.VirtualGift
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.ShantoTopHeader
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MistText
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.PlumOutline
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.SnowText
import com.example.ui.theme.WarmAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun GamesGiftsScreen(
    profile: UserProfile?,
    gifts: List<VirtualGift>,
    onCycleLanguage: () -> Unit,
    onPlayGame: (gameName: String, entryCoins: Long, winCoins: Long, onResult: (Long) -> Unit) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()

    val spinRewards = remember { listOf(0L, 150L, 50L, 500L, 100L, 1000L, 0L, 250L) }
    val wheelColors = remember {
        listOf(
            PlumContainerHigh, ElectricMagenta, RoyalViolet, ChampagneGold,
            NeonCyan, LiveEmerald, PlumContainerHigh, WarmAmber
        )
    }
    val wheelAngle = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var spinMessage by remember { mutableStateOf<String?>(null) }

    var myDice by remember { mutableIntStateOf(6) }
    var houseDice by remember { mutableIntStateOf(4) }
    var diceMessage by remember { mutableStateOf<String?>(null) }

    var lastNumber by remember { mutableIntStateOf(5) }
    var guessMessage by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ShantoTopHeader(
                title = tr(lang, "Mini Games & Gifts"),
                coins = profile?.coins ?: 10000L,
                onCycleLanguage = onCycleLanguage,
            )
        }

        // Free Entertainment Coin Notice
        item {
            Surface(
                color = LiveEmerald.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, LiveEmerald.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LiveEmerald, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = tr(lang, "Gifted coins convert to Host Gems • Tiered fees, KYC & 72h hold apply"),
                        style = MaterialTheme.typography.bodySmall,
                        color = LiveEmerald,
                    )
                }
            }
        }

        // Game 1: Lucky Spin Wheel
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 7.dp,
                border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.62f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .animateContentSize(animationSpec = spring()),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(PlumContainerHigh, PlumContainer)))
                        .padding(16.dp),
                ) {
                    Text(
                        text = tr(lang, "🎡 Lucky Spin Wheel"),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(lang, "Play 100 Coins • Win up to 1,000 Coins!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(216.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sweep = 360f / spinRewards.size
                            val bezelStroke = 14f
                            val diameter = size.minDimension - bezelStroke * 2f
                            val radius = diameter / 2f
                            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)

                            // Outer champagne-gold bezel ring
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.25f),
                                radius = radius + bezelStroke * 0.9f,
                                center = center,
                            )
                            drawCircle(
                                color = ChampagneGold,
                                radius = radius + bezelStroke * 0.45f,
                                center = center,
                                style = Stroke(width = 6f),
                            )

                            rotate(degrees = wheelAngle.value) {
                                spinRewards.forEachIndexed { idx, reward ->
                                    val startDeg = idx * sweep - 90f
                                    drawArc(
                                        color = wheelColors[idx],
                                        startAngle = startDeg,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                    )
                                    // Crisp divider line between slices
                                    drawArc(
                                        color = ObsidianBg.copy(alpha = 0.65f),
                                        startAngle = startDeg,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                        style = Stroke(width = 2.5f),
                                    )
                                    // Reward text label inside slice
                                    val midRad = ((startDeg + sweep / 2f) * PI / 180.0)
                                    val tx = center.x + (radius * 0.63f) * cos(midRad).toFloat()
                                    val ty = center.y + (radius * 0.63f) * sin(midRad).toFloat()
                                    val textPaint = android.graphics.Paint().apply {
                                        color = android.graphics.Color.WHITE
                                        textSize = 30f
                                        isFakeBoldText = true
                                        textAlign = android.graphics.Paint.Align.CENTER
                                        isAntiAlias = true
                                        setShadowLayer(4f, 0f, 2f, android.graphics.Color.BLACK)
                                    }
                                    drawContext.canvas.nativeCanvas.drawText(
                                        if (reward == 0L) "TRY" else "$reward",
                                        tx,
                                        ty + 10f,
                                        textPaint,
                                    )
                                }
                                // Glowing rim pegs
                                spinRewards.indices.forEach { idx ->
                                    val pegRad = ((idx * sweep - 90f) * PI / 180.0)
                                    val px = center.x + (radius + 6f) * cos(pegRad).toFloat()
                                    val py = center.y + (radius + 6f) * sin(pegRad).toFloat()
                                    drawCircle(
                                        color = if (idx % 2 == 0) SnowText else ChampagneGold,
                                        radius = 5.5f,
                                        center = Offset(px, py),
                                    )
                                }
                                // Center hub cap
                                drawCircle(color = ObsidianBg, radius = 34f, center = center)
                                drawCircle(color = ChampagneGold, radius = 26f, center = center, style = Stroke(width = 4f))
                                drawCircle(color = ElectricMagenta, radius = 14f, center = center)
                            }
                            // Top pointer triangle
                            val ptr = Path().apply {
                                moveTo(center.x, 30f)
                                lineTo(center.x - 16f, -2f)
                                lineTo(center.x + 16f, -2f)
                                close()
                            }
                            drawPath(ptr, color = ChampagneGold)
                            drawPath(ptr, color = ObsidianBg, style = Stroke(width = 2.5f))
                        }
                    }
                    if (spinMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(spinMessage.orEmpty(), color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryGradientButton(
                        text = if (spinning) tr(lang, "Spinning...") else tr(lang, "Spin Now (100 🪙)"),
                        enabled = !spinning && (profile?.coins ?: 0L) >= 100L,
                        onClick = {
                            if (spinning) return@PrimaryGradientButton
                            spinning = true
                            val idx = Random.nextInt(spinRewards.size)
                            val reward = spinRewards[idx]
                            val sectorAngle = 360f / spinRewards.size
                            val targetDeg = wheelAngle.value + 1440f + (360f - (idx * sectorAngle + sectorAngle / 2f))
                            scope.launch {
                                wheelAngle.animateTo(targetDeg, animationSpec = tween(2200, easing = FastOutSlowInEasing))
                                onPlayGame("Lucky Spin", 100L, reward) {
                                    spinMessage = if (reward > 100L) "You won +$reward Coins! 🎉" else "Result: $reward Coins"
                                }
                                spinning = false
                            }
                        },
                        testTag = "lucky_spin_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Game 2: Dice Party Duel
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 7.dp,
                border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.58f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .animateContentSize(animationSpec = spring()),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(PlumContainerHigh, PlumContainer)))
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "Dice Party Duel"), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        text = tr(lang, "Entry 150 • Beat the house to win 350!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        DiceTile(label = tr(lang, "You"), value = myDice, color = NeonCyan)
                        DiceTile(label = tr(lang, "House"), value = houseDice, color = ElectricMagenta)
                    }
                    if (diceMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(diceMessage.orEmpty(), color = ChampagneGold, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val p = Random.nextInt(1, 7)
                            val h = Random.nextInt(1, 7)
                            myDice = p
                            houseDice = h
                            val win = when {
                                p > h -> 350L
                                p == h -> 150L
                                else -> 0L
                            }
                            onPlayGame("Dice Party", 150L, win) {
                                diceMessage = when {
                                    p > h -> "You rolled $p vs $h! +350 Coins 🎉"
                                    p == h -> "Tie $p vs $h! 150 refunded"
                                    else -> "House won ($h vs $p). Try again!"
                                }
                            }
                        },
                        enabled = (profile?.coins ?: 0L) >= 150L,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalViolet),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dice_roll_button"),
                    ) {
                        Text(tr(lang, "Roll Dice (150 🪙)"), color = Color.White)
                    }
                }
            }
        }

        // Game 3: High / Low Blitz
        item {
            Surface(
                color = Color.Transparent,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 7.dp,
                border = BorderStroke(1.2.dp, ElectricMagenta.copy(alpha = 0.58f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .animateContentSize(animationSpec = spring()),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(PlumContainerHigh, PlumContainer)))
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = ElectricMagenta)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "High / Low Blitz"), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        text = tr(lang, "Guess next number vs $lastNumber (1–10) • Win 220!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("$lastNumber", fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = ChampagneGold)
                    if (guessMessage != null) {
                        Text(guessMessage.orEmpty(), color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                val next = Random.nextInt(1, 11)
                                val won = next < lastNumber
                                val prev = lastNumber
                                lastNumber = next
                                onPlayGame("High/Low Blitz", 100L, if (won) 220L else 0L) {
                                    guessMessage = if (won) "$next < $prev! You won +220 Coins!" else "$next vs $prev • Better luck next!"
                                }
                            },
                            enabled = (profile?.coins ?: 0L) >= 100L,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricMagenta),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text(tr(lang, "LOW ↓")) }
                        Button(
                            onClick = {
                                val next = Random.nextInt(1, 11)
                                val won = next > lastNumber
                                val prev = lastNumber
                                lastNumber = next
                                onPlayGame("High/Low Blitz", 100L, if (won) 220L else 0L) {
                                    guessMessage = if (won) "$next > $prev! You won +220 Coins!" else "$next vs $prev • Better luck next!"
                                }
                            },
                            enabled = (profile?.coins ?: 0L) >= 100L,
                            colors = ButtonDefaults.buttonColors(containerColor = LiveEmerald),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text(tr(lang, "HIGH ↑"), color = Color(0xFF090B1A)) }
                    }
                }
            }
        }

        // Virtual Gifts Showcase
        item {
            Text(
                text = tr(lang, "Virtual Gift Gallery"),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
        }
        item {
            val chunked = gifts.chunked(2)
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                chunked.forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { gift ->
                            Surface(
                                color = Color.Transparent,
                                shape = RoundedCornerShape(16.dp),
                                shadowElevation = 4.dp,
                                border = BorderStroke(1.dp, PlumOutline.copy(alpha = 0.7f)),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(listOf(PlumContainerHigh, PlumContainer)))
                                        .padding(12.dp),
                                ) {
                                    Text(gift.emoji, fontSize = 28.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(gift.nameEn, style = MaterialTheme.typography.labelLarge, color = SnowText, maxLines = 1)
                                        Text(gift.category, style = MaterialTheme.typography.bodySmall, color = MistText, maxLines = 1)
                                        Text("${gift.coinCost} 🪙 • VIP ${gift.vipRequired}+", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DiceTile(label: String, value: Int, color: Color) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(value) {
        scale.snapTo(1.22f)
        scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = PlumContainerHigh,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, color),
            modifier = Modifier
                .size(66.dp)
                .scale(scale.value),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("$value", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}
