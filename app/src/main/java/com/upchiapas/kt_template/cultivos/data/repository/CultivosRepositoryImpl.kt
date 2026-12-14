package com.upchiapas.kt_template.cultivos.data.repository

import com.upchiapas.kt_template.cultivos.data.datasource.CultivosApiService
import com.upchiapas.kt_template.cultivos.data.mapper.toDomain
import com.upchiapas.kt_template.cultivos.data.mapper.toDto
import com.upchiapas.kt_template.cultivos.domain.model.Parcela
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

class CultivosRepositoryImpl(
    private val apiService: CultivosApiService
) : CultivosRepository {

    override suspend fun getParcelas(): Result<List<Parcela>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getParcelas()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.map { it.toDomain() })
            } else {
                Result.failure(Exception("No se pudieron cargar las parcelas (código ${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión con el servidor. Verifica tu internet e inténtalo de nuevo."))
        } catch (e: Exception) {
            Result.failure(Exception("Error al procesar las parcelas: ${e.localizedMessage ?: "error desconocido"}"))
        }
    }

    override suspend fun getParcelaById(id: Int): Result<Parcela> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getParcelaById(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.toDomain())
            } else if (response.code() == 405 || response.code() == 404) {
                // Respaldo compatible cuando el backend solo expone listado general en GET /parcelas
                val listResponse = apiService.getParcelas()
                val found = listResponse.body()?.firstOrNull { it.id == id }
                if (listResponse.isSuccessful && found != null) {
                    Result.success(found.toDomain())
                } else {
                    Result.failure(Exception("No se encontró la parcela solicitada."))
                }
            } else {
                Result.failure(Exception("No se pudo obtener el detalle de la parcela (código ${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión con el servidor. Verifica tu internet e inténtalo de nuevo."))
        } catch (e: Exception) {
            Result.failure(Exception("Error al obtener la parcela: ${e.localizedMessage ?: "error desconocido"}"))
        }
    }

    override suspend fun createParcela(parcela: Parcela): Result<Parcela> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.createParcela(parcela.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.toDomain())
            } else {
                Result.failure(Exception("No se pudo registrar la parcela (código ${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión con el servidor. No se pudo guardar la parcela."))
        } catch (e: Exception) {
            Result.failure(Exception("Error al crear la parcela: ${e.localizedMessage ?: "error desconocido"}"))
        }
    }

    override suspend fun updateParcela(id: Int, parcela: Parcela): Result<Parcela> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateParcela(id, parcela.toDto())
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.toDomain())
            } else {
                Result.failure(Exception("No se pudo actualizar la parcela (código ${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión con el servidor. No se pudieron guardar los cambios."))
        } catch (e: Exception) {
            Result.failure(Exception("Error al actualizar la parcela: ${e.localizedMessage ?: "error desconocido"}"))
        }
    }

    override suspend fun deleteParcela(id: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.deleteParcela(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("No se pudo eliminar la parcela (código ${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión con el servidor. No se pudo eliminar la parcela."))
        } catch (e: Exception) {
            Result.failure(Exception("Error al eliminar la parcela: ${e.localizedMessage ?: "error desconocido"}"))
        }
    }
}
