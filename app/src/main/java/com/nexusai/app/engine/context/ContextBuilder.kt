package com.nexusai.app.engine.context

import com.nexusai.app.domain.models.EmotionState
import com.nexusai.app.domain.models.MemoryEntry
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality
import com.nexusai.app.domain.models.Relationship
import com.nexusai.app.domain.models.WorldInfo

/** Construye el contexto que se envía al modelo de lenguaje, con límites y recuperación selectiva. */
class ContextBuilder {

    fun build(
        npc: Npc,
        personality: Personality,
        emotionState: EmotionState,
        relationship: Relationship?,
        memories: List<MemoryEntry>,
        worldInfo: WorldInfo,
        playerMessage: String,
        sessionContext: Map<String, Any?>,
        maxTokens: Int? = null
    ): String {
        val sb = StringBuilder()
        sb.append("INSTRUCCIONES DEL SISTEMA:\n")
        sb.append(personality.buildSystemPrompt()).append("\n\n")

        sb.append("ESTADO EMOCIONAL ACTUAL:\n")
        val dominant = emotionState.realDominant()
        sb.append("Dominante: ").append(dominant.label).append(" (")
        sb.append("%.2f".format(emotionState.intensityOf(dominant))).append(")\n")
        emotionState.emotions.forEach { type, value ->
            sb.append("  ").append(type.label).append(": ").append("%.2f".format(value.value)).append("\n")
        }
        sb.append("\n")

        sb.append("RELACIÓN CON EL JUGADOR:\n")
        if (relationship != null) {
            sb.append("Confianza: ").append("%.2f".format(relationship.trust)).append("\n")
            sb.append("Amistad: ").append("%.2f".format(relationship.friendship)).append("\n")
            sb.append("Respeto: ").append("%.2f".format(relationship.respect)).append("\n")
            sb.append("Hostilidad: ").append("%.2f".format(relationship.hostility)).append("\n")
        } else {
            sb.append("Sin relación previa.\n")
        }
        sb.append("\n")

        sb.append("RECUERDOS RELEVANTES:\n")
        if (memories.isEmpty()) {
            sb.append("Sin recuerdos relevantes.\n")
        } else {
            memories.forEach { m ->
                sb.append("- [").append(m.type.label).append("] ").append(m.content).append("\n")
            }
        }
        sb.append("\n")

        sb.append("INFORMACIÓN DEL MUNDO:\n")
        sb.append(worldInfo.name).append(": ").append(worldInfo.description).append("\n")
        if (worldInfo.facts.isNotEmpty()) {
            sb.append("Hechos: ").append(worldInfo.facts.joinToString(", ")).append("\n")
        }
        sb.append("\n")

        sb.append("MENSAJE DEL JUGADOR:\n").append(playerMessage).append("\n\n")
        sb.append("RESPUESTA (en primera persona, coherente con tu identidad):\n")

        return sb.toString()
    }
}
