package com.nexusai.app.domain.models

import java.util.UUID
import java.time.Instant

/** Tipo de memoria del sistema de memoria persistente. */
enum class MemoryType(val label: String) {
    EPISODIC("Episódica"),
    SEMANTIC("Semántica"),
    SOCIAL("Social"),
    TEMPORAL("Temporal")
}

/** Un recuerdo individual persistente. */
data class MemoryEntry(
    val id: MemoryId,
    val npcId: NpcId,
    val type: MemoryType,
    val content: String,
    val createdAt: Timestamp,
    /** Importancia del recuerdo: 0.0 (trivial) a 1.0 (crítico). */
    val importance: Double = 0.5,
    /** Confianza en la veracidad del recuerdo: 0.0 a 1.0. */
    val confidence: Double = 1.0,
    val source: String = "conversation",
    val tags: List<String> = emptyList(),
    /** Referencias a otros personajes involucrados. */
    val referencedCharacterIds: List<String> = emptyList(),
    /** Consolidado: true si ha pasado por el proceso de consolidación. */
    val consolidated: Boolean = false
) {
    init {
        require(importance in 0.0..1.0)
        require(confidence in 0.0..1.0)
    }

    fun toMap(): Map<String, Any?> =
        mapOf("id" to id.value, "npcId" to npcId.value, "type" to type.name, "content" to content,
            "createdAt" to createdAt.toIso(), "importance" to importance, "confidence" to confidence,
            "source" to source, "tags" to tags, "referencedCharacterIds" to referencedCharacterIds,
            "consolidated" to consolidated)

    companion object {
        fun fromMap(map: Map<String, *>): MemoryEntry {
            val type = MemoryType.valueOf(map["type"]?.toString() ?: "EPISODIC")
            return MemoryEntry(
                id = MemoryId(map["id"]?.toString() ?: UUID.randomUUID().toString()),
                npcId = NpcId(map["npcId"]?.toString() ?: UUID.randomUUID().toString()),
                type = type,
                content = map["content"]?.toString() ?: "",
                createdAt = Timestamp.parse(map["createdAt"]?.toString() ?: Instant.now().toString()),
                importance = (map["importance"] as? Double) ?: 0.5,
                confidence = (map["confidence"] as? Double) ?: 1.0,
                source = map["source"]?.toString() ?: "conversation",
                tags = (map["tags"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                referencedCharacterIds = (map["referencedCharacterIds"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                consolidated = (map["consolidated"] as? Boolean) ?: false
            )
        }
    }
}
