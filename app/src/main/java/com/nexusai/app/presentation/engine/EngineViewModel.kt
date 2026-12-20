package com.nexusai.app.presentation.engine

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.ModelInfo
import com.nexusai.app.domain.usecases.ModelUseCases
import com.nexusai.app.engine.inference.InferenceEngine
import com.nexusai.app.engine.inference.GenerationParams
import kotlinx.coroutines.launch

class EngineViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: ModelUseCases = app.modelUseCases
    private val inference: InferenceEngine = app.inferenceEngine

    var models by androidx.lifecycle.MutableLiveData(emptyList<ModelInfo>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    var isBusy by androidx.lifecycle.MutableLiveData(false)
        private set

    init {
        load()
    }

    fun load() {
        models.value = useCases.getAll()
    }

    fun save(model: ModelInfo) {
        viewModelScope.launch {
            useCases.save(model)
            load()
            status.value = "Modelo guardado"
        }
    }

    fun setActive(id: String) {
        viewModelScope.launch {
            useCases.setActive(id)
            status.value = "Modelo activo actualizado"
        }
    }

    fun testInference(model: ModelInfo, prompt: String) {
        viewModelScope.launch {
            isBusy.value = true
            status.value = "Cargando modelo…"
            val ok = inference.loadModel(model, GenerationParams(
                contextSize = model.contextSize,
                temperature = model.temperature,
                maxTokens = model.maxTokens,
                threads = model.threads
            ))
            if (!ok) {
                status.value = "No se pudo cargar el modelo"
                isBusy.value = false
                return@launch
            }
            status.value = "Generando…"
            inference.generate(prompt) { result ->
                isBusy.value = false
                if (result.success) {
                    status.value = "Inferencia completada (${result.tokensUsed} tokens)"
                } else {
                    status.value = "Error: ${result.error}"
                }
            }
        }
    }

    fun cancel() {
        inference.cancelCurrent()
        status.value = "Inferencia cancelada"
        isBusy.value = false
    }
}
