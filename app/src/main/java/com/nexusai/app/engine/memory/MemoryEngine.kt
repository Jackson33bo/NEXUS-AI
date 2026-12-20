package com.nexusai.app.engine.memory

import com.nexusai.app.domain.models.MemoryEntry
import com.nexusai.app.domain.models.MemoryType
import com.nexusai.app.domain.models.NpcId

/** Motor de memoria persistente: cuatro tipos, consolidación, recuperación selectiva. */
class MemoryEngine {

    private val memories = mutableMapOf<String, MutableList<MemoryEntry>>()

    fun store(npcId: String, entry: MemoryEntry) {
        memories.getOrPut(npcId) { mutableListOf() }.add(entry)
    }

    fun getByNpc(npcId: String): List<MemoryEntry> =
        memories[npcId]?.toList() ?: emptyList()

    fun getByType(npcId: String, type: MemoryType): List<MemoryEntry> =
        memories[npcId]?.filter { it.type == type } ?: emptyList()

    /** Recuperación selectiva: solo recuerdos relevantes, no todo el historial. */
    fun retrieveRelevant(npcId: String, query: String, limit: Int = 5): List<MemoryEntry> {
        val list = memories[npcId] ?: return emptyList()
        val lower = query.lowercase()
        return list.sortedWith(compareBy({ it.importance }, { -it.createdAt.value.toEpochMilli() }))
            .filter { it.content.lowercase().contains(lower) || it.importance >= 0.6 }
            .take(limit)
    }

    fun search(npcId: String, query: String, limit: Int = 20): List<MemoryEntry> =
        retrieveRelevant(npcId, query, limit)

    fun delete(id: String) {
        memories.values.forEach { it.removeIf { it.id.value == id } }
    }

    /** Consolidación: marca recuerdos importantes como consolidados y descarta triviales. */
    fun consolidate(npcId: String, threshold: Double = 0.6) {
        val list = memories[npcId] ?: return
        val updated = list.map { entry ->
            if (entry.importance >= threshold) entry.copy(consolidated = true) else entry
        }
        memories[npcId] = updated.toMutableList()
    }

    fun detectImportantEvent(message: String, response: String): MemoryEntry? {
        val combined = (message + " " + response).lowercase()
        val keywords = listOf("secreto", "traición", "ayuda", "regalo", "promesa", "asesinato", "tesoro", "misión")
        val found = keywords.firstOrNull { combined.contains(it) } ?: return null
        return MemoryEntry(
            id = com.nexusai.app.domain.models.MemoryId.generate(),
            npcId = NpcId("PLAYER"),
            type = MemoryType.EPISODIC,
            content = "Acontecimiento detectado ($found): $message",
            createdAt = com.nexusai.app.domain.models.Timestamp.now(),
            importance = 0.8,
            source = "event_detection"
        )
    }

    fun count(): Int = memories.values.sumOf { it.size }
}
