package com.nexusai.app.domain.models

import java.util.UUID
import java.time.Instant

/** Mensaje de una conversación. */
data class ConversationMessage(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: SessionId,
    val npcId: NpcId,
    /** true si el emisor es el jugador, false si es el NPC. */
    val isPlayer: Boolean,
    val content: String,
    val timestamp: Timestamp = Timestamp.now(),
    val metadata: Map<String, Any?> = emptyMap()
) {
    fun toMap(): Map<String, Any?> =
        mapOf("id" to id, "sessionId" to sessionId.value, "npcId" to npcId.value, "isPlayer" to isPlayer,
            "content" to content, "timestamp" to timestamp.toIso(), "metadata" to metadata)

    companion object {
        fun fromMap(map: Map<String, *>): ConversationMessage {
            return ConversationMessage(
                id = map["id"]?.toString() ?: UUID.randomUUID().toString(),
                sessionId = SessionId(map["sessionId"]?.toString() ?: UUID.randomUUID().toString()),
                npcId = NpcId(map["npcId"]?.toString() ?: UUID.randomUUID().toString()),
                isPlayer = (map["isPlayer"] as? Boolean) ?: false,
                content = map["content"]?.toString() ?: "",
                timestamp = Timestamp.parse(map["timestamp"]?.toString() ?: Instant.now().toString()),
                metadata = ((map["metadata"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k, v) -> k.toString() to v }
            )
        }
    }
}

/** Sesión de conversación con un NPC. */
data class ConversationSession(
    val id: SessionId,
    val npcId: NpcId,
    val title: String,
    val createdAt: Timestamp = Timestamp.now(),
    val lastUpdatedAt: Timestamp = Timestamp.now(),
    val messageCount: Int = 0,
    val metadata: Map<String, Any?> = emptyMap()
) {
    fun toMap(): Map<String, Any?> =
        mapOf("id" to id.value, "npcId" to npcId.value, "title" to title, "createdAt" to createdAt.toIso(),
            "lastUpdatedAt" to lastUpdatedAt.toIso(), "messageCount" to messageCount, "metadata" to metadata)

    companion object {
        fun fromMap(map: Map<String, *>): ConversationSession {
            return ConversationSession(
                id = SessionId(map["id"]?.toString() ?: UUID.randomUUID().toString()),
                npcId = NpcId(map["npcId"]?.toString() ?: UUID.randomUUID().toString()),
                title = map["title"]?.toString() ?: "Sesión",
                createdAt = Timestamp.parse(map["createdAt"]?.toString() ?: Instant.now().toString()),
                lastUpdatedAt = Timestamp.parse(map["lastUpdatedAt"]?.toString() ?: Instant.now().toString()),
                messageCount = (map["messageCount"] as? Int) ?: 0,
                metadata = ((map["metadata"] as? Map<*, *>) ?: emptyMap<Any?, Any?>()).entries.associate { (k, v) -> k.toString() to v }
            )
        }
    }
}
