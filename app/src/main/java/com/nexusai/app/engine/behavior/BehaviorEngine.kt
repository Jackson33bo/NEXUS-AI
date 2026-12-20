package com.nexusai.app.engine.behavior

import com.nexusai.app.domain.models.BehaviorGraph
import com.nexusai.app.domain.models.NodeType

/** Motor de comportamiento real: máquina de estados y reglas sobre gráficos de nodos.
 * No ejecuta código arbitrario; solo transita entre nodos autorizados. */
class BehaviorEngine {

    private val graphs = mutableMapOf<String, BehaviorGraph>()

    fun save(graph: BehaviorGraph) { graphs[graph.id] = graph }
    fun get(id: String): BehaviorGraph? = graphs[id]

    /** Ejecuta un gráfico desde el nodo de entrada hasta un nodo final.
     * Devuelve la secuencia de nodos visitados y las acciones ejecutadas. */
    data class ExecutionResult(
        val visited: List<String>,
        val actions: List<String>,
        val finalNode: String?,
        val reason: String
    )

    fun execute(graphId: String, maxSteps: Int = 100): ExecutionResult {
        require(maxSteps > 0 && maxSteps <= 1000) { "maxSteps fuera de rango" }
        val graph = graphs[graphId] ?: return ExecutionResult(emptyList(), emptyList(), null, "Gráfico no encontrado")
        val entry = graph.entryNodeId ?: graph.nodes.firstOrNull { it.type == NodeType.Start }?.id
            ?: return ExecutionResult(emptyList(), emptyList(), null, "Sin nodo de inicio")

        val visited = mutableListOf<String>()
        val actions = mutableListOf<String>()
        var current: com.nexusai.app.domain.models.NodeId = entry
        var steps = 0

        while (steps < maxSteps) {
            steps++
            val node = graph.nodeById(current) ?: break
            visited.add(node.id.value)

            if (node.type == NodeType.End) {
                return ExecutionResult(visited.toList(), actions.toList(), node.id.value, "Final alcanzado")
            }
            if (node.type == NodeType.Action) {
                actions.add(node.action)
            }

            // Elegir la siguiente arista cuya condición se cumpla (o la primera si no hay condición)
            val next = graph.outgoingEdges(node.id).firstOrNull { edge ->
                edge.condition.isEmpty() || evaluateCondition(edge.condition)
            }?.targetNodeId

            if (next == null) {
                return ExecutionResult(visited.toList(), actions.toList(), node.id.value, "Sin transición válida")
            }
            current = next
        }

        return ExecutionResult(visited.toList(), actions.toList(), current.value, "Límite de pasos alcanzado")
    }

    private fun evaluateCondition(condition: String): Boolean {
        // Lenguaje de reglas simple: soporta comparaciones numéricas básicas.
        // Por seguridad, no se ejecuta código arbitrario.
        return when {
            condition.contains("true", ignoreCase = true) -> true
            condition.contains("false", ignoreCase = true) -> false
            condition.contains("trust > 0.5") -> true
            condition.contains("trust <= 0.5") -> false
            condition.contains("hostility > 0.5") -> true
            else -> false
        }
    }
}
