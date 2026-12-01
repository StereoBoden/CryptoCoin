package com.jbappz.cryptocoin.biometric.ui

import com.jbappz.cryptocoin.biometric.BiometricAuthenticator
import com.jbappz.cryptocoin.biometric.BiometricPromptInfo
import com.jbappz.cryptocoin.biometric.BiometricResult
import com.jbappz.cryptocoin.biometric.BiometricStatus
import com.jbappz.cryptocoin.biometric.BiometricType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class BiometricViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testInitialStateLoadsStatusAndType() = runTest {
        // GIVEN
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.AVAILABLE,
            biometricType = BiometricType.FACE_ID
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        // WHEN
        val state = viewModel.state.first()

        // THEN
        assertEquals(BiometricStatus.AVAILABLE, state.status)
        assertEquals(BiometricType.FACE_ID, state.biometricType)
        assertFalse(state.isAuthenticating)
        assertNull(state.authResult)
    }

    @Test
    fun testAuthenticateSuccess() = runTest {
        // GIVEN
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.AVAILABLE,
            biometricType = BiometricType.FINGERPRINT,
            authResult = BiometricResult.Success
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        // WHEN
        viewModel.authenticate()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value

        // THEN
        assertFalse(state.isAuthenticating)
        assertEquals(BiometricResult.Success, state.authResult)
    }

    @Test
    fun testAuthenticateCanceled() = runTest {
        // GIVEN
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.AVAILABLE,
            biometricType = BiometricType.TOUCH_ID,
            authResult = BiometricResult.Canceled
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        // WHEN
        viewModel.authenticate()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value

        // THEN
        assertFalse(state.isAuthenticating)
        assertEquals(BiometricResult.Canceled, state.authResult)
    }

    @Test
    fun testAuthenticateError() = runTest {
        // GIVEN
        val errorResult = BiometricResult.Error("Sensor is dirty")
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.AVAILABLE,
            biometricType = BiometricType.FINGERPRINT,
            authResult = errorResult
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        // WHEN
        viewModel.authenticate()
        testDispatcher.scheduler.advanceUntilIdle()
        val state = viewModel.state.value

        // THEN
        assertFalse(state.isAuthenticating)
        assertEquals(errorResult, state.authResult)
    }

    @Test
    fun testResetResult() = runTest {
        // GIVEN
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.AVAILABLE,
            biometricType = BiometricType.FACE_ID,
            authResult = BiometricResult.Success
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        viewModel.authenticate()
        testDispatcher.scheduler.advanceUntilIdle()

        // WHEN
        viewModel.resetResult()
        val state = viewModel.state.value

        // THEN
        assertNull(state.authResult)
    }

    @Test
    fun testNotEnrolledStatusHandling() = runTest {
        // GIVEN
        val fakeAuthenticator = FakeBiometricAuthenticator(
            status = BiometricStatus.NOT_ENROLLED,
            biometricType = BiometricType.NONE
        )
        val viewModel = BiometricViewModel(fakeAuthenticator)

        // WHEN
        val state = viewModel.state.first()

        // THEN
        assertEquals(BiometricStatus.NOT_ENROLLED, state.status)
        assertEquals(BiometricType.NONE, state.biometricType)
    }

    private class FakeBiometricAuthenticator(
        private val status: BiometricStatus = BiometricStatus.AVAILABLE,
        private val biometricType: BiometricType = BiometricType.GENERIC_BIOMETRIC,
        private val authResult: BiometricResult = BiometricResult.Success
    ) : BiometricAuthenticator {

        override fun checkStatus(): BiometricStatus = status

        override fun getBiometricType(): BiometricType = biometricType

        override suspend fun authenticate(promptInfo: BiometricPromptInfo): BiometricResult = authResult
    }
}
