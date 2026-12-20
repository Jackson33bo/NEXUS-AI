package com.nexusai.app.engine

import com.nexusai.app.domain.models.EmotionState
import com.nexusai.app.domain.models.MemoryEntry
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality
import com.nexusai.app.domain.models.Relationship
import com.nexusai.app.domain.models.WorldInfo
import com.nexusai.app.engine.context.ContextBuilder
import com.nexusai.app.engine.conversation.ConversationEngine
import com.nexusai.app.engine.emotion.EmotionEngine
import com.nexusai.app.engine.inference.InferenceEngine
import com.nexusai.app.engine.memory.MemoryEngine
import com.nexusai.app.engine.personality.PersonalityEngine
import com.nexusai.app.engine.relationship.RelationshipEngine
import com.nexusai.app.engine.world.WorldEngine

/** Resultado de una conversación procesada por el núcleo. */
data class ConversationResult(
    val npcId: String,
    val response: String,
    val emotionState: EmotionState,
    val relationship: Relationship?,
    val usedMemories: List<MemoryEntry>,
    val contextUsed: String,
    val tokensUsed: Int = 0,
    val timestamp: com.nexusai.app.domain.models.Timestamp = com.nexusai.app.domain.models.Timestamp.now()
)

/** Núcleo central de inteligencia de NEXUS AI. Independiente de la interfaz. */
class NexusCore(
    private val personalityEngine: PersonalityEngine,
    private val memoryEngine: MemoryEngine,
    private val emotionEngine: EmotionEngine,
    private val relationshipEngine: RelationshipEngine,
    private val conversationEngine: ConversationEngine,
    private val worldEngine: WorldEngine,
    private val inferenceEngine: InferenceEngine,
    private val contextBuilder: ContextBuilder,
    private val responseValidator: ResponseValidator
) {

    /** Ejecuta el flujo obligatorio de una conversación. */
    suspend fun processMessage(
        npcId: String,
        playerMessage: String,
        sessionContext: Map<String, Any?> = emptyMap()
    ): ConversationResult {
        // 1. Recibir mensaje (ya recibido)
        // 2. Identificar NPC
        val npc = personalityEngine.getNpc(npcId)
            ?: throw IllegalStateException("NPC no encontrado: $npcId")

        // 3. Cargar personalidad
        val personality = npc.personality

        // 4. Obtener estado emocional
        val emotionState = emotionEngine.getState(npcId)

        // 5. Recuperar relación con el jugador
        val relationship = relationshipEngine.getRelationship(npcId, "PLAYER")

        // 6. Consultar memoria
        val relevantMemories = memoryEngine.retrieveRelevant(npcId, playerMessage, limit = 5)

        // 7. Información del mundo
        val worldInfo = worldEngine.getWorldInfo()

        // 8. Construir contexto
        val context = contextBuilder.build(
            npc = npc,
            personality = personality,
            emotionState = emotionState,
            relationship = relationship,
            memories = relevantMemories,
            worldInfo = worldInfo,
            playerMessage = playerMessage,
            sessionContext = sessionContext
        )

        // 9. Ejecutar modelo local
        val rawResponse: String = inferenceEngine.generateBlocking(context, personality.maxContextTokens)

        // 10. Procesar respuesta
        val processed = conversationEngine.processResponse(rawResponse, npc)

        // 11. Validar formato
        val validated = responseValidator.validate(processed, npc)

        // 12. Detectar acontecimientos importantes
        val important = memoryEngine.detectImportantEvent(playerMessage, validated)

        // 13. Actualizar memoria
        if (important != null) {
            memoryEngine.store(npcId, important)
        }
        memoryEngine.store(npcId, MemoryEntry(
            id = com.nexusai.app.domain.models.MemoryId.generate(),
            npcId = com.nexusai.app.domain.models.NpcId(npcId),
            type = com.nexusai.app.domain.models.MemoryType.EPISODIC,
            content = "Jugador dijo: $playerMessage",
            createdAt = com.nexusai.app.domain.models.Timestamp.now(),
            importance = 0.3,
            source = "conversation"
        ))

        // 14. Actualizar emociones
        val newEmotion = emotionEngine.update(npcId, validated, emotionState)
        emotionEngine.saveState(npcId, newEmotion)

        // 15. Actualizar relaciones
        val newRel = relationshipEngine.updateAfterInteraction(npcId, "PLAYER", validated)
        relationshipEngine.save(npcId, "PLAYER", newRel)

        // 16. Guardar conversación
        conversationEngine.saveMessage(npcId, playerMessage, validated)

        // 17. Entregar respuesta
        return ConversationResult(
            npcId = npcId,
            response = validated,
            emotionState = newEmotion,
            relationship = newRel,
            usedMemories = relevantMemories,
            contextUsed = context,
            tokensUsed = rawResponse.length
        )
    }
}
