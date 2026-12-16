package com.example.canibuy.repository

import com.example.canibuy.service.ApiClient
import com.example.canibuy.model.ProfileDto
import com.example.canibuy.model.ProfilePatchDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** The signed-in user's profile and settings on the backend. */
object ProfileRepository {
    private val _profile = MutableStateFlow(RemoteData<ProfileDto>())
    val profile: StateFlow<RemoteData<ProfileDto>> = _profile.asStateFlow()

    fun clear() {
        _profile.value = RemoteData()
        CurrencyRepository.clear()
    }

    suspend fun refresh() {
        _profile.load { ApiClient.service.profile() }
        _profile.value.data?.let { CurrencyRepository.use(it.currency) }
    }

    suspend fun update(patch: ProfilePatchDto): ProfileDto =
        ApiClient.service.updateProfile(patch).also { saved ->
            CurrencyRepository.use(saved.currency)
            _profile.update { RemoteData(data = saved) }
        }
}
