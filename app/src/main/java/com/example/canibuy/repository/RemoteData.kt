package com.example.canibuy.repository

import com.example.canibuy.service.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import retrofit2.Response

/**
 * Something loaded from the backend. When a reload fails, [data] keeps the last value that
 * loaded, so screens can keep showing it next to the [error].
 */
data class RemoteData<T>(
    val data: T? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/** Runs [load] and stores the result (or the error) in this flow. */
internal suspend fun <T> MutableStateFlow<RemoteData<T>>.load(load: suspend () -> T) {
    update { it.copy(isLoading = true, error = null) }
    runCatching { load() }.fold(
        onSuccess = { value -> update { RemoteData(data = value) } },
        onFailure = { e -> update { it.copy(isLoading = false, error = e.toUserMessage()) } }
    )
}

/** For calls that return Response<Unit> (204 No Content): throws on a non-2xx status. */
internal fun Response<Unit>.orThrow() {
    if (!isSuccessful) throw HttpException(this)
}
