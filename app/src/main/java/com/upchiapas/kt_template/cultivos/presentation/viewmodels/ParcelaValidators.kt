package com.upchiapas.kt_template.cultivos.presentation.viewmodels

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

object ParcelaValidators {
    private val ISO_DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    const val MIN_HECTAREAS = 0.01
    const val MAX_HECTAREAS = 100_000.0

    fun validateNombre(nombre: String): String? {
        val trimmed = nombre.trim()
        return when {
            trimmed.isBlank() -> "El nombre de la parcela es obligatorio"
            trimmed.length < 3 -> "El nombre debe tener al menos 3 caracteres"
            else -> null
        }
    }

    fun validateCultivo(cultivo: String): String? {
        val trimmed = cultivo.trim()
        return when {
            trimmed.isBlank() -> "El tipo de cultivo es obligatorio"
            trimmed.length < 2 -> "El cultivo debe tener al menos 2 caracteres"
            else -> null
        }
    }

    fun parseHectareas(raw: String): Double? {
        return raw.trim().replace(',', '.').toDoubleOrNull()
    }

    fun validateHectareas(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return "Las hectáreas son obligatorias"
        val value = parseHectareas(trimmed) ?: return "Ingresa un número válido (ej. 2.5)"
        return when {
            value < MIN_HECTAREAS -> "La superficie debe ser mayor a 0 hectáreas"
            value > MAX_HECTAREAS -> "La superficie no puede superar 100,000 hectáreas"
            else -> null
        }
    }

    fun validateFechaSiembra(fecha: String): String? {
        val trimmed = fecha.trim()
        if (trimmed.isBlank()) return "La fecha de siembra es obligatoria"
        return try {
            LocalDate.parse(trimmed, ISO_DATE_FORMATTER)
            null
        } catch (_: DateTimeParseException) {
            "Usa el formato AAAA-MM-DD (ej. 2026-11-09) o el calendario"
        }
    }

    fun formatMillisToIsoDate(millis: Long): String {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(ISO_DATE_FORMATTER)
    }
}
