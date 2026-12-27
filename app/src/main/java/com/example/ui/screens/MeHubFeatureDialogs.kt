package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CoinTransaction
import com.example.data.EarningTier
import com.example.data.MeHubSnapshot
import com.example.data.ProfileGender
import com.example.data.UserProfile
import com.example.data.WallOfFameItem
import com.example.ui.components.CircularEmblemLevelBadge
import com.example.ui.components.MetallicCubeLevelBadge
import com.example.ui.components.formatCoins
import com.example.ui.theme.CardBorder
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

enum class MeHubFeature(val title: String) {
    BADGE("Badge"),
    MALL("Mall"),
    MY_INVITATION("My invitation"),
    CHAT_PRICE("Chat price"),
    MY_LEVEL("My level"),
    AGENCY("Agency"),
    POINTS_CENTER("Points Center"),
    PRETTY_ID("Pretty ID"),
    CP_LIST("CP List"),
    DAILY_TASKS("Daily tasks"),
    MATERIAL_RECORDS("Material Records"),
    BENEFITS("Benefits"),
    FEEDBACK("Feedback"),
    ANCHOR_POLICY("Anchor Policy"),
}

@Composable
fun EditIdentityDialog(
    profile: UserProfile?,
    snapshot: MeHubSnapshot,
    onDismiss: () -> Unit,
    onSave: (displayName: String, bio: String, frame: String, gender: ProfileGender, region: String) -> Unit,
) {
    var name by remember { mutableStateOf(profile?.displayName.orEmpty().ifBlank { "VoxParty Member" }) }
    var bio by remember { mutableStateOf(profile?.bio.orEmpty()) }
    var frame by remember { mutableStateOf(profile?.vipFrame.orEmpty().ifBlank { "GOLD_PULSE" }) }
    var gender by remember { mutableStateOf(snapshot.gender) }
    var region by remember { mutableStateOf(snapshot.regionCode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Edit Profile & Identity", color = SnowText) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(36) },
                    label = { Text("Display Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(120) },
                    label = { Text("Bio / Signature") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it.uppercase().filter(Char::isLetter).take(2) },
                    label = { Text("Region Code (e.g. FR, BD, US)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Gender Badge", style = MaterialTheme.typography.labelMedium, color = MistText)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ProfileGender.entries.forEach { g ->
                        FilterChip(
                            selected = gender == g,
                            onClick = { gender = g },
                            label = { Text("${g.symbol} ${g.label}") },
                        )
                    }
                }
                Text("Avatar Frame", style = MaterialTheme.typography.labelMedium, color = MistText)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("GOLD_PULSE" to "Gold", "NEON_CYAN" to "Cyan", "MAGMA_ROSE" to "Rose").forEach { (id, label) ->
                        FilterChip(
                            selected = frame == id,
                            onClick = { frame = id },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = { onSave(name.trim().ifBlank { "VoxParty Member" }, bio.trim(), frame, gender, region.ifBlank { "FR" }) },
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}

@Composable
fun AddWallOfFameSlotDialog(
    onDismiss: () -> Unit,
    onAdd: (WallOfFameItem) -> Unit,
) {
    val presets = remember {
        listOf(
            WallOfFameItem("wof_crown", "Voice Sovereign", "Honor", "CROWN", 0xFFF5C451L),
            WallOfFameItem("wof_spark", "Rising Creator", "Event", "STAR", 0xFF00F0B5L),
            WallOfFameItem("wof_prism", "Midnight Host", "Stage", "PRISM", 0xFF22D3EEL),
            WallOfFameItem("wof_crest", "Gifter Legend", "Gifts", "CREST", 0xFFE05285L),
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Add Wall of Fame Slot", color = SnowText) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select a bespoke showcase emblem to pin to your profile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistText,
                )
                presets.forEach { preset ->
                    val accent = Color(preset.accentHex)
                    Surface(
                        color = SurfaceHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        onClick = { onAdd(preset.copy(id = "${preset.id}_${System.currentTimeMillis()}")) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.title, color = SnowText, style = MaterialTheme.typography.titleSmall)
                                Text("${preset.category} • ${preset.badgeCode}", color = DimText, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = MetallicGold) }
        },
    )
}

@Composable
fun MeHubFeatureDialog(
    feature: MeHubFeature,
    profile: UserProfile?,
    snapshot: MeHubSnapshot,
    transactions: List<CoinTransaction>,
    onDismiss: () -> Unit,
    onUpdateChatPrice: (Long) -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenWallet: () -> Unit,
    onOpenRoleHierarchy: () -> Unit,
    onOpenAgencyDashboard: () -> Unit,
    onSubmitFeedback: (String) -> Unit,
) {
    val tier = remember(profile) { EarningTier.resolve(profile) }
    val displayId = remember(profile) { com.example.data.resolveDisplayNumericId(profile) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text(feature.title, color = MetallicGold, fontWeight = FontWeight.Bold) },
        text = {
            when (feature) {
                MeHubFeature.CHAT_PRICE -> {
                    var priceInput by remember { mutableStateOf(snapshot.chatPriceCoins.toString()) }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Set your private chat entry rate (in coins). Set 0 for free DMs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistText,
                        )
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it.filter(Char::isDigit).take(5) },
                            label = { Text("Coins per DM unlock") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0L, 100L, 300L, 500L).forEach { preset ->
                                FilterChip(
                                    selected = priceInput.toLongOrNull() == preset,
                                    onClick = { priceInput = preset.toString() },
                                    label = { Text(if (preset == 0L) "Free" else "$preset") },
                                )
                            }
                        }
                        Button(
                            onClick = {
                                onUpdateChatPrice(priceInput.toLongOrNull() ?: 0L)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Update Chat Price", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.MY_INVITATION -> {
                    val inviteCode = "VP-$displayId"
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            color = SurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("NEW CREATOR BONUS", color = NeonEmerald, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(4.dp))
                                Text(inviteCode, color = SnowText, style = MaterialTheme.typography.titleLarge.tabular(), fontWeight = FontWeight.Bold)
                                Text("Share your invite code with friends to unlock host referral bonuses.", color = MistText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = {
                                onCopyText("VoxParty Invite", inviteCode)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Copy Invite Code", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.MY_LEVEL -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Multi-Category Levels", color = SnowText, style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetallicCubeLevelBadge(level = snapshot.cubeLevel)
                            CircularEmblemLevelBadge(level = snapshot.emblemLevel)
                        }
                        HorizontalDivider(color = CardBorder)
                        InfoLine("Metallic Cube Level", "Lv.${snapshot.cubeLevel} • Wealth & Activity XP")
                        InfoLine("Circular Emblem Level", "Lv.${snapshot.emblemLevel} • Charm & Host XP")
                        InfoLine("Earning Tier", "${tier.title} (${tier.multiplierLabel})")
                    }
                }

                MeHubFeature.MATERIAL_RECORDS -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    ) {
                        if (transactions.isEmpty()) {
                            Text("No records yet. Claim bonuses or gift in rooms to build your ledger.", color = MistText, style = MaterialTheme.typography.bodySmall)
                        } else {
                            transactions.take(8).forEach { tx ->
                                Surface(color = SurfaceHigh, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(tx.note.ifBlank { tx.txType }, color = SnowText, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                            Text(tx.txType, color = DimText, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Text(
                                            text = if (tx.delta >= 0) "+${tx.delta}" else "${tx.delta}",
                                            color = if (tx.delta >= 0) NeonEmerald else Color(0xFFFF7A90),
                                            style = MaterialTheme.typography.labelMedium.tabular(),
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                MeHubFeature.FEEDBACK -> {
                    var feedback by remember { mutableStateOf("") }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Tell us how to improve VoxParty audio rooms, design, or payouts.", color = MistText, style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = feedback,
                            onValueChange = { feedback = it.take(300) },
                            label = { Text("Your feedback") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            enabled = feedback.trim().length >= 5,
                            onClick = {
                                onSubmitFeedback(feedback.trim())
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Submit Feedback", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.ANCHOR_POLICY -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Verified Host & Creator Standards", color = SnowText, style = MaterialTheme.typography.titleSmall)
                        }
                        PolicyBullet("1. Respectful Community", "Zero harassment, hate speech, or deceptive gift solicitations inside voice/video rooms.")
                        PolicyBullet("2. Authentic Engagement", "Artificial self-gifting, bot accounts, or payout manipulation voids pending gems.")
                        PolicyBullet("3. Monetization & KYC", "Gifts convert to Host Gems per tier. Withdrawals require KYC review and a 72-hour hold.")
                        PolicyBullet("4. Moderation Authority", "Admins and Country Managers may intervene in flagged rooms to protect members.")
                    }
                }

                MeHubFeature.BADGE -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Explore all 9 animated role frames, country-scoped ID pills, and SVIP/VIP privilege tags.", color = MistText, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenRoleHierarchy()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Open Role Hierarchy & Badges", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.AGENCY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Manage roster hosts, agency IDs, and regional partner performance.", color = MistText, style = MaterialTheme.typography.bodySmall)
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenAgencyDashboard()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Open Agency Dashboard", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.DAILY_TASKS, MeHubFeature.POINTS_CENTER, MeHubFeature.BENEFITS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoLine("Current Coins", formatCoins(profile?.coins ?: 10_000L))
                        InfoLine("Earning Tier", "${tier.title} • ${tier.multiplierLabel}")
                        InfoLine("Coin → Gem Rate", "${tier.coinToGemPercent}%")
                        InfoLine("Platform Fee", "${tier.platformFeePercent}%")
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenWallet()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Open Earn & Wallet", fontWeight = FontWeight.Bold) }
                    }
                }

                MeHubFeature.MALL -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoLine("Obsidian Crown Frame", "VIP Lv.1+")
                        InfoLine("Imperial Hex Aura", "Country Manager / SVIP")
                        InfoLine("Emerald Coin Ring", "Verified Seller")
                        InfoLine("Executive Champagne Toast", "Assistant / VIP")
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenRoleHierarchy()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text("Preview Frames & Tags", color = ElectricCyan) }
                    }
                }

                MeHubFeature.PRETTY_ID -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoLine("Current User ID", "ID:$displayId")
                        InfoLine("Reserved Format", "4-digit / repeating lucky IDs")
                        InfoLine("Status", "Contact Agency or CM for allocation")
                    }
                }

                MeHubFeature.CP_LIST -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MetallicGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Partner & CP Connections", color = SnowText, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "No active CP bond yet. Gift together in voice rooms to unlock custom dual-crest rings on your profile.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistText,
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (feature !in listOf(MeHubFeature.CHAT_PRICE, MeHubFeature.MY_INVITATION, MeHubFeature.FEEDBACK)) {
                TextButton(onClick = onDismiss) { Text("Done", color = MetallicGold) }
            }
        },
        dismissButton = {
            if (feature in listOf(MeHubFeature.CHAT_PRICE, MeHubFeature.MY_INVITATION, MeHubFeature.FEEDBACK)) {
                TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
            }
        },
    )
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, color = DimText, style = MaterialTheme.typography.bodySmall)
        Text(value, color = SnowText, style = MaterialTheme.typography.bodySmall.tabular(), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun PolicyBullet(title: String, body: String) {
    Column {
        Text(title, color = MetallicGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Text(body, color = MistText, style = MaterialTheme.typography.bodySmall)
    }
}
