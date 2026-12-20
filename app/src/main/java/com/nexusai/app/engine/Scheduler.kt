package com.nexusai.app.engine

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit

/** Programador de tareas en segundo plano del motor (no ejecuta simulaciones permanentes). */
class Scheduler {

    private val jobs = mutableMapOf<String, Runnable>()
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()

    fun schedule(id: String, delayMs: Long, action: () -> Unit) {
        val runnable = Runnable { action() }
        jobs[id] = runnable
        executor.schedule(runnable, delayMs, TimeUnit.MILLISECONDS)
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
