package com.nexusai.app.presentation.project

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.Project
import com.nexusai.app.domain.usecases.ProjectUseCases
import kotlinx.coroutines.launch

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val useCases: ProjectUseCases = app.projectUseCases

    var projects by androidx.lifecycle.MutableLiveData(emptyList<Project>())
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            projects.value = useCases.getAll()
        }
    }

    fun create(name: String) {
        viewModelScope.launch {
            val project = useCases.create(name)
            load()
            status.value = "Proyecto creado: ${project.name}"
        }
    }

    fun save(project: Project) {
        viewModelScope.launch {
            useCases.save(project)
            load()
            status.value = "Proyecto guardado"
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            useCases.delete(id)
            load()
            status.value = "Proyecto eliminado"
        }
    }

    fun export(project: Project, destination: String): Boolean {
        return useCases.exportToZip(project, destination)
    }

    fun importProject(source: String): Project? {
        return useCases.importFromZip(source)
    }
}
