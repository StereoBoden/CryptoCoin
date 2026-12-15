package com.jbappz.cryptocoin.biometric

import com.jbappz.cryptocoin.AndroidPlatformContext
import com.jbappz.cryptocoin.PlatformContext

actual fun getBiometricAuthenticator(context: PlatformContext): BiometricAuthenticator {
    val androidContext = (context as AndroidPlatformContext).context
    return AndroidBiometricAuthenticator(androidContext)
}
