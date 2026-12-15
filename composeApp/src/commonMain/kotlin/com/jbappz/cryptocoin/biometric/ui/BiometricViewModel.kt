package com.jbappz.cryptocoin.biometric.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jbappz.cryptocoin.biometric.BiometricAuthenticator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BiometricViewModel(
    private val authenticator: BiometricAuthenticator
) : ViewModel() {

    private val _state = MutableStateFlow(BiometricState())
    val state: StateFlow<BiometricState> = _state.asStateFlow()

    init {
        loadBiometricInfo()
    }

    fun loadBiometricInfo() {
        val status = authenticator.checkStatus()
        val type = authenticator.getBiometricType()
        _state.update {
            it.copy(
                status = status,
                biometricType = type
            )
        }
    }

    fun authenticate() {
        viewModelScope.launch {
            val status = authenticator.checkStatus()
            val type = authenticator.getBiometricType()
            _state.update {
                it.copy(
                    isAuthenticating = true,
                    authResult = null,
                    status = status,
                    biometricType = type
                )
            }
            val result = authenticator.authenticate()
            _state.update {
                it.copy(
                    isAuthenticating = false,
                    authResult = result
                )
            }
        }
    }

    fun resetResult() {
        _state.update { it.copy(authResult = null) }
    }
}

