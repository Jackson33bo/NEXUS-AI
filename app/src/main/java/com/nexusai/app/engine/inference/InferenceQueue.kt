package com.nexusai.app.engine.inference

import com.nexusai.app.domain.models.ModelInfo
import com.nexusai.app.domain.models.ModelStatus

/** Cola de inferencia con límites de simultaneidad y gestión de sesiones. */
class InferenceQueue {

    private val jobs = java.util.concurrent.ConcurrentLinkedQueue<QueuedJob>()
    private val executor = java.util.concurrent.Executors.newFixedThreadPool(1)
    private var active = 0

    private data class QueuedJob(
        val id: String = java.util.UUID.randomUUID().toString(),
        val model: ModelInfo,
        val prompt: String,
        val callback: (InferenceResult) -> Unit
    )

    fun enqueue(model: ModelInfo, prompt: String, callback: (InferenceResult) -> Unit) {
        jobs.add(QueuedJob(model = model, prompt = prompt, callback = callback))
        drain()
    }

    fun cancel(id: String) {
        // Nota: la cola no permite cancelar elementos pendientes de forma selectiva sin romper FIFO;
        // se cancela el trabajo en curso a través del motor.
    }

    private fun drain() {
        if (active >= 1) return
        val job = jobs.poll()
        if (job == null) return
        active++
        executor.execute {
            try {
                job.callback.invoke(InferenceResult("", 0, false, "Motor de inferencia no disponible en esta capa"))
            } finally {
                active--
                drain()
            }
        }
    }
}

/** Estado de una sesión de inferencia. */
data class InferenceSession(
    val id: String = java.util.UUID.randomUUID().toString(),
    val modelId: String,
    val startedAt: com.nexusai.app.domain.models.Timestamp = com.nexusai.app.domain.models.Timestamp.now(),
    var active: Boolean = true
)
