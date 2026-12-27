package com.example.core

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(
    val label: String,
    val code: String,
    val regionTag: String,
    val previewGreeting: String,
) {
    ENGLISH("English", "EN", "US", "Welcome to VoxParty"),
    FRENCH("Français", "FR", "FR", "Bienvenue sur VoxParty"),
    SPANISH("Español", "ES", "ES", "Bienvenido a VoxParty"),
    ARABIC("العربية", "AR", "AE", "مرحباً بك في VoxParty"),
    BENGALI("বাংলা", "BN", "BD", "VoxParty-তে স্বাগতম"),
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

fun tr(lang: AppLanguage, en: String, @Suppress("UNUSED_PARAMETER") bn: String = ""): String = en

fun trShort(lang: AppLanguage, en: String, @Suppress("UNUSED_PARAMETER") bn: String = ""): String = en

const val OWNER_EMAIL = "hasansaw.c@gmail.com"
const val OWNER_NAME = "SHANTO"
const val WELCOME_COINS = 10000L
const val DAILY_LOGIN_COINS = 1000L
