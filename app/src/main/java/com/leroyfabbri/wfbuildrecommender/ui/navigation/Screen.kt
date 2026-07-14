package com.leroyfabbri.wfbuildrecommender.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")

    data object BuildList : Screen("build_list")

    data object BuildDetail : Screen("build_detail/{buildId}") {
        fun createRoute(buildId: Int) = "build_detail/$buildId"
    }

    data object BuildForm : Screen("build_form?buildId={buildId}") {
        fun createRoute(buildId: Int = -1) = "build_form?buildId=$buildId"
    }

    data object SharedBuilds : Screen("shared_builds")

    data object Profile : Screen("profile")
}
