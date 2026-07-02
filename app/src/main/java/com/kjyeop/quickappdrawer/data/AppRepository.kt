package com.kjyeop.quickappdrawer.data

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import java.util.Locale

class AppRepository(
    private val packageManager: PackageManager
) {
    fun loadLaunchableApps(): List<InstalledApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        return resolveInfos
            .mapNotNull { resolveInfo ->
                runCatching {
                    val activityInfo = resolveInfo.activityInfo
                    val packageName = activityInfo.packageName
                    val label = resolveInfo.loadLabel(packageManager)
                        .toString()
                        .takeIf { it.isNotBlank() }
                        ?: packageName

                    InstalledApp(
                        label = label,
                        packageName = packageName,
                        activityName = activityInfo.name,
                        icon = resolveInfo.loadIcon(packageManager)
                    )
                }.getOrNull()
            }
            .distinctBy { "${it.packageName}/${it.activityName.orEmpty()}" }
            .sortedWith(
                compareBy<InstalledApp> { it.label.lowercase(Locale.getDefault()) }
                    .thenBy { it.packageName }
                    .thenBy { it.activityName.orEmpty() }
            )
    }
}
