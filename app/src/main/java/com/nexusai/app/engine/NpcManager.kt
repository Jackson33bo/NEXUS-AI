package com.nexusai.app.engine

import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality
import com.nexusai.app.engine.personality.PersonalityEngine

/** Gestor de NPCs: instancia y recupera personajes con su estado persistente. */
class NpcManager(private val personalityEngine: PersonalityEngine) {

    private val npcs = mutableMapOf<String, Npc>()

    fun register(npc: Npc) {
        npcs[npc.id.value] = npc
        personalityEngine.register(npc)
    }

    fun get(id: String): Npc? = npcs[id]
    fun getAll(): List<Npc> = npcs.values.toList()

    fun createDefault(name: String, profession: String): Npc {
        val npc = Npc.createDefault(name, profession)
        register(npc)
        return npc
    }

    fun updatePersonality(id: String, personality: Personality) {
        npcs[id]?.let { npcs[id] = it.withPersonality(personality); personalityEngine.register(npcs[id]!!) }
    }

    fun independentResponses(message: String): Map<String, String> {
        // Cada NPC responde de forma diferente a un mismo mensaje (verificación de personalidad).
        return npcs.mapValues { (_, npc) ->
            val prompt = personalityEngine.buildSystemPrompt(npc.id.value) ?: ""
            "$prompt\nUsuario: $message\nRespuesta:"
        }
    }
}

/** Extensiones de conveniencia para Npc. */
internal fun Npc.withPersonality(p: Personality): Npc =
    copy(personality = p, updatedAt = com.nexusai.app.domain.models.Timestamp.now())
