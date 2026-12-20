package com.nexusai.app.presentation.project

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.Project
import com.nexusai.app.domain.usecases.ProjectUseCases
import kotlinx.coroutines.launch

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: ProjectUseCases = app.projectUseCases

    var projects by mutableStateOf(emptyList<Project>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            projects = useCases.getAll()
        }
    }

    fun create(name: String) {
        viewModelScope.launch {
            val project = useCases.create(name)
            load()
            status = "Proyecto creado: ${project.name}"
        }
    }

    fun save(project: Project) {
        viewModelScope.launch {
            useCases.save(project)
            load()
            status = "Proyecto guardado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            status = "Proyecto eliminado"
        }
    }

    fun export(project: Project, destination: String): Boolean {
        return useCases.exportToZip(project, destination)
    }

    fun importProject(source: String): Project? {
        return useCases.importFromZip(source)
    }
}
