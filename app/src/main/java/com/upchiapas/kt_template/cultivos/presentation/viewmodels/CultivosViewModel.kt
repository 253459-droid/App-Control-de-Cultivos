package com.upchiapas.kt_template.cultivos.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upchiapas.kt_template.KtApplication
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import com.upchiapas.kt_template.cultivos.domain.model.Parcela
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CultivosViewModel(
    private val cultivosRepository: CultivosRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CultivosUiState())
    val uiState: StateFlow<CultivosUiState> = _uiState.asStateFlow()

    init {
        loadParcelas()
    }

    fun loadParcelas() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = cultivosRepository.getParcelas()
            result.fold(
                onSuccess = { lista ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            parcelas = lista,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Error al cargar las parcelas"
                        )
                    }
                }
            )
        }
    }

    fun onRequestDelete(parcela: Parcela) {
        _uiState.update { it.copy(parcelaToDelete = parcela) }
    }

    fun onDismissDeleteDialog() {
        if (!_uiState.value.isDeleting) {
            _uiState.update { it.copy(parcelaToDelete = null) }
        }
    }

    fun onConfirmDelete() {
        val target = _uiState.value.parcelaToDelete ?: return
        _uiState.update { it.copy(isDeleting = true) }

        viewModelScope.launch {
            val result = cultivosRepository.deleteParcela(target.id)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            parcelaToDelete = null,
                            snackbarMessage = "Parcela «${target.nombre}» eliminada correctamente"
                        )
                    }
                    loadParcelas()
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            parcelaToDelete = null,
                            snackbarMessage = error.message ?: "No se pudo eliminar la parcela"
                        )
                    }
                }
            )
        }
    }

    fun onRequestLogout() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun onDismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun onConfirmLogout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update {
                it.copy(
                    showLogoutDialog = false,
                    isLoggedOut = true
                )
            }
        }
    }

    fun onLogoutHandled() {
        _uiState.update { it.copy(isLoggedOut = false) }
    }

    fun onExternalOperationMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
        loadParcelas()
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as KtApplication
                CultivosViewModel(
                    cultivosRepository = application.container.cultivosRepository,
                    authRepository = application.container.authRepository
                )
            }
        }
    }
}
