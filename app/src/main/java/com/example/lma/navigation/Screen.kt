package com.example.lma.navigation

sealed class Screen(val route: String) {

    data object Archive : Screen("archive")

    data object SubmitCase : Screen("submit_case")

    data object Watchlist : Screen("watchlist")

    data object CaseDetails : Screen("case_details/{caseId}") {
        fun createRoute(caseId: Int): String = "case_details/$caseId"
    }

    data object EditCase : Screen("edit_case/{caseId}") {
        fun createRoute(caseId: Int): String = "edit_case/$caseId"
    }

    data object Login : Screen("login")

    data object Register : Screen("register")

    data object Profile : Screen("profile")
}