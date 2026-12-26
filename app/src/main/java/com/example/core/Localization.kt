package com.example.core

import androidx.compose.runtime.compositionLocalOf

enum class AppLanguage(val label: String) {
    BILINGUAL("বাংলা + EN"),
    BENGALI("বাংলা"),
    ENGLISH("English"),
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.BILINGUAL }

fun tr(lang: AppLanguage, en: String, bn: String): String = when (lang) {
    AppLanguage.ENGLISH -> en
    AppLanguage.BENGALI -> bn
    AppLanguage.BILINGUAL -> "$bn • $en"
}

fun trShort(lang: AppLanguage, en: String, bn: String): String = when (lang) {
    AppLanguage.ENGLISH -> en
    AppLanguage.BENGALI -> bn
    AppLanguage.BILINGUAL -> bn
}

const val OWNER_EMAIL = "hasansaw.c@gmail.com"
const val OWNER_NAME = "SHANTO"
const val WELCOME_COINS = 10000L
const val DAILY_LOGIN_COINS = 1000L
