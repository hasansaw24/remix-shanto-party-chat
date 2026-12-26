package com.example.data

object ShantoDefaults {
    val defaultGifts: List<VirtualGift> = listOf(
        VirtualGift(id = "gift_rose", nameEn = "Neon Rose", nameBn = "নিয়ন গোলাপ", emoji = "🌹", coinCost = 50L, category = "CLASSIC", vipRequired = 1L),
        VirtualGift(id = "gift_heart", nameEn = "Party Heart", nameBn = "পার্টি হার্ট", emoji = "💖", coinCost = 100L, category = "CLASSIC", vipRequired = 1L),
        VirtualGift(id = "gift_mic", nameEn = "Gold Mic", nameBn = "গোল্ড মাইক", emoji = "🎤", coinCost = 250L, category = "MUSIC", vipRequired = 1L),
        VirtualGift(id = "gift_cake", nameEn = "Party Cake", nameBn = "পার্টি কেক", emoji = "🎂", coinCost = 350L, category = "CELEBRATION", vipRequired = 1L),
        VirtualGift(id = "gift_fireworks", nameEn = "Fireworks", nameBn = "আতশবাজি", emoji = "🎆", coinCost = 500L, category = "CELEBRATION", vipRequired = 1L),
        VirtualGift(id = "gift_crown", nameEn = "VIP Crown", nameBn = "ভিআইপি মুকুট", emoji = "👑", coinCost = 1000L, category = "VIP", vipRequired = 1L),
        VirtualGift(id = "gift_diamond", nameEn = "Royal Diamond", nameBn = "রয়্যাল ডায়মন্ড", emoji = "💎", coinCost = 2500L, category = "VIP", vipRequired = 2L),
        VirtualGift(id = "gift_castle", nameEn = "Party Palace", nameBn = "পার্টি প্যালেস", emoji = "🏰", coinCost = 5000L, category = "VIP", vipRequired = 3L),
    )

    // Verified official embeddable YouTube video IDs for music / chill / DJ / karaoke search
    val defaultTracks: List<MusicTrack> = listOf(
        MusicTrack(id = "trk_lofi_1", title = "Midnight Party Beat Mix", artist = "ChilledCow Official", youtubeVideoId = "jfKfPfyJRdk", category = MusicCategory.DJ.name),
        MusicTrack(id = "trk_party_1", title = "Synthesizer Night Lounge", artist = "Lofi Synth Live", youtubeVideoId = "4xDzrJKXOOY", category = MusicCategory.DJ.name),
        MusicTrack(id = "trk_karaoke_1", title = "Acoustic Karaoke Jam", artist = "Music Sessions", youtubeVideoId = "5qap5aO4i9A", category = MusicCategory.KARAOKE.name),
        MusicTrack(id = "trk_bangla_1", title = "Dhaka Nights Acoustic", artist = "Studio Session", youtubeVideoId = "DWcJFNfaw9c", category = MusicCategory.BANGLA.name),
        MusicTrack(id = "trk_party_2", title = "Golden Rooftop Chill", artist = "Party Vibes Radio", youtubeVideoId = "rUxyKA_-grg", category = MusicCategory.PARTY.name),
        MusicTrack(id = "trk_karaoke_2", title = "Live Piano Karaoke Ballad", artist = "Sing Along Live", youtubeVideoId = "7NOSDKb0HlU", category = MusicCategory.KARAOKE.name),
    )

    val defaultVipTiers: List<VipConfig> = listOf(
        VipConfig(id = "vip_1", level = 1L, titleEn = "VIP Star", titleBn = "ভিআইপি স্টার", badgeEmoji = "⭐", minCoins = 0L, perks = "Free New User Tier • Gold Frame • VIP Room Entry"),
        VipConfig(id = "vip_2", level = 2L, titleEn = "VIP Royal", titleBn = "ভিআইপি রয়্যাল", badgeEmoji = "💠", minCoins = 25000L, perks = "Neon Cyan Frame • Priority Mic Seat • Royal Gift"),
        VipConfig(id = "vip_3", level = 3L, titleEn = "VIP Legend", titleBn = "ভিআইপি লিজেন্ড", badgeEmoji = "👑", minCoins = 75000L, perks = "Crown Aura Frame • Exclusive Stage Effect • Host Boost"),
        VipConfig(id = "vip_4", level = 4L, titleEn = "VIP Supreme", titleBn = "ভিআইপি সুপ্রিম", badgeEmoji = "🔥", minCoins = 200000L, perks = "Diamond Ring Frame • Custom Room Pin • Owner Honor"),
    )

    val defaultGames: List<GameConfig> = listOf(
        GameConfig(id = "game_spin", nameEn = "Lucky Spin Wheel", nameBn = "লাকি স্পিন হুইল", entryCoins = 100L, maxWinCoins = 1000L),
        GameConfig(id = "game_dice", nameEn = "Dice Party Duel", nameBn = "ডাইস পার্টি ডুয়েল", entryCoins = 150L, maxWinCoins = 450L),
        GameConfig(id = "game_guess", nameEn = "High / Low Blitz", nameBn = "হাই / লো সংখ্যা খেলা", entryCoins = 100L, maxWinCoins = 300L),
    )

    fun extractSafeYoutubeId(input: String): String {
        val trimmed = input.trim()
        val idRegex = Regex("^[a-zA-Z0-9_-]{6,20}$")
        if (idRegex.matches(trimmed)) return trimmed
        val watchRegex = Regex("[?&]v=([a-zA-Z0-9_-]{6,20})")
        watchRegex.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        val shortRegex = Regex("youtu\\.be/([a-zA-Z0-9_-]{6,20})")
        shortRegex.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        val embedRegex = Regex("/embed/([a-zA-Z0-9_-]{6,20})")
        embedRegex.find(trimmed)?.groupValues?.getOrNull(1)?.let { return it }
        return ""
    }
}
