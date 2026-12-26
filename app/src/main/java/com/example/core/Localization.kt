package com.example.core

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val label: String) {
    ENGLISH("English"),
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }

fun tr(lang: AppLanguage, en: String, @Suppress("UNUSED_PARAMETER") bn: String = ""): String = en

fun trShort(lang: AppLanguage, en: String, @Suppress("UNUSED_PARAMETER") bn: String = ""): String = en

const val OWNER_EMAIL = "hasansaw.c@gmail.com"
const val OWNER_NAME = "SHANTO"
const val WELCOME_COINS = 10000L
const val DAILY_LOGIN_COINS = 1000L
