package com.leroyfabbri.wfbuildrecommender.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.leroyfabbri.wfbuildrecommender.data.location.LocationHelper
import com.leroyfabbri.wfbuildrecommender.data.repository.AuthRepository
import com.leroyfabbri.wfbuildrecommender.data.repository.BuildRepository
import com.leroyfabbri.wfbuildrecommender.data.repository.SharedBuildRepository
import com.leroyfabbri.wfbuildrecommender.ui.screens.BuildDetailScreen
import com.leroyfabbri.wfbuildrecommender.ui.screens.BuildFormScreen
import com.leroyfabbri.wfbuildrecommender.ui.screens.BuildListScreen
import com.leroyfabbri.wfbuildrecommender.ui.screens.LoginScreen
import com.leroyfabbri.wfbuildrecommender.ui.screens.ProfileScreen
import com.leroyfabbri.wfbuildrecommender.ui.screens.SharedBuildsScreen
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.AuthViewModel
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.BuildViewModel
import com.leroyfabbri.wfbuildrecommender.ui.viewmodel.SharedBuildViewModel

private fun NavController.safeNavigate(route: String, builder: (NavOptionsBuilder.() -> Unit)? = null) {
    val isResumed = currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
    if (isResumed) {
        if (builder != null) navigate(route, builder) else navigate(route)
    }
}

@Composable
fun AppNavGraph(
    repository: BuildRepository,
    authRepository: AuthRepository,
    sharedBuildRepository: SharedBuildRepository
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val viewModel: BuildViewModel = viewModel(factory = BuildViewModel.Factory(repository))
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(authRepository))
    val sharedViewModel: SharedBuildViewModel = viewModel(
        factory = SharedBuildViewModel.Factory(sharedBuildRepository, LocationHelper(context))
    )

    val startDestination = if (authViewModel.isLoggedIn) Screen.BuildList.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onAuthenticated = {
                    navController.safeNavigate(Screen.BuildList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.BuildList.route) {
            BuildListScreen(
                viewModel = viewModel,
                onBuildClick = { id -> navController.safeNavigate(Screen.BuildDetail.createRoute(id)) },
                onAddClick = { navController.safeNavigate(Screen.BuildForm.createRoute()) },
                onLogout = {
                    authViewModel.signOut()
                    navController.safeNavigate(Screen.Login.route) {
                        popUpTo(Screen.BuildList.route) { inclusive = true }
                    }
                },
                onOpenSharedBuilds = { navController.safeNavigate(Screen.SharedBuilds.route) },
                onOpenProfile = { navController.safeNavigate(Screen.Profile.route) }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                currentUser = authRepository.currentUser,
                onBack = { navController.popBackStack() },
                onLogout = {
                    authViewModel.signOut()
                    navController.safeNavigate(Screen.Login.route) {
                        popUpTo(Screen.BuildList.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.SharedBuilds.route) {
            SharedBuildsScreen(
                viewModel = sharedViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BuildDetail.route,
            arguments = listOf(navArgument("buildId") { type = NavType.IntType })
        ) { backStackEntry ->
            val buildId = backStackEntry.arguments?.getInt("buildId") ?: -1
            BuildDetailScreen(
                buildId = buildId,
                viewModel = viewModel,
                sharedViewModel = sharedViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.safeNavigate(Screen.BuildForm.createRoute(id)) }
            )
        }

        composable(
            route = Screen.BuildForm.route,
            arguments = listOf(navArgument("buildId") { type = NavType.IntType; defaultValue = -1 })
        ) { backStackEntry ->
            val buildId = backStackEntry.arguments?.getInt("buildId") ?: -1
            BuildFormScreen(
                buildId = buildId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
