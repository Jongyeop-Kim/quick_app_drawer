package com.kjyeop.quickappdrawer.data

import org.junit.Assert.assertEquals
import org.junit.Test

class AppListLogicTest {
    private val apps = listOf(
        InstalledApp("Settings", "com.android.settings", null, null),
        InstalledApp("Files", "com.android.documentsui", null, null),
        InstalledApp("Scanner", "com.vendor.scanner", null, null),
        InstalledApp("Calculator", "com.android.calculator2", null, null)
    )

    @Test
    fun `filter matches labels case insensitively`() {
        val result = AppListLogic.filterApps(apps, "scan")

        assertEquals(listOf("com.vendor.scanner"), result.map { it.packageName })
    }

    @Test
    fun `filter matches package name fragments`() {
        val result = AppListLogic.filterApps(apps, "documents")

        assertEquals(listOf("com.android.documentsui"), result.map { it.packageName })
    }

    @Test
    fun `favorites are sorted before other apps`() {
        val result = AppListLogic.sortApps(
            apps = apps,
            favoritePackages = setOf("com.vendor.scanner")
        )

        assertEquals("com.vendor.scanner", result.first().packageName)
    }

    @Test
    fun `recent packages keep newest unique entries`() {
        val result = RecentAppsStore.nextRecent(
            current = listOf("a", "b", "c", "d", "e"),
            launchedPackage = "c"
        )

        assertEquals(listOf("c", "a", "b", "d", "e"), result)
    }

    @Test
    fun `recent packages are capped`() {
        val result = RecentAppsStore.nextRecent(
            current = listOf("a", "b", "c", "d", "e"),
            launchedPackage = "f"
        )

        assertEquals(listOf("f", "a", "b", "c", "d"), result)
    }
}
