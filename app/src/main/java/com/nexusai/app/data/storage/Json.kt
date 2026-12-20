package com.nexusai.app.data.storage

import org.json.JSONArray
import org.json.JSONObject

object Json {
    fun toJson(map: Map<String, Any?>): String = JSONObject(mapToJsonMap(map)).toString()

    fun fromMap(json: String): Map<String, *>? {
        if (json.isBlank()) return null
        return try {
            jsonToMap(JSONObject(json))
        } catch (_: Exception) {
            null
        }
    }

    private fun mapToJsonMap(map: Map<String, Any?>): Map<String, Any?> {
        val out = mutableMapOf<String, Any?>()
        for ((k, v) in map) out[k] = toJsonValue(v)
        return out
    }

    private fun toJsonValue(value: Any?): Any? = when (value) {
        null -> JSONObject.NULL
        is Map<*, *> -> JSONObject(mapToJsonMap(value.entries.associate { (k, v) -> k.toString() to v }))
        is List<*> -> JSONArray(value.map { toJsonValue(it) })
        is Enum<*> -> value.name
        else -> value
    }

    private fun jsonToMap(obj: JSONObject): Map<String, Any?> {
        val map = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = fromJsonValue(obj.get(key))
        }
        return map
    }

    private fun fromJsonValue(value: Any?): Any? = when (value) {
        is JSONObject -> jsonToMap(value)
        is JSONArray -> (0 until value.length()).map { fromJsonValue(value.get(it)) }
        JSONObject.NULL -> null
        else -> value
    }
}
