package com.example.ui.screens

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.AppLanguage
import com.example.core.InAppUpdateState
import com.example.data.FriendEdge
import com.example.data.PasswordStrength
import com.example.data.SecurityUtils
import com.example.data.UserProfile
import com.example.data.VOXPARTY_VERSION_DISPLAY
import com.example.data.resolveDisplayNumericId
import com.example.ui.components.VoxPartyHexEmblem
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CardBorderBright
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

data class NetworkProbeResult(
    val online: Boolean,
    val transport: String,
    val latencyMs: Long?,
    val statusText: String,
)

private suspend fun runNetworkDiagnosis(context: Context): NetworkProbeResult = withContext(Dispatchers.IO) {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    val network = cm?.activeNetwork
    val caps = network?.let { cm.getNetworkCapabilities(it) }
    val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    val transport = when {
        caps == null -> "Offline"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        else -> "Connected"
    }
    if (!hasInternet) {
        return@withContext NetworkProbeResult(false, transport, null, "No active internet connection detected.")
    }
    var conn: HttpURLConnection? = null
    return@withContext try {
        val start = System.currentTimeMillis()
        conn = (URL("https://www.google.com/generate_204").openConnection() as HttpURLConnection).apply {
            connectTimeout = 4_000
            readTimeout = 4_000
            requestMethod = "GET"
            instanceFollowRedirects = false
        }
        val code = conn.responseCode
        val elapsed = System.currentTimeMillis() - start
        val ok = code in 200..399
        NetworkProbeResult(
            online = ok,
            transport = transport,
            latencyMs = elapsed,
            statusText = if (ok) "Connection healthy (HTTP $code)" else "Reachable with unexpected HTTP $code",
        )
    } catch (e: Exception) {
        NetworkProbeResult(
            online = false,
            transport = transport,
            latencyMs = null,
            statusText = "Probe failed: ${e.javaClass.simpleName}. Check VPN or firewall.",
        )
    } finally {
        conn?.disconnect()
    }
}

@Composable
fun LanguageSelectorDialog(
    current: AppLanguage,
    onDismiss: () -> Unit,
    onApply: (AppLanguage) -> Unit,
) {
    var selected by remember(current) { mutableStateOf(current) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Select Language", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = SurfaceHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MetallicGold.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Live Preview (${selected.code})", color = MetallicGold, style = MaterialTheme.typography.labelSmall)
                        Text(selected.previewGreeting, color = SnowText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
                AppLanguage.entries.forEach { lang ->
                    val isSelected = selected == lang
                    Surface(
                        color = if (isSelected) MetallicGold.copy(alpha = 0.14f) else SurfaceHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSelected) MetallicGold else CardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { selected = lang },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(lang.regionTag, color = ElectricCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                            Text(lang.label, color = SnowText, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MetallicGold, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = { onApply(selected) },
            ) { Text("Apply", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}

@Composable
fun NetworkDiagnosisDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<NetworkProbeResult?>(null) }
    var attempt by remember { mutableIntStateOf(0) }

    LaunchedEffect(attempt) {
        checking = true
        result = runNetworkDiagnosis(context)
        checking = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        icon = { Icon(Icons.Filled.NetworkCheck, contentDescription = null, tint = ElectricCyan) },
        title = { Text("Network Diagnosis", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                if (checking) {
                    CircularProgressIndicator(color = ElectricCyan, modifier = Modifier.size(36.dp))
                    Text("Checking transport & HTTPS latency...", color = MistText, style = MaterialTheme.typography.bodySmall)
                } else {
                    val r = result
                    if (r != null) {
                        val accent = if (r.online) NeonEmerald else CoralAlert
                        Surface(
                            color = accent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        if (r.online) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (r.online) "Online & Ready" else "Connection Issue", color = accent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(r.statusText, color = SnowText, style = MaterialTheme.typography.bodySmall)
                                Text("Transport: ${r.transport}", color = MistText, style = MaterialTheme.typography.labelSmall)
                                Text("Latency: ${r.latencyMs?.let { "${it} ms" } ?: "—"}", color = MetallicGold, style = MaterialTheme.typography.labelMedium.tabular(), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = { scope.launch { attempt++ } },
                enabled = !checking,
            ) { Text("Retry Check", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = MistText) }
        },
    )
}

@Composable
fun SecurityCodeDialog(
    hasExistingCode: Boolean,
    onVerifyExisting: (String) -> Boolean,
    onSaveNewCode: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentCode by remember { mutableStateOf("") }
    var newCode by remember { mutableStateOf("") }
    var confirmCode by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text(if (hasExistingCode) "Update Security Code" else "Set Security Code", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Protect payouts and sensitive wallet actions with a 4–6 digit code.",
                    color = MistText,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (hasExistingCode) {
                    OutlinedTextField(
                        value = currentCode,
                        onValueChange = { currentCode = it.filter(Char::isDigit).take(6); error = null },
                        label = { Text("Current Code") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(
                    value = newCode,
                    onValueChange = { newCode = it.filter(Char::isDigit).take(6); error = null },
                    label = { Text("New Code (4–6 digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = confirmCode,
                    onValueChange = { confirmCode = it.filter(Char::isDigit).take(6); error = null },
                    label = { Text("Confirm New Code") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Text(error.orEmpty(), color = CoralAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = {
                    when {
                        hasExistingCode && !onVerifyExisting(currentCode) -> error = "Current security code does not match."
                        newCode.length !in 4..6 -> error = "Enter a 4 to 6 digit numeric code."
                        newCode != confirmCode -> error = "Confirmation code does not match."
                        else -> {
                            onSaveNewCode(newCode)
                            onDismiss()
                        }
                    }
                },
            ) { Text("Save Code", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}

@Composable
fun AccountDetailsDialog(
    profile: UserProfile?,
    userEmail: String,
    userId: String,
    onCopyId: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val displayId = remember(profile) { resolveDisplayNumericId(profile) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Account Details", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountDetailRow("Sign-in Provider", "Google Sign-In (Verified)")
                AccountDetailRow("Linked Email", userEmail.ifBlank { "Google Account" })
                AccountDetailRow("Display ID", "ID:$displayId")
                AccountDetailRow("Role", profile?.parsedRole?.titleEn ?: "Member")
                AccountDetailRow("Cloud UID", userId.take(12) + if (userId.length > 12) "…" else "")
                Spacer(Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { onCopyId(displayId) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Copy Display ID", color = MetallicGold) }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = MetallicGold) }
        },
    )
}

@Composable
private fun AccountDetailRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = DimText, style = MaterialTheme.typography.bodySmall)
        Text(value, color = SnowText, style = MaterialTheme.typography.bodySmall.tabular(), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ChangePasswordDialog(
    hasExistingPassword: Boolean,
    onVerifyExisting: (String) -> Boolean,
    onSavePassword: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val strength = remember(newPw) { SecurityUtils.evaluatePasswordStrength(newPw) }
    val strengthColor = when (strength) {
        PasswordStrength.STRONG -> NeonEmerald
        PasswordStrength.FAIR -> MetallicGold
        PasswordStrength.WEAK -> CoralAlert
        PasswordStrength.EMPTY -> DimText
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        icon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MetallicGold) },
        title = { Text("Change Vault Password", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Your sign-in password is managed by Google Account settings. Use this form to set or update your VoxParty local vault password.",
                    color = MistText,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (hasExistingPassword) {
                    OutlinedTextField(
                        value = currentPw,
                        onValueChange = { currentPw = it; error = null },
                        label = { Text("Current Vault Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(
                    value = newPw,
                    onValueChange = { newPw = it; error = null },
                    label = { Text("New Password (8+ chars)") },
                    visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showNew = !showNew }) {
                            Icon(if (showNew) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle visibility", tint = MistText)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(
                        progress = { strength.fraction },
                        color = strengthColor,
                        trackColor = SurfaceHigh,
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                    )
                    Text("Strength: ${strength.label}", color = strengthColor, style = MaterialTheme.typography.labelSmall)
                }
                OutlinedTextField(
                    value = confirmPw,
                    onValueChange = { confirmPw = it; error = null },
                    label = { Text("Confirm New Password") },
                    visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showConfirm = !showConfirm }) {
                            Icon(if (showConfirm) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, contentDescription = "Toggle visibility", tint = MistText)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (error != null) {
                    Text(error.orEmpty(), color = CoralAlert, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = {
                    when {
                        hasExistingPassword && !onVerifyExisting(currentPw) -> error = "Current password is incorrect."
                        newPw.length < 8 -> error = "Password must be at least 8 characters."
                        newPw != confirmPw -> error = "Passwords do not match."
                        else -> {
                            onSavePassword(newPw)
                            onDismiss()
                        }
                    }
                },
            ) { Text("Update Password", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}

@Composable
fun ClearCacheConfirmDialog(
    cacheSizeLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Clear App Cache?", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = "This will free temporary files currently occupying $cacheSizeLabel. Your account, coins, and profile settings will not be affected.",
                color = MistText,
                style = MaterialTheme.typography.bodySmall,
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                onClick = onConfirm,
            ) { Text("Clear Cache", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}

@Composable
fun BlacklistDialog(
    blockedEdges: List<FriendEdge>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Blacklist (${blockedEdges.size})", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                if (blockedEdges.isEmpty()) {
                    Text("No blocked accounts. Users you block in Messages or Rooms appear here.", color = MistText, style = MaterialTheme.typography.bodySmall)
                } else {
                    blockedEdges.forEach { edge ->
                        Surface(
                            color = SurfaceHigh,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(10.dp),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CoralAlert.copy(alpha = 0.2f)),
                                ) {
                                    Text(
                                        text = edge.friendName.take(1).uppercase().ifBlank { "U" },
                                        color = CoralAlert,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(edge.friendName.ifBlank { "Member" }, color = SnowText, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("ID:${edge.friendUniqueId.ifBlank { edge.friendId.take(6) }}", color = DimText, style = MaterialTheme.typography.labelSmall.tabular())
                                }
                                OutlinedButton(
                                    onClick = { onUnblock(edge.friendId) },
                                    border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                                ) { Text("Unblock", color = NeonEmerald, style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done", color = MetallicGold) }
        },
    )
}

@Composable
fun AboutUsDialog(
    updateState: InAppUpdateState,
    onCheckForUpdates: () -> Unit,
    onDismiss: () -> Unit,
) {
    val statusText = when (updateState) {
        InAppUpdateState.Idle -> "Tap below to check Google Play for newer versions."
        InAppUpdateState.Checking -> "Checking Google Play..."
        InAppUpdateState.UpToDate -> "You are running the latest version."
        is InAppUpdateState.Available -> "A newer update is ready to install."
        is InAppUpdateState.Downloading -> "Downloading update (${(updateState.progress * 100).toInt()}%)..."
        InAppUpdateState.Downloaded -> "Update ready — restart from the app banner to install."
        is InAppUpdateState.Info -> updateState.message
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VoxPartyHexEmblem(size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("VoxParty", color = SnowText, fontWeight = FontWeight.Bold)
                    Text("About us $VOXPARTY_VERSION_DISPLAY", color = MetallicGold, style = MaterialTheme.typography.labelSmall.tabular())
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "VoxParty blends live voice & video party rooms with bespoke Obsidian & Gold creator monetization, verified gifting, and role-based moderation.",
                    color = MistText,
                    style = MaterialTheme.typography.bodySmall,
                )
                HorizontalDivider(color = CardBorder)
                Text("Version: $VOXPARTY_VERSION_DISPLAY", color = SnowText, style = MaterialTheme.typography.labelMedium.tabular(), fontWeight = FontWeight.SemiBold)
                Text(statusText, color = ElectricCyan, style = MaterialTheme.typography.bodySmall)
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MetallicGold, contentColor = VoidObsidian),
                    onClick = onCheckForUpdates,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Check for Updates", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = MetallicGold) }
        },
    )
}

@Composable
fun UserAgreementDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("User Agreement", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                AgreementSection("1. Acceptance of Terms", "By using VoxParty ($VOXPARTY_VERSION_DISPLAY), you agree to abide by community safety guidelines, applicable local laws, and role-based moderation policies.")
                AgreementSection("2. Virtual Coins & Host Gems", "Virtual coins purchased or earned inside VoxParty convert to Host Gems upon gifting according to your active earning tier. Payouts require KYC verification, minimum thresholds, and a 72-hour anti-fraud review window.")
                AgreementSection("3. Privacy & Media Access", "VoxParty uses zero-permission Android system pickers when you choose photos for your Album. Private chats and blocked lists are protected by authenticated cloud security rules.")
                AgreementSection("4. Account Conduct", "Impersonation, fraudulent transactions, harassment, or automated abuse may result in permanent suspension and forfeiture of pending balances.")
                AgreementSection("5. Updates & Support", "Seamless updates are delivered via Google Play In-App Updates. Contact your regional Country Manager or submit in-app Feedback for assistance.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("I Understand", color = MetallicGold, fontWeight = FontWeight.Bold) }
        },
    )
}

@Composable
private fun AgreementSection(heading: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(heading, color = MetallicGold, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(body, color = MistText, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun SignOutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ElevatedSurface,
        title = { Text("Sign Out?", color = SnowText, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = "Are you sure you want to end your current VoxParty session? You can sign back in anytime with Google.",
                color = MistText,
                style = MaterialTheme.typography.bodySmall,
            )
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = CoralAlert, contentColor = SnowText),
                onClick = onConfirm,
                modifier = Modifier.testTag("confirm_sign_out_button"),
            ) { Text("Sign Out", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = MistText) }
        },
    )
}
