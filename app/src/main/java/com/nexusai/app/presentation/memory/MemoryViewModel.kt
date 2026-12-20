package com.nexusai.app.presentation.memory

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.usecases.MemoryUseCases
import kotlinx.coroutines.launch

class MemoryViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: MemoryUseCases = app.memoryUseCases

    var memories by mutableStateOf(emptyList<MemoryEntry>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    fun loadForNpc(npcId: String) {
        viewModelScope.launch {
            memories = useCases.getByNpc(npcId)
        }
    }

    fun loadByType(npcId: String, type: String) {
        viewModelScope.launch {
            memories = useCases.getByType(npcId, type)
        }
    }

    fun add(content: String, npcId: String, type: MemoryType, importance: Double = 0.5) {
        viewModelScope.launch {
            val entry = MemoryEntry(
                id = MemoryId.generate(),
                npcId = NpcId(npcId),
                type = type,
                content = content,
                createdAt = Timestamp.now(),
                importance = importance,
                source = "editor"
            )
            useCases.save(entry)
            loadForNpc(npcId)
            status = "Recuerdo añadido"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            status = "Recuerdo eliminado"
        }
    }

    fun consolidate(npcId: String, threshold: Double = 0.6) {
        viewModelScope.launch {
            useCases.consolidate(npcId, threshold)
            loadForNpc(npcId)
            status = "Memoria consolidada"
        }
    }
}
