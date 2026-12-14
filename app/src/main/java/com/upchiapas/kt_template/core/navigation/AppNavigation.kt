package com.upchiapas.kt_template.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upchiapas.kt_template.auth.presentation.screens.LoginScreen
import com.upchiapas.kt_template.auth.presentation.screens.RegisterScreen
import com.upchiapas.kt_template.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kt_template.auth.presentation.viewmodels.RegisterViewModel
import com.upchiapas.kt_template.cultivos.presentation.screens.CultivosScreen
import com.upchiapas.kt_template.cultivos.presentation.screens.ParcelaDetailScreen
import com.upchiapas.kt_template.cultivos.presentation.screens.ParcelaFormScreen
import com.upchiapas.kt_template.cultivos.presentation.viewmodels.CultivosViewModel
import com.upchiapas.kt_template.cultivos.presentation.viewmodels.ParcelaDetailViewModel
import com.upchiapas.kt_template.cultivos.presentation.viewmodels.ParcelaFormViewModel

object AppRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val PARCELA_DETAIL = "parcela_detail/{parcelaId}"
    const val PARCELA_FORM = "parcela_form?parcelaId={parcelaId}"

    const val RESULT_MESSAGE_KEY = "operation_result_message"
    const val REFRESH_HOME_KEY = "refresh_home_needed"

    fun parcelaDetail(parcelaId: Int): String = "parcela_detail/$parcelaId"
    fun parcelaFormCreate(): String = "parcela_form?parcelaId=-1"
    fun parcelaFormEdit(parcelaId: Int): String = "parcela_form?parcelaId=$parcelaId"
}

@Composable
fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = AppRoutes.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(AppRoutes.REGISTER)
                }
            )
        }

        composable(route = AppRoutes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory)
            RegisterScreen(
                viewModel = registerViewModel,
                onRegisterSuccess = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = AppRoutes.HOME) { backStackEntry ->
            val cultivosViewModel: CultivosViewModel = viewModel(factory = CultivosViewModel.Factory)

            val resultMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(AppRoutes.RESULT_MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            val refreshNeeded by backStackEntry.savedStateHandle
                .getStateFlow(AppRoutes.REFRESH_HOME_KEY, false)
                .collectAsStateWithLifecycle()

            LaunchedEffect(resultMessage) {
                val msg = resultMessage
                if (msg != null) {
                    backStackEntry.savedStateHandle[AppRoutes.RESULT_MESSAGE_KEY] = null
                    backStackEntry.savedStateHandle[AppRoutes.REFRESH_HOME_KEY] = false
                    cultivosViewModel.onExternalOperationMessage(msg)
                }
            }

            LaunchedEffect(refreshNeeded) {
                if (refreshNeeded && resultMessage == null) {
                    backStackEntry.savedStateHandle[AppRoutes.REFRESH_HOME_KEY] = false
                    cultivosViewModel.loadParcelas()
                }
            }

            CultivosScreen(
                viewModel = cultivosViewModel,
                onCreateParcela = {
                    navController.navigate(AppRoutes.parcelaFormCreate())
                },
                onOpenDetail = { parcelaId ->
                    navController.navigate(AppRoutes.parcelaDetail(parcelaId))
                },
                onEditParcela = { parcelaId ->
                    navController.navigate(AppRoutes.parcelaFormEdit(parcelaId))
                },
                onLoggedOut = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = AppRoutes.PARCELA_DETAIL,
            arguments = listOf(
                navArgument("parcelaId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val detailViewModel: ParcelaDetailViewModel =
                viewModel(factory = ParcelaDetailViewModel.Factory)

            val resultMessage by backStackEntry.savedStateHandle
                .getStateFlow<String?>(AppRoutes.RESULT_MESSAGE_KEY, null)
                .collectAsStateWithLifecycle()

            LaunchedEffect(resultMessage) {
                val msg = resultMessage
                if (msg != null) {
                    backStackEntry.savedStateHandle[AppRoutes.RESULT_MESSAGE_KEY] = null
                    detailViewModel.onExternalUpdateMessage(msg)
                }
            }

            ParcelaDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditParcela = { parcelaId ->
                    navController.navigate(AppRoutes.parcelaFormEdit(parcelaId))
                },
                onDeleted = { deletedMessage ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(AppRoutes.RESULT_MESSAGE_KEY, deletedMessage)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = AppRoutes.PARCELA_FORM,
            arguments = listOf(
                navArgument("parcelaId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            val formViewModel: ParcelaFormViewModel =
                viewModel(factory = ParcelaFormViewModel.Factory)

            ParcelaFormScreen(
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaved = { savedMessage ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(AppRoutes.RESULT_MESSAGE_KEY, savedMessage)

                    // Si veníamos desde la pantalla de Detalle, marcamos Home para refrescar al volver
                    runCatching {
                        navController.getBackStackEntry(AppRoutes.HOME)
                            .savedStateHandle[AppRoutes.REFRESH_HOME_KEY] = true
                    }

                    navController.popBackStack()
                }
            )
        }
    }
}
