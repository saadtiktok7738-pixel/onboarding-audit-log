package com.example.hire.audit

import android.app.Application
import android.util.Log

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FaceSdk.start(this) { ok, message -> Log.i("onboarding-audit-log", "engine ready=$ok ($message)") }
    }
}
