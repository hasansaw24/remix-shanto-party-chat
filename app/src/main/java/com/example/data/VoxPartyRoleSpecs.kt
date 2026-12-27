package com.example.data

import androidx.compose.ui.graphics.Color

enum class RoleTierGroup(val title: String) {
    ADMIN("Administrative"),
    GROWTH("Growth & Operations"),
    COMMERCE("Commerce"),
    PARTNER("Partner"),
    CREATOR("Creator"),
    PRIVILEGE("Privilege Tier"),
}

/**
 * Policy governing whether a role/tier triggers an animated room entrance banner.
 */
enum class EntryEffectPolicy(val label: String, val triggersBanner: Boolean) {
    YES("Entry Effect: YES", true),
    NO("Entry Effect: NO • Frame & Badge Only", false),
    MOD_NOTICE("Moderation Entry Notice", false),
    STANDARD("Standard Entry", false),
}

/**
 * VoxParty 9-Tier Role Hierarchy (strictly ordered Highest to Lowest Authority).
 * Every role has an animation-supported frame and an animated tag/badge.
 * Internal Firestore RBAC keys stay preserved so existing cloud rules remain intact.
 */
enum class VoxRoleTier(
    val rank: Int,
    val group: RoleTierGroup,
    val displayName: String,
    val badgeCode: String,
    val idPattern: String,
    val frameSpec: String,
    val badgeSpec: String,
    val entryPrivileges: String,
    val entryPolicy: EntryEffectPolicy,
    val entryEffectSummary: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val surfaceTint: Color,
    val isHexFrame: Boolean = false,
    val isAnimatedFrame: Boolean = true,
    val isCoinEdge: Boolean = false,
    val countryScoped: Boolean = false,
) {
    COUNTRY_MANAGER(
        rank = 1,
        group = RoleTierGroup.ADMIN,
        displayName = "Official Country Manager",
        badgeCode = "CM",
        idPattern = "VP-CM-[CC]-001",
        frameSpec = "Animated double-bevel obsidian & imperial gold hex frame with crown filigree",
        badgeSpec = "Animated 'CM' gold shield badge/tag with country flag",
        entryPrivileges = "All regional rooms • Stealth/invisible entry • Mic-lock override",
        entryPolicy = EntryEffectPolicy.YES,
        entryEffectSummary = "Custom animated imperial gold entrance banner",
        primaryColor = Color(0xFFF5C451),
        secondaryColor = Color(0xFFFFE08A),
        surfaceTint = Color(0xFF281E07),
        isHexFrame = true,
        countryScoped = true,
    ),
    ASSISTANT(
        rank = 2,
        group = RoleTierGroup.ADMIN,
        displayName = "Assistant",
        badgeCode = "ASST",
        idPattern = "VP-AS-[CC]-001",
        frameSpec = "Animated brushed champagne-gold glassmorphic frame",
        badgeSpec = "Animated 'ASST' gold-outlined diamond badge/tag",
        entryPrivileges = "Password bypass for ops checks • Discreet entry toggle",
        entryPolicy = EntryEffectPolicy.YES,
        entryEffectSummary = "Executive animated champagne-gold entrance toast",
        primaryColor = Color(0xFFE6C575),
        secondaryColor = Color(0xFFC5A35A),
        surfaceTint = Color(0xFF231D10),
        countryScoped = true,
    ),
    SUPER_ADMIN(
        rank = 3,
        group = RoleTierGroup.ADMIN,
        displayName = "Super Admin",
        badgeCode = "S-ADMIN",
        idPattern = "VP-SA-0001",
        frameSpec = "Animated obsidian & platinum-gold frame with active-mic pulse",
        badgeSpec = "Animated 'S-ADMIN' platinum-gold chevron shield badge/tag",
        entryPrivileges = "Global moderation entry • Lock/kick override • Instant room-ban authority",
        entryPolicy = EntryEffectPolicy.MOD_NOTICE,
        entryEffectSummary = "Global moderation access & active-mic pulse",
        primaryColor = Color(0xFFEDE2C4),
        secondaryColor = Color(0xFFF5C451),
        surfaceTint = Color(0xFF22211C),
    ),
    ADMIN(
        rank = 4,
        group = RoleTierGroup.ADMIN,
        displayName = "Admin",
        badgeCode = "ADMIN",
        idPattern = "VP-AD-0001",
        frameSpec = "Animated obsidian glass frame with silver-steel trim",
        badgeSpec = "Animated 'ADMIN' silver-steel hex badge/tag",
        entryPrivileges = "Bypass for flagged/reported rooms • Moderate entrance notice • Mute/kick controls",
        entryPolicy = EntryEffectPolicy.MOD_NOTICE,
        entryEffectSummary = "Moderate entrance notice for flagged rooms",
        primaryColor = Color(0xFFB8C4D9),
        secondaryColor = Color(0xFF7E8DA6),
        surfaceTint = Color(0xFF1A1F2B),
        isHexFrame = true,
    ),
    BD_LEADER(
        rank = 5,
        group = RoleTierGroup.GROWTH,
        displayName = "BD Leader",
        badgeCode = "BD LEAD",
        idPattern = "VP-BDL-0001",
        frameSpec = "Animated bronze-to-gold gradient vector frame",
        badgeSpec = "Animated 'BD LEAD' bronze-gold wing crest badge/tag",
        entryPrivileges = "Priority entry to managed agencies' rooms • VIP seat visibility",
        entryPolicy = EntryEffectPolicy.STANDARD,
        entryEffectSummary = "Priority agency room access & team tag",
        primaryColor = Color(0xFFE0A458),
        secondaryColor = Color(0xFFF5C451),
        surfaceTint = Color(0xFF261A0E),
    ),
    BD(
        rank = 6,
        group = RoleTierGroup.GROWTH,
        displayName = "BD",
        badgeCode = "BD",
        idPattern = "VP-BD-0001",
        frameSpec = "Animated matte bronze frame with obsidian inner bevel",
        badgeSpec = "Animated 'BD' minimalist bronze circle badge/tag",
        entryPrivileges = "Standard entry with recruitment tag • Fast-track invite to partner host rooms",
        entryPolicy = EntryEffectPolicy.STANDARD,
        entryEffectSummary = "Recruitment tag & fast-track invite",
        primaryColor = Color(0xFFCD7F4A),
        secondaryColor = Color(0xFF9C5E35),
        surfaceTint = Color(0xFF22160F),
    ),
    COIN_SELLER(
        rank = 7,
        group = RoleTierGroup.COMMERCE,
        displayName = "Coin Seller",
        badgeCode = "SELLER",
        idPattern = "VP-CS-0001",
        frameSpec = "Animated obsidian & emerald-gold coin-edge frame",
        badgeSpec = "Animated 'SELLER' verified emerald-gold coin badge/tag",
        entryPrivileges = "Verified seller indicator in room list",
        entryPolicy = EntryEffectPolicy.NO,
        entryEffectSummary = "Frame & badge only (no entrance effect)",
        primaryColor = Color(0xFF00F0B5),
        secondaryColor = Color(0xFFF5C451),
        surfaceTint = Color(0xFF0A241E),
        isCoinEdge = true,
    ),
    AGENCY(
        rank = 8,
        group = RoleTierGroup.PARTNER,
        displayName = "Agency",
        badgeCode = "AGENCY",
        idPattern = "VP-AG-0001",
        frameSpec = "Animated dark slate glassmorphic frame with teal-silver outline",
        badgeSpec = "Animated 'AGENCY' slate-teal emblem badge/tag",
        entryPrivileges = "Direct access to roster hosts' rooms",
        entryPolicy = EntryEffectPolicy.NO,
        entryEffectSummary = "Frame & badge only (no entrance effect)",
        primaryColor = Color(0xFF22D3EE),
        secondaryColor = Color(0xFF94A3B8),
        surfaceTint = Color(0xFF102026),
    ),
    HOST(
        rank = 9,
        group = RoleTierGroup.CREATOR,
        displayName = "Host",
        badgeCode = "HOST",
        idPattern = "VP-H-00001",
        frameSpec = "Animated obsidian glass frame scaling by earning tier (Starter / Host / VIP Pro)",
        badgeSpec = "Animated 'HOST' gold mic badge/tag with multiplier",
        entryPrivileges = "Full owner controls in own rooms • Earning multiplier active",
        entryPolicy = EntryEffectPolicy.NO,
        entryEffectSummary = "Frame & badge only (no entrance effect)",
        primaryColor = Color(0xFFF5C451),
        secondaryColor = Color(0xFF232738),
        surfaceTint = Color(0xFF151824),
    );

    companion object {
        fun fromUserRole(role: UserRole): VoxRoleTier = when (role) {
            UserRole.SUPER_ADMIN -> SUPER_ADMIN
            UserRole.ADMIN -> ADMIN
            UserRole.BD_MANAGER -> BD_LEADER
            UserRole.VD_MANAGER -> ASSISTANT
            UserRole.AGENCY_MANAGER -> AGENCY
            UserRole.HOST -> HOST
            UserRole.USER -> HOST
        }

        fun formatMemberId(tier: VoxRoleTier, rawUniqueId: String?, countryCode: String = "BD"): String {
            val digits = rawUniqueId.orEmpty().filter(Char::isDigit).takeLast(5)
            val seq4 = digits.takeLast(4).padStart(4, '0').ifBlank { "0001" }
            val seq5 = digits.padStart(5, '0').ifBlank { "00001" }
            val cc = countryCode.uppercase().take(2).ifBlank { "BD" }
            return when (tier) {
                COUNTRY_MANAGER -> "VP-CM-$cc-${seq4.takeLast(3)}"
                ASSISTANT -> "VP-AS-$cc-${seq4.takeLast(3)}"
                SUPER_ADMIN -> "VP-SA-$seq4"
                ADMIN -> "VP-AD-$seq4"
                BD_LEADER -> "VP-BDL-$seq4"
                BD -> "VP-BD-$seq4"
                COIN_SELLER -> "VP-CS-$seq4"
                AGENCY -> "VP-AG-$seq4"
                HOST -> "VP-H-$seq5"
            }
        }
    }
}

/**
 * Stackable Non-Admin Privilege Tier: SVIP (Super VIP)
 */
object SvipSpec {
    const val BADGE_CODE = "SVIP"
    const val TITLE = "SVIP (Super VIP)"
    const val SUBTITLE = "Stackable Privilege Tier • Non-Admin"
    const val FRAME_SPEC = "Dual-layer radiating molten-gold aura glassmorphic frame"
    const val BADGE_SPEC = "Animated imperial obsidian & molten-gold winged diamond crest tag"
    const val ENTRY_EFFECT = "Full-screen bespoke vector arrival banner with golden particle ripple & subtle audio chime"
    const val PRIVILEGE_DESC = "Highest spender & loyalty status above VIP • Zero admin authority • Stacks with any role"
    val MoltenGold = Color(0xFFFFCF5C)
    val ImperialAmber = Color(0xFFFFA800)
    val ObsidianCore = Color(0xFF0A0B10)

    fun isSvipUnlocked(profile: UserProfile?): Boolean =
        (profile?.vipLevel ?: 0L) >= 5L || (profile?.coins ?: 0L) >= 50_000L
}

/**
 * Stackable Non-Admin Privilege Tier: VIP
 */
object VipSpec {
    const val TITLE = "VIP Membership"
    const val SUBTITLE = "Stackable Privilege Tier • Non-Admin"
    const val FRAME_SPEC = "Animated obsidian glass frame with champagne-gold accents"
    const val BADGE_SPEC = "Animated brushed gold beveled shield/gem tag with tier numeral"
    const val ENTRY_EFFECT = "Compact animated horizontal entrance ribbon with soft gold shimmer"
    val ChampagneGold = Color(0xFFF5C451)
    val SoftGold = Color(0xFFFFE08A)
    val ObsidianDeep = Color(0xFF0D0F16)

    fun isVipActive(profile: UserProfile?): Boolean =
        (profile?.vipLevel ?: 0L) >= 1L
}

/**
 * Types of animated room entrance banners permitted by VoxParty policy.
 * Coin Seller, Agency, and Host have NO entry effect.
 */
enum class EntryEffectKind {
    COUNTRY_MANAGER,
    ASSISTANT,
    SVIP,
    VIP;

    companion object {
        fun resolveForUser(profile: UserProfile?): EntryEffectKind? {
            if (profile == null) return null
            val tier = VoxRoleTier.fromUserRole(profile.parsedRole)
            return when {
                tier == VoxRoleTier.COUNTRY_MANAGER -> COUNTRY_MANAGER
                tier == VoxRoleTier.ASSISTANT -> ASSISTANT
                SvipSpec.isSvipUnlocked(profile) -> SVIP
                VipSpec.isVipActive(profile) -> VIP
                else -> null
            }
        }
    }
}
