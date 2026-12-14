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
import com.upchiapas.kt_template.cultivos.domain.model.Parcela
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ParcelaFormViewModel(
    savedStateHandle: SavedStateHandle,
    private val cultivosRepository: CultivosRepository
) : ViewModel() {

    private val parcelaId: Int = savedStateHandle["parcelaId"] ?: -1
    private val isEditMode: Boolean = parcelaId > 0

    private val _uiState = MutableStateFlow(
        ParcelaFormUiState(
            isEditMode = isEditMode,
            isInitialLoading = isEditMode
        )
    )
    val uiState: StateFlow<ParcelaFormUiState> = _uiState.asStateFlow()

    init {
        if (isEditMode) {
            loadParcelaForEdit()
        }
    }

    fun loadParcelaForEdit() {
        if (!isEditMode) return
        _uiState.update { it.copy(isInitialLoading = true, loadErrorMessage = null) }
        viewModelScope.launch {
            val result = cultivosRepository.getParcelaById(parcelaId)
            result.fold(
                onSuccess = { parcela ->
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            loadErrorMessage = null,
                            nombre = parcela.nombre,
                            cultivo = parcela.cultivo,
                            hectareas = parcela.hectareas.toString(),
                            fechaSiembra = parcela.fechaSiembra,
                            tieneRiego = parcela.tieneRiego
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            loadErrorMessage = error.message ?: "No se pudieron cargar los datos de la parcela"
                        )
                    }
                }
            )
        }
    }

    fun onNombreChange(value: String) {
        _uiState.update { it.copy(nombre = value, nombreError = null, generalError = null) }
    }

    fun onCultivoChange(value: String) {
        _uiState.update { it.copy(cultivo = value, cultivoError = null, generalError = null) }
    }

    fun onHectareasChange(value: String) {
        _uiState.update { it.copy(hectareas = value, hectareasError = null, generalError = null) }
    }

    fun onFechaSiembraChange(value: String) {
        _uiState.update { it.copy(fechaSiembra = value, fechaSiembraError = null, generalError = null) }
    }

    fun onTieneRiegoChange(value: Boolean) {
        _uiState.update { it.copy(tieneRiego = value, generalError = null) }
    }

    fun onOpenDatePicker() {
        _uiState.update { it.copy(showDatePicker = true) }
    }

    fun onDismissDatePicker() {
        _uiState.update { it.copy(showDatePicker = false) }
    }

    fun onDateSelected(selectedMillis: Long?) {
        if (selectedMillis == null) {
            _uiState.update { it.copy(showDatePicker = false) }
            return
        }
        val formattedDate = ParcelaValidators.formatMillisToIsoDate(selectedMillis)
        _uiState.update {
            it.copy(
                fechaSiembra = formattedDate,
                fechaSiembraError = null,
                showDatePicker = false,
                generalError = null
            )
        }
    }

    fun onSaveClick() {
        val state = _uiState.value

        val nombreError = ParcelaValidators.validateNombre(state.nombre)
        val cultivoError = ParcelaValidators.validateCultivo(state.cultivo)
        val hectareasError = ParcelaValidators.validateHectareas(state.hectareas)
        val fechaError = ParcelaValidators.validateFechaSiembra(state.fechaSiembra)

        if (nombreError != null || cultivoError != null || hectareasError != null || fechaError != null) {
            _uiState.update {
                it.copy(
                    nombreError = nombreError,
                    cultivoError = cultivoError,
                    hectareasError = hectareasError,
                    fechaSiembraError = fechaError,
                    generalError = null
                )
            }
            return
        }

        val parsedHectareas = ParcelaValidators.parseHectareas(state.hectareas) ?: return

        val domainModel = Parcela(
            id = if (isEditMode) parcelaId else 0,
            nombre = state.nombre.trim(),
            cultivo = state.cultivo.trim(),
            hectareas = parsedHectareas,
            fechaSiembra = state.fechaSiembra.trim(),
            tieneRiego = state.tieneRiego
        )

        _uiState.update { it.copy(isSaving = true, generalError = null) }

        viewModelScope.launch {
            val result = if (isEditMode) {
                cultivosRepository.updateParcela(parcelaId, domainModel)
            } else {
                cultivosRepository.createParcela(domainModel)
            }

            result.fold(
                onSuccess = {
                    val successMsg = if (isEditMode) {
                        "Parcela «${domainModel.nombre}» actualizada correctamente"
                    } else {
                        "Parcela «${domainModel.nombre}» creada correctamente"
                    }
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            savedMessage = successMsg
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            generalError = error.message ?: "No se pudo guardar la parcela"
                        )
                    }
                }
            )
        }
    }

    fun onSavedHandled() {
        _uiState.update { it.copy(savedMessage = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as KtApplication
                val savedStateHandle = createSavedStateHandle()
                ParcelaFormViewModel(
                    savedStateHandle = savedStateHandle,
                    cultivosRepository = application.container.cultivosRepository
                )
            }
        }
    }
}
