package com.example.canibuy.data

import com.example.canibuy.data.remote.ApiClient
import com.example.canibuy.data.remote.ProfileDto
import com.example.canibuy.data.remote.ProfilePatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The signed-in user's profile and settings on the backend. */
object ProfileRepository {
    private val _profile = MutableStateFlow(RemoteData<ProfileDto>())
    val profile: StateFlow<RemoteData<ProfileDto>> = _profile.asStateFlow()

    suspend fun refresh() = _profile.load { ApiClient.service.profile() }

    suspend fun update(patch: ProfilePatchDto): ProfileDto =
        ApiClient.service.updateProfile(patch).also { saved -> _profile.update { RemoteData(data = saved) } }
}
