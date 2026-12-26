package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.RoleApplication
import com.example.data.UserProfile
import com.example.data.UserRole
import com.example.ui.components.PrimaryGradientButton
import com.example.ui.components.RoleBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.ElectricMagenta
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.VelvetSurface

@Composable
fun RoleApplicationFormScreen(
    requestedRole: UserRole,
    profile: UserProfile?,
    myApplications: List<RoleApplication>,
    onBack: () -> Unit,
    onSubmit: (agencyName: String, region: String, experience: String, motivation: String, contact: String) -> Unit,
) {
    BackHandler { onBack() }

    val lang = LocalAppLanguage.current
    var agencyName by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("Dhaka, Bangladesh") }
    var experience by remember { mutableStateOf("") }
    var motivation by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }

    val matchingApps = remember(myApplications, requestedRole) {
        myApplications.filter { it.requestedRole == requestedRole.name }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Surface(color = VelvetSurface, tonalElevation = 4.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("app_form_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${requestedRole.badgeEmoji} ${requestedRole.titleEn} Form",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        text = "${requestedRole.titleBn} আবেদন ফর্ম",
                        style = MaterialTheme.typography.bodySmall,
                        color = ChampagneGold,
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Surface(
                    color = PlumContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        RoleBadge(role = requestedRole)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = when (requestedRole) {
                                UserRole.SUPER_ADMIN -> tr(lang, "Only Owner (SHANTO) can approve another Super Admin.", "শুধুমাত্র ওনার (SHANTO) সুপার অ্যাডমিন অনুমোদন করতে পারেন।")
                                UserRole.ADMIN -> tr(lang, "Approved by Super Admin via verified backend rules.", "সুপার অ্যাডমিন ব্যাকএন্ড থেকে অনুমোদন করবেন।")
                                UserRole.BD_MANAGER -> tr(lang, "Manage Bangladesh agencies, hosts & growth reports.", "বাংলাদেশ এজেন্সি, হোস্ট ও রিপোর্ট পরিচালনা করুন।")
                                UserRole.VD_MANAGER -> tr(lang, "Manage Video & Voice party rooms and host activity.", "ভিডিও, ভয়েস রুম এবং হোস্ট অ্যাক্টিভিটি পরিচালনা করুন।")
                                else -> tr(lang, "Register your agency and recruit active party hosts.", "আপনার এজেন্সি খুলুন এবং হোস্ট যুক্ত করুন।")
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            text = "Applicant: ${profile?.displayName.orEmpty()} (${profile?.uniqueUserId.orEmpty()})",
                            color = NeonCyan,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (requestedRole == UserRole.AGENCY_MANAGER || requestedRole == UserRole.BD_MANAGER) {
                        OutlinedTextField(
                            value = agencyName,
                            onValueChange = { agencyName = it },
                            label = { Text(tr(lang, "Agency Name", "এজেন্সির নাম")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text(tr(lang, "City / Region", "শহর / এলাকা")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("app_region_input"),
                    )
                    OutlinedTextField(
                        value = experience,
                        onValueChange = { experience = it },
                        label = { Text(tr(lang, "Relevant Experience", "অভিজ্ঞতা")) },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("app_experience_input"),
                    )
                    OutlinedTextField(
                        value = motivation,
                        onValueChange = { motivation = it },
                        label = { Text(tr(lang, "Why should you be appointed?", "কেন আপনাকে নির্বাচন করা হবে?")) },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("app_motivation_input"),
                    )
                    OutlinedTextField(
                        value = contact,
                        onValueChange = { contact = it },
                        label = { Text(tr(lang, "Contact Handle (Optional)", "যোগাযোগ আইডি")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(6.dp))
                    PrimaryGradientButton(
                        text = tr(lang, "Submit ${requestedRole.titleEn} Application", "আবেদন জমা দিন"),
                        enabled = region.trim().length >= 2 && experience.trim().length >= 4 && motivation.trim().length >= 4,
                        onClick = {
                            onSubmit(agencyName, region, experience, motivation, contact)
                            experience = ""
                            motivation = ""
                        },
                        testTag = "submit_role_application_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            if (matchingApps.isNotEmpty()) {
                item {
                    Text(
                        text = tr(lang, "Your Submitted Applications", "আপনার জমাকৃত আবেদন"),
                        style = MaterialTheme.typography.titleSmall,
                        color = ChampagneGold,
                    )
                }
                items(matchingApps, key = { it.id }) { app ->
                    val statusColor = when (app.status) {
                        "APPROVED" -> LiveEmerald
                        "REJECTED" -> ElectricMagenta
                        else -> ChampagneGold
                    }
                    Surface(
                        color = PlumContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(app.region, color = Color.White, style = MaterialTheme.typography.labelLarge)
                                Text(app.status, color = statusColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(app.experience, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            if (app.reviewNote.isNotBlank()) {
                                Text("Note: ${app.reviewNote}", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
