package com.agasmus.quranfirst.platform.android.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.agasmus.quranfirst.domain.onboarding.PermissionSettingsLauncher
import com.agasmus.quranfirst.domain.onboarding.SettingsLaunchResult

class AndroidPermissionSettingsLauncher(context: Context) : PermissionSettingsLauncher {
    private val appContext = context.applicationContext

    override fun openUsageAccessSettings(): SettingsLaunchResult =
        launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))

    override fun openDisplayOverOtherAppsSettings(): SettingsLaunchResult =
        launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${appContext.packageName}")))

    private fun launch(intent: Intent): SettingsLaunchResult {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            appContext.startActivity(intent)
            SettingsLaunchResult.REQUESTED
        }.getOrDefault(SettingsLaunchResult.UNAVAILABLE)
    }
}
