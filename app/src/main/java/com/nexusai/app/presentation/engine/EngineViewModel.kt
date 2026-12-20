package com.nexusai.app.presentation.engine

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    var models by mutableStateOf(emptyList<ModelInfo>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    var isBusy by mutableStateOf(false)
        private set

    init {
        load()
    }

    fun load() {
        models = useCases.getAll()
    }

    fun save(model: ModelInfo) {
        viewModelScope.launch {
            useCases.save(model)
            load()
            status = "Modelo guardado"
        }
    }

    fun setActive(id: String) {
        viewModelScope.launch {
            useCases.setActive(id)
            status = "Modelo activo actualizado"
        }
    }

    fun testInference(model: ModelInfo, prompt: String) {
        viewModelScope.launch {
            isBusy = true
            status = "Cargando modelo…"
            val ok = inference.loadModel(model, GenerationParams(
                contextSize = model.contextSize,
                temperature = model.temperature,
                maxTokens = model.maxTokens,
                threads = model.threads
            ))
            if (!ok) {
                status = "No se pudo cargar el modelo"
                isBusy = false
                return@launch
            }
            status = "Generando…"
            inference.generate(prompt) { result ->
                isBusy = false
                if (result.success) {
                    status = "Inferencia completada (${result.tokensUsed} tokens)"
                } else {
                    status = "Error: ${result.error}"
                }
            }
        }
    }

    fun cancel() {
        inference.cancelCurrent()
        status = "Inferencia cancelada"
        isBusy = false
    }
}
