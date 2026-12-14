package com.upchiapas.kt_template.cultivos.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.upchiapas.kt_template.KtApplication
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ParcelaDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val cultivosRepository: CultivosRepository
) : ViewModel() {

    private val parcelaId: Int = savedStateHandle["parcelaId"] ?: -1

    private val _uiState = MutableStateFlow(ParcelaDetailUiState())
    val uiState: StateFlow<ParcelaDetailUiState> = _uiState.asStateFlow()

    init {
        loadParcela()
    }

    fun loadParcela() {
        if (parcelaId <= 0) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Identificador de parcela inválido"
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = cultivosRepository.getParcelaById(parcelaId)
            result.fold(
                onSuccess = { parcela ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            parcela = parcela,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Error al cargar el detalle de la parcela"
                        )
                    }
                }
            )
        }
    }

    fun onRequestDelete() {
        _uiState.update { it.copy(showDeleteDialog = true) }
    }

    fun onDismissDeleteDialog() {
        if (!_uiState.value.isDeleting) {
            _uiState.update { it.copy(showDeleteDialog = false) }
        }
    }

    fun onConfirmDelete() {
        val current = _uiState.value.parcela ?: return
        _uiState.update { it.copy(isDeleting = true) }

        viewModelScope.launch {
            val result = cultivosRepository.deleteParcela(current.id)
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            showDeleteDialog = false,
                            deletedMessage = "Parcela «${current.nombre}» eliminada correctamente"
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            showDeleteDialog = false,
                            snackbarMessage = error.message ?: "No se pudo eliminar la parcela"
                        )
                    }
                }
            )
        }
    }

    fun onExternalUpdateMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
        loadParcela()
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun onDeletedHandled() {
        _uiState.update { it.copy(deletedMessage = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as KtApplication
                val savedStateHandle = createSavedStateHandle()
                ParcelaDetailViewModel(
                    savedStateHandle = savedStateHandle,
                    cultivosRepository = application.container.cultivosRepository
                )
            }
        }
    }
}
