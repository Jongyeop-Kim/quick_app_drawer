package com.kjyeop.quickappdrawer.launcher

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

class FileOpenLauncher(
    private val activity: Activity
) {
    fun open(): LaunchResult {
        val openDocumentIntent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }

        if (!canHandle(openDocumentIntent)) {
            return LaunchResult.Failure()
        }

        val chooserIntent = Intent.createChooser(openDocumentIntent, "파일 열기")

        return runCatching {
            activity.startActivity(chooserIntent)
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

    private fun canHandle(intent: Intent): Boolean {
        val packageManager = activity.packageManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            ) != null
        } else {
            @Suppress("DEPRECATION")
            packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null
        }
    }
}
