package com.ic.platformer.data.net

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

object ResultsParser {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val nameKeys = listOf("userName", "username", "user_name", "name", "user", "player")
    private val resultKeys = listOf("userResult", "user_result", "result", "score", "value", "points")
    private val projectKeys = listOf("project", "projectName")
    private val dateKeys = listOf(
        "dateTime",
        "date",
        "createdAt",
        "created_at",
        "time",
        "timestamp",
        "created"
    )

    fun parse(body: String): List<ServerResult> {
        val text = body.trim()
        if (text.isEmpty()) return emptyList()
        val root = try {
            json.parseToJsonElement(text)
        } catch (e: Exception) {
            throw ResultsFormatException("Сервер вернул не JSON")
        }
        return fromElement(root)
    }

    private fun fromElement(element: JsonElement): List<ServerResult> = when (element) {
        is JsonArray -> element.mapNotNull { toResult(it) }
        is JsonObject -> {
            val inner = element.values.firstOrNull { it is JsonArray } as? JsonArray
            if (inner != null) inner.mapNotNull { toResult(it) }
            else listOfNotNull(toResult(element))
        }
        is JsonNull -> emptyList()
        is JsonPrimitive -> throw ResultsFormatException("Неожиданный ответ сервера: ${element.content}")
    }


    private fun toResult(element: JsonElement): ServerResult? = when (element) {
        is JsonObject -> {
            val result = pick(element, resultKeys)
            if (result == null) null
            else {
                val rawDate = pick(element, dateKeys)
                val formattedDate = rawDate?.toLongOrNull()?.let {
                    java.text.SimpleDateFormat(
                        "dd.MM.yyyy HH:mm",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(it * 1000L))
                } ?: rawDate

                ServerResult(
                    userName = pick(element, nameKeys),
                    project = pick(element, projectKeys),
                    result = result,
                    date = formattedDate
                )
            }
        }
        is JsonPrimitive -> if (element is JsonNull) null
        else ServerResult(null, null, element.content, null)
        else -> null
    }


    private fun pick(obj: JsonObject, keys: List<String>): String? {
        for (key in keys) {
            val entry = obj.entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: continue
            val value = entry.value
            if (value is JsonPrimitive && value !is JsonNull) return value.content
        }
        return null
    }
}

class ResultsFormatException(message: String) : Exception(message)
