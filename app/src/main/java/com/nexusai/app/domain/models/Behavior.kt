package com.nexusai.app.domain.models

import java.time.Instant
import java.util.UUID

/** Nodo del gráfico de comportamiento (motor de reglas/estados real). */
sealed class NodeType {
    object Start : NodeType()
    object Condition : NodeType()
    object Decision : NodeType()
    object Goal : NodeType()
    object Action : NodeType()
    object Event : NodeType()
    object Wait : NodeType()
    object End : NodeType()
}

/** Un nodo del diagrama de comportamiento. */
data class BehaviorNode(
    val id: NodeId,
    val type: NodeType,
    val label: String,
    /** Condición expresada como lenguaje de reglas simple (ej. "trust > 0.5"). */
    val condition: String = "",
    /** Acción a ejecutar al llegar al nodo. */
    val action: String = "",
    /** Tiempo de espera en milisegundos (para nodo Wait). */
    val waitMs: Long = 0,
    /** Posición en el editor (x, y). */
    val posX: Float = 0f,
    val posY: Float = 0f,
    val metadata: Map<String, Any?> = emptyMap()
)

/** Arista dirigida entre dos nodos de comportamiento. */
data class BehaviorEdge(
    val id: String = UUID.randomUUID().toString(),
    val sourceNodeId: NodeId,
    val targetNodeId: NodeId,
    /** Condición de transición opcional. */
    val condition: String = "",
    val metadata: Map<String, Any?> = emptyMap()
)

/** Gráfico de comportamiento completo de un NPC o del mundo. */
data class BehaviorGraph(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val npcId: String? = null, // null = grafo global del mundo
    val nodes: List<BehaviorNode> = emptyList(),
    val edges: List<BehaviorEdge> = emptyList(),
    val entryNodeId: NodeId? = null,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val active: Boolean = true
) {
    fun nodeById(id: NodeId): BehaviorNode? = nodes.firstOrNull { it.id == id }
    fun outgoingEdges(from: NodeId): List<BehaviorEdge> = edges.filter { it.sourceNodeId == from }
    fun outgoing(from: NodeId): List<BehaviorEdge> = edges.filter { it.sourceNodeId == from }

    fun toMap(): Map<String, Any?> =
        mapOf("id" to id, "name" to name, "npcId" to npcId,
            "nodes" to nodes.map { n ->
                mapOf("id" to n.id.value, "type" to n.type.javaClass.simpleName, "label" to n.label,
                    "condition" to n.condition, "action" to n.action, "waitMs" to n.waitMs,
                    "posX" to n.posX, "posY" to n.posY, "metadata" to n.metadata)
            },
            "edges" to edges.map { e ->
                mapOf("id" to e.id, "sourceNodeId" to e.sourceNodeId.value, "targetNodeId" to e.targetNodeId.value,
                    "condition" to e.condition, "metadata" to e.metadata)
            },
            "entryNodeId" to entryNodeId?.value, "createdAt" to createdAt.toIso(),
            "updatedAt" to updatedAt.toIso(), "active" to active)

    companion object {
        fun fromMap(map: Map<String, *>): BehaviorGraph {
            val nodes = (map["nodes"] as? List<*>)?.mapNotNull { item ->
                val nodeMap = item as? Map<*, *> ?: return@mapNotNull null
                val type = when (nodeMap["type"]?.toString()) {
                    "Condition" -> NodeType.Condition
                    "Decision" -> NodeType.Decision
                    "Goal" -> NodeType.Goal
                    "Action" -> NodeType.Action
                    "Event" -> NodeType.Event
                    "Wait" -> NodeType.Wait
                    "End" -> NodeType.End
                    else -> NodeType.Start
                }
                val metadataAny = nodeMap["metadata"] as? Map<*, *>
                val metadata = metadataAny?.entries?.associate { (k, v) -> k.toString() to v } ?: emptyMap<String, Any?>()
                BehaviorNode(
                    id = NodeId(nodeMap["id"]?.toString() ?: UUID.randomUUID().toString()),
                    type = type,
                    label = nodeMap["label"]?.toString() ?: "",
                    condition = nodeMap["condition"]?.toString() ?: "",
                    action = nodeMap["action"]?.toString() ?: "",
                    waitMs = (nodeMap["waitMs"] as? Number)?.toLong() ?: 0L,
                    posX = (nodeMap["posX"] as? Number)?.toFloat() ?: 0f,
                    posY = (nodeMap["posY"] as? Number)?.toFloat() ?: 0f,
                    metadata = metadata
                )
            } ?: emptyList()

            val edges = (map["edges"] as? List<*>)?.mapNotNull { item ->
                val edgeMap = item as? Map<*, *> ?: return@mapNotNull null
                val metadataAny = edgeMap["metadata"] as? Map<*, *>
                val metadata = metadataAny?.entries?.associate { (k, v) -> k.toString() to v } ?: emptyMap<String, Any?>()
                BehaviorEdge(
                    id = edgeMap["id"]?.toString() ?: UUID.randomUUID().toString(),
                    sourceNodeId = NodeId(edgeMap["sourceNodeId"]?.toString() ?: UUID.randomUUID().toString()),
                    targetNodeId = NodeId(edgeMap["targetNodeId"]?.toString() ?: UUID.randomUUID().toString()),
                    condition = edgeMap["condition"]?.toString() ?: "",
                    metadata = metadata
                )
            } ?: emptyList()

            val entryId = map["entryNodeId"]?.toString()?.let { NodeId(it) }
            return BehaviorGraph(
                id = map["id"]?.toString() ?: UUID.randomUUID().toString(),
                name = map["name"]?.toString() ?: "Comportamiento",
                npcId = map["npcId"]?.toString(),
                nodes = nodes,
                edges = edges,
                entryNodeId = entryId,
                createdAt = Timestamp.parse(map["createdAt"]?.toString() ?: Instant.now().toString()),
                updatedAt = Timestamp.parse(map["updatedAt"]?.toString() ?: Instant.now().toString()),
                active = (map["active"] as? Boolean) ?: true
            )
        }
    }
}

/** Objetivo de comportamiento de un NPC. */
data class BehaviorGoal(
    val id: String = UUID.randomUUID().toString(),
    val npcId: String,
    val title: String,
    val description: String = "",
    val priority: Double = 0.5,
    val completed: Boolean = false,
    val createdAt: Timestamp = Timestamp.now()
) {
    init { require(priority in 0.0..1.0) }
}

/** Información del mundo ficticio compartido por los NPCs. */
data class WorldInfo(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Mundo NEXUS",
    val description: String = "",
    val currentTime: Timestamp = Timestamp.now(),
    val facts: List<String> = emptyList(),
    val factions: List<String> = emptyList(),
    val metadata: Map<String, Any?> = emptyMap()
)

/** Proyecto NEXUS: contenedor de personajes, mundo, relaciones y comportamientos. */
data class Project(
    val id: ProjectId,
    val name: String,
    val description: String = "",
    val version: Int = 1,
    val world: WorldInfo = WorldInfo(),
    val characters: List<Npc> = emptyList(),
    val relationships: Map<String, Relationship> = emptyMap(),
    val behaviors: List<BehaviorGraph> = emptyList(),
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    fun toMap(): Map<String, Any?> =
        mapOf("id" to id.value, "name" to name, "description" to description, "version" to version,
            "world" to mapOf("name" to world.name, "description" to world.description,
                "currentTime" to world.currentTime.toIso(), "facts" to world.facts,
                "factions" to world.factions),
            "characters" to characters.map { it.toMap() },
            "relationships" to relationships.mapValues { it.value.toMap() },
            "behaviors" to behaviors.map { it.toMap() },
            "createdAt" to createdAt.toIso(), "updatedAt" to updatedAt.toIso())

    companion object {
        fun fromMap(map: Map<String, *>): Project {
            val worldMap = (map["world"] as? Map<*, *>)?.entries?.associate { (k, v) -> k.toString() to v } ?: emptyMap<String, Any?>()
            val chars = (map["characters"] as? List<*>)?.mapNotNull { item ->
                val m = (item as? Map<*, *>)?.entries?.associate { (k, v) -> k.toString() to v } ?: return@mapNotNull null
                Npc.fromMap(m)
            } ?: emptyList()
            val rels = (map["relationships"] as? Map<*, *>)?.entries?.associate { (k, v) ->
                val m = (v as? Map<*, *>)?.entries?.associate { (k2, v2) -> k2.toString() to v2 } ?: emptyMap<String, Any?>()
                k.toString() to Relationship.fromMap(m)
            } ?: emptyMap()
            val behs = (map["behaviors"] as? List<*>)?.mapNotNull { item ->
                val m = (item as? Map<*, *>)?.entries?.associate { (k, v) -> k.toString() to v } ?: return@mapNotNull null
                BehaviorGraph.fromMap(m)
            } ?: emptyList()
            return Project(
                id = ProjectId(map["id"]?.toString() ?: UUID.randomUUID().toString()),
                name = map["name"]?.toString() ?: "Proyecto NEXUS",
                description = map["description"]?.toString() ?: "",
                version = (map["version"] as? Number)?.toInt() ?: 1,
                world = WorldInfo(
                    name = worldMap["name"]?.toString() ?: "Mundo NEXUS",
                    description = worldMap["description"]?.toString() ?: "",
                    currentTime = Timestamp.parse(worldMap["currentTime"]?.toString() ?: Instant.now().toString()),
                    facts = (worldMap["facts"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
                    factions = (worldMap["factions"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
                ),
                characters = chars,
                relationships = rels,
                behaviors = behs,
                createdAt = Timestamp.parse(map["createdAt"]?.toString() ?: Instant.now().toString()),
                updatedAt = Timestamp.parse(map["updatedAt"]?.toString() ?: Instant.now().toString())
            )
        }

        fun createDefault(name: String): Project {
            return Project(id = ProjectId.generate(), name = name)
        }
    }
}
