package com.jbappz.cryptocoin.biometric

data class BiometricPromptInfo(
    val title: String = "Biometric Authentication",
    val subtitle: String? = "Verify your identity to proceed",
    val description: String? = "Use biometrics to secure your CryptoCoin account",
    val negativeButtonText: String = "Cancel"
)
