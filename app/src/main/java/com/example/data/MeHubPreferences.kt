package com.example.data

import android.content.Context
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.max

const val VOXPARTY_VERSION_DISPLAY = "v2.1.2.0"
const val DEFAULT_PROFILE_ID = "4682328"
const val DEFAULT_REGION_CODE = "FR"
const val DEFAULT_BIO_SIGNATURE = "Live voice rooms, global vibes & creator rewards."

enum class ProfileGender(val symbol: String, val label: String) {
    FEMALE("♀", "Female"),
    MALE("♂", "Male"),
    NON_BINARY("✦", "Creator"),
}

enum class PasswordStrength(val label: String, val fraction: Float) {
    EMPTY("Enter password", 0f),
    WEAK("Weak", 0.3f),
    FAIR("Fair", 0.62f),
    STRONG("Strong", 1f),
}

data class WallOfFameItem(
    val id: String,
    val title: String,
    val category: String,
    val badgeCode: String,
    val accentHex: Long,
)

data class MeHubSnapshot(
    val gender: ProfileGender = ProfileGender.FEMALE,
    val regionCode: String = DEFAULT_REGION_CODE,
    val cubeLevel: Int = 0,
    val emblemLevel: Int = 0,
    val seasonalThemeIndex: Int = 0,
    val useSystemFilePicker: Boolean = true,
    val hasSecurityCode: Boolean = false,
    val hasVaultPassword: Boolean = false,
    val chatPriceCoins: Long = 100L,
    val wallOfFameItems: List<WallOfFameItem> = emptyList(),
    val albumUris: List<String> = emptyList(),
)

object SecurityUtils {
    fun hashSecret(secret: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest("$salt:$secret".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun evaluatePasswordStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.EMPTY
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return when {
            score >= 4 -> PasswordStrength.STRONG
            score >= 2 -> PasswordStrength.FAIR
            else -> PasswordStrength.WEAK
        }
    }

    fun formatByteSize(bytes: Long): String {
        val safe = max(0L, bytes)
        return when {
            safe < 1024L -> "$safe B"
            safe < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
            safe < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
            else -> String.format(Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
        }
    }

    fun computeCacheSizeBytes(context: Context): Long {
        return dirSize(context.cacheDir) + dirSize(context.codeCacheDir)
    }

    fun clearCacheAndMeasureReclaimed(context: Context): Long {
        val before = computeCacheSizeBytes(context)
        deleteChildrenSafely(context.cacheDir)
        deleteChildrenSafely(context.codeCacheDir)
        val after = computeCacheSizeBytes(context)
        return max(0L, before - after)
    }

    private fun dirSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        var total = 0L
        dir.listFiles()?.forEach { child ->
            total += if (child.isDirectory) dirSize(child) else child.length()
        }
        return total
    }

    private fun deleteChildrenSafely(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            runCatching { child.deleteRecursively() }
        }
    }
}

class MeHubPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("voxparty_me_hub_v1", Context.MODE_PRIVATE)

    private fun key(userId: String, name: String): String =
        "${userId.ifBlank { "default" }}_$name"

    fun load(userId: String): MeHubSnapshot {
        val genderRaw = prefs.getString(key(userId, "gender"), ProfileGender.FEMALE.name)
        val gender = ProfileGender.entries.firstOrNull { it.name == genderRaw } ?: ProfileGender.FEMALE
        val region = prefs.getString(key(userId, "region"), DEFAULT_REGION_CODE)
            .orEmpty().uppercase().take(2).ifBlank { DEFAULT_REGION_CODE }
        val wallRaw = prefs.getString(key(userId, "wall_of_fame"), "").orEmpty()
        val wallItems = wallRaw.split("\n").filter { it.isNotBlank() }.mapNotNull { line ->
            val p = line.split("|")
            if (p.size < 5) null else runCatching {
                WallOfFameItem(p[0], p[1], p[2], p[3], p[4].toLong())
            }.getOrNull()
        }
        val albumRaw = prefs.getString(key(userId, "album_uris"), "").orEmpty()
        val albumUris = albumRaw.split("\n").filter { it.isNotBlank() }

        return MeHubSnapshot(
            gender = gender,
            regionCode = region,
            cubeLevel = prefs.getInt(key(userId, "cube_level"), 0).coerceAtLeast(0),
            emblemLevel = prefs.getInt(key(userId, "emblem_level"), 0).coerceAtLeast(0),
            seasonalThemeIndex = prefs.getInt(key(userId, "season_theme"), 0).coerceIn(0, 2),
            useSystemFilePicker = prefs.getBoolean(key(userId, "use_sys_picker"), true),
            hasSecurityCode = !prefs.getString(key(userId, "sec_code_hash"), null).isNullOrBlank(),
            hasVaultPassword = !prefs.getString(key(userId, "vault_pw_hash"), null).isNullOrBlank(),
            chatPriceCoins = prefs.getLong(key(userId, "chat_price"), 100L).coerceAtLeast(0L),
            wallOfFameItems = wallItems,
            albumUris = albumUris,
        )
    }

    fun updateIdentity(userId: String, gender: ProfileGender, regionCode: String): MeHubSnapshot {
        prefs.edit()
            .putString(key(userId, "gender"), gender.name)
            .putString(key(userId, "region"), regionCode.trim().uppercase().take(2).ifBlank { DEFAULT_REGION_CODE })
            .apply()
        return load(userId)
    }

    fun cycleSeasonalTheme(userId: String): MeHubSnapshot {
        val next = (load(userId).seasonalThemeIndex + 1) % 3
        prefs.edit().putInt(key(userId, "season_theme"), next).apply()
        return load(userId)
    }

    fun setUseSystemFilePicker(userId: String, enabled: Boolean): MeHubSnapshot {
        prefs.edit().putBoolean(key(userId, "use_sys_picker"), enabled).apply()
        return load(userId)
    }

    fun setChatPrice(userId: String, coins: Long): MeHubSnapshot {
        prefs.edit().putLong(key(userId, "chat_price"), coins.coerceIn(0L, 50_000L)).apply()
        return load(userId)
    }

    fun setSecurityCode(userId: String, code: String): MeHubSnapshot {
        val hash = SecurityUtils.hashSecret(code, "sc:$userId")
        prefs.edit().putString(key(userId, "sec_code_hash"), hash).apply()
        return load(userId)
    }

    fun verifySecurityCode(userId: String, code: String): Boolean {
        val stored = prefs.getString(key(userId, "sec_code_hash"), null) ?: return false
        return stored == SecurityUtils.hashSecret(code, "sc:$userId")
    }

    fun setVaultPassword(userId: String, password: String): MeHubSnapshot {
        val hash = SecurityUtils.hashSecret(password, "pw:$userId")
        prefs.edit().putString(key(userId, "vault_pw_hash"), hash).apply()
        return load(userId)
    }

    fun verifyVaultPassword(userId: String, password: String): Boolean {
        val stored = prefs.getString(key(userId, "vault_pw_hash"), null) ?: return false
        return stored == SecurityUtils.hashSecret(password, "pw:$userId")
    }

    fun addWallOfFameSlot(userId: String, item: WallOfFameItem): MeHubSnapshot {
        val current = load(userId).wallOfFameItems.filterNot { it.id == item.id }
        val updated = (listOf(item) + current).take(8)
        val encoded = updated.joinToString("\n") {
            "${it.id}|${it.title.replace("|", "")}|${it.category.replace("|", "")}|${it.badgeCode.replace("|", "")}|${it.accentHex}"
        }
        prefs.edit().putString(key(userId, "wall_of_fame"), encoded).apply()
        return load(userId)
    }

    fun removeWallOfFameSlot(userId: String, id: String): MeHubSnapshot {
        val updated = load(userId).wallOfFameItems.filterNot { it.id == id }
        val encoded = updated.joinToString("\n") {
            "${it.id}|${it.title}|${it.category}|${it.badgeCode}|${it.accentHex}"
        }
        prefs.edit().putString(key(userId, "wall_of_fame"), encoded).apply()
        return load(userId)
    }

    fun addAlbumUri(userId: String, uri: String): MeHubSnapshot {
        val clean = uri.trim()
        if (clean.isBlank()) return load(userId)
        val updated = (listOf(clean) + load(userId).albumUris.filterNot { it == clean }).take(24)
        prefs.edit().putString(key(userId, "album_uris"), updated.joinToString("\n")).apply()
        return load(userId)
    }

    fun removeAlbumUri(userId: String, uri: String): MeHubSnapshot {
        val updated = load(userId).albumUris.filterNot { it == uri }
        prefs.edit().putString(key(userId, "album_uris"), updated.joinToString("\n")).apply()
        return load(userId)
    }
}

fun resolveDisplayNumericId(profile: UserProfile?): String {
    val rawDigits = profile?.uniqueUserId.orEmpty().filter(Char::isDigit)
    return if (rawDigits.length >= 5) rawDigits else DEFAULT_PROFILE_ID
}
