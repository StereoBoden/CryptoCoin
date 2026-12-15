package com.jbappz.cryptocoin

import androidx.compose.runtime.Composable

object IosPlatformContext : PlatformContext

@Composable
actual fun getPlatformContext(): PlatformContext = IosPlatformContext
