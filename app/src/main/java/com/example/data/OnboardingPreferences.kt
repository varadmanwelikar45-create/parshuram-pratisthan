package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pratishthan_onboarding_prefs"
)

data class StoredOnboardingProfile(
  val completed: Boolean = false,
  val purposeCode: String? = null,
  val fullName: String = "",
  val mobileNumber: String = "",
  val email: String = "",
  val authMethod: String = "google"
)

class OnboardingPreferences(private val context: Context) {

  private fun completedKey(uid: String) = booleanPreferencesKey("onboarding_completed_$uid")
  private fun purposeKey(uid: String) = stringPreferencesKey("onboarding_purpose_$uid")
  private fun nameKey(uid: String) = stringPreferencesKey("onboarding_name_$uid")
  private fun mobileKey(uid: String) = stringPreferencesKey("onboarding_mobile_$uid")
  private fun emailKey(uid: String) = stringPreferencesKey("onboarding_email_$uid")
  private fun authMethodKey(uid: String) = stringPreferencesKey("onboarding_auth_method_$uid")

  fun observeProfile(uid: String): Flow<StoredOnboardingProfile> {
    return context.onboardingDataStore.data.map { prefs ->
      StoredOnboardingProfile(
        completed = prefs[completedKey(uid)] ?: false,
        purposeCode = prefs[purposeKey(uid)],
        fullName = prefs[nameKey(uid)].orEmpty(),
        mobileNumber = prefs[mobileKey(uid)].orEmpty(),
        email = prefs[emailKey(uid)].orEmpty(),
        authMethod = prefs[authMethodKey(uid)] ?: "google"
      )
    }
  }

  suspend fun saveVerifiedUserDetails(
    uid: String,
    fullName: String,
    mobileNumber: String,
    email: String,
    authMethod: String
  ) {
    context.onboardingDataStore.edit { prefs ->
      if (fullName.isNotBlank()) prefs[nameKey(uid)] = fullName.trim()
      if (mobileNumber.isNotBlank()) prefs[mobileKey(uid)] = mobileNumber.trim()
      if (email.isNotBlank()) prefs[emailKey(uid)] = email.trim()
      prefs[authMethodKey(uid)] = authMethod
    }
  }

  suspend fun completeOnboarding(
    uid: String,
    purposes: Set<OnboardingPurpose>,
    fullName: String,
    mobileNumber: String,
    email: String,
    authMethod: String
  ) {
    context.onboardingDataStore.edit { prefs ->
      prefs[completedKey(uid)] = true
      prefs[purposeKey(uid)] = OnboardingPurpose.serializeSet(purposes)
      if (fullName.isNotBlank()) prefs[nameKey(uid)] = fullName.trim()
      if (mobileNumber.isNotBlank()) prefs[mobileKey(uid)] = mobileNumber.trim()
      if (email.isNotBlank()) prefs[emailKey(uid)] = email.trim()
      prefs[authMethodKey(uid)] = authMethod
    }
  }

  suspend fun clearCompletionFlag(uid: String) {
    context.onboardingDataStore.edit { prefs ->
      prefs[completedKey(uid)] = false
    }
  }
}
