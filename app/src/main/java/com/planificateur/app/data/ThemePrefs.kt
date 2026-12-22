package com.planificateur.app.data

import android.content.Context
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/** Mémorise le choix clair / sombre (par défaut : réglage du téléphone). */
@Singleton
class ThemePrefs @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val systemDark =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private val _dark = MutableStateFlow(
        if (prefs.contains("dark")) prefs.getBoolean("dark", systemDark) else systemDark
    )
    val dark: StateFlow<Boolean> = _dark.asStateFlow()

    fun set(value: Boolean) {
        _dark.value = value
        prefs.edit().putBoolean("dark", value).apply()
    }
}
