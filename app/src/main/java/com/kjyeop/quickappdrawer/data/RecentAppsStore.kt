package com.kjyeop.quickappdrawer.data

import android.content.Context

class RecentAppsStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): List<String> {
        return prefs.getString(KEY_RECENT_PACKAGES, null)
            ?.lineSequence()
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.distinct()
            ?.take(MAX_RECENT)
            ?.toList()
            ?: emptyList()
    }

    fun record(packageName: String): List<String> {
        val updated = nextRecent(load(), packageName)
        prefs.edit()
            .putString(KEY_RECENT_PACKAGES, updated.joinToString(separator = "\n"))
            .apply()
        return updated
    }

    companion object {
        const val MAX_RECENT = 5
        private const val PREFS_NAME = "quick_app_drawer_recent"
        private const val KEY_RECENT_PACKAGES = "recent_packages"

        fun nextRecent(
            current: List<String>,
            launchedPackage: String,
            maxSize: Int = MAX_RECENT
        ): List<String> {
            if (maxSize <= 0 || launchedPackage.isBlank()) return emptyList()

            return sequenceOf(launchedPackage)
                .plus(current.asSequence().filterNot { it == launchedPackage })
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(maxSize)
                .toList()
        }
    }
}
