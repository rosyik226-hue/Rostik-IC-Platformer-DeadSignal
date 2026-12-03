package com.ic.platformer.data.net

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object Network {
    val api: ResultsApi by lazy { ResultsApi() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun sendResultAsync(userName: String, score: Int) {
        scope.launch { api.sendResult(userName, score) }
    }
}
