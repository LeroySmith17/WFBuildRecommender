package com.leroyfabbri.wfbuildrecommender.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import java.io.File
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.leroyfabbri.wfbuildrecommender.data.local.Build
import com.leroyfabbri.wfbuildrecommender.data.local.CatalogEntry
import com.leroyfabbri.wfbuildrecommender.data.local.ModCategory
import com.leroyfabbri.wfbuildrecommender.data.local.RecommendedBuildPresets
import com.leroyfabbri.wfbuildrecommender.data.local.catalogFor
import com.leroyfabbri.wfbuildrecommender.data.local.categoryIcon
import com.leroyfabbri.wfbuildrecommender.data.local.displayLabel
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.BuildViewModel
import androidx.compose.material3.ExposedDropdownMenuAnchorType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildFormScreen(
    buildId: Int,
    viewModel: BuildViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val isEditing = buildId != -1
    val existing by if (isEditing) viewModel.buildDetailFlow(buildId).collectAsState(initial = null)
    else remember { mutableStateOf(null) }
    val allMods by viewModel.allMods.collectAsState()

    var name by remember { mutableStateOf("") }
    var targetCategory by remember { mutableStateOf(ModCategory.WARFRAME) }
    var targetName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<String?>(null) }
    var equippedModIds by remember { mutableStateOf(setOf<Int>()) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(existing) {
        if (isEditing && existing != null && !initialized) {
            val item = existing!!
            name = item.build.name
            targetCategory = item.build.targetCategory
            targetName = item.build.targetName
            notes = item.build.notes
            imageUri = item.build.imageUri
            equippedModIds = item.mods.map { it.id }.toSet()
            initialized = true
        }
    }

    fun onCategoryChange(newCategory: ModCategory) {
        if (newCategory != targetCategory) {
            targetCategory = newCategory
            targetName = ""
            equippedModIds = emptySet()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let { imageUri = it.toString() } }

    val context = LocalContext.current
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            imageUri = pendingCameraUri?.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Modifica build" else "Nuova build") },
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
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome build") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))

            Text("Tipo di build", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModCategory.entries.forEach { category ->
                    FilterChip(
                        selected = targetCategory == category,
                        onClick = { onCategoryChange(category) },
                        label = { Text(category.displayLabel()) }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            TargetDropdown(
                label = targetCategory.displayLabel(),
                selected = targetName,
                options = catalogFor(targetCategory),
                onSelected = { targetName = it }
            )

            catalogFor(targetCategory).find { it.name == targetName }?.let { info ->
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(info.imageRes),
                        contentDescription = targetName,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                    )
                    Text(
                        text = targetName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            if (targetName.isNotBlank()) {
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(categoryIcon(targetCategory)),
                        contentDescription = targetCategory.name,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        "Mod disponibili (${targetCategory.displayLabel()})",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                val relevantMods = allMods.filter { it.category == targetCategory }
                relevantMods.forEach { mod ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Checkbox(
                            checked = equippedModIds.contains(mod.id),
                            onCheckedChange = { checked ->
                                equippedModIds = if (checked) equippedModIds + mod.id else equippedModIds - mod.id
                            }
                        )
                        Text(mod.name, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            }

            if (targetCategory == ModCategory.WARFRAME && targetName.isNotBlank()) {
                val hasPreset = RecommendedBuildPresets.forWarframe(targetName) != null
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        RecommendedBuildPresets.forWarframe(targetName)?.let { recommendedNames ->
                            equippedModIds = allMods
                                .filter { it.name in recommendedNames }
                                .map { it.id }
                                .toSet()
                        }
                    },
                    enabled = hasPreset,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Build consigliata per $targetName")
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(16.dp))
            Text("Immagine", style = MaterialTheme.typography.titleSmall)
            imageUri?.let {
                AsyncImage(model = it, contentDescription = "Anteprima", modifier = Modifier.fillMaxWidth().height(160.dp))
                Spacer(Modifier.height(4.dp))
            }
            OutlinedButton(onClick = {
                imagePicker.launch(
                    androidx.activity.result.PickVisualMediaRequest(
                        ActivityResultContracts.PickVisualMedia.ImageOnly
                    )
                )
            }) { Text(if (imageUri == null) "Scegli immagine dalla galleria" else "Cambia immagine") }

            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = {
                val uri = createCameraImageUri(context)
                pendingCameraUri = uri
                cameraLauncher.launch(uri)
            }) { Text("Scatta una foto") }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    val build = Build(
                        id = if (isEditing) buildId else 0,
                        name = name,
                        targetCategory = targetCategory,
                        targetName = targetName,
                        notes = notes,
                        imageUri = imageUri,
                        isFavorite = existing?.build?.isFavorite ?: false
                    )
                    viewModel.saveBuild(build, equippedModIds) { onSaved() }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank() && targetName.isNotBlank()
            ) {
                Text("Salva build")
            }
        }
    }
}

private fun createCameraImageUri(context: Context): Uri {
    val cameraDir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File(cameraDir, "build_photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetDropdown(
    label: String,
    selected: String,
    options: List<CatalogEntry>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { info ->
                DropdownMenuItem(
                    text = { Text(info.name) },
                    leadingIcon = {
                        Image(
                            painter = painterResource(info.imageRes),
                            contentDescription = info.name,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )
                    },
                    onClick = {
                        onSelected(info.name)
                        expanded = false
                    }
                )
            }
        }
    }
}
