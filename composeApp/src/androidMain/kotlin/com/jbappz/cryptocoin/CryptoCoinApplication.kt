package com.jbappz.cryptocoin

import android.app.Application
import com.jbappz.cryptocoin.biometric.ActivityProvider
import com.jbappz.cryptocoin.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.component.KoinComponent
import org.koin.dsl.module

class CryptoCoinApplication : Application(), KoinComponent {

    val activityProvider = ActivityProvider()

    override fun onCreate() {
        super.onCreate()
        registerActivityLifecycleCallbacks(activityProvider)
        initKoin {
            androidLogger()
            androidContext(this@CryptoCoinApplication)
            modules(module {
                single { activityProvider }
            })
        }
    }
}
