package com.jbappz.cryptocoin.biometric.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jbappz.cryptocoin.biometric.BiometricResult
import com.jbappz.cryptocoin.biometric.BiometricStatus
import com.jbappz.cryptocoin.biometric.BiometricType

@Composable
actual fun PlatformBiometricScreenContent(
    state: BiometricState,
    onAuthenticateClick: () -> Unit,
    modifier: Modifier
) {
    Scaffold(
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Apple Biometric Emblem
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A84FF).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0A84FF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when (state.biometricType) {
                            BiometricType.FACE_ID -> "👤"
                            BiometricType.TOUCH_ID -> "👆"
                            BiometricType.OPTIC_ID -> "👁️"
                            else -> ""
                        },
                        fontSize = 36.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Welcome Back",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = when (state.biometricType) {
                    BiometricType.FACE_ID -> "Log in with Face ID"
                    BiometricType.TOUCH_ID -> "Log in with Touch ID"
                    BiometricType.OPTIC_ID -> "Log in with Optic ID"
                    else -> "Log in with Apple Biometrics"
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Action or Loading
            if (state.isAuthenticating) {
                CircularProgressIndicator(
                    color = Color(0xFF0A84FF),
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Evaluating LAContext Policy...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Button(
                    onClick = onAuthenticateClick,
                    enabled = (state.status == BiometricStatus.AVAILABLE || state.status == BiometricStatus.NOT_ENROLLED),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0A84FF),
                        contentColor = Color.White
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text(
                        text = when (state.biometricType) {
                            BiometricType.FACE_ID -> "👤"
                            BiometricType.TOUCH_ID -> "👆"
                            BiometricType.OPTIC_ID -> "👁️"
                            else -> "🔑"
                        },
                        fontSize = 22.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = when (state.biometricType) {
                            BiometricType.FACE_ID -> "Log In with Face ID"
                            BiometricType.TOUCH_ID -> "Log In with Touch ID"
                            BiometricType.OPTIC_ID -> "Log In with Optic ID"
                            else -> "Log In with Biometrics"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            // Error or Status Notice
            val statusOrResultText = when {
                state.authResult != null -> when (val result = state.authResult) {
                    is BiometricResult.Canceled -> "Authentication canceled"
                    is BiometricResult.Failed -> "Authentication failed. Try again."
                    is BiometricResult.NotAvailable -> "Biometrics unavailable"
                    is BiometricResult.NotEnrolled -> "Not enrolled in iOS Settings"
                    is BiometricResult.Error -> result.message
                    is BiometricResult.Success -> null
                }
                state.status != BiometricStatus.AVAILABLE -> when (state.status) {
                    BiometricStatus.NOT_ENROLLED -> when (state.biometricType) {
                        BiometricType.FACE_ID -> "Face ID is not enrolled in iOS Settings"
                        BiometricType.TOUCH_ID -> "Touch ID is not enrolled in iOS Settings"
                        BiometricType.OPTIC_ID -> "Optic ID is not enrolled in iOS Settings"
                        else -> "Biometrics is not enrolled in iOS Settings"
                    }
                    BiometricStatus.HARDWARE_UNAVAILABLE -> "Biometrics unavailable on this device"
                    BiometricStatus.NOT_SUPPORTED -> "Biometric authentication not supported"
                    BiometricStatus.AVAILABLE -> null
                }
                else -> null
            }

            statusOrResultText?.let { text ->
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = text,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

