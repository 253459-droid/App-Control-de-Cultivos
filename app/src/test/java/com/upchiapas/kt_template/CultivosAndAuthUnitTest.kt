package com.upchiapas.kt_template

import androidx.lifecycle.SavedStateHandle
import com.upchiapas.kt_template.auth.data.dto.AuthResponse
import com.upchiapas.kt_template.auth.data.mapper.toDomain
import com.upchiapas.kt_template.auth.data.mapper.toDto
import com.upchiapas.kt_template.auth.domain.model.LoginCredentials
import com.upchiapas.kt_template.auth.domain.model.RegisterData
import com.upchiapas.kt_template.auth.domain.model.UserSession
import com.upchiapas.kt_template.auth.domain.repository.AuthRepository
import com.upchiapas.kt_template.auth.presentation.viewmodels.LoginViewModel
import com.upchiapas.kt_template.auth.presentation.viewmodels.RegisterViewModel
import com.upchiapas.kt_template.cultivos.data.dto.ParcelaDto
import com.upchiapas.kt_template.cultivos.data.mapper.toDomain
import com.upchiapas.kt_template.cultivos.data.mapper.toDto
import com.upchiapas.kt_template.cultivos.domain.model.Parcela
import com.upchiapas.kt_template.cultivos.domain.repository.CultivosRepository
import com.upchiapas.kt_template.cultivos.presentation.viewmodels.CultivosViewModel
import com.upchiapas.kt_template.cultivos.presentation.viewmodels.ParcelaFormViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CultivosAndAuthUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun parcelaMapper_convertsBetweenDtoAndDomainCorrectly() {
        val dto = ParcelaDto(
            id = 7,
            nombre = "Parcela Sur",
            cultivo = "Maíz",
            hectareas = 5.5,
            fechaSiembra = "2026-11-09",
            tieneRiego = true
        )

        val domain = dto.toDomain()
        assertEquals(7, domain.id)
        assertEquals("Parcela Sur", domain.nombre)
        assertEquals(5.5, domain.hectareas, 0.001)
        assertTrue(domain.tieneRiego)

        val newDomain = domain.copy(id = 0)
        val mappedDto = newDomain.toDto()
        assertNull(mappedDto.id)
        assertEquals("Parcela Sur", mappedDto.nombre)
    }

    @Test
    fun authMapper_convertsCredentialsAndResponseCorrectly() {
        val credentials = LoginCredentials(email = "  user@upchiapas.edu.mx ", contrasena = "secret123")
        val dto = credentials.toDto()
        assertEquals("user@upchiapas.edu.mx", dto.email)
        assertEquals("secret123", dto.contrasena)

        val session = AuthResponse(token = "jwt-token-123").toDomain(
            email = credentials.email,
            nombre = "Russell"
        )
        assertEquals("jwt-token-123", session.token)
        assertEquals("user@upchiapas.edu.mx", session.email)
    }

    @Test
    fun registerViewModel_validatesEmailPasswordLengthAndConfirmation() = runTest {
        val fakeAuthRepo = FakeAuthRepository()
        val viewModel = RegisterViewModel(fakeAuthRepo)

        viewModel.onNombreChange("Russell")
        viewModel.onEmailChange("correo-invalido")
        viewModel.onContrasenaChange("12345")
        viewModel.onConfirmarContrasenaChange("99999")
        viewModel.onRegisterSubmit()

        val errorState = viewModel.uiState.value
        assertNotNull(errorState.emailError)
        assertNotNull(errorState.contrasenaError)
        assertNotNull(errorState.confirmarContrasenaError)
        assertFalse(errorState.isRegisterSuccess)

        viewModel.onEmailChange("russell@upchiapas.edu.mx")
        viewModel.onContrasenaChange("segura1234")
        viewModel.onConfirmarContrasenaChange("segura1234")
        viewModel.onRegisterSubmit()

        val successState = viewModel.uiState.value
        assertNull(successState.emailError)
        assertNull(successState.contrasenaError)
        assertNull(successState.confirmarContrasenaError)
        assertTrue(successState.isRegisterSuccess)
    }

    @Test
    fun loginViewModel_validatesEmptyAndEmailFormatAndAuthenticates() = runTest {
        val fakeAuthRepo = FakeAuthRepository()
        val viewModel = LoginViewModel(fakeAuthRepo)

        viewModel.onEmailChange("malformato")
        viewModel.onContrasenaChange("")
        viewModel.onLoginSubmit()

        assertNotNull(viewModel.uiState.value.emailError)
        assertNotNull(viewModel.uiState.value.contrasenaError)

        viewModel.onEmailChange("productor@campo.mx")
        viewModel.onContrasenaChange("password123")
        viewModel.onLoginSubmit()

        assertTrue(viewModel.uiState.value.isLoginSuccess)
    }

    @Test
    fun parcelaFormViewModel_validatesFieldsAndCreatesParcela() = runTest {
        val fakeCultivosRepo = FakeCultivosRepository()
        val viewModel = ParcelaFormViewModel(
            savedStateHandle = SavedStateHandle(),
            cultivosRepository = fakeCultivosRepo
        )

        viewModel.onNombreChange("A")
        viewModel.onCultivoChange("")
        viewModel.onHectareasChange("-3")
        viewModel.onFechaSiembraChange("fecha-invalida")
        viewModel.onSaveClick()

        val invalidState = viewModel.uiState.value
        assertNotNull(invalidState.nombreError)
        assertNotNull(invalidState.cultivoError)
        assertNotNull(invalidState.hectareasError)
        assertNotNull(invalidState.fechaSiembraError)

        viewModel.onNombreChange("Parcela Norte")
        viewModel.onCultivoChange("Café")
        viewModel.onHectareasChange("4.5")
        viewModel.onFechaSiembraChange("2026-11-09")
        viewModel.onTieneRiegoChange(true)
        viewModel.onSaveClick()

        assertNotNull(viewModel.uiState.value.savedMessage)
        assertEquals(1, fakeCultivosRepo.items.size)
        assertEquals("Parcela Norte", fakeCultivosRepo.items.first().nombre)
    }

    @Test
    fun cultivosViewModel_deletesWithConfirmationAndUpdatesList() = runTest {
        val fakeCultivosRepo = FakeCultivosRepository().apply {
            items.add(
                Parcela(
                    id = 10,
                    nombre = "Lote Central",
                    cultivo = "Maíz",
                    hectareas = 3.0,
                    fechaSiembra = "2026-10-15",
                    tieneRiego = false
                )
            )
        }
        val fakeAuthRepo = FakeAuthRepository()
        val viewModel = CultivosViewModel(fakeCultivosRepo, fakeAuthRepo)

        assertEquals(1, viewModel.uiState.value.parcelas.size)

        val target = viewModel.uiState.value.parcelas.first()
        viewModel.onRequestDelete(target)
        assertEquals(target, viewModel.uiState.value.parcelaToDelete)

        viewModel.onConfirmDelete()
        assertNull(viewModel.uiState.value.parcelaToDelete)
        assertTrue(viewModel.uiState.value.parcelas.isEmpty())
        assertNotNull(viewModel.uiState.value.snackbarMessage)
    }

    private class FakeAuthRepository : AuthRepository {
        private var active = false

        override suspend fun login(credentials: LoginCredentials): Result<UserSession> {
            active = true
            return Result.success(UserSession(token = "token-test", email = credentials.email))
        }

        override suspend fun register(data: RegisterData): Result<UserSession> {
            active = true
            return Result.success(UserSession(token = "token-test", email = data.email, nombre = data.nombre))
        }

        override fun hasActiveSession(): Boolean = active

        override suspend fun logout() {
            active = false
        }
    }

    private class FakeCultivosRepository : CultivosRepository {
        val items = mutableListOf<Parcela>()
        private var nextId = 1

        override suspend fun getParcelas(): Result<List<Parcela>> = Result.success(items.toList())

        override suspend fun getParcelaById(id: Int): Result<Parcela> {
            val item = items.firstOrNull { it.id == id }
            return if (item != null) Result.success(item) else Result.failure(Exception("No encontrada"))
        }

        override suspend fun createParcela(parcela: Parcela): Result<Parcela> {
            val created = parcela.copy(id = nextId++)
            items.add(created)
            return Result.success(created)
        }

        override suspend fun updateParcela(id: Int, parcela: Parcela): Result<Parcela> {
            val index = items.indexOfFirst { it.id == id }
            if (index == -1) return Result.failure(Exception("No encontrada"))
            val updated = parcela.copy(id = id)
            items[index] = updated
            return Result.success(updated)
        }

        override suspend fun deleteParcela(id: Int): Result<Unit> {
            items.removeAll { it.id == id }
            return Result.success(Unit)
        }
    }
}
