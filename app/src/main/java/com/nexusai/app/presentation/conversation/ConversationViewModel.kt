package com.nexusai.app.presentation.conversation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nexusai.app.domain.models.*
import com.nexusai.app.domain.usecases.ConversationUseCases
import com.nexusai.app.domain.usecases.NpcUseCases
import com.nexusai.app.engine.NexusCore
import kotlinx.coroutines.launch

class ConversationViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext as com.nexusai.app.NexusApplication
    private val conversationUseCases: ConversationUseCases = app.conversationUseCases
    private val npcUseCases: NpcUseCases = app.npcUseCases
    private val core: NexusCore = app.core

    var sessions by androidx.lifecycle.MutableLiveData(emptyList<ConversationSession>())
        private set

    var messages by androidx.lifecycle.MutableLiveData(emptyList<ConversationMessage>())
        private set

    var currentSession by androidx.lifecycle.MutableLiveData<ConversationSession?>(null)
        private set

    var generating by androidx.lifecycle.MutableLiveData(false)
        private set

    var response by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    fun loadSessionsForNpc(npcId: String) {
        sessions.value = conversationUseCases.getSessionsForNpc(npcId)
    }

    fun createSession(npcId: String, title: String) {
        viewModelScope.launch {
            val session = conversationUseCases.createSession(npcId, title)
            currentSession.value = session
            loadSessionsForNpc(npcId)
            messages.value = emptyList()
            status.value = "Sesión creada"
        }
    }

    fun selectSession(session: ConversationSession) {
        currentSession.value = session
        messages.value = conversationUseCases.getMessages(session.id.value)
    }

    fun sendPlayerMessage(npcId: String, content: String) {
        val session = currentSession.value
            ?: conversationUseCases.createSession(npcId, "Sesión con $npcId")
        currentSession.value = session

        val playerMsg = conversationUseCases.sendMessage(session.id.value, npcId, content, true)
        val current = messages.value ?: emptyList()
        messages.value = current + listOf(playerMsg)

        generating.value = true
        response.value = null

        viewModelScope.launch {
            try {
                val result = core.processMessage(npcId, content, mapOf("sessionId" to session.id.value))
                val npcMsg = conversationUseCases.sendMessage(session.id.value, npcId, result.response, false)
                val updated = messages.value ?: emptyList()
                messages.value = updated + listOf(npcMsg)
                response.value = result.response
                status.value = "Respuesta generada"
            } catch (e: Exception) {
                status.value = "Error: ${e.message}"
            } finally {
                generating.value = false
            }
        }
    }

    fun cancelGeneration() {
        generating.value = false
        status.value = "Generación cancelada"
    }
}
