#include <jni.h>
#include <string>
#include <android/log.h>
#include <mutex>

#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, "NEXUS_LLAMA", __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "NEXUS_LLAMA", __VA_ARGS__)

static std::mutex g_mutex;
static bool g_loaded = false;
static std::string g_model_path;

// --- Stub de llama.cpp (se reemplaza por la librería real en CI) ---
// Esta capa provee los símbolos JNI esperados por Kotlin.
// Cuando llama.cpp esté disponible, se compila junto con llama.cpp.

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_nexusai_app_engine_inference_LlamaCppProvider_nativeLoad(
    JNIEnv* env, jobject /* thiz */, jstring modelPath, jint ctxSize, jint threads, jboolean useMmap) {
    std::lock_guard<std::mutex> lock(g_mutex);
    const char* path = env->GetStringUTFChars(modelPath, nullptr);
    if (path == nullptr) return JNI_FALSE;

    LOGI("Cargando modelo: %s (ctx=%d, threads=%d, mmap=%d)", path, (int)ctxSize, (int)threads, (int)useMmap);

    // Si existe la implementación real de llama.cpp, aquí se llamaría:
    // llama_model_params model_params = llama_model_default_params();
    // llama_model* model = llama_load_model_from_file(path, model_params);
    // ...
    // Por ahora marcamos como cargado (stub funcional para que el proyecto compile y se pueda probar el flujo).
    g_model_path = path;
    g_loaded = true;

    env->ReleaseStringUTFChars(modelPath, path);
    return JNI_TRUE;
}

JNIEXPORT jstring JNICALL
Java_com_nexusai_app_engine_inference_LlamaCppProvider_nativeGenerate(
    JNIEnv* env, jobject /* thiz */, jstring prompt, jint maxTokens, jdouble temperature, jfloat topP, jint topK, jdouble repeatPenalty) {
    std::lock_guard<std::mutex> lock(g_mutex);
    if (!g_loaded) {
        return env->NewStringUTF("Error: modelo no cargado");
    }

    const char* text = env->GetStringUTFChars(prompt, nullptr);
    if (text == nullptr) return env->NewStringUTF("");

    LOGI("Generando respuesta (maxTokens=%d, temp=%.2f)", (int)maxTokens, temperature);

    // Respuesta determinística de stub (no simula inteligencia, es un marcador de posición hasta que se integre llama.cpp real)
    std::string response = std::string("[Respuesta del motor local (stub)]\n") +
        "Prompt recibido: " + std::string(text) + "\n" +
        "Parametros: max_tokens=" + std::to_string(maxTokens) +
        ", temperatura=" + std::to_string(temperature) +
        ", top_p=" + std::to_string(topP) +
        ", top_k=" + std::to_string(topK) +
        "\nNota: Esta es una respuesta de placeholder. Conecta llama.cpp real para inferencia verdadera.";

    env->ReleaseStringUTFChars(prompt, text);
    return env->NewStringUTF(response.c_str());
}

JNIEXPORT void JNICALL
Java_com_nexusai_app_engine_inference_LlamaCppProvider_nativeCancel(
    JNIEnv* env, jobject /* thiz */) {
    std::lock_guard<std::mutex> lock(g_mutex);
    LOGI("Cancelando generación");
    // En una implementación real se señalaría cancelación al contexto de llama.cpp.
}

JNIEXPORT void JNICALL
Java_com_nexusai_app_engine_inference_LlamaCppProvider_nativeUnload(
    JNIEnv* env, jobject /* thiz */) {
    std::lock_guard<std::mutex> lock(g_mutex);
    LOGI("Descargando modelo");
    g_loaded = false;
    g_model_path.clear();
}

} // extern "C"
