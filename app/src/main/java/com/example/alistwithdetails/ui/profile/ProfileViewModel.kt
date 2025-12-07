package com.example.alistwithdetails.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alistwithdetails.data.profile.ProfileData
import com.example.alistwithdetails.data.profile.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    val profileState: StateFlow<ProfileData> = repository.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileData("", "", "", "") // Add empty string for new field
    )

    fun saveProfile(
        fullName: String,
        avatarUri: String,
        resumeUrl: String,
        favoriteTime: String // Add new parameter
    ) {
        viewModelScope.launch {
            repository.saveProfile(
                ProfileData(
                    fullName = fullName,
                    avatarUri = avatarUri,
                    resumeUrl = resumeUrl,
                    favoriteTime = favoriteTime // Pass new parameter
                )
            )
        }
    }
}
