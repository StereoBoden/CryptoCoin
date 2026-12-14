package com.jbappz.cryptocoin.biometric

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AndroidBiometricAuthenticator(
    private val context: Context,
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

    /**
     * Initiates biometric authentication by resolving the host [FragmentActivity] from [context]
     * using [findFragmentActivity] and displaying a Jetpack [BiometricPrompt].
     *
     * @return [BiometricResult.Success] on successful authentication, [BiometricResult.Canceled] when
     * dismissed by the user, [BiometricResult.NotAvailable] / [BiometricResult.NotEnrolled] on hardware or enrollment
     * issues, or [BiometricResult.Error] if [FragmentActivity] cannot be found or another error occurs.
     */
    override suspend fun authenticate(): BiometricResult {
        // Attempts to resolve a FragmentActivity required by BiometricPrompt from the Context wrapper hierarchy.
        val activity = context.findFragmentActivity()
            ?: return BiometricResult.Error("FragmentActivity is required for biometric authentication")

        return suspendCancellableCoroutine { continuation ->
            val executor = ContextCompat.getMainExecutor(context)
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
            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Authentication")  // TODO: Add strings to strings.xml
                .setSubtitle("Authenticate using biometrics")
                .setNegativeButtonText("Cancel")
                .build()

            continuation.invokeOnCancellation {
                prompt.cancelAuthentication()
            }

            prompt.authenticate(promptInfo)
        }
    }

    /**
     * Recursively traverses the [Context] wrapper hierarchy to locate an enclosing [FragmentActivity].
     *
     * AndroidX [BiometricPrompt] requires a [FragmentActivity] instance to attach its internal lifecycle fragment.
     * When using Jetpack Compose or UI context wrappers, the provided [Context] may be wrapped inside
     * one or more [ContextWrapper] instances. This tail-recursive function unwraps them until a
     * [FragmentActivity] is found, or returns `null` if the context does not originate from a [FragmentActivity].
     *
     * @return The underlying [FragmentActivity] if present in the context chain, or `null` otherwise.
     */
    private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
        is FragmentActivity -> this
        is ContextWrapper -> baseContext.findFragmentActivity()
        else -> null
    }
}
