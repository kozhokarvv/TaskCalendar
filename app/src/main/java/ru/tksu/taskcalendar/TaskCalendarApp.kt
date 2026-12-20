package ru.tksu.taskcalendar

import android.app.Application

class TaskCalendarApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}