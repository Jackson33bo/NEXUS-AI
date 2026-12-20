package com.nexusai.app.engine.simulation

import com.nexusai.app.domain.models.Npc
import com.nexusai.app.engine.NexusCore
import com.nexusai.app.engine.memory.MemoryEngine
import com.nexusai.app.engine.relationship.RelationshipEngine

/** Simulación NPC-a-NPC: transferencia de información y memoria individual. */
class NpcSimulation(
    private val core: NexusCore,
    private val memory: MemoryEngine,
    private val relationship: RelationshipEngine
) {

    /** Un NPC le cuenta algo a otro. La información se almacena en la memoria del receptor
     * solo si la relación y la confianza lo permiten (respeto a privacidad). */
    fun shareInformation(
        speakerId: String,
        listenerId: String,
        content: String,
        importance: Double = 0.5,
        secret: Boolean = false
    ): Boolean {
        val speakerRel = relationship.getRelationship(speakerId, listenerId) ?: return false
        val listenerRel = relationship.getRelationship(listenerId, speakerId) ?: return false

        // Si es secreto y hay baja confianza, no se comparte.
        if (secret && speakerRel.trust < 0.4) return false

        memory.store(listenerId, com.nexusai.app.domain.models.MemoryEntry(
            id = com.nexusai.app.domain.models.MemoryId.generate(),
            npcId = com.nexusai.app.domain.models.NpcId(listenerId),
            type = com.nexusai.app.domain.models.MemoryType.SOCIAL,
            content = "De $speakerId: $content",
            createdAt = com.nexusai.app.domain.models.Timestamp.now(),
            importance = importance,
            source = "npc_to_npc",
            referencedCharacterIds = listOf(speakerId)
        ))

        // Aumentar familiaridad entre ambos
        relationship.adjustFamiliarity(speakerId, listenerId, 0.1)
        relationship.adjustFamiliarity(listenerId, speakerId, 0.1)
        return true
    }

    /** Simula un evento compartido entre dos NPCs. */
    fun sharedEvent(npcA: String, npcB: String, event: String, importance: Double = 0.6) {
        memory.store(npcA, com.nexusai.app.domain.models.MemoryEntry(
            id = com.nexusai.app.domain.models.MemoryId.generate(),
            npcId = com.nexusai.app.domain.models.NpcId(npcA),
            type = com.nexusai.app.domain.models.MemoryType.EPISODIC,
            content = event,
            createdAt = com.nexusai.app.domain.models.Timestamp.now(),
            importance = importance,
            source = "shared_event",
            referencedCharacterIds = listOf(npcB)
        ))
        memory.store(npcB, com.nexusai.app.domain.models.MemoryEntry(
            id = com.nexusai.app.domain.models.MemoryId.generate(),
            npcId = com.nexusai.app.domain.models.NpcId(npcB),
            type = com.nexusai.app.domain.models.MemoryType.EPISODIC,
            content = event,
            createdAt = com.nexusai.app.domain.models.Timestamp.now(),
            importance = importance,
            source = "shared_event",
            referencedCharacterIds = listOf(npcA)
        ))
    }
}
