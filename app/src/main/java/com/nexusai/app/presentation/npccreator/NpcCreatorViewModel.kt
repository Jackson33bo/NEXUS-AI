package com.nexusai.app.presentation.npccreator

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.usecases.NpcUseCases
import kotlinx.coroutines.launch

class NpcCreatorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: NpcUseCases = app.npcUseCases

    var npcs by mutableStateOf(emptyList<Npc>())
        private set

    var selected by androidx.lifecycle.MutableLiveData<Npc?>(null)
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        npcs = useCases.getAll()
    }

    fun select(npc: Npc) {
        selected = npc
    }

    fun createDefault(name: String, profession: String) {
        viewModelScope.launch {
            val npc = useCases.createDefault(name, profession)
            useCases.save(npc)
            load()
            status = "NPC creado: ${npc.personality.name}"
        }
    }

    fun savePersonality(id: String, personality: Personality) {
        viewModelScope.launch {
            useCases.updatePersonality(id, personality)
            load()
            status = "Personalidad guardada"
        }
    }

    fun updateEmotion(id: String, state: EmotionState) {
        viewModelScope.launch {
            useCases.updateEmotion(id, state)
            status = "Estado emocional actualizado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            selected = null
            status = "NPC eliminado"
        }
    }

    fun adjustRelationship(npcId: String, targetId: String, rel: Relationship) {
        viewModelScope.launch {
            useCases.adjustRelationship(npcId, targetId, rel)
            status = "Relación actualizada"
        }
    }
}
