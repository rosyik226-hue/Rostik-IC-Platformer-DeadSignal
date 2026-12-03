package com.ic.platformer.data.net

import kotlinx.serialization.Serializable

@Serializable
data class SendResultRequest(
    val project: String,
    val userName: String,
    val userResult: Int,
)

data class ServerResult(
    val userName: String?,
    val project: String?,
    val result: String,       // число или текст как пришло с сервера
    val date: String?,        // дата, если сервер её присылает
)

sealed interface RemoteState<out T> {
    data object Loading : RemoteState<Nothing>
    data class Success<T>(val data: T) : RemoteState<T>
    data class Error(val message: String) : RemoteState<Nothing>
}
