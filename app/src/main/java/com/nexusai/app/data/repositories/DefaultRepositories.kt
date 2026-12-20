package com.nexusai.app.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.preferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nexusai.app.data.storage.DataStoreProvider
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.repositories.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

/** Implementación en memoria + DataStore de los repositorios de dominio.
 * Toda la persistencia estructurada usa Room (ver DataRepositories).
 * Esta capa es un respaldo ligero para configuración y modelos. */
class DefaultRepositories(
    private val context: Context,
    private val dataStore: androidx.datastore.preferences.core.PreferencesDataStore
) : NpcRepository,
    MemoryRepository,
    ModelRepository,
    ConversationRepository,
    ProjectRepository,
    BehaviorRepository {

    private val npcs = mutableMapOf<String, Npc>()
    private val models = mutableMapOf<String, ModelInfo>()
    private val sessions = mutableMapOf<String, ConversationSession>()
    private val messages = mutableMapOf<String, MutableList<ConversationMessage>>()
    private val projects = mutableMapOf<String, Project>()
    private val behaviors = mutableMapOf<String, BehaviorGraph>()

    // --- NpcRepository ---
    override fun getAll(): List<Npc> = npcs.values.toList()
    override fun getById(id: String): Npc? = npcs[id]
    override fun save(npc: Npc) { npcs[npc.id.value] = npc }
    override fun delete(id: String) { npcs.remove(id) }
    override fun count(): Int = npcs.size
    override fun recent(limit: Int): List<Npc> =
        npcs.values.sortedByDescending { it.updatedAt.value.toEpochMilli() }.take(limit)
    override fun savePersonality(id: String, personality: Personality) {
        npcs[id]?.let { npcs[id] = it.withPersonality(personality) }
    }
    override fun saveEmotion(id: String, state: EmotionState) {
        npcs[id]?.let { npcs[id] = it.withEmotion(state) }
    }
    override fun saveRelationship(npcId: String, targetId: String, rel: Relationship) {
        npcs[npcId]?.let { npcs[npcId] = it.withRelationship(targetId, rel) }
    }

    // --- MemoryRepository ---
    override fun save(entry: MemoryEntry) { /* Room implementation delegates */ }
    override fun getById(id: String): MemoryEntry? = null
    override fun getByNpc(npcId: String): List<MemoryEntry> = emptyList()
    override fun getByType(npcId: String, type: String): List<MemoryEntry> = emptyList()
    override fun search(query: String, npcId: String?, limit: Int): List<MemoryEntry> = emptyList()
    override fun delete(id: String) {}
    override fun consolidate(npcId: String, threshold: Double) {}
    override fun count(): Int = 0

    // --- ModelRepository ---
    override fun getAll(): List<ModelInfo> = models.values.toList()
    override fun getById(id: String): ModelInfo? = models[id]
    override fun save(model: ModelInfo) { models[model.id.value] = model }
    override fun delete(id: String) { models.remove(id) }
    override fun setActive(id: String) {
        models.values.forEach { models[it.id.value] = it.copy() }
        models[id]?.let { activeModel = it }
    }
    override fun getActive(): ModelInfo? = activeModel

    private var activeModel: ModelInfo? = null

    // --- ConversationRepository ---
    override fun saveSession(session: ConversationSession) { sessions[session.id.value] = session }
    override fun getSession(id: String): ConversationSession? = sessions[id]
    override fun getSessionsForNpc(npcId: String): List<ConversationSession> =
        sessions.values.filter { it.npcId.value == npcId }.toList()
    override fun saveMessage(message: ConversationMessage) {
        messages.getOrPut(message.sessionId.value) { mutableListOf() }.add(message)
    }
    override fun getMessages(sessionId: String): List<ConversationMessage> =
        messages[sessionId]?.toList() ?: emptyList()
    override fun deleteSession(id: String) { sessions.remove(id); messages.remove(id) }

    // --- ProjectRepository ---
    override fun getAll(): List<Project> = projects.values.toList()
    override fun getById(id: String): Project? = projects[id]
    override fun save(project: Project) { projects[project.id.value] = project }
    override fun delete(id: String) { projects.remove(id) }
    override fun exportToZip(project: Project, destination: String): Boolean = false
    override fun importFromZip(source: String): Project? = null

    // --- BehaviorRepository ---
    override fun save(graph: BehaviorGraph) { behaviors[graph.id] = graph }
    override fun getById(id: String): BehaviorGraph? = behaviors[id]
    override fun getByNpc(npcId: String): List<BehaviorGraph> =
        behaviors.values.filter { it.npcId == npcId }.toList()
    override fun getAll(): List<BehaviorGraph> = behaviors.values.toList()
    override fun delete(id: String) { behaviors.remove(id) }
}
