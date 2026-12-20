package com.nexusai.app.presentation.npccreator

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
import com.nexusai.app.domain.models.EmotionState
import com.nexusai.app.domain.models.EmotionType
import com.nexusai.app.domain.models.Npc
import com.nexusai.app.domain.models.Personality
import com.nexusai.app.domain.models.Relationship
import com.nexusai.app.domain.models.RelationshipType
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusOutlinedButton
import com.nexusai.app.presentation.NexusTextField
import com.nexusai.app.presentation.NexusChip

@Composable
fun NpcCreatorScreen(navController: androidx.navigation.NavHostController) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[NpcCreatorViewModel::class.java]

    val npcs by viewModel.npcs.collectAsState()
    val selected by viewModel.selected.collectAsState()
    val status by viewModel.status.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text(text = "Creador de NPCs", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primaryContainer)
        Text(text = "Diseña personajes inteligentes", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))

        // Lista de NPCs
        NexusSection(title = "Personajes") {
            if (npcs.isEmpty()) {
                Text(text = "No hay NPCs creados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(npcs) { npc ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text(text = npc.personality.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.weight(1f))
                                NexusButton(onClick = { viewModel.select(npc) }, text = "Editar")
                                NexusOutlinedButton(onClick = { navController.navigate("conversation?npcId=${npc.id.value}&npcName=${npc.personality.name}") }, text = "Probar")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Formulario de edición
        selected?.let { npc ->
            NexusSection(title = "Editar: ${npc.personality.name}") {
                var name by remember { mutableStateOf(npc.personality.name) }
                var profession by remember { mutableStateOf(npc.personality.profession) }
                var description by remember { mutableStateOf(npc.personality.description) }
                var biography by remember { mutableStateOf(npc.personality.biography) }
                var traits by remember { mutableStateOf(npc.personality.traits.joinToString { it.name }) }
                var temperament by remember { mutableStateOf(npc.personality.temperament) }
                var speakingStyle by remember { mutableStateOf(npc.personality.speakingStyle) }

                NexusTextField(value = name, onValueChange = { name = it }, label = "Nombre")
                NexusTextField(value = profession, onValueChange = { profession = it }, label = "Profesión")
                NexusTextField(value = description, onValueChange = { description = it }, label = "Descripción")
                NexusTextField(value = biography, onValueChange = { biography = it }, label = "Biografía", singleLine = false)
                NexusTextField(value = traits, onValueChange = { traits = it }, label = "Rasgos (separados por coma)")
                NexusTextField(value = temperament, onValueChange = { temperament = it }, label = "Temperamento")
                NexusTextField(value = speakingStyle, onValueChange = { speakingStyle = it }, label = "Forma de hablar")

                Spacer(modifier = Modifier.height(12.dp))
                Row {
                    NexusButton(onClick = {
                        val updatedTraits = traits.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            .mapIndexed { i, t -> com.nexusai.app.domain.models.Trait(t, 0.5) }
                        val personality = Personality(
                            name = name, id = npc.personality.id, profession = profession,
                            description = description, biography = biography,
                            traits = updatedTraits, temperament = temperament, speakingStyle = speakingStyle,
                            sociability = npc.personality.sociability, trustBase = npc.personality.trustBase,
                            memoryEnabled = npc.personality.memoryEnabled,
                            emotionEnabled = npc.personality.emotionEnabled,
                            autonomyEnabled = npc.personality.autonomyEnabled,
                            initiativeLevel = npc.personality.initiativeLevel,
                            maxContextTokens = npc.personality.maxContextTokens
                        )
                        viewModel.savePersonality(npc.id.value, personality)
                    }, text = "Guardar personalidad")
                    Spacer(modifier = Modifier.width(8.dp))
                    NexusButton(onClick = { viewModel.delete(npc.id.value) }, text = "Eliminar", enabled = true)
                }
            }

            // Emociones
            NexusSection(title = "Estado emocional") {
                val emotionState = viewModel // no usamos directamente, mostramos controles
                var joy by remember { mutableStateOf(0.0) }
                var trust by remember { mutableStateOf(0.0) }
                var curiosity by remember { mutableStateOf(0.0) }

                Row {
                    NexusChip(text = "Alegría: ${"%.0f".format(joy * 100)}%")
                    NexusChip(text = "Confianza: ${"%.0f".format(trust * 100)}%")
                    NexusChip(text = "Curiosidad: ${"%.0f".format(curiosity * 100)}%")
                }
                Slider(value = joy, onValueChange = { joy = it }, valueRange = 0.0..1.0)
                Slider(value = trust, onValueChange = { trust = it }, valueRange = 0.0..1.0)
                Slider(value = curiosity, onValueChange = { curiosity = it }, valueRange = 0.0..1.0)
                NexusButton(onClick = {
                    val state = EmotionState(
                        emotions = mapOf(
                            EmotionType.JOY to com.nexusai.app.domain.models.EmotionValue(EmotionType.JOY, joy),
                            EmotionType.TRUST to com.nexusai.app.domain.models.EmotionValue(EmotionType.TRUST, trust),
                            EmotionType.CURIOSITY to com.nexusai.app.domain.models.EmotionValue(EmotionType.CURIOSITY, curiosity)
                        )
                    )
                    viewModel.updateEmotion(npc.id.value, state)
                }, text = "Aplicar emociones")
            }
        }

        // Crear nuevo
        NexusSection(title = "Crear NPC por defecto") {
            var newName by remember { mutableStateOf("") }
            var newProfession by remember { mutableStateOf("") }
            NexusTextField(value = newName, onValueChange = { newName = it }, label = "Nombre")
            NexusTextField(value = newProfession, onValueChange = { newProfession = it }, label = "Profesión")
            NexusButton(onClick = {
                if (newName.isNotBlank() && newProfession.isNotBlank()) {
                    viewModel.createDefault(newName, newProfession)
                }
            }, text = "Crear NPC")
        }

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}
