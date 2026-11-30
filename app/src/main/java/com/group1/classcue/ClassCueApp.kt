package com.group1.classcue

import android.app.Application
import com.group1.classcue.reminder.Notifications

/** Runs once when the app process starts. */
class ClassCueApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Notifications.createChannels(this)
    }
}
