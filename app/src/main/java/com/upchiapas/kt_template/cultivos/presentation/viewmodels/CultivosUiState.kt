package com.upchiapas.kt_template.cultivos.presentation.viewmodels

import com.upchiapas.kt_template.cultivos.domain.model.Parcela

data class CultivosUiState(
    val isLoading: Boolean = true,
    val parcelas: List<Parcela> = emptyList(),
    val errorMessage: String? = null,
    val parcelaToDelete: Parcela? = null,
    val isDeleting: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val isLoggedOut: Boolean = false,
    val snackbarMessage: String? = null
)

data class ParcelaDetailUiState(
    val isLoading: Boolean = true,
    val parcela: Parcela? = null,
    val errorMessage: String? = null,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val deletedMessage: String? = null,
    val snackbarMessage: String? = null
)

data class ParcelaFormUiState(
    val isEditMode: Boolean = false,
    val isInitialLoading: Boolean = false,
    val loadErrorMessage: String? = null,
    val nombre: String = "",
    val cultivo: String = "",
    val hectareas: String = "",
    val fechaSiembra: String = "",
    val tieneRiego: Boolean = false,
    val showDatePicker: Boolean = false,
    val nombreError: String? = null,
    val cultivoError: String? = null,
    val hectareasError: String? = null,
    val fechaSiembraError: String? = null,
    val generalError: String? = null,
    val isSaving: Boolean = false,
    val savedMessage: String? = null
)
