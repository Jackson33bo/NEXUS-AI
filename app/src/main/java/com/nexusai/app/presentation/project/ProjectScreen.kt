package com.nexusai.app.presentation.project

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
import com.nexusai.app.domain.models.Project
import com.nexusai.app.presentation.NexusCard
import com.nexusai.app.presentation.NexusSection
import com.nexusai.app.presentation.NexusButton
import com.nexusai.app.presentation.NexusTextField
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ProjectScreen(navController: androidx.navigation.NavHostController) {
    val context = androidx.lifecycle.LocalContext.current
    val activity = context as androidx.activity.ComponentActivity
    val viewModel = ViewModelProvider(activity, ViewModelProvider.NewInstanceViewModelFactory())[ProjectViewModel::class.java]

    val projects by viewModel.projects.collectAsState()
    val status by viewModel.status.collectAsState()

    var newName by remember { mutableStateOf("") }

    // Launchers para seleccionar archivos
    var openZipLauncher by remember { mutableStateOf<ActivityResultContracts.OpenDocument?>(null) }
    var saveZipLauncher by remember { mutableStateOf<ActivityResultContracts.CreateDocument?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        Text(text = "Project Manager", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primaryContainer)
        Text(text = "Gestión de mundos y proyectos", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))

        NexusSection(title = "Proyectos") {
            if (projects.isEmpty()) {
                Text(text = "No hay proyectos creados.", style = MaterialTheme.typography.bodyMedium)
            } else {
                LazyColumn {
                    items(projects) { p: Project ->
                        NexusCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                Text(text = p.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primaryContainer)
                                Text(text = "Personajes: ${p.characters.size}  |  Comportamientos: ${p.behaviors.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row {
                                    NexusButton(onClick = { viewModel.save(p) }, text = "Guardar")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    NexusButton(onClick = { viewModel.delete(p.id.value) }, text = "Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        NexusSection(title = "Crear proyecto") {
            NexusTextField(value = newName, onValueChange = { newName = it }, label = "Nombre del proyecto")
            NexusButton(onClick = {
                if (newName.isNotBlank()) {
                    viewModel.create(newName)
                    newName = ""
                }
            }, text = "Crear proyecto")
        }

        Row {
            NexusButton(onClick = {
                val launcher = ActivityResultContracts.CreateDocument("application/zip")
                saveZipLauncher = launcher
                // Se lanza a través del ActivityResultCaller
                (context as androidx.activity.ComponentActivity).registerForActivityResult(launcher) { uri ->
                    uri?.let {
                        val project = projects.firstOrNull() ?: return@let
                        val ok = viewModel.export(project, it.toString())
                        if (ok) status = "Proyecto exportado" else status = "Error al exportar"
                    }
                }
                // Nota: en este contexto simplificado, usamos un intent directo
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/zip"
                    putExtra(Intent.EXTRA_TITLE, "nexus_project.zip")
                }
                (context as androidx.activity.ComponentActivity).startActivityForResult(intent, 1001)
            }, text = "Exportar ZIP")
            Spacer(modifier = Modifier.width(8.dp))
            NexusButton(onClick = {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/zip"
                }
                (context as androidx.activity.ComponentActivity).startActivityForResult(intent, 1002)
            }, text = "Importar ZIP")
        }

        status?.let { s ->
            Text(text = s, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
        }
    }
}
