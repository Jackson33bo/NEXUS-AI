package com.nexusai.app.presentation.behavior

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.BehaviorGraph
import com.nexusai.app.domain.usecases.BehaviorUseCases
import kotlinx.coroutines.launch

class BehaviorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: BehaviorUseCases = app.behaviorUseCases

    var graphs by androidx.lifecycle.MutableLiveData(emptyList<BehaviorGraph>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            graphs.value = useCases.getAll()
        }
    }

    fun save(graph: BehaviorGraph) {
        viewModelScope.launch {
            useCases.save(graph)
            load()
            status.value = "Comportamiento guardado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            status.value = "Comportamiento eliminado"
        }
    }

    fun execute(graphId: String) {
        viewModelScope.launch {
            val result = app.behaviorEngine.execute(graphId)
            status.value = "Ejecutado: ${result.reason} (${result.visited.size} nodos)"
        }
    }
}
