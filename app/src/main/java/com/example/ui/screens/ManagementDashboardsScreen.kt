package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.data.AdminLog
import com.example.data.Agency
import com.example.data.AgencyHost
import com.example.data.GameConfig
import com.example.data.PartyRoom
import com.example.data.RoleApplication
import com.example.data.RoomCategory
import com.example.data.UserProfile
import com.example.data.UserReport
import com.example.data.UserRole
import com.example.data.VipConfig
import com.example.ui.components.EmptyPartyState
import com.example.ui.components.RoleBadge
import com.example.ui.components.VipBadge
import com.example.ui.components.formatCoins
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumContainerHigh
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.VelvetSurface

@Composable
fun ManagementDashboardScreen(
    dashboardRole: UserRole,
    profile: UserProfile?,
    isOwner: Boolean,
    allUsers: List<UserProfile>,
    rooms: List<PartyRoom>,
    pendingApplications: List<RoleApplication>,
    agencies: List<Agency>,
    agencyHosts: List<AgencyHost>,
    reports: List<UserReport>,
    logs: List<AdminLog>,
    vipConfigs: List<VipConfig>,
    gameConfigs: List<GameConfig>,
    onBack: () -> Unit,
    onOpenApplicationForm: (UserRole) -> Unit,
    onReviewApplication: (RoleApplication, Boolean, String) -> Unit,
    onAppointRole: (UserProfile, UserRole) -> Unit,
    onSuperAdminAdjustUser: (UserProfile, Long, Long, Boolean) -> Unit,
    onToggleBlockUser: (UserProfile, Boolean) -> Unit,
    onCreateGift: (nameEn: String, nameBn: String, emoji: String, cost: Long, vipReq: Long) -> Unit,
    onSaveVip: (VipConfig) -> Unit,
    onSaveGame: (String, GameConfig) -> Unit,
    onRegisterAgency: (name: String, region: String) -> Unit,
    onRegisterHost: (Agency, UserProfile, RoomCategory) -> Unit,
    onSelectAgency: (String) -> Unit,
    onEndRoom: (String) -> Unit,
    onResolveReport: (String, String) -> Unit,
) {
    BackHandler { onBack() }

    val lang = LocalAppLanguage.current
    val myRole = if (isOwner) UserRole.SUPER_ADMIN else (profile?.parsedRole ?: UserRole.USER)
    val hasAccess = when (dashboardRole) {
        UserRole.SUPER_ADMIN -> isOwner || myRole == UserRole.SUPER_ADMIN
        UserRole.ADMIN -> isOwner || myRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN)
        UserRole.BD_MANAGER -> isOwner || myRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.BD_MANAGER)
        UserRole.VD_MANAGER -> isOwner || myRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.VD_MANAGER)
        UserRole.AGENCY_MANAGER -> isOwner || myRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.BD_MANAGER, UserRole.AGENCY_MANAGER)
        else -> true
    }

    var giftDialog by remember { mutableStateOf(false) }
    var agencyDialog by remember { mutableStateOf(false) }
    var adjustTarget by remember { mutableStateOf<UserProfile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Surface(color = VelvetSurface, tonalElevation = 4.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("dashboard_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${dashboardRole.badgeEmoji} ${dashboardRole.titleEn} Dashboard", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("${dashboardRole.titleBn} ড্যাশবোর্ড", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                }
                RoleBadge(role = myRole)
            }
        }

        if (!hasAccess) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize().padding(24.dp),
            ) {
                EmptyPartyState(
                    icon = Icons.Filled.Lock,
                    title = tr(lang, "Backend Verification Required", "ব্যাকএন্ড অনুমোদন প্রয়োজন"),
                    subtitle = tr(
                        lang,
                        "Your account role (${myRole.titleEn}) does not have permission for ${dashboardRole.titleEn} Dashboard. Submit an application form for verified approval.",
                        "এই ড্যাশবোর্ডের জন্য ${dashboardRole.titleBn} অনুমোদন প্রয়োজন। আবেদন ফর্ম জমা দিন।"
                    ),
                )
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onOpenApplicationForm(dashboardRole) }) {
                    Text(tr(lang, "Open ${dashboardRole.titleEn} Application Form", "আবেদন ফর্ম খুলুন"))
                }
            }
            return@Column
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Analytics Overview Row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    AnalyticsTile(tr(lang, "Members", "সদস্য"), "${allUsers.size}", NeonCyan, Modifier.weight(1f))
                    AnalyticsTile(tr(lang, "Live Rooms", "রুম"), "${rooms.size}", ElectricMagenta, Modifier.weight(1f))
                    AnalyticsTile(tr(lang, "Agencies", "এজেন্সি"), "${agencies.size}", LiveEmerald, Modifier.weight(1f))
                    AnalyticsTile(tr(lang, "Pending", "পেন্ডিং"), "${pendingApplications.size}", ChampagneGold, Modifier.weight(1f))
                }
            }

            // Quick Actions per Dashboard
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    if (dashboardRole == UserRole.SUPER_ADMIN || dashboardRole == UserRole.ADMIN) {
                        Button(onClick = { giftDialog = true }) { Text(tr(lang, "+ Create Gift", "+ নতুন গিফট")) }
                    }
                    if (dashboardRole == UserRole.BD_MANAGER || dashboardRole == UserRole.AGENCY_MANAGER || dashboardRole == UserRole.SUPER_ADMIN) {
                        Button(
                            onClick = { agencyDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = LiveEmerald),
                        ) { Text(tr(lang, "+ Register Agency", "+ নতুন এজেন্সি"), color = Color(0xFF0A0816)) }
                    }
                }
            }

            // 1. Applications Approval Queue (Super Admin / Admin / BD Manager)
            if (dashboardRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.BD_MANAGER)) {
                val visibleApps = pendingApplications.filter { app ->
                    when (dashboardRole) {
                        UserRole.SUPER_ADMIN -> true
                        UserRole.ADMIN -> app.requestedRole in listOf(UserRole.AGENCY_MANAGER.name)
                        UserRole.BD_MANAGER -> app.requestedRole == UserRole.AGENCY_MANAGER.name
                        else -> false
                    }
                }
                item {
                    SectionTitle(tr(lang, "Pending Role Applications (${visibleApps.size})", "পেন্ডিং আবেদনসমূহ (${visibleApps.size})"), ChampagneGold)
                }
                if (visibleApps.isEmpty()) {
                    item { Text(tr(lang, "No pending applications.", "কোনো পেন্ডিং আবেদন নেই।"), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
                } else {
                    items(visibleApps, key = { it.id }) { app ->
                        val canApproveThis = app.requestedRole != UserRole.SUPER_ADMIN.name || isOwner
                        Surface(color = PlumContainer, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("${app.applicantName} (${app.applicantUniqueId})", color = Color.White, fontWeight = FontWeight.Bold)
                                    RoleBadge(role = app.parsedRequestedRole)
                                }
                                Text("Region: ${app.region} • ${app.experience}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                                Text(app.motivation, color = NeonCyan, style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onReviewApplication(app, true, "Approved") },
                                        enabled = canApproveThis,
                                        colors = ButtonDefaults.buttonColors(containerColor = LiveEmerald),
                                    ) { Text(tr(lang, "Approve", "অনুমোদন"), color = Color(0xFF0A0816)) }
                                    OutlinedButton(onClick = { onReviewApplication(app, false, "Declined") }) {
                                        Text(tr(lang, "Reject", "বাতিল"), color = ElectricMagenta)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Super Admin / Admin User Control
            if (dashboardRole == UserRole.SUPER_ADMIN || dashboardRole == UserRole.ADMIN) {
                item {
                    SectionTitle(tr(lang, "User Management (${allUsers.size})", "ইউজার পরিচালনা"), NeonCyan)
                }
                items(allUsers.take(25), key = { "u_${it.userId}" }) { u ->
                    Surface(color = PlumContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${u.displayName} (${u.uniqueUserId})", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                    Text("Coins: ${formatCoins(u.coins)} • VIP ${u.vipLevel} • ${u.role}", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                                }
                                VipBadge(level = u.vipLevel)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                                if (dashboardRole == UserRole.SUPER_ADMIN) {
                                    Button(onClick = { adjustTarget = u }) { Text("Coins / VIP / Role") }
                                } else {
                                    OutlinedButton(onClick = { onToggleBlockUser(u, !u.blocked) }) {
                                        Text(if (u.blocked) "Unblock" else "Block", color = ElectricMagenta)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Super Admin VIP & Mini Games Control
            if (dashboardRole == UserRole.SUPER_ADMIN) {
                item { SectionTitle(tr(lang, "VIP Tiers Control", "ভিআইপি কন্ট্রোল"), ChampagneGold) }
                items(vipConfigs, key = { "vip_${it.level}" }) { tier ->
                    Surface(color = PlumContainerHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(12.dp)) {
                            Text("${tier.badgeEmoji} VIP ${tier.level} • ${tier.titleEn} (min ${tier.minCoins})", color = Color.White, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { onSaveVip(tier.copy(active = true)) }) { Text("Sync") }
                        }
                    }
                }
                item { SectionTitle(tr(lang, "Mini Games Control", "মিনি গেম কন্ট্রোল"), RoyalViolet) }
                items(gameConfigs, key = { "g_${it.id}" }) { g ->
                    Surface(color = PlumContainerHigh, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(12.dp)) {
                            Text("${g.nameEn} • Entry ${g.entryCoins} / Max ${g.maxWinCoins}", color = Color.White, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { onSaveGame(g.id.ifBlank { "game_custom" }, g) }) { Text("Save") }
                        }
                    }
                }
            }

            // 4. Live Room Management (VD Manager / Admin / Super Admin)
            if (dashboardRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN, UserRole.VD_MANAGER)) {
                item { SectionTitle(tr(lang, "Live Room & Host Activity (${rooms.size})", "লাইভ রুম ও হোস্ট"), ElectricMagenta) }
                items(rooms, key = { "r_${it.id}" }) { r ->
                    Surface(color = PlumContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.padding(12.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(r.title, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Text("${r.parsedCategory.titleEn} • Host: ${r.hostName} • Listeners: ${r.activeListeners}", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { onEndRoom(r.id) }) {
                                Text(tr(lang, "End", "বন্ধ"), color = ElectricMagenta)
                            }
                        }
                    }
                }
            }

            // 5. Agency System (BD Manager / Agency Manager / Super Admin)
            if (dashboardRole in listOf(UserRole.SUPER_ADMIN, UserRole.BD_MANAGER, UserRole.AGENCY_MANAGER)) {
                item { SectionTitle(tr(lang, "Agencies Directory (${agencies.size})", "এজেন্সি তালিকা"), LiveEmerald) }
                items(agencies, key = { "ag_${it.id}" }) { ag ->
                    Surface(color = PlumContainer, shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, LiveEmerald.copy(alpha = 0.35f)), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(ag.name, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(ag.agencyCode, color = LiveEmerald, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("${ag.region} • Manager: ${ag.managerName} • Hosts: ${ag.hostCount}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onSelectAgency(ag.id) }) { Text(tr(lang, "Load Hosts", "হোস্ট দেখুন")) }
                                val sampleHost = allUsers.firstOrNull { it.userId != profile?.userId }
                                if (sampleHost != null) {
                                    TextButton(onClick = { onRegisterHost(ag, sampleHost, RoomCategory.VOICE) }) {
                                        Text(tr(lang, "+ Add ${sampleHost.displayName.take(8)}", "+ হোস্ট যোগ"))
                                    }
                                }
                            }
                        }
                    }
                }
                if (agencyHosts.isNotEmpty()) {
                    item { SectionTitle(tr(lang, "Registered Agency Hosts", "নিবন্ধিত এজেন্সি হোস্ট"), NeonCyan) }
                    items(agencyHosts, key = { "ah_${it.id}" }) { h ->
                        Surface(color = PlumContainerHigh, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text("${h.displayName} (${h.uniqueUserId}) • ${h.roomType} • ${h.status}", color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }

            // 6. Moderation Reports & Audit Logs (Admin / Super Admin)
            if (dashboardRole in listOf(UserRole.SUPER_ADMIN, UserRole.ADMIN)) {
                item { SectionTitle(tr(lang, "Open Reports (${reports.size})", "ওপেন রিপোর্ট"), ElectricMagenta) }
                items(reports, key = { "rep_${it.id}" }) { rep ->
                    Surface(color = PlumContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${rep.targetType}: ${rep.reason}", color = Color.White, fontWeight = FontWeight.Bold)
                            Text(rep.details.ifBlank { rep.targetId }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onResolveReport(rep.id, "RESOLVED") }) { Text("Resolve") }
                                OutlinedButton(onClick = { onResolveReport(rep.id, "DISMISSED") }) { Text("Dismiss") }
                            }
                        }
                    }
                }

                item { SectionTitle(tr(lang, "Admin Activity Audit Logs", "অ্যাক্টিভিটি লগ"), ChampagneGold) }
                items(logs.take(15), key = { "log_${it.id}" }) { log ->
                    Surface(color = PlumContainerHigh, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${log.action} • ${log.actorRole}", color = ChampagneGold, style = MaterialTheme.typography.labelSmall)
                            Text(log.details, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (giftDialog) {
        var nameEn by remember { mutableStateOf("") }
        var nameBn by remember { mutableStateOf("") }
        var emoji by remember { mutableStateOf("🎁") }
        var cost by remember { mutableStateOf("500") }
        var vip by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { giftDialog = false },
            title = { Text("Create Virtual Gift") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Gift Name (English)") }, singleLine = true)
                    OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("গিফটের নাম (বাংলা)") }, singleLine = true)
                    OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("Emoji") }, singleLine = true)
                    OutlinedTextField(value = cost, onValueChange = { cost = it }, label = { Text("Coin Cost") }, singleLine = true)
                    OutlinedTextField(value = vip, onValueChange = { vip = it }, label = { Text("Min VIP Level") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onCreateGift(nameEn, nameBn, emoji, cost.toLongOrNull() ?: 500L, vip.toLongOrNull() ?: 1L)
                    giftDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { giftDialog = false }) { Text("Cancel") } },
        )
    }

    if (agencyDialog) {
        var name by remember { mutableStateOf("") }
        var region by remember { mutableStateOf("Dhaka, Bangladesh") }
        AlertDialog(
            onDismissRequest = { agencyDialog = false },
            title = { Text("Register New Agency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agency Name") }, singleLine = true)
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text("Region / District") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRegisterAgency(name, region)
                    agencyDialog = false
                }, enabled = name.trim().length >= 2) { Text("Register") }
            },
            dismissButton = { TextButton(onClick = { agencyDialog = false }) { Text("Cancel") } },
        )
    }

    adjustTarget?.let { target ->
        var coinsText by remember { mutableStateOf(target.coins.toString()) }
        var vipText by remember { mutableStateOf(target.vipLevel.toString()) }
        var selectedRole by remember { mutableStateOf(target.parsedRole) }
        AlertDialog(
            onDismissRequest = { adjustTarget = null },
            title = { Text("Super Admin: ${target.displayName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = coinsText, onValueChange = { coinsText = it }, label = { Text("Coins") }, singleLine = true)
                    OutlinedTextField(value = vipText, onValueChange = { vipText = it }, label = { Text("VIP Level (1-10)") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        UserRole.entries.filter { it != UserRole.SUPER_ADMIN || isOwner }.forEach { r ->
                            FilterChip(selected = selectedRole == r, onClick = { selectedRole = r }, label = { Text(r.titleEn) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSuperAdminAdjustUser(target, coinsText.toLongOrNull() ?: target.coins, vipText.toLongOrNull() ?: target.vipLevel, target.blocked)
                    if (selectedRole != target.parsedRole) onAppointRole(target, selectedRole)
                    adjustTarget = null
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { adjustTarget = null }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AnalyticsTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(color = PlumContainer, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, color.copy(alpha = 0.3f)), modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(value, color = color, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(text = text, color = color, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
}
