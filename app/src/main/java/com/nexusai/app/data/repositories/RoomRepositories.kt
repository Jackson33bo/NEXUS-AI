package com.nexusai.app.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.PreferencesDataStore
import com.nexusai.app.data.database.AppDatabase
import com.nexusai.app.data.database.EntityMapper
import com.nexusai.app.data.storage.DataStoreProvider
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.repositories.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/** Implementación de los repositorios de dominio basada en Room + DataStore. */
class RoomRepositories(
    context: Context,
    private val dataStore: PreferencesDataStore
) : NpcRepository,
    MemoryRepository,
    ModelRepository,
    ConversationRepository,
    ProjectRepository,
    BehaviorRepository {

    private val db = AppDatabase.getDatabase(context)
    private val executor = Executors.newFixedThreadPool(2)
    private val scope = CoroutineScope(Job() + Dispatchers.IO)

    // --- NpcRepository ---
    override fun getAll(): List<Npc> =
        runBlocking { withContext(Dispatchers.IO) { db.npcDao().getAll().map { it.toDomain() } } }

    override fun getById(id: String): Npc? =
        runBlocking { withContext(Dispatchers.IO) { db.npcDao().getById(id)?.toDomain() } }

    override fun save(npc: Npc) {
        scope.launch { db.npcDao().insert(npc.toEntity()) }
    }

    override fun delete(id: String) {
        scope.launch {
            val entity = db.npcDao().getById(id)
            if (entity != null) db.npcDao().delete(entity)
        }
    }

    override fun count(): Int =
        runBlocking { withContext(Dispatchers.IO) { db.npcDao().count() } }

    override fun recent(limit: Int): List<Npc> =
        getAll().sortedByDescending { it.updatedAt.value.toEpochMilli() }.take(limit)

    override fun savePersonality(id: String, personality: Personality) {
        scope.launch {
            val entity = db.npcDao().getById(id) ?: return@launch
            val updated = entity.copy(
                personalityJson = com.nexusai.app.util.Json.toJson(personality.toMap()),
                updatedAt = com.nexusai.app.domain.models.Timestamp.now().toIso()
            )
            db.npcDao().insert(updated)
        }
    }

    override fun saveEmotion(id: String, state: EmotionState) {
        scope.launch {
            val entity = db.npcDao().getById(id) ?: return@launch
            val updated = entity.copy(
                emotionJson = com.nexusai.app.util.Json.toJson(state.toMap()),
                updatedAt = com.nexusai.app.domain.models.Timestamp.now().toIso()
            )
            db.npcDao().insert(updated)
        }
    }

    override fun saveRelationship(npcId: String, targetId: String, rel: Relationship) {
        scope.launch { db.relationshipDao().insert(rel.toEntity(npcId)) }
    }

    // --- MemoryRepository ---
    override fun save(entry: MemoryEntry) {
        scope.launch { db.memoryDao().insert(entry.toEntity(entry.npcId.value)) }
    }

    override fun getById(id: String): MemoryEntry? = null

    override fun getByNpc(npcId: String): List<MemoryEntry> =
        runBlocking { withContext(Dispatchers.IO) { db.memoryDao().getByNpc(npcId).map { it.toDomain() } } }

    override fun getByType(npcId: String, type: String): List<MemoryEntry> =
        runBlocking { withContext(Dispatchers.IO) { db.memoryDao().getByType(npcId, type).map { it.toDomain() } } }

    override fun search(query: String, npcId: String?, limit: Int): List<MemoryEntry> =
        runBlocking {
            withContext(Dispatchers.IO) {
                val all = if (npcId != null) db.memoryDao().getByNpc(npcId) else emptyList()
                val lower = query.lowercase()
                all.filter { it.content.lowercase().contains(lower) }
                    .sortedByDescending { it.importance }
                    .take(limit)
                    .map { it.toDomain() }
            }
        }

    override fun delete(id: String) {}

    override fun consolidate(npcId: String, threshold: Double) {
        scope.launch { db.memoryDao().consolidate(npcId, threshold) }
    }

    override fun count(): Int = 0

    // --- ModelRepository ---
    override fun getAll(): List<ModelInfo> =
        runBlocking { withContext(Dispatchers.IO) { db.modelDao().getAll().map { it.toDomain() } } }

    override fun getById(id: String): ModelInfo? =
        runBlocking { withContext(Dispatchers.IO) { db.modelDao().getById(id)?.toDomain() } }

    override fun save(model: ModelInfo) {
        scope.launch { db.modelDao().insert(model.toEntity()) }
    }

    override fun delete(id: String) {
        scope.launch {
            val entity = db.modelDao().getById(id)
            if (entity != null) db.modelDao().delete(entity)
        }
    }

    override fun setActive(id: String) {
        scope.launch { DataStoreProvider.saveActiveModelId(dataStore, id) }
    }

    override fun getActive(): ModelInfo? {
        return runBlocking {
            withContext(Dispatchers.IO) {
                DataStoreProvider.readActiveModelId(dataStore).first()?.let { id ->
                    db.modelDao().getById(id)?.toDomain()
                }
            }
        }
    }

    // --- ConversationRepository ---
    override fun saveSession(session: ConversationSession) {
        scope.launch { db.sessionDao().insert(session.toEntity()) }
    }

    override fun getSession(id: String): ConversationSession? =
        runBlocking { withContext(Dispatchers.IO) { db.sessionDao().getById(id)?.toDomain() } }

    override fun getSessionsForNpc(npcId: String): List<ConversationSession> =
        runBlocking { withContext(Dispatchers.IO) { db.sessionDao().getByNpc(npcId).map { it.toDomain() } } }

    override fun saveMessage(message: ConversationMessage) {
        scope.launch { db.messageDao().insert(message.toEntity()) }
    }

    override fun getMessages(sessionId: String): List<ConversationMessage> =
        runBlocking { withContext(Dispatchers.IO) { db.messageDao().getBySession(sessionId).map { it.toDomain() } } }

    override fun deleteSession(id: String) {
        scope.launch {
            val session = db.sessionDao().getById(id)
            if (session != null) {
                db.messageDao().deleteBySession(id)
                db.sessionDao().delete(session)
            }
        }
    }

    // --- ProjectRepository ---
    override fun getAll(): List<Project> =
        runBlocking { withContext(Dispatchers.IO) { db.projectDao().getAll().map { it.toDomain() } } }

    override fun getById(id: String): Project? =
        runBlocking { withContext(Dispatchers.IO) { db.projectDao().getById(id)?.toDomain() } }

    override fun save(project: Project) {
        scope.launch { db.projectDao().insert(project.toEntity()) }
    }

    override fun delete(id: String) {
        scope.launch {
            val entity = db.projectDao().getById(id)
            if (entity != null) db.projectDao().delete(entity)
        }
    }

    override fun exportToZip(project: Project, destination: String): Boolean {
        return try {
            java.util.zip.ZipOutputStream(java.io.FileOutputStream(destination)).use { zos ->
                zos.putNextEntry(java.util.zip.ZipEntry("project.json"))
                zos.write(com.nexusai.app.util.Json.toJson(project.toMap()).toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    override fun importFromZip(source: String): Project? {
        return try {
            java.util.zip.ZipFile(java.io.File(source)).use { zip ->
                val entry = zip.getEntry("project.json") ?: return@use null
                val input = zip.getInputStream(entry)
                val json = input.bufferedReader().readText()
                com.nexusai.app.domain.models.Project.fromMap(com.nexusai.app.util.Json.toMap(json))
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- BehaviorRepository ---
    override fun save(graph: com.nexusai.app.domain.models.BehaviorGraph) {
        scope.launch { db.behaviorDao().insert(graph.toEntity()) }
    }

    override fun getById(id: String): com.nexusai.app.domain.models.BehaviorGraph? =
        runBlocking { withContext(Dispatchers.IO) { db.behaviorDao().getById(id)?.toDomain() } }

    override fun getByNpc(npcId: String): List<com.nexusai.app.domain.models.BehaviorGraph> =
        runBlocking { withContext(Dispatchers.IO) { db.behaviorDao().getByNpc(npcId).map { it.toDomain() } } }

    override fun getAll(): List<com.nexusai.app.domain.models.BehaviorGraph> =
        runBlocking { withContext(Dispatchers.IO) { db.behaviorDao().getAll().map { it.toDomain() } } }

    override fun delete(id: String) {
        scope.launch {
            val entity = db.behaviorDao().getById(id)
            if (entity != null) db.behaviorDao().delete(entity)
        }
    }
}
