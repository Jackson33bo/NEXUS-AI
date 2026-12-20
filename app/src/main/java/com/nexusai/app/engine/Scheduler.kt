package com.nexusai.app.engine

/** Programador de tareas en segundo plano del motor (no ejecuta simulaciones permanentes). */
class Scheduler {

    private val jobs = mutableMapOf<String, java.lang.Runnable>()

    fun schedule(id: String, delayMs: Long, action: () -> Unit) {
        jobs[id] = action
        java.util.concurrent.Executors.newSingleThreadScheduledExecutor().schedule({ action.run() }, delayMs, java.util.concurrent.TimeUnit.MILLISECONDS)
    }

    fun cancel(id: String) { jobs.remove(id) }
}

/** Gestor de sesiones activas del motor. */
class SessionManager {

    private val sessions = mutableMapOf<String, Any>()

    fun create(id: String, data: Any) { sessions[id] = data }
    fun get(id: String): Any? = sessions[id]
    fun remove(id: String) { sessions.remove(id) }
}

/** Validador de respuestas re-exportado desde el motor central para la capa de dominio. */
typealias CoreResponseValidator = com.nexusai.app.engine.ResponseValidator
