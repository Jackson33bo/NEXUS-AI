package com.nexusai.app.engine.inference

/** Proveedor local abstracto para futuros motores de inferencia. */
interface InferenceProvider {
    fun load(modelPath: String): Boolean
    fun generate(prompt: String, maxTokens: Int, temperature: Double): String
    fun cancel()
    fun isLoaded(): Boolean
    fun unload()
}

/** Nativo de llama.cpp (delegado a JNI). Se conecta a la biblioteca compilada con el NDK. */
class LlamaCppNative : InferenceProvider {

    override fun load(modelPath: String): Boolean {
        return nativeLoad(modelPath, 4096, 4, true)
    }

    override fun generate(prompt: String, maxTokens: Int, temperature: Double): String {
        return nativeGenerate(prompt, maxTokens, temperature, 0.9f, 40, 1.1)
    }

    override fun cancel() = nativeCancel()
    override fun isLoaded(): Boolean = nativeIsLoaded()
    override fun unload() = nativeUnload()

    external fun nativeLoad(path: String, ctx: Int, threads: Int, mmap: Boolean): Boolean
    external fun nativeGenerate(prompt: String, maxTokens: Int, temp: Double, topP: Float, topK: Int, repPen: Double): String
    external fun nativeCancel()
    external fun nativeIsLoaded(): Boolean
    external fun nativeUnload()

    companion object {
        init {
            System.loadLibrary("nexus_llama")
        }
    }
}
