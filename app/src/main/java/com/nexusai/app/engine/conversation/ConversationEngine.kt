package com.nexusai.app.engine.conversation

import com.nexusai.app.domain.models.ConversationMessage
import com.nexusai.app.domain.models.ConversationSession
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.SessionId

/** Motor de conversación: sesiones, mensajes, historial. */
class ConversationEngine {

    private val sessions = mutableMapOf<String, ConversationSession>()
    private val messages = mutableMapOf<String, MutableList<ConversationMessage>>()

    fun createSession(npcId: String, title: String): ConversationSession {
        val id = SessionId.generate()
        val session = ConversationSession(id = id, npcId = com.nexusai.app.domain.models.NpcId(npcId), title = title)
        sessions[id.value] = session
        messages[id.value] = mutableListOf()
        return session
    }

    fun getSession(id: String): ConversationSession? = sessions[id]
    fun getSessionsForNpc(npcId: String): List<ConversationSession> =
        sessions.values.filter { it.npcId.value == npcId }.toList()

    fun saveMessage(npcId: String, playerMessage: String, npcResponse: String) {
        val session = sessions.values.firstOrNull { it.npcId.value == npcId }
            ?: createSession(npcId, "Sesión con $npcId")
        val sid = session.id.value
        messages.getOrPut(sid) { mutableListOf() }
        messages[sid]!!.add(ConversationMessage(
            sessionId = session.id, npcId = com.nexusai.app.domain.models.NpcId(npcId),
            isPlayer = true, content = playerMessage
        ))
        messages[sid]!!.add(ConversationMessage(
            sessionId = session.id, npcId = com.nexusai.app.domain.models.NpcId(npcId),
            isPlayer = false, content = npcResponse
        ))
        sessions[sid] = session.copy(messageCount = messages[sid]!!.size, lastUpdatedAt = com.nexusai.app.domain.models.Timestamp.now())
    }

    fun getMessages(sessionId: String): List<ConversationMessage> =
        messages[sessionId]?.toList() ?: emptyList()

    /** Procesa la respuesta cruda del modelo antes de validar. */
    fun processResponse(raw: String, npc: Npc): String {
        return raw.trim()
    }
}
