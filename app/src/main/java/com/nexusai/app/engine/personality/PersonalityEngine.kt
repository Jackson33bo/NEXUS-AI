package com.nexusai.app.engine.personality

import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality

/** Motor de personalidad: construye instrucciones contextualizadas y asegura coherencia. */
class PersonalityEngine {

    private val npcs = mutableMapOf<String, Npc>()

    fun register(npc: Npc) { npcs[npc.id.value] = npc }
    fun getNpc(id: String): Npc? = npcs[id]
    fun getAll(): List<Npc> = npcs.values.toList()

    fun savePersonality(id: String, personality: Personality) {
        npcs[id]?.let { npcs[id] = it.withPersonality(personality) }
    }

    /** Construye el system prompt de un NPC. */
    fun buildSystemPrompt(npcId: String): String? =
        npcs[npcId]?.personality?.buildSystemPrompt()

    /** Verifica que una respuesta no contradiga hechos conocidos del NPC. */
    fun isConsistent(npcId: String, response: String): Boolean {
        val npc = npcs[npcId] ?: return true
        // Si el NPC tiene límites de conocimiento, no debe mencionarlos abiertamente como desconocidos.
        val limits = npc.personality.knowledgeLimits
        return limits.none { limit ->
            response.contains(limit, ignoreCase = true) && response.contains("no sé", ignoreCase = true)
        }
    }
}

/** Extensiones para construir copias de Npc con personalidad. */
internal fun Npc.withPersonality(p: Personality): Npc =
    copy(personality = p, updatedAt = com.nexusai.app.domain.models.Timestamp.now())
