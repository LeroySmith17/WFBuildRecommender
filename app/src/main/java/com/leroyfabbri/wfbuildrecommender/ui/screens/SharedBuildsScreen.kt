package com.leroyfabbri.wfbuildrecommender.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.leroyfabbri.wfbuildrecommender.data.remote.SharedBuildEntry
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.SharedBuildViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SharedBuildsScreen(
    viewModel: SharedBuildViewModel,
    onBack: () -> Unit
) {
    val countries by viewModel.countries.collectAsState()
    val selectedCountry by viewModel.selectedCountry.collectAsState()
    val sharedBuilds by viewModel.sharedBuilds.collectAsState()
    var selectedEntry by remember { mutableStateOf<SharedBuildEntry?>(null) }

    LaunchedEffect(Unit) { viewModel.loadAvailableCountries() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Build del mondo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (countries.isEmpty()) {
                Text("Nessuna build condivisa. Sii il primo")
            } else {
                Text("Seleziona una nazione", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.padding(top = 8.dp))

                LazyRow {
                    items(countries) { country ->
                        FilterChip(
                            selected = selectedCountry == country,
                            onClick = { viewModel.selectCountry(country) },
                            label = { Text(country) },
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(top = 16.dp))

                when {
                    selectedCountry == null -> Text("Scegli una nazione per vedere le build condivise")
                    sharedBuilds.isEmpty() -> Text("Nessuna build condivisa per $selectedCountry")
                    else -> LazyColumn {
                        items(sharedBuilds, key = { it.id }) { entry ->
                            SharedBuildItem(entry, onClick = { selectedEntry = entry })
                        }
                    }
                }
            }
        }

        selectedEntry?.let { entry ->
            AlertDialog(
                onDismissRequest = { selectedEntry = null },
                title = { Text(entry.buildName) },
                text = {
                    Column {
                        Text("${entry.targetCategory}: ${entry.targetName}", style = MaterialTheme.typography.bodyMedium)
                        Text("Nazione: ${entry.country}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.padding(top = 12.dp))
                        Text("Mod equipaggiate", style = MaterialTheme.typography.titleSmall)
                        if (entry.modNames.isEmpty()) {
                            Text("Nessuna mod equipaggiata.", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            entry.modNames.forEach { modName ->
                                Text("• $modName", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedEntry = null }) { Text("Chiudi") }
                }
            )
        }
    }
}

@Composable
private fun SharedBuildItem(entry: SharedBuildEntry, onClick: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(entry.buildName, style = MaterialTheme.typography.titleMedium)
            Text("${entry.targetCategory}: ${entry.targetName}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Pubblicata il ${dateFormat.format(Date(entry.sharedAt))}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
