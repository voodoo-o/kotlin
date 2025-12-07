package com.example.alistwithdetails

import android.app.Application
import com.example.alistwithdetails.notifications.NotificationScheduler
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val scheduler = NotificationScheduler(this)
        scheduler.createNotificationChannel()
    }
}
