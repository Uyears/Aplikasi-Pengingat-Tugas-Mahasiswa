package com.example.edutask

import android.app.Application
import com.example.edutask.di.AppContainer
import com.example.edutask.notification.NotificationHelper

class EduTaskApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
    }
}
