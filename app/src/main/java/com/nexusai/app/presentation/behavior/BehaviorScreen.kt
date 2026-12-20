package com.nexusai.app.presentation.behavior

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
import com.nexusai.app.domain.models.BehaviorGraph
import com.nexusai.app.domain.models.NodeId
import com.nexusai.app.domain.models.NodeType
import com.nexusai.app.domain.models.BehaviorNode
import com.nexusai.app.domain.models.BehaviorEdge
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusTextField
import com.nexusai.app.presentation.NexusChip

@Composable
fun BehaviorScreen(navController: androidx.navigation.NavHostController) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[BehaviorViewModel::class.java]

    val graphs by viewModel.graphs.collectAsState()
    val status by viewModel.status.collectAsState()

    var graphName by remember { mutableStateOf("") }
    var selectedGraph by remember { mutableStateOf<BehaviorGraph?>(null) }

    viewModel.load()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text(text = "Behavior Designer", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primaryContainer)
        Text(text = "Editor de reglas y autonomía", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))

        // Lista de comportamientos
        NexusSection(title = "Comportamientos") {
            if (graphs.isEmpty()) {
                Text(text = "No hay comportamientos creados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(graphs) { g: BehaviorGraph ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text(text = g.name, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.weight(1f))
                                NexusButton(onClick = { selectedGraph = g }, text = "Editar")
                                NexusButton(onClick = { viewModel.execute(g.id) }, text = "Ejecutar")
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Editor de nodos
        NexusSection(title = "Nodos disponibles") {
        Row {
            listOf("Inicio", "Condición", "Decisión", "Objetivo", "Acción", "Evento", "Espera", "Finalización").forEach { label ->
                NexusChip(text = label)
            }
        }
        }

        NexusSection(title = "Crear gráfico") {
            NexusTextField(value = graphName, onValueChange = { graphName = it }, label = "Nombre del comportamiento")
            NexusButton(onClick = {
                if (graphName.isNotBlank()) {
                    val graph = BehaviorGraph(
                        name = graphName,
                        nodes = listOf(
                            BehaviorNode(id = NodeId.generate(), type = NodeType.Start, label = "Inicio", posX = 100f, posY = 100f),
                            BehaviorNode(id = NodeId.generate(), type = NodeType.End, label = "Final", posX = 300f, posY = 100f)
                        ),
                        edges = emptyList(),
                        entryNodeId = NodeId.generate()
                    )
                    viewModel.save(graph)
                    graphName = ""
                }
            }, text = "Guardar comportamiento")
        }

        selectedGraph?.let { g ->
            NexusSection(title = "Gráfico: ${g.name}") {
                Text(text = "Nodos: ${g.nodes.size}, Aristas: ${g.edges.size}", style = MaterialTheme.typography.bodyMedium)
                NexusButton(onClick = { viewModel.execute(g.id) }, text = "Ejecutar comportamiento")
            }
        }

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}
