package com.jbappz.cryptocoin.biometric.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jbappz.cryptocoin.biometric.BiometricResult
import com.jbappz.cryptocoin.biometric.BiometricStatus
import com.jbappz.cryptocoin.biometric.getBiometricAuthenticator
import com.jbappz.cryptocoin.getPlatformContext
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun BiometricScreen(
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val platformContext = getPlatformContext()
    val biometricAuthenticator = remember { getBiometricAuthenticator(platformContext) }
    val viewModel: BiometricViewModel = koinViewModel(
        parameters = { parametersOf(biometricAuthenticator) }
    )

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

    PlatformBiometricScreenContent(
        state = state,
        onAuthenticateClick = { viewModel.authenticate() },
        modifier = modifier
    )
}
