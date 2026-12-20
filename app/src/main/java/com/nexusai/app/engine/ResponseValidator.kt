package com.nexusai.app.engine

/** Validador de respuestas del modelo: evita contenido no autorizado y contradicciones. */
class ResponseValidator {

    private val forbiddenCommands = listOf(
        "exec(", "run(", "shell:", "rm ", "del ", "format", "http://", "https://", "file://",
        "<script", "javascript:", "eval("
    )

    /** Valida y limpia una respuesta generada por el modelo. */
    fun validate(response: String, npc: com.nexusai.app.domain.models.Npc): String {
        var cleaned = response.trim()

        // Eliminar posibles comandos o inyecciones
        forbiddenCommands.forEach { cmd ->
            cleaned = cleaned.replace(cmd, "", ignoreCase = true)
        }

        // No permitir que el NPC afirme conocer algo que no está en sus límites
        val limits = npc.personality.knowledgeLimits
        val lower = cleaned.lowercase()
        val violation = limits.firstOrNull { limit -> lower.contains(limit.lowercase()) && lower.contains("no sé") }
        if (violation != null) {
            cleaned = cleaned.replace("No sé $violation", "", ignoreCase = true).trim()
        }

        if (cleaned.isEmpty()) {
            cleaned = "..."
        }
        return cleaned
    }

    /** Verifica que una acción generada sea una capacidad autorizada. */
    fun isAuthorizedAction(action: String, allowed: List<String>): Boolean {
        return allowed.any { action.contains(it, ignoreCase = true) }
    }
}
