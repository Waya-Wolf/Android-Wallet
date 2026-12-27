package com.brainwallet.data.model

import java.util.Locale

/**
 * Language
 * This enum is not meant to be exhaustive nor alphabetical but
 * subjectively ordered to reflect current usage patterns and current
 * Brainwallet localizations. Will be updated from time to time
 * based on business objectives
 */
enum class Language(
    val code: String,
    val title: String,
    val desc: String,
) {
    ENGLISH("en", "English", "Select language"),
    ROMANIAN("ro", "Română", "Selectați limba"),
    SPANISH("es", "Español", "Seleccione el idioma"),
    INDONESIAN("in", "Indonesia", "Pilih bahasa"),
    ARABIC("ar", "عربي", "اختر اللغة"),
    UKRAINIAN("uk", "Yкраїнський", "Оберіть мову"),
    RUSSIAN("ru", "Pусский", "Выберите язык"),
    PORTUGUESE("pt", "Português", "Selecione o idioma"),
    HINDI("hi", "हिंदी", "भाषा चुने"),
    GERMAN("de", "Deutsch", "Sprache auswählen"),
    PERSIAN("fa", "فارسی", "زبان را انتخاب کنید"),
    PUNJABI("pa", "پنجابی", "زبان دا انتخاب کرو"),
    POLISH("pl", "Polski", "Wybierz język"),
    KOREAN("ko", "한국어", "언어 선택"),
    DUTCH("nl", "Nederlands", "Taal selecteren"),
    THAI("th", "ไทย", "เลือกภาษา"),
    FRENCH("fr", "Français", "Sélectionner la langue"),
    CHINESE_TRADITIONAL("zh-TW", "繁體字", "選擇語言"),
    TURKISH("tr", "Türkçe", "Dil Seçin"),
    JAPANESE("ja", "日本語", "言語を選択する"),
    CHINESE_SIMPLIFIED("zh-CN", "简化字", "选择语言"),
    ITALIAN("it", "Italiano", "Seleziona la lingua"),
    SWEDISH("sv", "Svenska", "Välj språk")
    ;

    companion object {
        fun find(code: String?): Language {
            val normalized = code?.trim()?.lowercase()?.replace('_', '-').orEmpty()
            return when {
                normalized == "id" || normalized == "in" -> INDONESIAN
                normalized == "pt" || normalized == "pt-br" || normalized == "pt-pt" -> PORTUGUESE
                normalized == "zh-hans" || normalized == "zh-cn" -> CHINESE_SIMPLIFIED
                normalized == "zh-hant" || normalized == "zh-tw" -> CHINESE_TRADITIONAL
                else -> entries.find { it.code.equals(normalized, ignoreCase = true) }
                    ?: entries.find { normalized.startsWith("${it.code.lowercase()}-") }
                    ?: ENGLISH
            }
        }
    }

    fun toLocale(): Locale = when (this) {
        PORTUGUESE -> Locale("pt", "BR")
        INDONESIAN -> Locale("in")
        CHINESE_SIMPLIFIED -> Locale("zh", "CN")
        CHINESE_TRADITIONAL -> Locale("zh", "TW")
        else -> {
            val codes = code.split("-")
            if (codes.size == 2) Locale(codes[0], codes[1]) else Locale(codes[0])
        }
    }
}
