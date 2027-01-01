package com.agasmus.quranfirst.platform.android.permissions

import android.app.AppOpsManager
import android.content.Context
import android.provider.Settings
import com.agasmus.quranfirst.domain.onboarding.CapabilityState
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityProvider
import com.agasmus.quranfirst.domain.onboarding.OnboardingCapabilityStatus

class AndroidOnboardingCapabilityProvider(context: Context) : OnboardingCapabilityProvider {
    private val appContext = context.applicationContext

    override fun currentStatus() = OnboardingCapabilityStatus(
        usageAccess = runCatching {
            val appOps = appContext.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            if (appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS,
                    android.os.Process.myUid(),
                    appContext.packageName,
                ) == AppOpsManager.MODE_ALLOWED
            ) CapabilityState.READY else CapabilityState.ACTION_REQUIRED
        }.getOrDefault(CapabilityState.UNAVAILABLE),
        displayOverOtherApps = runCatching {
            if (Settings.canDrawOverlays(appContext)) CapabilityState.READY
            else CapabilityState.ACTION_REQUIRED
        }.getOrDefault(CapabilityState.UNAVAILABLE),
    )
}
