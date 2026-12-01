package com.jbappz.cryptocoin.biometric.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jbappz.cryptocoin.biometric.BiometricResult
import com.jbappz.cryptocoin.biometric.BiometricStatus
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BiometricScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BiometricViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.authResult) {
        if (state.authResult is BiometricResult.Success) {
            onLoginSuccess()
        }
    }

    LaunchedEffect(state.status) {
        if (state.status == BiometricStatus.AVAILABLE && state.authResult == null && !state.isAuthenticating) {
            viewModel.authenticate()
        }
    }

    PlatformBiometricView(
        state = state,
        onAuthenticateClick = { viewModel.authenticate() },
        modifier = modifier
    )
}
