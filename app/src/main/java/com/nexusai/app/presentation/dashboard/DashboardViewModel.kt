package com.nexusai.app.presentation.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.usecases.NpcUseCases
import com.nexusai.app.domain.usecases.ModelUseCases

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val npcUseCases: NpcUseCases = app.npcUseCases
    private val modelUseCases: ModelUseCases = app.modelUseCases

    var npcs by androidx.lifecycle.MutableLiveData(emptyList<Npc>())
        private set

    var totalNpcs by androidx.lifecycle.MutableLiveData(0)
        private set

    var modelsInstalled by androidx.lifecycle.MutableLiveData(0)
        private set

    var activeModel by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    var engineState by androidx.lifecycle.MutableLiveData<String>("Desconectado")
        private set

    init {
        load()
    }

    fun load() {
        val list = npcUseCases.getAll()
        npcs.value = list
        totalNpcs.value = list.size
        modelsInstalled.value = modelUseCases.getAll().size
        activeModel.value = modelUseCases.getActive()?.name
        engineState.value = if (modelUseCases.getActive() != null) "Activo" else "Desconectado"
    }

    fun recentNpcs(limit: Int = 5): List<Npc> = npcUseCases.getAll().take(limit)
}
