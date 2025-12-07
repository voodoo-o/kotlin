package com.example.alistwithdetails.data.profile

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

@Singleton
class ProfileRepository @Inject constructor(@ApplicationContext private val context: Context) {

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val RESUME_URL = stringPreferencesKey("resume_url")
        val FAVORITE_TIME = stringPreferencesKey("favorite_time") // New key
    }

    val profileFlow: Flow<ProfileData> = context.dataStore.data.map {
        ProfileData(
            fullName = it[Keys.FULL_NAME] ?: "",
            avatarUri = it[Keys.AVATAR_URI] ?: "",
            resumeUrl = it[Keys.RESUME_URL] ?: "",
            favoriteTime = it[Keys.FAVORITE_TIME] ?: "" // Load new field
        )
    }

    suspend fun saveProfile(profileData: ProfileData) {
        context.dataStore.edit {
            it[Keys.FULL_NAME] = profileData.fullName
            it[Keys.AVATAR_URI] = profileData.avatarUri
            it[Keys.RESUME_URL] = profileData.resumeUrl
            it[Keys.FAVORITE_TIME] = profileData.favoriteTime // Save new field
        }
    }
}
