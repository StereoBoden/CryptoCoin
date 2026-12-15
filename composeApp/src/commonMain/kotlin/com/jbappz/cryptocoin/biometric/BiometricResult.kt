package com.jbappz.cryptocoin.biometric

sealed interface BiometricResult {
    data object Success : BiometricResult
    data object Failed : BiometricResult
    data object Canceled : BiometricResult
    data object NotAvailable : BiometricResult
    data object NotEnrolled : BiometricResult
    data class Error(val message: String) : BiometricResult
}
