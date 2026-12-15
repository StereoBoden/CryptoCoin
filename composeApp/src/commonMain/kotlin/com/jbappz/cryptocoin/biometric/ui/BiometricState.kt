package com.jbappz.cryptocoin.biometric.ui

import com.jbappz.cryptocoin.biometric.BiometricResult
import com.jbappz.cryptocoin.biometric.BiometricStatus
import com.jbappz.cryptocoin.biometric.BiometricType

data class BiometricState(
    val status: BiometricStatus = BiometricStatus.NOT_SUPPORTED,
    val biometricType: BiometricType = BiometricType.NONE,
    val isAuthenticating: Boolean = false,
    val authResult: BiometricResult? = null
)
