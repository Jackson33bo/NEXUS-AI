package com.nexusai.app.engine.relationship

import com.nexusai.app.domain.models.Relationship
import com.nexusai.app.domain.models.RelationshipType

/** Motor de relaciones entre NPCs, jugador, grupos y facciones. */
class RelationshipEngine {

    private val relationships = mutableMapOf<String, MutableMap<String, Relationship>>() // npcId -> targetId -> rel

    fun getRelationship(npcId: String, targetId: String): Relationship? =
        relationships[npcId]?.get(targetId)

    fun save(npcId: String, targetId: String, rel: Relationship) {
        relationships.getOrPut(npcId) { mutableMapOf() }[targetId] = rel
    }

    fun adjustTrust(npcId: String, targetId: String, delta: Double) {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        save(npcId, targetId, current.adjustTrust(delta))
    }

    fun adjustFriendship(npcId: String, targetId: String, delta: Double) {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        save(npcId, targetId, current.adjustFriendship(delta))
    }

    fun adjustRespect(npcId: String, targetId: String, delta: Double) {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        save(npcId, targetId, current.adjustRespect(delta))
    }

    fun adjustHostility(npcId: String, targetId: String, delta: Double) {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        save(npcId, targetId, current.adjustHostility(delta))
    }

    fun adjustFamiliarity(npcId: String, targetId: String, delta: Double) {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        save(npcId, targetId, current.adjustFamiliarity(delta))
    }

    fun updateAfterInteraction(npcId: String, targetId: String, response: String): Relationship {
        val current = getRelationship(npcId, targetId) ?: Relationship(targetId = targetId)
        val updated = current.adjustFamiliarity(0.01).adjustTrust(0.005)
        save(npcId, targetId, updated)
        return updated
    }

    fun getAllFor(npcId: String): List<Relationship> =
        relationships[npcId]?.values?.toList() ?: emptyList()
}
