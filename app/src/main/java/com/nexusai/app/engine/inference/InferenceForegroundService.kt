package com.nexusai.app.engine.inference

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.ServiceCompat

/** Servicio de foreground para mantener la inferencia activa en segundo plano. */
class InferenceForegroundService : Service() {

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ServiceCompat.startForegroundService(this, Intent(this, InferenceForegroundService::class.java))
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
