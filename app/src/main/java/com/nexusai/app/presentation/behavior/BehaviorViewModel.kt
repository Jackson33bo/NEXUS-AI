package com.nexusai.app.presentation.behavior

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.BehaviorGraph
import com.nexusai.app.domain.usecases.BehaviorUseCases
import kotlinx.coroutines.launch

class BehaviorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: BehaviorUseCases = app.behaviorUseCases

    var graphs by mutableStateOf(emptyList<BehaviorGraph>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    fun load() {
        viewModelScope.launch {
            graphs = useCases.getAll()
        }
    }

    fun save(graph: BehaviorGraph) {
        viewModelScope.launch {
            useCases.save(graph)
            load()
            status = "Comportamiento guardado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            status = "Comportamiento eliminado"
        }
    }

    fun execute(graphId: String) {
        viewModelScope.launch {
            val result = app.behaviorEngine.execute(graphId)
            status = "Ejecutado: ${result.reason} (${result.visited.size} nodos)"
        }
    }
}
