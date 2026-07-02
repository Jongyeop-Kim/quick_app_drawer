package com.kjyeop.quickappdrawer.data

import android.content.Context

class FavoritesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun load(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())
            ?.toSet()
            ?: emptySet()
    }

    fun toggle(packageName: String): Set<String> {
        val updated = load().toMutableSet().apply {
            if (contains(packageName)) {
                remove(packageName)
            } else {
                add(packageName)
            }
        }.toSet()

        prefs.edit()
            .putStringSet(KEY_FAVORITES, updated)
            .apply()

        return updated
    }

    private companion object {
        const val PREFS_NAME = "quick_app_drawer_favorites"
        const val KEY_FAVORITES = "favorite_packages"
    }
}
