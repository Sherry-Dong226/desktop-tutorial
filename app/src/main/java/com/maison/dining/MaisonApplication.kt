package com.maison.dining

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.maison.dining.data.AiClient
import com.maison.dining.data.AppDatabase
import com.maison.dining.data.MaisonRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.get(context)
    val repository: MaisonRepository = MaisonRepository(database)
    val aiClient: AiClient = AiClient()
}

class MaisonApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // 首次启动写入示例菜品与会员，之后全部从数据库读取
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            container.repository.seedIfEmpty()
        }

        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ORDERS,
            "订单与订座提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "下单成功、订单完成、订座确认时提醒"
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ORDERS = "maison_orders"
    }
}
