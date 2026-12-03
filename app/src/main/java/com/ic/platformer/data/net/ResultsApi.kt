package com.ic.platformer.data.net

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

/**
 * Клиент сервера на Ktor. Два запроса из Postman-коллекции:
 *  - sendResult: POST send-data/  (отправить результат забега)
 *  - getResult:  GET  get-data/   (получить результаты игрока)
 * Функции suspend и Flow: вызывать из корутины. Ktor сам уходит с главного потока.
 */
class ResultsApi(
    private val client: HttpClient = defaultClient(),
    private val baseUrl: String = ApiConfig.BASE_URL,
) {
    /** GET getResult. Возвращает сырой текст ответа и разбирает его в список. */
    suspend fun getResults(userName: String, project: String = ApiConfig.PROJECT): List<ServerResult> {
        val response = client.get(baseUrl + ApiConfig.GET_PATH) {
            parameter("userName", userName)
            parameter("project", project)
        }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) throw ApiException("Сервер ответил ${response.status.value}")
        return ResultsParser.parse(body)
    }

    /** Результаты как Flow: Loading, затем Success или Error. Экран просто подписывается. */
    fun resultsFlow(userName: String, project: String = ApiConfig.PROJECT): Flow<RemoteState<List<ServerResult>>> = flow {
        emit(RemoteState.Loading)
        emit(
            try {
                RemoteState.Success(getResults(userName, project))
            } catch (e: CancellationException) {
                throw e                                       // отмену корутины не глотаем
            } catch (e: Exception) {
                RemoteState.Error(describe(e))
            },
        )
    }

    suspend fun sendResult(userName: String, score: Int, project: String = ApiConfig.PROJECT): Boolean =
        try {
            val response = client.post(baseUrl + ApiConfig.SEND_PATH) {
                contentType(ContentType.Application.Json)
                setBody(SendResultRequest(project = project, userName = userName, userResult = score))
            }
            response.status.isSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }

    fun close() = client.close()

    companion object {
        fun defaultClient(): HttpClient = HttpClient(OkHttp) {
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
            install(HttpTimeout) {
                requestTimeoutMillis = ApiConfig.TIMEOUT_MS
                connectTimeoutMillis = ApiConfig.TIMEOUT_MS
                socketTimeoutMillis = ApiConfig.TIMEOUT_MS
            }
            expectSuccess = false
        }

        fun describe(e: Throwable): String = when (e) {
            is ResultsFormatException -> e.message ?: "Не удалось разобрать ответ"
            is ApiException -> e.message ?: "Ошибка сервера"
            is java.net.UnknownHostException -> "Нет соединения с сервером"
            is io.ktor.client.plugins.HttpRequestTimeoutException -> "Сервер не ответил вовремя"
            else -> "Ошибка сети: ${e.javaClass.simpleName}"
        }
    }
}

class ApiException(message: String) : Exception(message)
