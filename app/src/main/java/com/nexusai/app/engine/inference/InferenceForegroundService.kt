package com.nexusai.app.engine.inference

import android.app.Service
import android.content.Intent
import android.os.IBinder

/** Servicio de foreground para mantener la inferencia activa en segundo plano. */
class InferenceForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
