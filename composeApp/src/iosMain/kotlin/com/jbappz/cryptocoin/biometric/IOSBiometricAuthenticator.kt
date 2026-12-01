package com.jbappz.cryptocoin.biometric

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAErrorAppCancel
import platform.LocalAuthentication.LAErrorAuthenticationFailed
import platform.LocalAuthentication.LAErrorBiometryNotAvailable
import platform.LocalAuthentication.LAErrorBiometryNotEnrolled
import platform.LocalAuthentication.LAErrorSystemCancel
import platform.LocalAuthentication.LAErrorUserCancel
import platform.LocalAuthentication.LABiometryTypeFaceID
import platform.LocalAuthentication.LABiometryTypeOpticID
import platform.LocalAuthentication.LABiometryTypeTouchID
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthenticationWithBiometrics
import kotlin.coroutines.resume

class IOSBiometricAuthenticator : BiometricAuthenticator {

    @OptIn(ExperimentalForeignApi::class)
    override fun checkStatus(): BiometricStatus {
        val context = LAContext()
        return memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            val canEvaluate = context.canEvaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                errorPtr.ptr
            )
            if (canEvaluate) {
                BiometricStatus.AVAILABLE
            } else {
                val error = errorPtr.value
                if (error != null) {
                    when (error.code) {
                        LAErrorBiometryNotEnrolled -> BiometricStatus.NOT_ENROLLED
                        LAErrorBiometryNotAvailable -> BiometricStatus.HARDWARE_UNAVAILABLE
                        else -> BiometricStatus.NOT_SUPPORTED
                    }
                } else {
                    BiometricStatus.NOT_SUPPORTED
                }
            }
        }
    }

    override fun getBiometricType(): BiometricType {
        val context = LAContext()
        @OptIn(ExperimentalForeignApi::class)
        memScoped {
            val errorPtr = alloc<ObjCObjectVar<NSError?>>()
            context.canEvaluatePolicy(
                LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                errorPtr.ptr
            )
        }
        return when (context.biometryType) {
            LABiometryTypeFaceID -> BiometricType.FACE_ID
            LABiometryTypeTouchID -> BiometricType.TOUCH_ID
            LABiometryTypeOpticID -> BiometricType.OPTIC_ID
            else -> {
                if (checkStatus() == BiometricStatus.AVAILABLE) {
                    BiometricType.GENERIC_BIOMETRIC
                } else {
                    BiometricType.NONE
                }
            }
        }
    }

    override suspend fun authenticate(promptInfo: BiometricPromptInfo): BiometricResult {
        val context = LAContext()
        val reason = promptInfo.description ?: promptInfo.subtitle ?: promptInfo.title

        return suspendCancellableCoroutine { continuation ->
            context.evaluatePolicy(
                policy = LAPolicyDeviceOwnerAuthenticationWithBiometrics,
                localizedReason = reason
            ) { success, error ->
                if (continuation.isActive) {
                    if (success) {
                        continuation.resume(BiometricResult.Success)
                    } else {
                        val result = if (error != null) {
                            when (error.code) {
                                LAErrorUserCancel,
                                LAErrorSystemCancel,
                                LAErrorAppCancel -> BiometricResult.Canceled

                                LAErrorBiometryNotEnrolled -> BiometricResult.NotEnrolled
                                LAErrorBiometryNotAvailable -> BiometricResult.NotAvailable
                                LAErrorAuthenticationFailed -> BiometricResult.Failed
                                else -> BiometricResult.Error(error.localizedDescription)
                            }
                        } else {
                            BiometricResult.Failed
                        }
                        continuation.resume(result)
                    }
                }
            }
        }
    }
}
