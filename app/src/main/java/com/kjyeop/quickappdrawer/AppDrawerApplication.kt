package com.kjyeop.quickappdrawer

import android.app.Application
import com.kjyeop.quickappdrawer.notification.AppNotificationManager

class AppDrawerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppNotificationManager(this).createNotificationChannel()
    }
}
