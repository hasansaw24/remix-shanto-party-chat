package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.WarmAmber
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
                title = tr(lang, "Mini Games & Gifts", "গেমস ও গিফট"),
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
                        text = tr(
                            lang,
                            "100% Free Entertainment Coins • No Real Money / No Cash Withdrawal",
                            "১০০% ফ্রি এন্টারটেইনমেন্ট কয়েন • কোনো আসল টাকা বা ক্যাশ উইথড্র নেই"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = LiveEmerald,
                    )
                }
            }
        }

        // Game 1: Lucky Spin Wheel
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = tr(lang, "🎡 Lucky Spin Wheel", "🎡 লাকি স্পিন হুইল"),
                        style = MaterialTheme.typography.titleLarge,
                        color = ChampagneGold,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = tr(lang, "Play 100 Coins • Win up to 1,000 Coins!", "১০০ কয়েন • জিতুন ১,০০০ কয়েন পর্যন্ত!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(196.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sweep = 360f / spinRewards.size
                            val diameter = size.minDimension
                            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
                            rotate(degrees = wheelAngle.value) {
                                spinRewards.forEachIndexed { idx, _ ->
                                    drawArc(
                                        color = wheelColors[idx],
                                        startAngle = idx * sweep - 90f,
                                        sweepAngle = sweep,
                                        useCenter = true,
                                        topLeft = topLeft,
                                        size = Size(diameter, diameter),
                                    )
                                }
                                drawCircle(color = Color(0xFF0A0816), radius = 26f, center = center)
                                drawCircle(color = ChampagneGold, radius = 14f, center = center)
                            }
                            // Top pointer triangle
                            val ptr = Path().apply {
                                moveTo(center.x, 22f)
                                lineTo(center.x - 16f, -4f)
                                lineTo(center.x + 16f, -4f)
                                close()
                            }
                            drawPath(ptr, color = Color.White)
                        }
                    }
                    if (spinMessage != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(spinMessage.orEmpty(), color = NeonCyan, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryGradientButton(
                        text = if (spinning) tr(lang, "Spinning...", "ঘুরছে...") else tr(lang, "Spin Now (100 🪙)", "স্পিন করুন (১০০ 🪙)"),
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
                color = PlumContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Casino, contentDescription = null, tint = NeonCyan)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "Dice Party Duel", "ডাইস পার্টি ডুয়েল"), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        text = tr(lang, "Entry 150 • Beat the house to win 350!", "এন্ট্রি ১৫০ • জিতলে ৩৫০ কয়েন!"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        DiceTile(label = tr(lang, "You", "আপনি"), value = myDice, color = NeonCyan)
                        DiceTile(label = tr(lang, "House", "হাউস"), value = houseDice, color = ElectricMagenta)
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
                        Text(tr(lang, "Roll Dice (150 🪙)", "ডাইস রোল করুন (১৫০ 🪙)"), color = Color.White)
                    }
                }
            }
        }

        // Game 3: High / Low Blitz
        item {
            Surface(
                color = PlumContainer,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, ElectricMagenta.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = ElectricMagenta)
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "High / Low Blitz", "হাই / লো সংখ্যা খেলা"), style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        text = tr(lang, "Guess next number vs $lastNumber (1–10) • Win 220!", "পরবর্তী সংখ্যা (১-১০) অনুমান করুন • জিতলে ২২০!"),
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
                        ) { Text(tr(lang, "LOW ↓", "কম ↓")) }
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
                        ) { Text(tr(lang, "HIGH ↑", "বেশি ↑"), color = Color(0xFF0A0816)) }
                    }
                }
            }
        }

        // Virtual Gifts Showcase
        item {
            Text(
                text = tr(lang, "Virtual Gift Gallery", "ভার্চুয়াল গিফট গ্যালারি"),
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
                                color = PlumContainer,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.25f)),
                                modifier = Modifier.weight(1f),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    Text(gift.emoji, fontSize = 28.sp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(gift.nameEn, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
                                        Text(gift.nameBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            color = PlumContainerHigh,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, color),
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("$value", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = color)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}
