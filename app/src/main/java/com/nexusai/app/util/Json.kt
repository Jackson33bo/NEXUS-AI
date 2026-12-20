package com.nexusai.app.util

/** Utilidad mínima de serialización JSON sin dependencias externas.
 * Usa el API de JSONObject de Android (org.json) disponible en el SDK. */
object Json {
    fun toMap(json: String): Map<String, Any?> {
        return try {
            org.json.JSONObject(json).toMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun toJson(map: Map<String, Any?>): String {
        return org.json.JSONObject(map).toString()
    }

    private fun org.json.JSONObject.toMap(): Map<String, Any?> {
        val result = mutableMapOf<String, Any?>()
        val keys = keys()
        while (keys.hasNext()) {
            val key = keys.next() as String
            result[key] = toValue(get(key))
        }
        return result
    }

    private fun toValue(value: Any): Any {
        return when (value) {
            is org.json.JSONObject -> value.toMap()
            is org.json.JSONArray -> value.map { toValue(it) }
            else -> value
        }
    }
}
