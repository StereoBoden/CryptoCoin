package com.jbappz.cryptocoin.biometric.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun PlatformBiometricScreenContent(
    state: BiometricState,
    onAuthenticateClick: () -> Unit,
    modifier: Modifier = Modifier
)
