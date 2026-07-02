package com.kjyeop.quickappdrawer.data

import java.util.Locale

object AppListLogic {
    fun filterApps(apps: List<InstalledApp>, query: String): List<InstalledApp> {
        val normalizedQuery = query.trim().lowercase(Locale.getDefault())
        if (normalizedQuery.isEmpty()) return apps

        return apps.filter { app ->
            app.label.lowercase(Locale.getDefault()).contains(normalizedQuery) ||
                app.packageName.lowercase(Locale.ROOT).contains(normalizedQuery)
        }
    }

    fun sortApps(
        apps: List<InstalledApp>,
        favoritePackages: Set<String>
    ): List<InstalledApp> {
        return apps.sortedWith(
            compareByDescending<InstalledApp> { favoritePackages.contains(it.packageName) }
                .thenBy { it.label.lowercase(Locale.getDefault()) }
                .thenBy { it.packageName }
                .thenBy { it.activityName.orEmpty() }
        )
    }

    fun favoriteApps(
        apps: List<InstalledApp>,
        favoritePackages: Set<String>
    ): List<InstalledApp> {
        return sortApps(
            apps = apps.filter { favoritePackages.contains(it.packageName) },
            favoritePackages = emptySet()
        )
    }

    fun nonFavoriteApps(
        apps: List<InstalledApp>,
        favoritePackages: Set<String>
    ): List<InstalledApp> {
        return sortApps(
            apps = apps.filterNot { favoritePackages.contains(it.packageName) },
            favoritePackages = emptySet()
        )
    }

    fun recentApps(
        apps: List<InstalledApp>,
        recentPackageNames: List<String>
    ): List<InstalledApp> {
        val firstAppByPackage = apps.distinctBy { it.packageName }.associateBy { it.packageName }
        return recentPackageNames.mapNotNull { firstAppByPackage[it] }
    }
}
