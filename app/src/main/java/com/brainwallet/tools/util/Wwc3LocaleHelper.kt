package com.brainwallet.tools.util

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.brainwallet.data.model.Language
import com.brainwallet.data.repository.SettingRepository
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

val LocalLocalizedResources = staticCompositionLocalOf<Resources?> { null }

/**
 * Reliable multi-locale helper for Android 10+ (API 29..36).
 * Preserves Activity identity in Compose while supplying live-updated localized Resources
 * matching [SettingRepository.KEY_LANGUAGE_CODE].
 */
object Wwc3LocaleHelper {
    private val resourceCache = ConcurrentHashMap<String, Resources>()

    fun getSavedLanguage(context: Context): Language {
        val prefsName = "${context.packageName}.prefs"
        val code = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .getString(SettingRepository.KEY_LANGUAGE_CODE, Language.ENGLISH.code)
        return Language.find(code)
    }

    fun createLocalizedConfiguration(baseConfig: Configuration, language: Language): Configuration {
        val locale = language.toLocale()
        return Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    @JvmOverloads
    fun wrapContext(base: Context, language: Language = getSavedLanguage(base)): Context {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        val config = createLocalizedConfiguration(base.resources.configuration, language)
        return base.createConfigurationContext(config)
    }

    fun getLocalizedResources(context: Context, languageCode: String? = null): Resources {
        val lang = if (languageCode.isNullOrBlank()) {
            getSavedLanguage(context)
        } else {
            Language.find(languageCode)
        }
        val appCtx = context.applicationContext ?: context
        val uiNight = appCtx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val cacheKey = "${lang.code}:$uiNight"
        return resourceCache.getOrPut(cacheKey) {
            val config = createLocalizedConfiguration(appCtx.resources.configuration, lang)
            appCtx.createConfigurationContext(config).resources
        }
    }

    @Suppress("DEPRECATION")
    fun applyLocaleInProcess(context: Context, language: Language) {
        val locale = language.toLocale()
        Locale.setDefault(locale)
        val appCtx = context.applicationContext ?: context
        listOf(context, appCtx).distinct().forEach { ctx ->
            val res = ctx.resources
            val config = createLocalizedConfiguration(res.configuration, language)
            res.updateConfiguration(config, res.displayMetrics)
        }
        resourceCache.clear()
    }

    fun getString(
        context: Context,
        @StringRes resId: Int,
        vararg formatArgs: Any
    ): String {
        val res = getLocalizedResources(context)
        return if (formatArgs.isEmpty()) {
            res.getString(resId)
        } else {
            res.getString(resId, *formatArgs)
        }
    }
}

@Composable
@ReadOnlyComposable
fun ww3Str(@StringRes resId: Int, vararg formatArgs: Any): String {
    val localized = LocalLocalizedResources.current
        ?: androidx.compose.ui.platform.LocalContext.current.resources
    return if (formatArgs.isEmpty()) {
        localized.getString(resId)
    } else {
        localized.getString(resId, *formatArgs)
    }
}
