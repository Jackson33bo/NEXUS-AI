package com.nexusai.app.presentation.conversation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexusai.app.domain.models.ConversationMessage
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusTextField
import com.nexusai.app.presentation.NexusChip

@Composable
fun ConversationScreen(
    navController: androidx.navigation.NavHostController,
    npcId: String,
    npcName: String
) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[ConversationViewModel::class.java]

    val messages by viewModel.messages.collectAsState()
    val generating by viewModel.generating.collectAsState()
    val response by viewModel.response.collectAsState()
    val status by viewModel.status.collectAsState()

    var messageText by remember { mutableStateOf("") }

    viewModel.loadSessionsForNpc(npcId)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        TopAppBar(
            title = { Text(text = "Conversation Lab — $npcName") },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Habla con $npcName", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primaryContainer)
        Spacer(modifier = Modifier.height(8.dp))

        // Historial
        NexusCard(modifier = Modifier.weight(1f).padding(bottom = 12.dp)) {
            LazyColumn {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isPlayer) Arrangement.End else Arrangement.Start,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(12.dp)
                                .background(
                                    if (msg.isPlayer) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                                )
                                .padding(start = if (msg.isPlayer) 48.dp else 0.dp, end = if (msg.isPlayer) 0.dp else 48.dp)
                                .wrapContentWidth(align = if (msg.isPlayer) androidx.compose.ui.Alignment.End else androidx.compose.ui.Alignment.Start)
                        )
                    }
                }
                if (generating) {
                    Text(text = "Generando respuesta…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Entrada de mensaje
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            NexusTextField(
                value = messageText,
                onValueChange = { messageText = it },
                label = "Escribe un mensaje…",
                modifier = Modifier.weight(1f),
                enabled = !generating,
                singleLine = false
            )
            Spacer(modifier = Modifier.width(8.dp))
            NexusButton(
                onClick = {
                    if (messageText.isNotBlank()) {
                        viewModel.sendPlayerMessage(npcId, messageText)
                        messageText = ""
                    }
                },
                text = "Enviar",
                enabled = !generating && messageText.isNotBlank()
            )
            if (generating) {
                NexusButton(onClick = { viewModel.cancelGeneration() }, text = "Cancelar")
            }
        }

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}
