package com.allient.lipi

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.os.LocaleList
import java.util.Locale

/**
 * The app language (Preferences → Language).
 *
 * Android 13+ (the app's minimum) keeps it as the platform per-app language ([LocaleManager]), the same value as
 * Settings → Apps → Folio → Language. The system applies it to every activity and restarts them when it changes.
 *
 * With no choice ("") Folio follows the system languages: the first one it is translated into, else English
 * ([AppLanguages.resolve]). Android `res/values*` resolve that way by themselves; Compose Multiplatform resources read the
 * JVM default locale instead, so [wrap] also sets [Locale.setDefault] to the resolved language, which keeps the shared
 * screens, date and number formatting in the same language as the rest of the app.
 */
internal object AppLocales {
    /** The chosen language tag, or "" to follow the system. */
    fun choice(context: Context): String = AppLanguages.choice(
        context.getSystemService(LocaleManager::class.java)?.applicationLocales?.toLanguageTags().orEmpty()
    )

    /** Saves [tag] ("" = system) and shows it right away. Call on the main thread. */
    fun choose(activity: Activity, tag: String) {
        val value = AppLanguages.choice(tag)
        if (value == choice(activity)) return
        // The platform stores it and restarts the app's activities in the new language.
        activity.getSystemService(LocaleManager::class.java)?.applicationLocales =
            if (value.isEmpty()) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(value)
    }

    /** For `attachBaseContext`: sets the JVM default locale. */
    fun wrap(base: Context): Context {
        Locale.setDefault(resolved(base))
        return base
    }

    /**
     * Resources in the app language for code without an activity (ViewModels, workers). Unlike [wrap] it changes no
     * global state, so it is safe on any thread.
     */
    fun resources(context: Context): android.content.res.Resources = context.resources

    /** The locale the app shows: the first of the context's locales Folio is translated into, else English. */
    fun resolved(context: Context): Locale {
        val locales = context.resources.configuration.locales
        val all = (0 until locales.size()).map { locales[it] }
        val language = AppLanguages.resolve(all.map { it.toLanguageTag() })
        // Keep the region (es-MX, pt-BR) for dates and numbers when it belongs to the chosen language.
        return all.firstOrNull { it.language == language } ?: Locale.forLanguageTag(language)
    }
}
