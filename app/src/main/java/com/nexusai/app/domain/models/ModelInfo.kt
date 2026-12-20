package com.nexusai.app.domain.models

import java.util.UUID
import java.time.Instant

/** Estado de un modelo de IA local. */
enum class ModelStatus {
    NOT_INSTALLED,
    INSTALLED,
    LOADING,
    READY,
    ERROR,
    INCOMPATIBLE
}

/** Información de un modelo GGUF registrado. */
data class ModelInfo(
    val id: ModelId,
    val name: String,
    val filePath: String,
    val sizeBytes: Long,
    val status: ModelStatus = ModelStatus.NOT_INSTALLED,
    val contextSize: Int = 4096,
    val temperature: Double = 0.7,
    val topP: Double = 0.9,
    val topK: Int = 40,
    val maxTokens: Int = 512,
    val repeatPenalty: Double = 1.1,
    val seed: Long = -1,
    val threads: Int = 4,
    val useMlock: Boolean = false,
    val useMmap: Boolean = true,
    val compatibilityNote: String = "",
    val registeredAt: Timestamp = Timestamp.now(),
    val lastUsedAt: Timestamp? = null
) {
    val sizeMb: Double get() = sizeBytes / (1024.0 * 1024.0)
    val isReady: Boolean get() = status == ModelStatus.READY

    fun toMap(): Map<String, Any?> =
        mapOf("id" to id.value, "name" to name, "filePath" to filePath, "sizeBytes" to sizeBytes,
            "status" to status.name, "contextSize" to contextSize, "temperature" to temperature,
            "topP" to topP, "topK" to topK, "maxTokens" to maxTokens, "repeatPenalty" to repeatPenalty,
            "seed" to seed, "threads" to threads, "useMlock" to useMlock, "useMmap" to useMmap,
            "compatibilityNote" to compatibilityNote, "registeredAt" to registeredAt.toIso(),
            "lastUsedAt" to lastUsedAt?.toIso())

    companion object {
        fun fromMap(map: Map<String, *>): ModelInfo {
            val status = ModelStatus.valueOf(map["status"]?.toString() ?: "NOT_INSTALLED")
            return ModelInfo(
                id = ModelId(map["id"]?.toString() ?: UUID.randomUUID().toString()),
                name = map["name"]?.toString() ?: "",
                filePath = map["filePath"]?.toString() ?: "",
                sizeBytes = (map["sizeBytes"] as? Long) ?: (map["sizeBytes"] as? Int)?.toLong() ?: 0L,
                status = status,
                contextSize = (map["contextSize"] as? Int) ?: 4096,
                temperature = (map["temperature"] as? Double) ?: 0.7,
                topP = (map["topP"] as? Double) ?: 0.9,
                topK = (map["topK"] as? Int) ?: 40,
                maxTokens = (map["maxTokens"] as? Int) ?: 512,
                repeatPenalty = (map["repeatPenalty"] as? Double) ?: 1.1,
                seed = (map["seed"] as? Long) ?: (map["seed"] as? Int)?.toLong() ?: -1L,
                threads = (map["threads"] as? Int) ?: 4,
                useMlock = (map["useMlock"] as? Boolean) ?: false,
                useMmap = (map["useMmap"] as? Boolean) ?: true,
                compatibilityNote = map["compatibilityNote"]?.toString() ?: "",
                registeredAt = Timestamp.parse(map["registeredAt"]?.toString() ?: Instant.now().toString()),
                lastUsedAt = map["lastUsedAt"]?.let { Timestamp.parse(it.toString()) }
            )
        }
    }
}
