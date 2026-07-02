package com.kjyeop.quickappdrawer.launcher

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.kjyeop.quickappdrawer.data.InstalledApp

class AppLauncher(
    private val context: Context
) {
    fun launch(app: InstalledApp): LaunchResult {
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(app.packageName)
            ?.applyLaunchFlags()
            ?: app.activityName?.let { activityName ->
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_LAUNCHER)
                    setClassName(app.packageName, activityName)
                    applyLaunchFlags()
                }
            }
            ?: return LaunchResult.Failure()

        return runCatching {
            context.startActivity(launchIntent)
        }.fold(
            onSuccess = { LaunchResult.Success },
            onFailure = { throwable ->
                when (throwable) {
                    is ActivityNotFoundException -> LaunchResult.Failure(throwable)
                    else -> LaunchResult.Failure(throwable)
                }
            }
        )
    }

    private fun Intent.applyLaunchFlags(): Intent = apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
    }
}
