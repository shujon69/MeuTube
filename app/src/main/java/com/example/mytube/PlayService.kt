package com.example.mytube

import android.app.*
import android.content.Intent
import android.os.Build
import android.os.IBinder

// Background-e app-ke chalu rakhe
class PlayService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("play", "Background play", NotificationManager.IMPORTANCE_LOW))
            Notification.Builder(this, "play")
        } else Notification.Builder(this)
        val open = PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE)
        startForeground(1, builder.setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("MeuTube").setContentText("Background play")
            .setContentIntent(open).build())
        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        stopSelf()
    }
}
