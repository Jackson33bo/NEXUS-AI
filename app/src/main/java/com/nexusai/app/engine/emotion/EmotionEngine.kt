package com.nexusai.app.engine.emotion

import com.nexusai.app.domain.models.EmotionState
import com.nexusai.app.domain.models.EmotionType

/** Motor emocional: estados, transiciones, intensidad, decaimiento. */
class EmotionEngine {

    private val states = mutableMapOf<String, EmotionState>()

    fun getState(npcId: String): EmotionState =
        states[npcId] ?: EmotionState.initial()

    fun saveState(npcId: String, state: EmotionState) { states[npcId] = state }

    /** Aplica una influencia emocional a una emoción concreta. */
    fun influence(npcId: String, type: EmotionType, delta: Double): EmotionState {
        val current = getState(npcId)
        val newState = current.withEmotion(type, (current.intensityOf(type) + delta).coerceIn(0.0, 1.0))
        saveState(npcId, newState)
        return newState
    }

    /** Decaimiento temporal de todas las emociones (factor 0.0-1.0). */
    fun decay(npcId: String, factor: Double): EmotionState {
        val current = getState(npcId)
        val newState = current.decay(factor)
        saveState(npcId, newState)
        return newState
    }

    /** Actualiza emociones basándose en una respuesta validada del NPC. */
    fun update(npcId: String, response: String, previous: EmotionState): EmotionState {
        var state = previous
        val lower = response.lowercase()
        // Heurística simple y determinística ligada al contenido de la respuesta.
        if (lower.contains("gracias") || lower.contains("alegr") || lower.contains("feliz")) {
            state = state.withEmotion(EmotionType.JOY, (state.intensityOf(EmotionType.JOY) + 0.15).coerceIn(0.0, 1.0))
        }
        if (lower.contains("triste") || lower.contains("lamento") || lower.contains("pérdida")) {
            state = state.withEmotion(EmotionType.SADNESS, (state.intensityOf(EmotionType.SADNESS) + 0.15).coerceIn(0.0, 1.0))
        }
        if (lower.contains("enoj") || lower.contains("ira") || lower.contains("molest")) {
            state = state.withEmotion(EmotionType.ANGER, (state.intensityOf(EmotionType.ANGER) + 0.15).coerceIn(0.0, 1.0))
        }
        if (lower.contains("miedo") || lower.contains("temor") || lower.contains("asust")) {
            state = state.withEmotion(EmotionType.FEAR, (state.intensityOf(EmotionType.FEAR) + 0.15).coerceIn(0.0, 1.0))
        }
        if (lower.contains("confío") || lower.contains("confianza") || lower.contains("lealt")) {
            state = state.withEmotion(EmotionType.TRUST, (state.intensityOf(EmotionType.TRUST) + 0.15).coerceIn(0.0, 1.0))
        }
        if (lower.contains("curios") || lower.contains("pregunta") || lower.contains("¿")) {
            state = state.withEmotion(EmotionType.CURIOSITY, (state.intensityOf(EmotionType.CURIOSITY) + 0.15).coerceIn(0.0, 1.0))
        }
        saveState(npcId, state)
        return state
    }
}
