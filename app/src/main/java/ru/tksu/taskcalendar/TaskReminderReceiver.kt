package ru.tksu.taskcalendar

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TaskReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("extra_task_id", -1)
        val title = intent.getStringExtra("extra_title") ?: "Напоминание"
        val description = intent.getStringExtra("extra_description").orEmpty()

        if (taskId != -1) {
            NotificationHelper.showNotification(context, taskId, title, description)
        }
    }
}