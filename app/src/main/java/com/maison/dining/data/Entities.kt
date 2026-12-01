package com.maison.dining.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation

/* =========================================================================
   数据表（共 9 张）
   dishes        菜品
   cart_items    购物车
   orders        订单
   order_items   订单明细
   reservations  订座
   members       会员
   reviews       订单评价
   ai_logs       AI 调用记录
   settings      设置（API Key / 模型等）
   ========================================================================= */

@Entity(tableName = "dishes")
data class Dish(
    @PrimaryKey val id: String,
    val name: String,
    val nameEn: String,
    val category: String,
    val price: Int,
    val description: String,
    val tags: String = "",
    val imageAsset: String = "",
    val available: Boolean = true,
    @ColumnInfo(defaultValue = "0") val soldOut: Boolean = false,
    val signature: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val tagList: List<String>
        get() = tags.split(',', '，').map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val dishId: String,
    val qty: Int
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val status: String,
    val mode: String,
    val note: String,
    val total: Int,
    val pointsEarned: Int,
    val source: String
)

@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val dishId: String,
    val dishName: String,
    val unitPrice: Int,
    val qty: Int
)

@Entity(tableName = "reservations")
data class Reservation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val date: String,
    val time: String,
    val guests: Int,
    val store: String,
    val note: String,
    val status: String
)

@Entity(tableName = "members")
data class Member(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phone: String,
    val points: Int,
    val totalSpend: Int,
    val joinedAt: Long
)

@Entity(tableName = "ai_logs")
data class AiLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val model: String,
    val requestSummary: String,
    val responseJson: String,
    val success: Boolean,
    val latencyMs: Long,
    val error: String
)

@Entity(tableName = "settings")
data class Setting(
    @PrimaryKey val key: String,
    val value: String
)

/** 顾客对已完成订单的评价：星级 + 快捷标签 + 文字。一张订单最多一条评价。 */
@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val rating: Int,
    val tags: String = "",
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    val tagList: List<String>
        get() = tags.split(',', '，').map { it.trim() }.filter { it.isNotEmpty() }
}

/** 按天聚合的营业额，供后厨「近 7 天趋势」使用。 */
data class DailyTotal(
    val day: String,
    val total: Int
)

/* ---------------- 关联模型 ---------------- */

data class OrderWithItems(
    @Embedded val order: Order,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val items: List<OrderItem>
)

data class CartLine(
    @Embedded val item: CartItem,
    @Relation(parentColumn = "dishId", entityColumn = "id", entity = Dish::class)
    val dish: Dish?
)

data class DishSales(
    val dishName: String,
    val qty: Int
)

/* ---------------- 常量 ---------------- */

/** 评价快捷标签，保持与后厨看板一致的说法。 */
object ReviewTags {
    val all = listOf("分量足", "上菜快", "环境好", "服务贴心", "性价比高")
}

object Categories {
    const val STARTER = "starter"
    const val MAIN = "main"
    const val STEAK = "steak"
    const val DESSERT = "dessert"
    const val DRINK = "drink"

    val ordered = listOf(STARTER, MAIN, STEAK, DESSERT, DRINK)

    fun label(key: String): String = when (key) {
        STARTER -> "前菜"
        MAIN -> "主菜"
        STEAK -> "牛排"
        DESSERT -> "甜品"
        DRINK -> "饮品"
        else -> key
    }
}

object OrderStatus {
    const val PLACED = "已下单"
    const val COOKING = "制作中"
    const val DONE = "已完成"
    const val CANCELED = "已取消"
}

object ReservationStatus {
    const val WAITING = "待到店"
    const val ARRIVED = "已到店"
    const val CANCELED = "已取消"
}

object MemberLevel {
    fun levelOf(totalSpend: Int): String = when {
        totalSpend >= 20000 -> "L'Etoile"
        totalSpend >= 5000 -> "Signature"
        else -> "Maison"
    }

    fun nextThreshold(totalSpend: Int): Int = when {
        totalSpend >= 20000 -> 0
        totalSpend >= 5000 -> 20000
        else -> 5000
    }
}

object SettingsKeys {
    const val AI_BASE_URL = "ai_base_url"
    const val AI_API_KEY = "ai_api_key"
    const val AI_MODEL = "ai_model"
    const val PENDING_ORDER_SOURCE = "pending_order_source"
    const val DEFAULT_BASE_URL = "https://api.deepseek.com/v1"
    const val DEFAULT_MODEL = "deepseek-chat"
    const val SOURCE_MANUAL = "手动点餐"
    const val SOURCE_AI = "AI 套餐"
}
