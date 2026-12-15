package com.jbappz.cryptocoin.biometric

import com.jbappz.cryptocoin.PlatformContext

actual fun getBiometricAuthenticator(context: PlatformContext): BiometricAuthenticator =
    IOSBiometricAuthenticator()
