package com.nexusai.app.domain.models

import java.time.Instant

/** Tipo de relación. */
enum class RelationshipType { PLAYER, NPC, GROUP, FACTION }

/** Relación entre un NPC y otra entidad (jugador u otro NPC). */
data class Relationship(
    val targetId: String,
    val type: RelationshipType = RelationshipType.PLAYER,
    /** Confianza: -1.0 (máxima desconfianza) a 1.0 (máxima confianza). */
    val trust: Double = 0.0,
    /** Amistad: 0.0 a 1.0. */
    val friendship: Double = 0.0,
    /** Respeto: 0.0 a 1.0. */
    val respect: Double = 0.0,
    /** Hostilidad: 0.0 a 1.0. */
    val hostility: Double = 0.0,
    /** Familiaridad: 0.0 a 1.0. */
    val familiarity: Double = 0.0,
    val updatedAt: Timestamp = Timestamp.now(),
    val notes: String = ""
) {
    init {
        require(trust in -1.0..1.0)
        require(friendship in 0.0..1.0)
        require(respect in 0.0..1.0)
        require(hostility in 0.0..1.0)
        require(familiarity in 0.0..1.0)
    }

    fun adjustTrust(delta: Double): Relationship =
        copy(trust = (trust + delta).coerceIn(-1.0, 1.0), updatedAt = Timestamp.now())

    fun adjustFriendship(delta: Double): Relationship =
        copy(friendship = (friendship + delta).coerceIn(0.0, 1.0), updatedAt = Timestamp.now())

    fun adjustRespect(delta: Double): Relationship =
        copy(respect = (respect + delta).coerceIn(0.0, 1.0), updatedAt = Timestamp.now())

    fun adjustHostility(delta: Double): Relationship =
        copy(hostility = (hostility + delta).coerceIn(0.0, 1.0), updatedAt = Timestamp.now())

    fun adjustFamiliarity(delta: Double): Relationship =
        copy(familiarity = (familiarity + delta).coerceIn(0.0, 1.0), updatedAt = Timestamp.now())

    fun toMap(): Map<String, Any?> =
        mapOf("targetId" to targetId, "type" to type.name, "trust" to trust, "friendship" to friendship,
            "respect" to respect, "hostility" to hostility, "familiarity" to familiarity,
            "updatedAt" to updatedAt.toIso(), "notes" to notes)

    companion object {
        fun fromMap(map: Map<String, *>): Relationship {
            val type = RelationshipType.valueOf(map["type"]?.toString() ?: "PLAYER")
            return Relationship(
                targetId = map["targetId"]?.toString() ?: "",
                type = type,
                trust = (map["trust"] as? Double) ?: 0.0,
                friendship = (map["friendship"] as? Double) ?: 0.0,
                respect = (map["respect"] as? Double) ?: 0.0,
                hostility = (map["hostility"] as? Double) ?: 0.0,
                familiarity = (map["familiarity"] as? Double) ?: 0.0,
                updatedAt = Timestamp.parse(map["updatedAt"]?.toString() ?: Instant.now().toString()),
                notes = map["notes"]?.toString() ?: ""
            )
        }
    }
}
