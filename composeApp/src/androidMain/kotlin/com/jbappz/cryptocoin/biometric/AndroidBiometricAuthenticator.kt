package com.jbappz.cryptocoin.biometric

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidBiometricAuthenticator(
    private val context: Context,
    private val activityProvider: ActivityProvider
) : BiometricAuthenticator {

    override fun checkStatus(): BiometricStatus {
        val biometricManager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        return when (biometricManager.canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> BiometricStatus.AVAILABLE
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NOT_ENROLLED
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricStatus.HARDWARE_UNAVAILABLE
            else -> BiometricStatus.NOT_SUPPORTED
        }
    }

    override fun getBiometricType(): BiometricType {
        val biometricManager = BiometricManager.from(context)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
        val canAuth = biometricManager.canAuthenticate(authenticators)
        if (canAuth == BiometricManager.BIOMETRIC_SUCCESS || canAuth == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED) {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                BiometricType.FINGERPRINT
            } else {
                BiometricType.GENERIC_BIOMETRIC
            }
        }
        return BiometricType.NONE
    }

    override suspend fun authenticate(promptInfo: BiometricPromptInfo): BiometricResult {
        val activity = activityProvider.currentActivity
            ?: return BiometricResult.Error("No active Activity found to host BiometricPrompt")

        return suspendCancellableCoroutine { continuation ->
            val executor = ContextCompat.getMainExecutor(activity)
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    if (continuation.isActive) {
                        continuation.resume(BiometricResult.Success)
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    if (continuation.isActive) {
                        val result = when (errorCode) {
                            BiometricPrompt.ERROR_USER_CANCELED,
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                            BiometricPrompt.ERROR_CANCELED -> BiometricResult.Canceled

                            BiometricPrompt.ERROR_NO_BIOMETRICS -> BiometricResult.NotEnrolled

                            BiometricPrompt.ERROR_HW_NOT_PRESENT,
                            BiometricPrompt.ERROR_HW_UNAVAILABLE -> BiometricResult.NotAvailable

                            else -> BiometricResult.Error(errString.toString())
                        }
                        continuation.resume(result)
                    }
                }

                override fun onAuthenticationFailed() {
                    // Biometric failed single attempt, prompt remains showing
                }
            }

            val prompt = BiometricPrompt(activity, executor, callback)
            val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK
            val builder = BiometricPrompt.PromptInfo.Builder()
                .setTitle(promptInfo.title)
                .setNegativeButtonText(promptInfo.negativeButtonText)
                .setAllowedAuthenticators(authenticators)

            promptInfo.subtitle?.let { builder.setSubtitle(it) }
            promptInfo.description?.let { builder.setDescription(it) }

            val info = builder.build()

            continuation.invokeOnCancellation {
                prompt.cancelAuthentication()
            }

            prompt.authenticate(info)
        }
    }
}
