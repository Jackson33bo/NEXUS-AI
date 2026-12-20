package com.nexusai.app.presentation.npccreator

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.usecases.NpcUseCases
import kotlinx.coroutines.launch

class NpcCreatorViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: NpcUseCases = app.npcUseCases

    var npcs by androidx.lifecycle.MutableLiveData(emptyList<Npc>())
        private set

    var selected by androidx.lifecycle.MutableLiveData<Npc?>(null)
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        npcs.value = useCases.getAll()
    }

    fun select(npc: Npc) {
        selected.value = npc
    }

    fun createDefault(name: String, profession: String) {
        viewModelScope.launch {
            val npc = useCases.createDefault(name, profession)
            useCases.save(npc)
            load()
            status.value = "NPC creado: ${npc.personality.name}"
        }
    }

    fun savePersonality(id: String, personality: Personality) {
        viewModelScope.launch {
            useCases.updatePersonality(id, personality)
            load()
            status.value = "Personalidad guardada"
        }
    }

    fun updateEmotion(id: String, state: EmotionState) {
        viewModelScope.launch {
            useCases.updateEmotion(id, state)
            status.value = "Estado emocional actualizado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            selected.value = null
            status.value = "NPC eliminado"
        }
    }

    fun adjustRelationship(npcId: String, targetId: String, rel: Relationship) {
        viewModelScope.launch {
            useCases.adjustRelationship(npcId, targetId, rel)
            status.value = "Relación actualizada"
        }
    }
}
