package com.nexusai.app.engine.inference

import com.nexusai.app.domain.models.ModelInfo
import com.nexusai.app.domain.models.ModelStatus

/** Resultado de una petición de inferencia. */
data class InferenceResult(
    val text: String,
    val tokensUsed: Int = 0,
    val success: Boolean = true,
    val error: String? = null
)

/** Parámetros de generación. */
data class GenerationParams(
    val contextSize: Int = 4096,
    val temperature: Double = 0.7,
    val topP: Double = 0.9,
    val topK: Int = 40,
    val maxTokens: Int = 512,
    val repeatPenalty: Double = 1.1,
    val seed: Long = -1,
    val threads: Int = 4
)

/** Estado del motor de inferencia. */
enum class InferenceEngineStatus { IDLE, LOADING, READY, BUSY, ERROR }

/** Abstracción del proveedor local de inferencia. Permite cambiar de motor en el futuro. */
interface LocalInferenceProvider {
    fun loadModel(modelPath: String, params: GenerationParams): Boolean
    fun generate(prompt: String, params: GenerationParams): InferenceResult
    fun cancel()
    fun isLoaded(): Boolean
    fun unload()
    fun getStatus(): InferenceEngineStatus
}

/** Motor de inferencia local con cola, límites y gestión de sesiones. */
class InferenceEngine(
    private val provider: LocalInferenceProvider
) {

    private val queue = java.util.concurrent.ConcurrentLinkedQueue<InferenceJob>()
    private val executor = java.util.concurrent.Executors.newSingleThreadExecutor()
    private var currentJob: InferenceJob? = null

    var status: InferenceEngineStatus = InferenceEngineStatus.IDLE
        private set

    private data class InferenceJob(
        val prompt: String,
        val params: GenerationParams,
        val callback: (InferenceResult) -> Unit,
        val cancel: () -> Boolean = { false }
    )

    fun enqueue(prompt: String, params: GenerationParams, callback: (InferenceResult) -> Unit) {
        queue.add(InferenceJob(prompt, params, callback))
        processNext()
    }

    fun cancelCurrent() {
        currentJob?.cancel?.invoke()
        currentJob = null
        status = InferenceEngineStatus.IDLE
    }

    private fun processNext() {
        if (currentJob != null || status == InferenceEngineStatus.BUSY) return
        val job = queue.poll()
        if (job == null) {
            status = InferenceEngineStatus.IDLE
            return
        }
        currentJob = job
        status = InferenceEngineStatus.BUSY
        executor.execute {
            try {
                val result = provider.generate(job.prompt, job.params)
                job.callback.invoke(result)
            } catch (e: Exception) {
                job.callback.invoke(InferenceResult("", 0, false, e.message ?: "Error de inferencia"))
            } finally {
                currentJob = null
                status = InferenceEngineStatus.IDLE
                processNext()
            }
        }
    }

    fun loadModel(model: ModelInfo): Boolean {
        status = InferenceEngineStatus.LOADING
        val ok = provider.loadModel(model.filePath, GenerationParams(
            contextSize = model.contextSize,
            temperature = model.temperature,
            topP = model.topP,
            topK = model.topK,
            maxTokens = model.maxTokens,
            repeatPenalty = model.repeatPenalty,
            threads = model.threads
        ))
        status = if (ok) InferenceEngineStatus.READY else InferenceEngineStatus.ERROR
        return ok
    }

    fun generate(prompt: String, callback: (InferenceResult) -> Unit) {
        if (status != InferenceEngineStatus.READY) {
            callback.invoke(InferenceResult("", 0, false, "Modelo no cargado"))
            return
        }
        enqueue(prompt, GenerationParams(), callback)
    }

    fun generateBlocking(prompt: String, maxTokens: Int = 512): String {
        if (status != InferenceEngineStatus.READY) return ""
        val params = GenerationParams(maxTokens = maxTokens)
        val result = provider.generate(prompt, params)
        return result.text
    }

    fun unload() {
        cancelCurrent()
        provider.unload()
        status = InferenceEngineStatus.IDLE
    }

    fun isReady(): Boolean = status == InferenceEngineStatus.READY
    fun isBusy(): Boolean = status == InferenceEngineStatus.BUSY
}

/** Implementación nativa del proveedor mediante JNI/llama.cpp. Se conecta a la biblioteca nativa. */
class LlamaCppProvider : LocalInferenceProvider {

    private var loadedPath: String? = null

    override fun loadModel(modelPath: String, params: GenerationParams): Boolean {
        return try {
            val ok = nativeLoad(modelPath, params.contextSize, params.threads.toInt(), params.useMmap)
            if (ok) loadedPath = modelPath
            ok
        } catch (e: UnsatisfiedLinkError) {
            false
        }
    }

    override fun generate(prompt: String, params: GenerationParams): InferenceResult {
        if (loadedPath == null) {
            return InferenceResult("", 0, false, "No hay modelo cargado")
        }
        return try {
            val text = nativeGenerate(prompt, params.maxTokens, params.temperature, params.topP.toFloat(), params.topK, params.repeatPenalty)
            InferenceResult(text, text.length, true)
        } catch (e: Exception) {
            InferenceResult("", 0, false, e.message ?: "Error generando")
        }
    }

    override fun cancel() { nativeCancel() }
    override fun isLoaded(): Boolean = loadedPath != null
    override fun unload() { nativeUnload(); loadedPath = null }
    override fun getStatus(): InferenceEngineStatus =
        if (loadedPath == null) InferenceEngineStatus.IDLE else InferenceEngineStatus.READY

    external fun nativeLoad(modelPath: String, ctxSize: Int, threads: Int, useMmap: Boolean): Boolean
    external fun nativeGenerate(prompt: String, maxTokens: Int, temperature: Double, topP: Float, topK: Int, repeatPenalty: Double): String
    external fun nativeCancel()
    external fun nativeUnload()

    companion object {
        init {
            try {
                System.loadLibrary("nexus_llama")
            } catch (e: UnsatisfiedLinkError) {
                // La biblioteca nativa se compila con el NDK en GitHub Actions; en entorno de desarrollo puede no estar.
            }
        }
    }
}

/** Propiedad de uso de mmap (se añade a GenerationParams para no romper la API). */
private val GenerationParams.useMmap: Boolean
    get() = true
