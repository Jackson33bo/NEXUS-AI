package com.nexusai.app.domain.models

import java.util.UUID
import java.time.Instant

/** NPC: entidad central del motor. Tiene estado individual y persistente. */
data class Npc(
    val id: NpcId,
    val personality: Personality,
    val createdAt: Timestamp,
    val updatedAt: Timestamp,
    /** Estado emocional actual del NPC. */
    val emotionState: EmotionState = EmotionState.initial(),
    /** Relaciones conocidas por este NPC (clave: id del otro personaje/jugador). */
    val relationships: Map<String, Relationship> = emptyMap(),
    /** Metadatos de ejecución. */
    val metadata: Map<String, Any?> = emptyMap()
) {
    /** Construye una copia con la personalidad actualizada. */
    fun withPersonality(p: Personality): Npc = copy(personality = p, updatedAt = Timestamp.now())

    /** Construye una copia con el estado emocional actualizado. */
    fun withEmotion(state: EmotionState): Npc = copy(emotionState = state, updatedAt = Timestamp.now())

    /** Añade o actualiza una relación. */
    fun withRelationship(key: String, rel: Relationship): Npc =
        copy(relationships = relationships + (key to rel), updatedAt = Timestamp.now())

    fun toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id.value,
            "personality" to personality.toMap(),
            "createdAt" to createdAt.toIso(),
            "updatedAt" to updatedAt.toIso(),
            "emotionState" to emotionState.toMap(),
            "relationships" to relationships.mapValues { it.value.toMap() },
            "metadata" to metadata
        )
    }

    companion object {
        fun fromMap(map: Map<String, *>): Npc {
            val personalityMap = ((map["personality"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k, v) -> k.toString() to v }
            val personality = Personality.fromMap(personalityMap)
            val emotionMap = ((map["emotionState"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k, v) -> k.toString() to v }
            val relsRaw = (map["relationships"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()
            val relationships = relsRaw.entries.associate { (k, v) ->
                val rm = ((v as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k2, v2) -> k2.toString() to v2 }
                k.toString() to Relationship.fromMap(rm)
            }
            val metadata = ((map["metadata"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k, v) -> k.toString() to v }
            return Npc(
                id = NpcId(map["id"]?.toString() ?: UUID.randomUUID().toString()),
                personality = personality,
                createdAt = Timestamp.parse(map["createdAt"]?.toString() ?: Instant.now().toString()),
                updatedAt = Timestamp.parse(map["updatedAt"]?.toString() ?: Instant.now().toString()),
                emotionState = EmotionState.fromMap(emotionMap),
                relationships = relationships,
                metadata = metadata
            )
        }

        fun createDefault(name: String, profession: String): Npc {
            val id = NpcId.generate()
            return Npc(
                id = id,
                personality = Personality(
                    name = name,
                    id = id.value,
                    profession = profession,
                    description = "",
                    biography = "",
                    personalHistory = "",
                    traits = emptyList(),
                    temperament = "",
                    speakingStyle = "",
                    sociability = 0.5,
                    trustBase = 0.5,
                    maxContextTokens = 2048
                ),
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        }
    }
}
