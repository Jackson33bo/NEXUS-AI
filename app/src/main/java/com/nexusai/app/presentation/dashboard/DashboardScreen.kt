package com.nexusai.app.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusMetric
import com.nexusai.app.presentation.StateIndicator
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton

@Composable
fun DashboardScreen(navController: androidx.navigation.NavHostController) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[DashboardViewModel::class.java]

    val npcs by viewModel.npcs.collectAsState()
    val totalNpcs by viewModel.totalNpcs.collectAsState()
    val modelsInstalled by viewModel.modelsInstalled.collectAsState()
    val activeModel by viewModel.activeModel.collectAsState()
    val engineState by viewModel.engineState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "NEXUS Studio",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Motor de personajes vivos — v1.0.0",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Métricas principales
        val metrics = listOf(
            NexusMetric(label = "NPCs totales", value = totalNpcs.toString()),
            NexusMetric(label = "Modelos instalados", value = modelsInstalled.toString()),
            NexusMetric(label = "Modelo activo", value = activeModel ?: "Ninguno"),
            NexusMetric(label = "Estado del motor", value = engineState)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
        ) {
            items(metrics) { metric ->
                NexusCard(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        metric(modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
        }

        // Estado de inferencia
        NexusSection(title = "Estado de inferencia") {
            NexusCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Motor IA:", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(8.dp))
                    StateIndicator(state = engineState, modifier = Modifier.weight(1f))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Últimos NPCs
        NexusSection(title = "Últimos NPCs") {
            if (npcs.isEmpty()) {
                Text(text = "No hay NPCs creados. Crea tu primer personaje.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(npcs.take(5)) { npc ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = npc.personality.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                NexusButton(
                                    onClick = { navController.navigate("conversation?npcId=${npc.id.value}&npcName=${npc.personality.name}") },
                                    text = "Conversar"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
