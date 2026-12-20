package com.nexusai.app.presentation.engine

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
import com.nexusai.app.domain.models.ModelInfo
import com.nexusai.app.domain.models.ModelStatus
import com.nexusai.app.engine.inference.GenerationParams
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusTextField
import com.nexusai.app.presentation.NexusChip

@Composable
fun EngineScreen(navController: androidx.navigation.NavHostController) {
    val viewModel = androidx.lifecycle.ViewModelProvider(
        androidApp = androidx.lifecycle.LocalContext.current as androidx.activity.ComponentActivity,
        factory = androidx.lifecycle.ViewModelProvider.NewInstanceViewModelFactory()
    )[EngineViewModel::class.java]

    val models by viewModel.models.collectAsState()
    val status by viewModel.status.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    var modelName by remember { mutableStateOf("") }
    var contextSize by remember { mutableStateOf("4096") }
    var temperature by remember { mutableStateOf("0.7") }
    var maxTokens by remember { mutableStateOf("512") }
    var threads by remember { mutableStateOf("4") }
    var testPrompt by remember { mutableStateOf("Hola, ¿quién eres?") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text(text = "Motor IA", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primaryContainer)
        Text(text = "Administrador de modelos locales", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))

        // Lista de modelos
        NexusSection(title = "Modelos instalados") {
            if (models.isEmpty()) {
                Text(text = "No hay modelos instalados. Importa un modelo GGUF.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(models) { m: ModelInfo ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text(text = m.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primaryContainer)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    NexusChip(text = m.status.name)
                                }
                                Text(text = "Ruta: ${m.filePath}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = "Tamaño: ${"%.2f".format(m.sizeMb)} MB  |  Contexto: ${m.contextSize}  |  Hilos: ${m.threads}", style = MaterialTheme.typography.labelSmall)
                                Row {
                                    NexusButton(onClick = { viewModel.setActive(m.id.value) }, text = "Activar")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    NexusButton(onClick = { viewModel.testInference(m, testPrompt) }, text = "Probar inferencia")
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Importar modelo
        NexusSection(title = "Importar modelo GGUF") {
            NexusTextField(value = modelName, onValueChange = { modelName = it }, label = "Nombre del modelo")
            NexusTextField(value = contextSize, onValueChange = { contextSize = it }, label = "Contexto (tokens)")
            NexusTextField(value = temperature, onValueChange = { temperature = it }, label = "Temperatura")
            NexusTextField(value = maxTokens, onValueChange = { maxTokens = it }, label = "Máx. tokens")
            NexusTextField(value = threads, onValueChange = { threads = it }, label = "Hilos")
            NexusButton(onClick = {
                val model = ModelInfo(
                    id = com.nexusai.app.domain.models.ModelId.generate(),
                    name = modelName,
                    filePath = "",
                    sizeBytes = 0,
                    status = ModelStatus.NOT_INSTALLED,
                    contextSize = contextSize.toIntOrNull() ?: 4096,
                    temperature = temperature.toDoubleOrNull() ?: 0.7,
                    maxTokens = maxTokens.toIntOrNull() ?: 512,
                    threads = threads.toIntOrNull() ?: 4
                )
                viewModel.save(model)
                modelName = ""
            }, text = "Registrar modelo")
        }

        // Prueba de inferencia
        NexusSection(title = "Prueba de inferencia") {
            NexusTextField(value = testPrompt, onValueChange = { testPrompt = it }, label = "Prompt de prueba")
            NexusButton(
                onClick = {
                    val active = models.firstOrNull { it.status == ModelStatus.READY } ?: models.firstOrNull()
                    if (active != null) {
                        viewModel.testInference(active, testPrompt)
                    }
                },
                text = "Ejecutar prueba",
                enabled = !isBusy
            )
        }

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
        if (isBusy) {
            CircularProgressIndicator()
        }
    }
}
