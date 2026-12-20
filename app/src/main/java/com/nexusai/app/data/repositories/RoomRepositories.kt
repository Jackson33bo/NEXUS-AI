package com.nexusai.app.data.repositories

import android.content.Context
import androidx.datastore.preferences.core.PreferencesDataStore
import com.nexusai.app.data.storage.DataStoreProvider
import com.nexusai.app.data.storage.Json
import com.nexusai.app.domain.models.*
import java.io.File

/** Implementación de los repositorios de dominio basada en archivos JSON + DataStore.
 * No requiere Room ni procesamiento de anotaciones. */
class JsonRepositories(
    context: Context,
    private val dataStore: PreferencesDataStore
) {

    private val filesDir: File = context.filesDir
    private val npcsDir = File(filesDir, "npcs")
    private val memoriesDir = File(filesDir, "memories")
    private val modelsDir = File(filesDir, "models")
    private val sessionsDir = File(filesDir, "sessions")
    private val projectsDir = File(filesDir, "projects")
    private val behaviorsDir = File(filesDir, "behaviors")

    init {
        npcsDir.mkdirs()
        memoriesDir.mkdirs()
        modelsDir.mkdirs()
        sessionsDir.mkdirs()
        projectsDir.mkdirs()
        behaviorsDir.mkdirs()
    }

    // --- Npc ---
    fun getAllNpcs(): List<Npc> = npcsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { Npc.fromMap(it) } }
        ?: emptyList()

    fun getNpcById(id: String): Npc? {
        val f = File(npcsDir, "$id.json")
        if (!f.exists()) return null
        return Json.fromMap(f.readText())?.let { Npc.fromMap(it) }
    }

    fun saveNpc(npc: Npc) {
        File(npcsDir, "${npc.id.value}.json").writeText(Json.toJson(npc.toMap()))
    }

    fun deleteNpc(id: String) { File(npcsDir, "$id.json").delete() }

    fun countNpcs(): Int = npcsDir.listFiles()?.size ?: 0

    fun recentNpcs(limit: Int): List<Npc> =
        getAllNpcs().sortedByDescending { it.updatedAt.value.toEpochMilli() }.take(limit)

    fun savePersonality(id: String, personality: Personality) {
        getNpcById(id)?.let { npc ->
            saveNpc(npc.withPersonality(personality))
        }
    }

    fun saveEmotion(id: String, state: EmotionState) {
        getNpcById(id)?.let { npc ->
            saveNpc(npc.withEmotion(state))
        }
    }

    fun saveRelationship(npcId: String, targetId: String, rel: Relationship) {
        getNpcById(npcId)?.let { npc ->
            val updated = npc.withRelationship(targetId, rel)
            saveNpc(updated)
        }
    }

    // --- Memory ---
    fun saveMemory(entry: MemoryEntry) {
        File(memoriesDir, "${entry.id.value}.json").writeText(Json.toJson(entry.toMap()))
    }

    fun getMemoryById(id: String): MemoryEntry? = null

    fun getMemoriesByNpc(npcId: String): List<MemoryEntry> = memoriesDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { MemoryEntry.fromMap(it) } }
        ?.filter { it.npcId.value == npcId }
        ?: emptyList()

    fun getMemoriesByType(npcId: String, type: String): List<MemoryEntry> =
        getMemoriesByNpc(npcId).filter { it.type.name == type }

    fun searchMemories(query: String, npcId: String?, limit: Int): List<MemoryEntry> {
        val all = if (npcId != null) getMemoriesByNpc(npcId) else getAllMemories()
        val lower = query.lowercase()
        return all.filter { it.content.lowercase().contains(lower) }
            .sortedByDescending { it.importance }
            .take(limit)
    }

    private fun getAllMemories(): List<MemoryEntry> = memoriesDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { MemoryEntry.fromMap(it) } }
        ?: emptyList()

    fun deleteMemory(id: String) {
        memoriesDir.listFiles()?.forEach { file ->
            val content = File(file).readText()
            Json.fromMap(content)?.let { map ->
                if (map["id"] == id) file.delete()
            }
        }
    }

    fun consolidateMemories(npcId: String, threshold: Double) {
        getMemoriesByNpc(npcId).forEach { entry ->
            if (entry.importance >= threshold) {
                saveMemory(entry.copy(consolidated = true))
            }
        }
    }

    fun countMemories(): Int = 0

    // --- Model ---
    fun getAllModels(): List<ModelInfo> = modelsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { ModelInfo.fromMap(it) } }
        ?: emptyList()

    fun getModelById(id: String): ModelInfo? {
        val f = File(modelsDir, "$id.json")
        if (!f.exists()) return null
        return Json.fromMap(f.readText())?.let { ModelInfo.fromMap(it) }
    }

    fun saveModel(model: ModelInfo) {
        File(modelsDir, "${model.id.value}.json").writeText(Json.toJson(model.toMap()))
    }

    fun deleteModel(id: String) { File(modelsDir, "$id.json").delete() }

    fun setActiveModel(id: String) {
        File(filesDir, "active_model.txt").writeText(id)
    }

    fun getActiveModel(): ModelInfo? {
        val f = File(filesDir, "active_model.txt")
        if (!f.exists()) return null
        val id = f.readText().trim()
        if (id.isEmpty()) return null
        return getModelById(id)
    }

    // --- Conversation ---
    fun saveSession(session: ConversationSession) {
        File(sessionsDir, "${session.id.value}.json").writeText(Json.toJson(session.toMap()))
    }

    fun getSession(id: String): ConversationSession? {
        val f = File(sessionsDir, "$id.json")
        if (!f.exists()) return null
        return Json.fromMap(f.readText())?.let { ConversationSession.fromMap(it) }
    }

    fun getSessionsForNpc(npcId: String): List<ConversationSession> = sessionsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { ConversationSession.fromMap(it) } }
        ?.filter { it.npcId.value == npcId }
        ?: emptyList()

    fun saveMessage(message: ConversationMessage) {
        val file = File(sessionsDir, "${message.sessionId.value}.json")
        val existing = if (file.exists()) (Json.fromMap(file.readText())?.toMutableMap() ?: mutableMapOf<String, Any?>()) else mutableMapOf<String, Any?>()
        val messages = ((existing["messages"] as? List<*>)?.mapNotNull { (it as? Map<*, *>)?.mapKeys { e -> e.key.toString() } } ?: emptyList()).toMutableList()
        messages.add(message.toMap().mapKeys { e -> e.key.toString() })
        existing["messages"] = messages
        file.writeText(Json.toJson(existing))
    }

    fun getMessages(sessionId: String): List<ConversationMessage> {
        val file = File(sessionsDir, "$sessionId.json")
        if (!file.exists()) return emptyList()
        val map = Json.fromMap(file.readText()) ?: return emptyList()
        return (map["messages"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let { ConversationMessage.fromMap(it.mapKeys { e -> e.key.toString() }) }
        } ?: emptyList()
    }

    fun deleteSession(id: String) { File(sessionsDir, "$id.json").delete() }

    // --- Project ---
    fun getAllProjects(): List<Project> = projectsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { Project.fromMap(it) } }
        ?: emptyList()

    fun getProjectById(id: String): Project? {
        val f = File(projectsDir, "$id.json")
        if (!f.exists()) return null
        return Json.fromMap(f.readText())?.let { Project.fromMap(it) }
    }

    fun saveProject(project: Project) {
        File(projectsDir, "${project.id.value}.json").writeText(Json.toJson(project.toMap()))
    }

    fun deleteProject(id: String) { File(projectsDir, "$id.json").delete() }

    fun exportProjectToZip(project: Project, destination: String): Boolean {
        return try {
            java.util.zip.ZipOutputStream(java.io.FileOutputStream(destination)).use { zos ->
                zos.putNextEntry(java.util.zip.ZipEntry("project.json"))
                zos.write(Json.toJson(project.toMap()).toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun importProjectFromZip(source: String): Project? {
        return try {
            java.util.zip.ZipFile(java.io.File(source)).use { zip ->
                val entry = zip.getEntry("project.json") ?: return@use null
                val input = zip.getInputStream(entry)
                val json = input.bufferedReader().readText()
                Project.fromMap(Json.fromMap(json))
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- Behavior ---
    fun saveBehavior(graph: BehaviorGraph) {
        File(behaviorsDir, "${graph.id}.json").writeText(Json.toJson(graph.toMap()))
    }

    fun getBehaviorById(id: String): BehaviorGraph? {
        val f = File(behaviorsDir, "$id.json")
        if (!f.exists()) return null
        return Json.fromMap(f.readText())?.let { BehaviorGraph.fromMap(it) }
    }

    fun getBehaviorsByNpc(npcId: String): List<BehaviorGraph> = behaviorsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { BehaviorGraph.fromMap(it) } }
        ?.filter { it.npcId == npcId }
        ?: emptyList()

    fun getAllBehaviors(): List<BehaviorGraph> = behaviorsDir.listFiles()
        ?.mapNotNull { Json.fromMap(File(it).readText())?.let { BehaviorGraph.fromMap(it) } }
        ?: emptyList()

    fun deleteBehavior(id: String) { File(behaviorsDir, "$id.json").delete() }
}
