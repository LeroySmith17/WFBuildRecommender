package com.leroyfabbri.wfbuildrecommender

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.leroyfabbri.wfbuildrecommender.data.local.AppDatabase
import com.leroyfabbri.wfbuildrecommender.data.repository.AuthRepository
import com.leroyfabbri.wfbuildrecommender.data.repository.BuildRepository
import com.leroyfabbri.wfbuildrecommender.data.repository.SharedBuildRepository
import com.leroyfabbri.wfbuildrecommender.ui.navigation.AppNavGraph
import com.leroyfabbri.wfbuildrecommender.ui.theme.WarframeBuildsTheme

class MainActivity : ComponentActivity() {

    private val repository: BuildRepository by lazy {
        val database = AppDatabase.getInstance(applicationContext)
        BuildRepository(
            buildDao = database.buildDao(),
            modDao = database.modDao()
        )
    }

    private val authRepository: AuthRepository by lazy { AuthRepository() }
    private val sharedBuildRepository: SharedBuildRepository by lazy { SharedBuildRepository() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WarframeBuildsApp(
                repository = repository,
                authRepository = authRepository,
                sharedBuildRepository = sharedBuildRepository
            )
        }
    }
}

@Composable
fun WarframeBuildsApp(
    repository: BuildRepository,
    authRepository: AuthRepository,
    sharedBuildRepository: SharedBuildRepository
) {
    WarframeBuildsTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            AppNavGraph(
                repository = repository,
                authRepository = authRepository,
                sharedBuildRepository = sharedBuildRepository
            )
        }
    }
}
