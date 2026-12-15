package com.jbappz.cryptocoin.biometric

import com.jbappz.cryptocoin.PlatformContext

interface BiometricAuthenticator {
    fun checkStatus(): BiometricStatus
    fun getBiometricType(): BiometricType
    suspend fun authenticate(): BiometricResult
}

expect fun getBiometricAuthenticator(context: PlatformContext): BiometricAuthenticator
