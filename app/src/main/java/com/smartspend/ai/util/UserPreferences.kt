package com.smartspend.ai.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    private val DARK_THEME = booleanPreferencesKey("dark_theme")
    private val FOLLOW_SYSTEM_THEME = booleanPreferencesKey("follow_system_theme")
    private val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    private val SMS_ENABLED = booleanPreferencesKey("sms_enabled")
    private val TOTAL_MONTHLY_BUDGET = doublePreferencesKey("total_monthly_budget")

    val isDarkTheme: Flow<Boolean?> = context.dataStore.data.map { it[DARK_THEME] }
    val followSystemTheme: Flow<Boolean> = context.dataStore.data.map { it[FOLLOW_SYSTEM_THEME] ?: true }
    val isOnboardingDone: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_DONE] ?: false }
    val isSmsEnabled: Flow<Boolean> = context.dataStore.data.map { it[SMS_ENABLED] ?: false }
    val totalMonthlyBudget: Flow<Double> = context.dataStore.data.map { it[TOTAL_MONTHLY_BUDGET] ?: 0.0 }

    suspend fun setDarkTheme(value: Boolean) = context.dataStore.edit { it[DARK_THEME] = value }
    suspend fun setFollowSystemTheme(value: Boolean) = context.dataStore.edit { it[FOLLOW_SYSTEM_THEME] = value }
    suspend fun setOnboardingDone(value: Boolean) = context.dataStore.edit { it[ONBOARDING_DONE] = value }
    suspend fun setSmsEnabled(value: Boolean) = context.dataStore.edit { it[SMS_ENABLED] = value }
    suspend fun setTotalMonthlyBudget(value: Double) = context.dataStore.edit { it[TOTAL_MONTHLY_BUDGET] = value }
}
