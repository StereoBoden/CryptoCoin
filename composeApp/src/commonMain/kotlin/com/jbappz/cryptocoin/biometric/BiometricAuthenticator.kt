package com.jbappz.cryptocoin.biometric

interface BiometricAuthenticator {
    fun checkStatus(): BiometricStatus
    fun getBiometricType(): BiometricType
    suspend fun authenticate(promptInfo: BiometricPromptInfo = BiometricPromptInfo()): BiometricResult
}
