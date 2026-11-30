package com.maison.dining.util

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.maison.dining.MaisonApplication
import com.maison.dining.R

object Notifications {

    fun orderPlaced(context: Context, orderId: Long) {
        send(context, "下单成功", "订单 #$orderId 已进入厨房，约 25 分钟后上菜。")
    }

    fun orderDone(context: Context, orderId: Long) {
        send(context, "订单已完成", "订单 #$orderId 已完成，欢迎下次光临。")
    }

    fun reservationCreated(context: Context, date: String, time: String) {
        send(context, "订座已确认", "$date $time 的座位已为你保留，到店报手机号即可。")
    }

    private fun send(context: Context, title: String, text: String) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(context, MaisonApplication.CHANNEL_ORDERS)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .build()
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
