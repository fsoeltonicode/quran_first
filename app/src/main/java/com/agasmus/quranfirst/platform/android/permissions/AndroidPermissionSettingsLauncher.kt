package com.agasmus.quranfirst.platform.android.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.agasmus.quranfirst.domain.onboarding.PermissionSettingsLauncher

class AndroidPermissionSettingsLauncher(context: Context) : PermissionSettingsLauncher {
    private val appContext = context.applicationContext

    override fun openUsageAccessSettings() {
        launch(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    override fun openDisplayOverOtherAppsSettings() {
        launch(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${appContext.packageName}")))
    }

    private fun launch(intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { appContext.startActivity(intent) }
    }
}
