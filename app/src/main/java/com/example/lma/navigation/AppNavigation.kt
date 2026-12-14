package com.example.lma.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lma.data.ArchiveRepository
import com.example.lma.data.AuthRepository
import com.example.lma.data.local.TokenManager
import com.example.lma.data.remote.RetrofitClient
import com.example.lma.ui.archive.ArchiveScreen
import com.example.lma.ui.auth.LoginScreen
import com.example.lma.ui.auth.ProfileScreen
import com.example.lma.ui.auth.RegisterScreen
import com.example.lma.ui.components.GlobalSnackbar
import com.example.lma.ui.details.CaseDetailsScreen
import com.example.lma.ui.submit.SubmitCaseScreen
import com.example.lma.ui.watchlist.WatchlistScreen
import com.example.lma.viewmodel.ArchiveViewModel
import com.example.lma.viewmodel.ArchiveViewModelFactory
import com.example.lma.viewmodel.AuthState
import com.example.lma.viewmodel.AuthViewModel
import com.example.lma.viewmodel.AuthViewModelFactory
import com.example.lma.data.local.ArchiveDatabaseProvider

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    val database = remember {
        ArchiveDatabaseProvider.getDatabase(context)
    }

    val tokenManager = remember {
        TokenManager(context.applicationContext)
    }

    val archiveRepository = remember {
        ArchiveRepository(
            api = RetrofitClient.getArchiveApi(context),
            mediaCaseDao = database.mediaCaseDao(),
            recoveryEventDao = database.recoveryEventDao()
        )
    }

    val authRepository = remember {
        AuthRepository(
            api = RetrofitClient.getAuthApi(context),
            tokenManager = tokenManager
        )
    }

    val archiveViewModel: ArchiveViewModel = viewModel(
        factory = ArchiveViewModelFactory(archiveRepository)
    )

    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository)
    )

    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(authUiState.authState, currentRoute) {
        if (
            authUiState.authState is AuthState.Authenticated &&
            (currentRoute == Screen.Login.route ||
                    currentRoute == Screen.Register.route)
        ) {
            navController.navigate(Screen.Profile.route) {
                popUpTo(currentRoute!!) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Archive.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Archive.route) {
                ArchiveScreen(
                    viewModel = archiveViewModel,
                    authViewModel = authViewModel,
                    onCaseClick = { caseId ->
                        navController.navigate(
                            Screen.CaseDetails.createRoute(caseId)
                        )
                    },
                    onSubmitClick = {
                        if (authUiState.authState is AuthState.Authenticated) {
                            navController.navigate(Screen.SubmitCase.route)
                        } else {
                            navController.navigate(Screen.Login.route)
                        }
                    },
                    onWatchlistClick = {
                        navController.navigate(Screen.Watchlist.route)
                    },
                    onAccountClick = {
                        navController.navigate(Screen.Profile.route)
                    },
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }

            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    },
                    onBack = {
                        navController.popBackStack(
                            route = Screen.Archive.route,
                            inclusive = false
                        )
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    onBack = {
                        navController.popBackStack(
                            route = Screen.Archive.route,
                            inclusive = false
                        )
                    }
                )
            }

            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = authViewModel,
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route)
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.SubmitCase.route) {
                SubmitCaseScreen(
                    viewModel = archiveViewModel,
                    authViewModel = authViewModel,
                    onLoginClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.SubmitCase.route) {
                                inclusive = true
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    },
                    onSubmitted = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Screen.Watchlist.route) {
                WatchlistScreen(
                    viewModel = archiveViewModel,
                    authViewModel = authViewModel,
                    onCaseClick = { caseId ->
                        navController.navigate(
                            Screen.CaseDetails.createRoute(caseId)
                        )
                    },
                    onBack = {
                        navController.popBackStack()
                    },
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    }
                )
            }

            composable(
                route = Screen.CaseDetails.route,
                arguments = listOf(
                    navArgument("caseId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val caseId = requireNotNull(
                    backStackEntry.arguments?.getInt("caseId")
                )

                CaseDetailsScreen(
                    caseId = caseId,
                    viewModel = archiveViewModel,
                    authViewModel = authViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onLoginClick = {
                        navController.navigate(Screen.Login.route)
                    },
                    onEditClick = { id ->
                        if (authUiState.authState is AuthState.Authenticated) {
                            navController.navigate(
                                Screen.EditCase.createRoute(id)
                            )
                        } else {
                            navController.navigate(Screen.Login.route)
                        }
                    }
                )
            }

            composable(
                route = Screen.EditCase.route,
                arguments = listOf(
                    navArgument("caseId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->
                val caseId = requireNotNull(
                    backStackEntry.arguments?.getInt("caseId")
                )

                SubmitCaseScreen(
                    viewModel = archiveViewModel,
                    authViewModel = authViewModel,
                    caseId = caseId,
                    onLoginClick = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.EditCase.route) {
                                inclusive = true
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    },
                    onSubmitted = {
                        navController.popBackStack()
                    }
                )
            }
        }

        GlobalSnackbar(viewModel = archiveViewModel)
    }
}