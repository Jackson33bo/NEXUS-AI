package com.nexusai.app.presentation.memory

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexusai.app.domain.models.MemoryEntry
import com.nexusai.app.domain.models.MemoryType
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusTextField
import com.nexusai.app.presentation.NexusChip

@Composable
fun MemoryScreen(
    navController: androidx.navigation.NavHostController,
    npcId: String,
    npcName: String
) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[MemoryViewModel::class.java]

    val memories by viewModel.memories.collectAsState()
    val status by viewModel.status.collectAsState()

    var newContent by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(MemoryType.EPISODIC) }
    var importance by remember { mutableStateOf(0.5) }

    viewModel.loadForNpc(npcId)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = { Text(text = "Memory Lab — $npcName") },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Administrador de recuerdos de $npcName", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primaryContainer)
        Spacer(modifier = Modifier.height(8.dp))

        // Tabs por tipo
        val types = MemoryType.values()
        var selectedTab by remember { mutableStateOf(types[0]) }

        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
            types.forEach { type ->
                val selected = selectedTab == type
                Button(
                    onClick = { selectedTab = type; viewModel.loadByType(npcId, type.name) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                ) {
                    Text(text = type.label, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        NexusSection(title = "Recuerdos (${memories.size})") {
            if (memories.isEmpty()) {
                Text(text = "Sin recuerdos para este NPC.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(memories) { m: MemoryEntry ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(8.dp)
                            ) {
                                Text(text = m.content, style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                                ) {
                                    Text(text = "[${m.type.label}] Importancia: ${"%.0f".format(m.importance * 100)}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "Fuente: ${m.source}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                NexusButton(onClick = { viewModel.delete(m.id.value) }, text = "Eliminar recuerdo")
                            }
                        }
                    }
                }
            }
        }

        // Añadir recuerdo
        NexusSection(title = "Añadir recuerdo") {
            NexusTextField(value = newContent, onValueChange = { newContent = it }, label = "Contenido del recuerdo")
            NexusTextField(value = importance.toString(), onValueChange = { importance = it.toDoubleOrNull() ?: 0.5 }, label = "Importancia (0-1)")
            NexusButton(onClick = {
                if (newContent.isNotBlank()) {
                    viewModel.add(newContent, npcId, selectedType, importance)
                    newContent = ""
                }
            }, text = "Guardar recuerdo")
        }

        NexusButton(onClick = { viewModel.consolidate(npcId) }, text = "Consolidar memoria")

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}
