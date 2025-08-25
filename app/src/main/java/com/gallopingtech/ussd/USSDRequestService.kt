package com.gallopingtech.ussd

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*

class USSDRequestService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val CHANNEL_ID = "USSDServiceChannel"

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundServiceWithNotification()

        serviceScope.launch {
            while (isActive) {
                sendUSSD("*140*5*0711672739#") // test USSD
                delay(30000) // every 3 seconds
            }
        }

        return START_STICKY
    }

    private fun startForegroundServiceWithNotification() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "USSD Request Service",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("USSD Service Running")
            .setContentText("Executing USSD requests every 3 seconds")
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1, notification)
        }
    }

//    private fun sendUSSD(code: String) {
//        val ussd = code.replace("#", Uri.encode("#"))
//        val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$ussd"))
//        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
//
//        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.CALL_PHONE)
//            == PackageManager.PERMISSION_GRANTED) {
//            startActivity(intent)
//        } else {
//            println("CALL_PHONE permission not granted!")
//        }
//    }
private fun sendUSSD(code: String) {
    val ussd = code.replace("#", Uri.encode("#")) // encode # so Android accepts it
    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$ussd"))
    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

    if (ActivityCompat.checkSelfPermission(
            this,
            android.Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        startActivity(intent)   // this actually dials
        println("Calling USSD: $code")
    } else {
        println("CALL_PHONE permission not granted!")
    }
}

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
