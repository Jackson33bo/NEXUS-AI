package com.nexusai.app.presentation.conversation

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    var sessions by mutableStateOf(emptyList<ConversationSession>())
        private set

    var messages by mutableStateOf(emptyList<ConversationMessage>())
        private set

    var currentSession by androidx.lifecycle.MutableLiveData<ConversationSession?>(null)
        private set

    var generating by mutableStateOf(false)
        private set

    var response by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    var status by androidx.lifecycle.MutableLiveData<String?>(null)
        private set

    fun loadSessionsForNpc(npcId: String) {
        sessions = conversationUseCases.getSessionsForNpc(npcId)
    }

    fun createSession(npcId: String, title: String) {
        viewModelScope.launch {
            val session = conversationUseCases.createSession(npcId, title)
            currentSession = session
            loadSessionsForNpc(npcId)
            messages = emptyList()
            status = "Sesión creada"
        }
    }

    fun selectSession(session: ConversationSession) {
        currentSession = session
        messages = conversationUseCases.getMessages(session.id.value)
    }

    fun sendPlayerMessage(npcId: String, content: String) {
        val session = currentSession.value
            ?: conversationUseCases.createSession(npcId, "Sesión con $npcId")
        currentSession = session

        val playerMsg = conversationUseCases.sendMessage(session.id.value, npcId, content, true)
        val current = messages ?: emptyList()
        messages = current + listOf(playerMsg)

        generating = true
        response = null

        viewModelScope.launch {
            try {
                val result = core.processMessage(npcId, content, mapOf("sessionId" to session.id.value))
                val npcMsg = conversationUseCases.sendMessage(session.id.value, npcId, result.response, false)
                val updated = messages ?: emptyList()
                messages = updated + listOf(npcMsg)
                response = result.response
                status = "Respuesta generada"
            } catch (e: Exception) {
                status = "Error: ${e.message}"
            } finally {
                generating = false
            }
        }
    }

    fun cancelGeneration() {
        generating = false
        status = "Generación cancelada"
    }
}
