package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.UiState
import com.example.data.CoinTransaction
import com.example.data.EarningTier
import com.example.data.KycStatus
import com.example.data.PayoutHoldItem
import com.example.data.UserProfile
import com.example.data.WalletEconomics
import com.example.data.WalletLocalSnapshot
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.ShantoTopHeader
import com.example.ui.components.formatCoins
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

private enum class LedgerFilter(val label: String) {
    ALL("All"),
    BONUS("Bonuses"),
    GIFT("Gifts"),
    GAME("Games"),
}

@Composable
fun EarnWalletScreen(
    profile: UserProfile?,
    coinHistoryState: UiState<List<CoinTransaction>>,
    walletSnapshot: WalletLocalSnapshot,
    onCycleLanguage: () -> Unit,
    onClaimDailyBonus: () -> Unit,
    onSubmitKyc: (fullName: String, docType: String, last4: String) -> Unit,
    onRequestPayout: (gemsAmount: Long, method: String, account: String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var ledgerFilter by remember { mutableStateOf(LedgerFilter.ALL) }
    var showKycDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    val transactions = (coinHistoryState as? UiState.Success)?.data.orEmpty()
    val tier = remember(profile) { EarningTier.resolve(profile) }
    val coins = profile?.coins ?: 10_000L

    // Real ledger-driven Host Gems calculation (gifted coins convert at tier rate)
    val giftedCoinsTotal = remember(transactions) {
        WalletEconomics.deriveGiftedCoinsTotal(transactions)
    }
    val giftCount = remember(transactions) {
        WalletEconomics.deriveGiftCount(transactions)
    }
    val earnedGemsTotal = remember(giftedCoinsTotal, tier) {
        WalletEconomics.coinsToGems(giftedCoinsTotal, tier)
    }
    val availableGems = max(0L, earnedGemsTotal - walletSnapshot.reservedGems)
    val withdrawableCashUsd = remember(availableGems, tier) {
        WalletEconomics.netUsdAfterFee(availableGems, tier)
    }
    val heldCashUsd = remember(walletSnapshot.payoutHolds) {
        walletSnapshot.payoutHolds.sumOf { it.netUsd }
    }

    val todayUtc = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date())
    }
    val claimedToday = profile?.lastDailyClaimDay == todayUtc
    val streakDays = remember(profile?.lastDailyClaimDay, walletSnapshot.streakDays) {
        val base = WalletEconomics.computeStreakDays(profile?.lastDailyClaimDay, walletSnapshot.streakDays)
        if (claimedToday) max(1, base) else base
    }

    val filteredTx = remember(transactions, ledgerFilter) {
        when (ledgerFilter) {
            LedgerFilter.ALL -> transactions
            LedgerFilter.BONUS -> transactions.filter {
                it.txType in listOf("WELCOME_BONUS", "DAILY_BONUS", "REWARD_CLAIM")
            }
            LedgerFilter.GIFT -> transactions.filter {
                it.txType in listOf("GIFT_SENT", "GIFT_RECEIVED")
            }
            LedgerFilter.GAME -> transactions.filter { it.txType == "MINI_GAME" }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            ShantoTopHeader(
                title = "Earn & Wallet",
                coins = coins,
                onCycleLanguage = onCycleLanguage,
            )
        }

        // Dual-Balance Header (Withdrawable Cash vs Pending / Locked Coins)
        item {
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(
                        listOf(MetallicGold.copy(alpha = 0.6f), CardBorder, NeonEmerald.copy(alpha = 0.45f))
                    ),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("dual_balance_card"),
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(MetallicGold.copy(alpha = 0.10f), ElevatedSurface)
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MetallicGold,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "VoxParty Treasury",
                                style = MaterialTheme.typography.titleSmall,
                                color = MetallicGold,
                            )
                        }
                        Surface(
                            color = when (walletSnapshot.kycStatus) {
                                KycStatus.VERIFIED -> NeonEmerald.copy(alpha = 0.16f)
                                KycStatus.PENDING_REVIEW -> MetallicGold.copy(alpha = 0.16f)
                                KycStatus.NOT_SUBMITTED -> SurfaceHigh
                            },
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                when (walletSnapshot.kycStatus) {
                                    KycStatus.VERIFIED -> NeonEmerald.copy(alpha = 0.5f)
                                    KycStatus.PENDING_REVIEW -> MetallicGold.copy(alpha = 0.5f)
                                    KycStatus.NOT_SUBMITTED -> CardBorder
                                },
                            ),
                            modifier = Modifier.clickable { showKycDialog = true },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    Icons.Filled.VerifiedUser,
                                    contentDescription = "KYC Status",
                                    tint = when (walletSnapshot.kycStatus) {
                                        KycStatus.VERIFIED -> NeonEmerald
                                        KycStatus.PENDING_REVIEW -> MetallicGold
                                        KycStatus.NOT_SUBMITTED -> MistText
                                    },
                                    modifier = Modifier.size(12.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "KYC: ${walletSnapshot.kycStatus.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when (walletSnapshot.kycStatus) {
                                        KycStatus.VERIFIED -> NeonEmerald
                                        KycStatus.PENDING_REVIEW -> MetallicGold
                                        KycStatus.NOT_SUBMITTED -> MistText
                                    },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Two-column dual balance
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        BalanceTile(
                            label = "Withdrawable Cash",
                            value = WalletEconomics.formatUsd(withdrawableCashUsd),
                            subValue = "${formatCoins(availableGems)} Gems net",
                            accent = NeonEmerald,
                            icon = Icons.Filled.Diamond,
                            modifier = Modifier.weight(1f),
                        )
                        BalanceTile(
                            label = "Pending / Locked",
                            value = formatCoins(coins),
                            subValue = if (heldCashUsd > 0.0) {
                                "${WalletEconomics.formatUsd(heldCashUsd)} in 72h hold"
                            } else {
                                "Coins • Convert via Gifts"
                            },
                            accent = MetallicGold,
                            icon = Icons.Filled.MonetizationOn,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Live conversion rate bar
                    Surface(
                        color = SurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "100 Coins → ${tier.coinToGemPercent} Gems",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = AmberHighlight,
                            )
                            Text(
                                text = "1,000 Gems = $1.00",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = ElectricCyan,
                            )
                            Text(
                                text = "${tier.platformFeePercent}% Fee",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = NeonEmerald,
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = { showWithdrawDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MetallicGold,
                                contentColor = VoidObsidian,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_withdraw_button"),
                        ) {
                            Text("Withdraw Gems", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showKycDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wallet_kyc_button"),
                        ) {
                            Text(
                                text = if (walletSnapshot.kycStatus == KycStatus.NOT_SUBMITTED) "Verify KYC" else "KYC Details",
                                color = ElectricCyan,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }

        // Monetization & Payout Flow Pipeline
        item {
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Monetization & Payout Flow",
                        style = MaterialTheme.typography.titleSmall,
                        color = SnowText,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FlowStepPill("Coins", MetallicGold, Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = DimText, modifier = Modifier.size(14.dp))
                        FlowStepPill("Host Gems", ElectricCyan, Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = DimText, modifier = Modifier.size(14.dp))
                        FlowStepPill("KYC+Hold", AmberHighlight, Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = DimText, modifier = Modifier.size(14.dp))
                        FlowStepPill("Cash", NeonEmerald, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Min withdrawal $${WalletEconomics.MIN_WITHDRAW_USD.toInt()}.00 (${formatCoins(WalletEconomics.MIN_WITHDRAW_GEMS)} Gems) • ${WalletEconomics.HOLD_WINDOW_HOURS}h anti-fraud hold",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = DimText,
                    )
                }
            }
        }

        // Daily Login Streak Meter
        item {
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    1.dp,
                    if (claimedToday) NeonEmerald.copy(alpha = 0.45f) else MetallicGold.copy(alpha = 0.45f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Text(
                                text = "Daily Login Streak",
                                style = MaterialTheme.typography.titleMedium,
                                color = SnowText,
                            )
                            Text(
                                text = "Day $streakDays of 7 • +1,000 Coins/day",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = if (claimedToday) NeonEmerald else MetallicGold,
                            )
                        }
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = !claimedToday && profile != null,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MetallicGold,
                                contentColor = VoidObsidian,
                                disabledContainerColor = SurfaceHigh,
                                disabledContentColor = DimText,
                            ),
                            modifier = Modifier.testTag("wallet_claim_streak_button"),
                        ) {
                            Text(if (claimedToday) "Claimed" else "Claim +1K", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        (1..7).forEach { day ->
                            val done = day <= streakDays && (claimedToday || day < streakDays)
                            val active = day == streakDays && !claimedToday
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            done -> NeonEmerald.copy(alpha = 0.16f)
                                            active -> MetallicGold.copy(alpha = 0.18f)
                                            else -> SurfaceHigh
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            done -> NeonEmerald.copy(alpha = 0.55f)
                                            active -> MetallicGold
                                            else -> CardBorder
                                        },
                                        RoundedCornerShape(10.dp),
                                    ),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "D$day",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = when {
                                            done -> NeonEmerald
                                            active -> AmberHighlight
                                            else -> DimText
                                        },
                                    )
                                    Text(
                                        text = if (day == 7) "2K" else "1K",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = if (done) SnowText else DimText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Earning Task Checklist
        item {
            Text(
                text = "Earning Tasks",
                style = MaterialTheme.typography.titleMedium,
                color = SnowText,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        item {
            val hostMins = walletSnapshot.voiceMinutesToday
            val referralCode = profile?.uniqueUserId ?: "VP-MEMBER"
            Surface(
                color = ElevatedSurface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TaskProgressRow(
                        icon = Icons.Filled.Mic,
                        title = "Voice Host Minutes",
                        subtitle = "$hostMins / 30 min hosted today",
                        rewardText = "+250 Gems",
                        progress = (hostMins / 30f).coerceIn(0f, 1f),
                        accent = NeonEmerald,
                    )
                    HorizontalDivider(color = CardBorder)
                    TaskProgressRow(
                        icon = Icons.Filled.CardGiftcard,
                        title = "Gift Milestones",
                        subtitle = "$giftCount / 5 gifts exchanged",
                        rewardText = "+500 Gems",
                        progress = (giftCount / 5f).coerceIn(0f, 1f),
                        accent = MetallicGold,
                    )
                    HorizontalDivider(color = CardBorder)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElectricCyan.copy(alpha = 0.14f)),
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Invite Referrals", style = MaterialTheme.typography.titleSmall, color = SnowText)
                            Text(
                                text = "Code: $referralCode • ${walletSnapshot.referralCount} joined",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = MistText,
                            )
                        }
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("VoxParty Referral Code", referralCode))
                                onNotify("Referral code copied: $referralCode")
                            },
                            modifier = Modifier.testTag("copy_referral_code_button"),
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Referral Code", tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Pending 72-Hour Anti-Fraud Hold Queue
        if (walletSnapshot.payoutHolds.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Icon(Icons.Filled.HourglassTop, contentDescription = null, tint = AmberHighlight, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Anti-Fraud Hold Window (72h)", style = MaterialTheme.typography.titleMedium, color = SnowText)
                }
            }
            items(walletSnapshot.payoutHolds, key = { it.id }) { hold ->
                PayoutHoldCard(hold = hold, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // Transaction Ledger Header + Filters
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.History, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Transaction Ledger", style = MaterialTheme.typography.titleMedium, color = SnowText)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    LedgerFilter.entries.forEach { f ->
                        FilterChip(
                            selected = ledgerFilter == f,
                            onClick = { ledgerFilter = f },
                            label = { Text(f.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ElevatedSurface,
                                labelColor = MistText,
                                selectedContainerColor = MetallicGold.copy(alpha = 0.2f),
                                selectedLabelColor = AmberHighlight,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = ledgerFilter == f,
                                borderColor = CardBorder,
                                selectedBorderColor = MetallicGold,
                            ),
                        )
                    }
                }
            }
        }

        when (coinHistoryState) {
            is UiState.Error -> item {
                EmptyPartyState(
                    icon = Icons.Filled.History,
                    title = "Ledger Unavailable",
                    subtitle = coinHistoryState.message,
                )
            }
            else -> if (filteredTx.isEmpty()) {
                item {
                    EmptyPartyState(
                        icon = Icons.Filled.AccountBalanceWallet,
                        title = "No Transactions Yet",
                        subtitle = "Claim your daily bonus, host rooms, or send gifts to build your ledger.",
                    )
                }
            } else {
                items(filteredTx.take(30), key = { it.id }) { tx ->
                    TransactionLedgerRow(
                        tx = tx,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }

    if (showKycDialog) {
        KycSubmissionDialog(
            snapshot = walletSnapshot,
            onDismiss = { showKycDialog = false },
            onSubmit = { name, doc, last4 ->
                showKycDialog = false
                onSubmitKyc(name, doc, last4)
            },
        )
    }

    if (showWithdrawDialog) {
        WithdrawGemsDialog(
            tier = tier,
            availableGems = availableGems,
            kycStatus = walletSnapshot.kycStatus,
            onDismiss = { showWithdrawDialog = false },
            onOpenKyc = {
                showWithdrawDialog = false
                showKycDialog = true
            },
            onConfirmWithdraw = { gems, method, account ->
                showWithdrawDialog = false
                onRequestPayout(gems, method, account)
            },
        )
    }
}

@Composable
private fun BalanceTile(
    label: String,
    value: String,
    subValue: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = SurfaceHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MistText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.tabular(),
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(subValue, style = MaterialTheme.typography.labelSmall.tabular(), color = DimText, maxLines = 1)
        }
    }
}

@Composable
private fun FlowStepPill(text: String, accent: Color, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accent.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(vertical = 6.dp, horizontal = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TaskProgressRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    rewardText: String,
    progress: Float,
    accent: Color,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = SnowText)
                Text(subtitle, style = MaterialTheme.typography.bodySmall.tabular(), color = MistText)
            }
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = CircleShape,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
            ) {
                Text(
                    text = rewardText,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(SurfaceHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.03f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
    }
}

@Composable
private fun PayoutHoldCard(hold: PayoutHoldItem, modifier: Modifier = Modifier) {
    val remainingHours = remember(hold.holdEndsAtMillis) {
        max(0L, (hold.holdEndsAtMillis - System.currentTimeMillis()) / (60L * 60L * 1000L))
    }
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AmberHighlight.copy(alpha = 0.4f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Icon(Icons.Filled.Schedule, contentDescription = null, tint = AmberHighlight, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${hold.id} • ${hold.method} (${hold.accountMasked})", style = MaterialTheme.typography.titleSmall, color = SnowText)
                Text(
                    text = "${formatCoins(hold.gemsAmount)} Gems • ${hold.feePercent}% fee • ${remainingHours}h hold left",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = DimText,
                )
            }
            Text(
                text = WalletEconomics.formatUsd(hold.netUsd),
                style = MaterialTheme.typography.titleSmall.tabular(),
                color = NeonEmerald,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TransactionLedgerRow(tx: CoinTransaction, modifier: Modifier = Modifier) {
    val positive = tx.delta >= 0
    val icon = when (tx.txType) {
        "GIFT_SENT", "GIFT_RECEIVED" -> Icons.Filled.CardGiftcard
        "MINI_GAME" -> Icons.Filled.SportsEsports
        else -> Icons.Filled.MonetizationOn
    }
    val accent = if (positive) NeonEmerald else AmberHighlight
    Surface(
        color = ElevatedSurface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, CardBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(tx.note, color = SnowText, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(tx.txType.replace('_', ' '), color = DimText, style = MaterialTheme.typography.labelSmall)
            }
            Text(
                text = if (positive) "+${formatCoins(tx.delta)}" else formatCoins(tx.delta),
                color = accent,
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun KycSubmissionDialog(
    snapshot: WalletLocalSnapshot,
    onDismiss: () -> Unit,
    onSubmit: (fullName: String, docType: String, last4: String) -> Unit,
) {
    var fullName by remember { mutableStateOf(snapshot.kycFullName) }
    var docType by remember { mutableStateOf(snapshot.kycDocType.ifBlank { "National ID" }) }
    var last4 by remember { mutableStateOf(snapshot.kycLast4) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Shield, contentDescription = null, tint = ElectricCyan) },
        title = { Text("KYC Identity Verification") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Required before withdrawing Host Gems. Verification preview is saved locally until payout backend review is enabled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                )
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Legal Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_name_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("National ID", "Passport", "Driver ID").forEach { d ->
                        FilterChip(
                            selected = docType == d,
                            onClick = { docType = d },
                            label = { Text(d) },
                        )
                    }
                }
                OutlinedTextField(
                    value = last4,
                    onValueChange = { last4 = it.take(4) },
                    label = { Text("Document Last 4 Characters") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("kyc_last4_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(fullName, docType, last4) },
                enabled = fullName.trim().length >= 3 && last4.trim().length == 4,
                modifier = Modifier.testTag("kyc_submit_button"),
            ) {
                Text("Submit KYC")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun WithdrawGemsDialog(
    tier: EarningTier,
    availableGems: Long,
    kycStatus: KycStatus,
    onDismiss: () -> Unit,
    onOpenKyc: () -> Unit,
    onConfirmWithdraw: (gemsAmount: Long, method: String, account: String) -> Unit,
) {
    var gemsInput by remember { mutableStateOf(if (availableGems >= WalletEconomics.MIN_WITHDRAW_GEMS) availableGems.toString() else "10000") }
    var method by remember { mutableStateOf("Bank Transfer") }
    var account by remember { mutableStateOf("") }

    val parsedGems = gemsInput.toLongOrNull() ?: 0L
    val meetsMin = parsedGems >= WalletEconomics.MIN_WITHDRAW_GEMS
    val hasBalance = parsedGems in 1L..availableGems
    val kycReady = kycStatus != KycStatus.NOT_SUBMITTED
    val grossUsd = WalletEconomics.grossUsdForGems(parsedGems)
    val netUsd = WalletEconomics.netUsdAfterFee(parsedGems, tier)
    val canQueue = meetsMin && hasBalance && kycReady && account.trim().length >= 4

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = MetallicGold) },
        title = { Text("Redeem Host Gems") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Available: ${formatCoins(availableGems)} Gems • Tier: ${tier.title} (${tier.platformFeePercent}% fee)",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = MistText,
                )
                GateRow("KYC Submitted", kycReady)
                GateRow("Min ${formatCoins(WalletEconomics.MIN_WITHDRAW_GEMS)} Gems ($${WalletEconomics.MIN_WITHDRAW_USD.toInt()})", meetsMin)
                GateRow("72h Anti-Fraud Hold Window", true)

                OutlinedTextField(
                    value = gemsInput,
                    onValueChange = { gemsInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Gems to Redeem") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_gems_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    listOf("Bank Transfer", "bKash", "Nagad", "PayPal").forEach { m ->
                        FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                    }
                }
                OutlinedTextField(
                    value = account,
                    onValueChange = { account = it },
                    label = { Text("Payout Account / Wallet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input"),
                )
                Surface(
                    color = SurfaceHigh,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Gross: ${WalletEconomics.formatUsd(grossUsd)}  •  Fee (${tier.platformFeePercent}%): -${WalletEconomics.formatUsd(grossUsd - netUsd)}",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = DimText,
                        )
                        Text(
                            text = "Estimated Net Payout: ${WalletEconomics.formatUsd(netUsd)}",
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            color = NeonEmerald,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                if (!kycReady) {
                    TextButton(onClick = onOpenKyc) {
                        Text("Complete KYC verification first →", color = ElectricCyan)
                    }
                }
                Text(
                    text = "Preview queue: actual settlement requires server-side payout approval.",
                    style = MaterialTheme.typography.labelSmall,
                    color = DimText,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmWithdraw(parsedGems, method, account) },
                enabled = canQueue,
                modifier = Modifier.testTag("confirm_withdraw_button"),
            ) {
                Text("Queue 72h Hold")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun GateRow(label: String, ok: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = if (ok) NeonEmerald else CoralAlert.copy(alpha = 0.7f),
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) SnowText else DimText,
        )
    }
}
