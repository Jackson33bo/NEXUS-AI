package com.nexusai.app.domain.models

import java.time.Instant
import java.util.UUID

/** Identificador único de un NPC dentro de un proyecto. */
data class NpcId(val value: String) {
    override fun toString(): String = value
    companion object {
        fun generate(): NpcId = NpcId(UUID.randomUUID().toString())
    }
}

/** Identificador de una sesión de conversación. */
data class SessionId(val value: String) {
    companion object {
        fun generate(): SessionId = SessionId(UUID.randomUUID().toString())
    }
}

/** Identificador de un recuerdo. */
data class MemoryId(val value: String) {
    companion object {
        fun generate(): MemoryId = MemoryId(UUID.randomUUID().toString())
    }
}

/** Identificador de un modelo de IA local. */
data class ModelId(val value: String) {
    companion object {
        fun generate(): ModelId = ModelId(UUID.randomUUID().toString())
    }
}

/** Identificador de un proyecto NEXUS. */
data class ProjectId(val value: String) {
    companion object {
        fun generate(): ProjectId = ProjectId(UUID.randomUUID().toString())
    }
}

/** Identificador de un nodo de comportamiento. */
data class NodeId(val value: String) {
    companion object {
        fun generate(): NodeId = NodeId(UUID.randomUUID().toString())
    }
}

/** Marca de tiempo UTC. */
data class Timestamp(val value: Instant) {
    companion object {
        fun now(): Timestamp = Timestamp(Instant.now())
        fun parse(iso: String): Timestamp = Timestamp(Instant.parse(iso))
    }
    fun toIso(): String = value.toString()
}

/** Entidad base de dominio con identificador y marcas de tiempo. */
abstract class DomainEntity<TID> {
    abstract val id: TID
    abstract val createdAt: Timestamp
    abstract val updatedAt: Timestamp
}
