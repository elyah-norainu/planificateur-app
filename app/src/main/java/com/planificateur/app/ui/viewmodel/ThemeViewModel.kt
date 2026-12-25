package com.planificateur.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.planificateur.app.data.ThemePrefs
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(private val prefs: ThemePrefs) : ViewModel() {
    val dark = prefs.dark
    fun toggle() = prefs.set(!dark.value)
}
