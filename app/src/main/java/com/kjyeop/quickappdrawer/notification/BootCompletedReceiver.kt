package com.kjyeop.quickappdrawer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> restoreEntryNotification(context, intent.action)
        }
    }

    private fun restoreEntryNotification(context: Context, action: String?) {
        val notificationManager = AppNotificationManager(context)
        val canPostNotifications = notificationManager.canPostNotifications()
        val notificationShown = notificationManager.showEntryNotification()

        val message = "${context.packageName} handled $action; " +
            "canPostNotifications=$canPostNotifications, " +
            "notificationShown=$notificationShown"

        if (notificationShown) {
            Log.i(TAG, message)
        } else {
            Log.w(TAG, message)
        }
    }

    companion object {
        private const val TAG = "QuickAppDrawerBoot"
    }
}
