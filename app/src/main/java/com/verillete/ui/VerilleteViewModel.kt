package com.verillete.ui

import androidx.lifecycle.ViewModel
import com.verillete.data.repository.SerialRepository
import com.verillete.data.source.LocalSerialDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ValidationStatus {
    VALIDO,
    INHABILITADO,
    NO_DETECTADO_O_INVALIDO
}

data class VerilleteUiState(
    val denomination: String = "10",
    val serialInput: String = "",
    val detectedLiveText: String = "",
    val normalizedSerial: Long? = null,
    val validationStatus: ValidationStatus = ValidationStatus.NO_DETECTADO_O_INVALIDO,
    val statusText: String = "No detectado / inválido"
)

class VerilleteViewModel : ViewModel() {

    private val repository = SerialRepository(LocalSerialDataSource())
    private val serialRegex = Regex("^\\d{8,9}$")

    private val _uiState = MutableStateFlow(VerilleteUiState())
    val uiState: StateFlow<VerilleteUiState> = _uiState.asStateFlow()

    fun onDenominationSelected(denomination: String) {
        _uiState.update { current -> current.copy(denomination = denomination) }
        validateCurrentSerial()
    }

    fun onManualSerialChanged(input: String) {
        // Se aceptan solo dígitos y un máximo de 9 caracteres.
        val digitsOnly = input.filter(Char::isDigit).take(9)
        _uiState.update { current -> current.copy(serialInput = digitsOnly) }
        validateCurrentSerial()
    }

    fun onSerialDetectedByOcr(input: String) {
        // El OCR puede traer espacios/símbolos: aquí se normaliza antes de validar.
        val candidate = input.filter(Char::isDigit).take(9)
        _uiState.update { current ->
            current.copy(
                detectedLiveText = candidate,
                serialInput = if (candidate.isNotBlank()) candidate else current.serialInput
            )
        }
        validateCurrentSerial()
    }

    private fun validateCurrentSerial() {
        val state = _uiState.value
        val serialText = state.serialInput

        // Regla de negocio solicitada: solo 8 a 9 dígitos numéricos.
        if (!serialRegex.matches(serialText)) {
            _uiState.update {
                it.copy(
                    normalizedSerial = null,
                    validationStatus = ValidationStatus.NO_DETECTADO_O_INVALIDO,
                    statusText = "No detectado / inválido"
                )
            }
            return
        }

        val serialLong = serialText.toLongOrNull()
        if (serialLong == null) {
            _uiState.update {
                it.copy(
                    normalizedSerial = null,
                    validationStatus = ValidationStatus.NO_DETECTADO_O_INVALIDO,
                    statusText = "No detectado / inválido"
                )
            }
            return
        }

        val isInhabilitated = repository.isInhabilitated(state.denomination, serialLong)
        _uiState.update {
            it.copy(
                normalizedSerial = serialLong,
                validationStatus = if (isInhabilitated) ValidationStatus.INHABILITADO else ValidationStatus.VALIDO,
                statusText = if (isInhabilitated) "Inhabilitado" else "Válido"
            )
        }
    }
}
