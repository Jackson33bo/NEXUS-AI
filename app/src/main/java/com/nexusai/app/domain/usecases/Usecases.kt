package com.nexusai.app.domain.usecases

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

/** Casos de uso de personajes. */
interface NpcUseCases {
    fun createDefault(name: String, profession: String): Npc
    fun save(npc: Npc)
    fun delete(id: String)
    fun getAll(): List<Npc>
    fun getById(id: String): Npc?
    fun updatePersonality(id: String, personality: Personality)
    fun updateEmotion(id: String, state: EmotionState)
    fun adjustRelationship(npcId: String, targetId: String, rel: Relationship)
}

/** Casos de uso de memoria. */
interface MemoryUseCases {
    fun save(entry: MemoryEntry)
    fun getByNpc(npcId: String): List<MemoryEntry>
    fun getByType(npcId: String, type: String): List<MemoryEntry>
    fun search(query: String, npcId: String? = null, limit: Int): List<MemoryEntry>
    fun delete(id: String)
    fun consolidate(npcId: String, threshold: Double)
}

/** Casos de uso de emociones. */
interface EmotionUseCases {
    fun getState(npcId: String): EmotionState?
    fun updateState(npcId: String, state: EmotionState)
    fun decay(npcId: String, factor: Double)
}

/** Casos de uso de relaciones. */
interface RelationshipUseCases {
    fun get(npcId: String, targetId: String): Relationship?
    fun adjustTrust(npcId: String, targetId: String, delta: Double)
    fun adjustFriendship(npcId: String, targetId: String, delta: Double)
    fun adjustRespect(npcId: String, targetId: String, delta: Double)
    fun adjustHostility(npcId: String, targetId: String, delta: Double)
}

/** Casos de uso de conversación. */
interface ConversationUseCases {
    fun createSession(npcId: String, title: String): ConversationSession
    fun sendMessage(sessionId: String, npcId: String, content: String, isPlayer: Boolean): ConversationMessage
    fun getSession(id: String): ConversationSession?
    fun getMessages(sessionId: String): List<ConversationMessage>
    fun getSessionsForNpc(npcId: String): List<ConversationSession>
}

/** Casos de uso de modelos IA. */
interface ModelUseCases {
    fun getAll(): List<ModelInfo>
    fun getById(id: String): ModelInfo?
    fun save(model: ModelInfo)
    fun setActive(id: String)
    fun getActive(): ModelInfo?
}

/** Casos de uso de proyectos. */
interface ProjectUseCases {
    fun create(name: String): Project
    fun save(project: Project)
    fun getAll(): List<Project>
    fun getById(id: String): Project?
    fun exportToZip(project: Project, destination: String): Boolean
    fun importFromZip(source: String): Project?
}

/** Casos de uso de comportamiento. */
interface BehaviorUseCases {
    fun save(graph: BehaviorGraph)
    fun getById(id: String): BehaviorGraph?
    fun getByNpc(npcId: String): List<BehaviorGraph>
    fun getAll(): List<BehaviorGraph>
    fun delete(id: String)
}
