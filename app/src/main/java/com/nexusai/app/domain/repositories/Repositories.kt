package com.nexusai.app.domain.repositories

import com.nexusai.app.domain.models.BehaviorGraph
import com.nexusai.app.domain.models.ConversationMessage
import com.nexusai.app.domain.models.ConversationSession
import com.nexusai.app.domain.models.EmotionState
import com.nexusai.app.domain.models.MemoryEntry
import com.nexusai.app.domain.models.ModelInfo
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality
import com.nexusai.app.domain.models.Project
import com.nexusai.app.domain.models.Relationship
import kotlinx.coroutines.flow.Flow

/** Repositorio de personajes (NPC). Fuente de verdad del dominio. */
interface NpcRepository {
    fun getAll(): List<Npc>
    fun getById(id: String): Npc?
    fun save(npc: Npc)
    fun delete(id: String)
    fun count(): Int
    fun recent(limit: Int): List<Npc>
    fun savePersonality(id: String, personality: Personality)
    fun saveEmotion(id: String, state: EmotionState)
    fun saveRelationship(npcId: String, targetId: String, rel: Relationship)
}

/** Repositorio de memoria persistente. */
interface MemoryRepository {
    fun save(entry: MemoryEntry)
    fun getById(id: String): MemoryEntry?
    fun getByNpc(npcId: String): List<MemoryEntry>
    fun getByType(npcId: String, type: String): List<MemoryEntry>
    fun search(query: String, npcId: String? = null, limit: Int = 20): List<MemoryEntry>
    fun delete(id: String)
    fun consolidate(npcId: String, threshold: Double)
    fun count(): Int
}

/** Repositorio de modelos de IA local. */
interface ModelRepository {
    fun getAll(): List<ModelInfo>
    fun getById(id: String): ModelInfo?
    fun save(model: ModelInfo)
    fun delete(id: String)
    fun setActive(id: String)
    fun getActive(): ModelInfo?
}

/** Repositorio de sesiones y mensajes de conversación. */
interface ConversationRepository {
    fun saveSession(session: ConversationSession)
    fun getSession(id: String): ConversationSession?
    fun getSessionsForNpc(npcId: String): List<ConversationSession>
    fun saveMessage(message: ConversationMessage)
    fun getMessages(sessionId: String): List<ConversationMessage>
    fun deleteSession(id: String)
}

/** Repositorio de proyectos. */
interface ProjectRepository {
    fun getAll(): List<Project>
    fun getById(id: String): Project?
    fun save(project: Project)
    fun delete(id: String)
    fun exportToZip(project: Project, destination: String): Boolean
    fun importFromZip(source: String): Project?
}

/** Repositorio de gráficos de comportamiento. */
interface BehaviorRepository {
    fun save(graph: BehaviorGraph)
    fun getById(id: String): BehaviorGraph?
    fun getByNpc(npcId: String): List<BehaviorGraph>
    fun getAll(): List<BehaviorGraph>
    fun delete(id: String)
}
