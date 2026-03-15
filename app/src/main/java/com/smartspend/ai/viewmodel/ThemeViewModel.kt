package com.smartspend.ai.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartspend.ai.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel @Inject constructor(private val prefs: UserPreferences) : ViewModel() {
    val isDarkTheme = prefs.isDarkTheme.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val followSystemTheme = prefs.followSystemTheme.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val isSmsEnabled = prefs.isSmsEnabled.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun toggleTheme(isDark: Boolean) = viewModelScope.launch { 
        prefs.setFollowSystemTheme(false)
        prefs.setDarkTheme(isDark) 
    }
    
    fun setFollowSystemTheme(enabled: Boolean) = viewModelScope.launch {
        prefs.setFollowSystemTheme(enabled)
    }

    fun toggleSms(enabled: Boolean) = viewModelScope.launch { prefs.setSmsEnabled(enabled) }
}
