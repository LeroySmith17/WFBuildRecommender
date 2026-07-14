package com.leroyfabbri.wfbuildrecommender.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.leroyfabbri.wfbuildrecommender.data.local.categoryIcon
import com.leroyfabbri.wfbuildrecommender.data.local.displayLabel
import com.leroyfabbri.wfbuildrecommender.data.local.imageForTarget
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.BuildViewModel
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.ShareState
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.SharedBuildViewModel
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildDetailScreen(
    buildId: Int,
    viewModel: BuildViewModel,
    sharedViewModel: SharedBuildViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit
) {
    val buildWithMods by viewModel.buildDetailFlow(buildId).collectAsState(initial = null)
    var showDeleteDialog by remember { mutableStateOf(false) }
    val shareState by sharedViewModel.shareState.collectAsState()
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            buildWithMods?.let { item -> sharedViewModel.shareBuild(item.build, item.mods.map { it.name }) }
        }
    }

    fun requestShare() {
        val hasPermission = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            buildWithMods?.let { item -> sharedViewModel.shareBuild(item.build, item.mods.map { it.name }) }
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(shareState) {
        if (shareState is ShareState.Shared || shareState is ShareState.Error) {
            kotlinx.coroutines.delay(3.seconds)
            sharedViewModel.resetShareState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(buildWithMods?.build?.name ?: "Dettagli build") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro")
                    }
                },
                actions = {
                    buildWithMods?.let { item ->
                        IconButton(onClick = { shareBuildAsText(context, item) }) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Condividi (testo)")
                        }
                        IconButton(onClick = ::requestShare) {
                            Icon(Icons.Default.Public, contentDescription = "Condividi nel mondo (GPS)")
                        }
                        IconButton(onClick = { viewModel.toggleFavorite(item.build) }) {
                            Icon(
                                imageVector = if (item.build.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Preferito"
                            )
                        }
                        IconButton(onClick = { onEdit(buildId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifica")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Elimina")
                        }
                    }
                }
            )
        }
    ) { padding ->
        val item = buildWithMods
        if (item == null) {
            Text("Build non trovata", modifier = Modifier.padding(padding).padding(16.dp))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when (shareState) {
                is ShareState.LocatingDevice -> ShareStatusRow("Rilevo la posizione...")
                is ShareState.ResolvingCountry -> ShareStatusRow("Determino la nazione...")
                is ShareState.Shared -> Text(
                    "Build condivisa!",
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                is ShareState.Error -> Text(
                    (shareState as ShareState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                else -> {}
            }

            imageForTarget(item.build.targetCategory, item.build.targetName)?.let { imageRes ->
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = item.build.targetName,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                "${item.build.targetCategory.displayLabel()}: ${item.build.targetName}",
                style = MaterialTheme.typography.bodyLarge
            )

            item.build.imageUri?.let { uri ->
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = "Immagine build",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            if (item.build.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Note", style = MaterialTheme.typography.titleSmall)
                Text(item.build.notes, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(categoryIcon(item.build.targetCategory)),
                    contentDescription = item.build.targetCategory.name,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    "Mod equipaggiate",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (item.mods.isEmpty()) {
                Text("Nessuna mod equipaggiata.", style = MaterialTheme.typography.bodyMedium)
            } else {
                item.mods.forEach { mod ->
                    Text("• ${mod.name} (${mod.polarity})", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Eliminare questa build?") },
                text = { Text("L'azione non può essere annullata.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteBuild(item.build)
                        showDeleteDialog = false
                        onBack()
                    }) { Text("Elimina") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Annulla") }
                }
            )
        }
    }
}

@Composable
private fun ShareStatusRow(message: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 8.dp)
    ) {
        CircularProgressIndicator(modifier = Modifier.size(16.dp))
        Text(message, modifier = Modifier.padding(start = 8.dp))
    }
}

/**
 * Apre il selettore di condivisione di sistema (WhatsApp, email, ecc.)
 * con un riassunto testuale della build. A differenza della condivisione
 * GPS, qui non serve nessun permesso: è un semplice intent implicito.
 */
private fun shareBuildAsText(context: android.content.Context, item: com.leroyfabbri.wfbuildrecommender.data.local.BuildWithMods) {
    val text = buildString {
        appendLine("Build: ${item.build.name}")
        appendLine("${item.build.targetCategory.displayLabel()}: ${item.build.targetName}")
        if (item.build.notes.isNotBlank()) {
            appendLine("Note: ${item.build.notes}")
        }
        appendLine()
        appendLine("Mod equipaggiate:")
        if (item.mods.isEmpty()) {
            append("Nessuna")
        } else {
            append(item.mods.joinToString("\n") { "- ${it.name} (${it.polarity})" })
        }
    }

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Condividi build"))
}
