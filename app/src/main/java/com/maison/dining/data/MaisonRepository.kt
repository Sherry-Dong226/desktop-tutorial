package com.maison.dining.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 唯一的数据入口：界面只跟仓库打交道，仓库读写 Room。
 * 这样订单、购物车、AI 记录都会在关掉应用后保留。
 */
class MaisonRepository(private val db: AppDatabase) {

    private val dishDao = db.dishDao()
    private val cartDao = db.cartDao()
    private val orderDao = db.orderDao()
    private val reservationDao = db.reservationDao()
    private val memberDao = db.memberDao()
    private val reviewDao = db.reviewDao()
    private val dishRatingDao = db.dishRatingDao()
    private val couponDao = db.couponDao()
    private val aiLogDao = db.aiLogDao()
    private val settingDao = db.settingDao()

    /* ---------------- 只读流 ---------------- */

    val dishes: Flow<List<Dish>> = dishDao.observeAll()
    val availableDishes: Flow<List<Dish>> = dishDao.observeAvailable()
    val cartLines: Flow<List<CartLine>> = cartDao.observeLines()
    val cartQty: Flow<Int> = cartDao.observeQty()
    val orders: Flow<List<OrderWithItems>> = orderDao.observeAll()
    val reservations: Flow<List<Reservation>> = reservationDao.observeAll()
    val member: Flow<Member?> = memberDao.observe()
    val aiLogs: Flow<List<AiLog>> = aiLogDao.observe()
    val settings: Flow<List<Setting>> = settingDao.observeAll()
    val orderCount: Flow<Int> = orderDao.observeOrderCount()
    val revenue: Flow<Int> = orderDao.observeRevenue()
    val topDishes: Flow<List<DishSales>> = orderDao.observeTopDishes()
    val waitingReservations: Flow<Int> = reservationDao.observeWaitingCount()
    val reviews: Flow<List<Review>> = reviewDao.observeAll()
    val averageRating: Flow<Double?> = reviewDao.observeAverage()
    val reviewCount: Flow<Int> = reviewDao.observeCount()
    val dishRatings: Flow<List<DishRatingSummary>> = dishRatingDao.observeSummaries()
    val coupons: Flow<List<Coupon>> = couponDao.observeAll()
    val usableCoupons: Flow<List<Coupon>> = couponDao.observeByStatus(CouponStatus.USABLE)

    val cartTotal: Flow<Int> = cartLines.map { lines ->
        lines.sumOf { (it.dish?.price ?: 0) * it.item.qty }
    }

    fun order(id: Long): Flow<OrderWithItems?> = orderDao.observeOne(id)

    /** 近 N 天每日营业额（本地时区按天聚合），供后厨趋势图使用。 */
    fun dailyTotals(since: Long): Flow<List<DailyTotal>> = orderDao.observeDailyTotals(since)

    /** 今日营业总额（后厨看板）。 */
    fun revenueSince(since: Long): Flow<Int> = orderDao.observeRevenueSince(since)

    /** 今日单品销量（后厨看板，每道菜卖了几份）。 */
    fun soldSince(since: Long): Flow<List<DishSold>> = orderDao.observeSoldSince(since)

    /** 某门店某日某时段的已有订座，用来算余位。 */
    fun reservationsAt(store: String, date: String, time: String): Flow<List<Reservation>> =
        reservationDao.observeSlot(store, date, time)

    fun reviewFor(orderId: Long): Flow<Review?> = reviewDao.observeForOrder(orderId)

    fun dishRating(dishId: String): Flow<DishRatingSummary?> = dishRatingDao.observeSummary(dishId)

    /** 用积分兑换一张优惠券：扣积分、生成券码。积分不足会抛错。 */
    suspend fun redeemCoupon(template: CouponTemplate): Coupon = db.withTransaction {
        val member = memberDao.get() ?: error("会员信息不存在")
        check(member.points >= template.pointsCost) {
            "积分不足：还差 ${template.pointsCost - member.points} 分"
        }
        memberDao.addPoints(-template.pointsCost, 0)
        val coupon = Coupon(
            code = "M" + (System.currentTimeMillis() % 1000000).toString().padStart(6, '0'),
            title = template.title,
            type = template.type,
            value = template.value,
            minSpend = template.minSpend,
            pointsCost = template.pointsCost
        )
        val id = couponDao.insert(coupon)
        coupon.copy(id = id)
    }

    suspend fun couponById(id: Long): Coupon? = couponDao.find(id)

    /* ---------------- 初始化 ---------------- */

    suspend fun seedIfEmpty() {
        if (dishDao.count() == 0) {
            dishDao.upsertAll(SeedData.dishes())
        }
        // 老版本升级：给已存在的示例菜品补上本地图片
        SeedData.dishes().forEach { dish ->
            if (dish.imageAsset.isNotBlank()) {
                dishDao.fillImageAsset(dish.id, dish.imageAsset)
            }
        }
        // 老版本升级：补上菜品「详细介绍」，只填空白记录
        SeedData.dishes().forEach { dish ->
            if (dish.detail.isNotBlank()) {
                dishDao.fillDetail(dish.id, dish.detail)
            }
        }
        // 老版本升级：补上后来新增的菜品（按 id 判断，已在库里的保持不变）
        val knownIds = dishDao.allDetails().map { it.id }.toHashSet()
        val missing = SeedData.dishes().filter { it.id !in knownIds }
        if (missing.isNotEmpty()) {
            dishDao.upsertAll(missing)
        }

        // 菜单改版（v1.8.0 整体调价）：只同步一次，之后店长手动改的价格不会被覆盖
        val menuRev = settingDao.get("menu_rev")?.toIntOrNull() ?: 0
        if (menuRev < 5) {
            // 2 起：整体调价；3 起：再调价 + 下架 6 道菜（m8/m14/m15/m17/m24/m25）
            listOf("m8", "m14", "m15", "m17", "m24", "m25", "d3", "k3").forEach { gone ->
                cartDao.remove(gone)
                dishDao.deleteById(gone)
            }
            SeedData.dishes().forEach { dish -> dishDao.updatePrice(dish.id, dish.price) }
            settingDao.put(Setting("menu_rev", "5"))
        }
        if (menuRev < 6) {
            // 6 起：强制同步最新配图（部分菜换过图，老库里还是旧文件名）
            SeedData.dishes().forEach { dish ->
                if (dish.imageAsset.isNotBlank()) dishDao.updateImageAsset(dish.id, dish.imageAsset)
            }
            settingDao.put(Setting("menu_rev", "6"))
        }
        if (memberDao.get() == null) {
            memberDao.upsert(SeedData.member())
        }
        if (settingDao.get(SettingsKeys.AI_BASE_URL) == null) {
            settingDao.put(Setting(SettingsKeys.AI_BASE_URL, SettingsKeys.DEFAULT_BASE_URL))
        }
        if (settingDao.get(SettingsKeys.AI_MODEL) == null) {
            settingDao.put(Setting(SettingsKeys.AI_MODEL, SettingsKeys.DEFAULT_MODEL))
        }
        if (settingDao.get(SettingsKeys.AI_API_KEY) == null) {
            settingDao.put(Setting(SettingsKeys.AI_API_KEY, ""))
        }
        if (settingDao.get(SettingsKeys.PENDING_ORDER_SOURCE) == null) {
            settingDao.put(Setting(SettingsKeys.PENDING_ORDER_SOURCE, SettingsKeys.SOURCE_MANUAL))
        }
    }

    /* ---------------- 菜品 ---------------- */

    suspend fun saveDish(dish: Dish) {
        dishDao.upsert(dish)
    }

    suspend fun deleteDish(dishId: String) {
        db.withTransaction {
            cartDao.remove(dishId)
            dishDao.deleteById(dishId)
        }
    }

    suspend fun dishById(id: String): Dish? = dishDao.find(id)

    suspend fun availableDishList(): List<Dish> = dishDao.availableList()

    /** 给某道菜打星（1–5 星），同一道菜可多次评分。 */
    suspend fun rateDish(dishId: String, rating: Int) {
        dishRatingDao.insert(DishRating(dishId = dishId, rating = rating.coerceIn(1, 5)))
    }

    /** 后厨一键沽清 / 恢复供应。 */
    suspend fun setDishSoldOut(dishId: String, soldOut: Boolean) {
        dishDao.setSoldOut(dishId, soldOut)
    }

    /** 提交订单评价；同一订单重复提交会覆盖旧评价。 */
    suspend fun submitReview(orderId: Long, rating: Int, tags: List<String>, comment: String): Long {
        val old = reviewDao.forOrder(orderId)
        if (old != null) {
            reviewDao.clearForOrder(orderId)
        }
        return reviewDao.insert(
            Review(
                orderId = orderId,
                rating = rating.coerceIn(1, 5),
                tags = tags.joinToString(","),
                comment = comment.trim()
            )
        )
    }

    /* ---------------- 购物车 ---------------- */

    suspend fun addToCart(dishId: String, delta: Int = 1, source: String? = null) {
        val current = cartDao.find(dishId)
        val next = (current?.qty ?: 0) + delta
        if (next <= 0) cartDao.remove(dishId) else cartDao.upsert(CartItem(dishId, next))
        if (source != null) {
            settingDao.put(Setting(SettingsKeys.PENDING_ORDER_SOURCE, source))
        }
    }

    suspend fun setPendingOrderSource(source: String) {
        settingDao.put(Setting(SettingsKeys.PENDING_ORDER_SOURCE, source))
    }

    suspend fun pendingOrderSource(): String =
        settingDao.get(SettingsKeys.PENDING_ORDER_SOURCE).orEmpty()
            .ifBlank { SettingsKeys.SOURCE_MANUAL }

    suspend fun setCartQty(dishId: String, qty: Int) {
        if (qty <= 0) cartDao.remove(dishId) else cartDao.upsert(CartItem(dishId, qty))
    }

    suspend fun clearCart() = cartDao.clear()

    suspend fun cartTotalNow(): Int = cartDao.lines().sumOf { (it.dish?.price ?: 0) * it.item.qty }

    /* ---------------- 订单 ---------------- */

    suspend fun placeOrder(
        mode: String,
        note: String,
        source: String,
        couponId: Long = 0
    ): Long = db.withTransaction {
        val lines = cartDao.lines().filter { it.dish != null && it.item.qty > 0 }
        check(lines.isNotEmpty()) { "购物车是空的" }
        val soldOut = lines.filter { it.dish!!.soldOut }.map { it.dish!!.name }.distinct()
        check(soldOut.isEmpty()) { "「${soldOut.joinToString("、")}」已沽清，请先从购物车移除再下单。" }

        val subtotal = lines.sumOf { (it.dish!!.price) * it.item.qty }
        var discount = 0
        if (couponId > 0) {
            val coupon = couponDao.find(couponId)
            if (coupon != null && coupon.status == CouponStatus.USABLE) {
                discount = coupon.discountFor(subtotal)
                if (discount > 0) {
                    couponDao.updateStatus(coupon.id, CouponStatus.USED, System.currentTimeMillis())
                }
            }
        }
        val total = (subtotal - discount).coerceAtLeast(0)
        val points = total / 10
        val orderId = orderDao.insert(
            Order(
                createdAt = System.currentTimeMillis(),
                status = OrderStatus.PLACED,
                mode = mode,
                note = note.trim(),
                total = total,
                pointsEarned = points,
                source = source,
                discount = discount,
                couponId = couponId
            )
        )
        orderDao.insertItems(
            lines.map { line ->
                val dish = line.dish!!
                OrderItem(
                    orderId = orderId,
                    dishId = dish.id,
                    dishName = dish.name,
                    unitPrice = dish.price,
                    qty = line.item.qty
                )
            }
        )
        cartDao.clear()
        memberDao.addPoints(points, total)
        settingDao.put(Setting(SettingsKeys.PENDING_ORDER_SOURCE, SettingsKeys.SOURCE_MANUAL))
        orderId
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        orderDao.updateStatus(orderId, status)
    }

    /** 取消订单：只有「已下单」可取消，同时回退积分与消费额 */
    suspend fun cancelOrder(orderId: Long) {
        db.withTransaction {
            val found = orderDao.find(orderId) ?: return@withTransaction
            if (found.order.status != OrderStatus.PLACED) return@withTransaction
            orderDao.updateStatus(orderId, OrderStatus.CANCELED)
            memberDao.addPoints(-found.order.pointsEarned, -found.order.total)
        }
    }

    suspend fun deleteOrder(orderId: Long) {
        db.withTransaction {
            orderDao.deleteItems(orderId)
            orderDao.deleteOrder(orderId)
        }
    }

    /* ---------------- 订座 ---------------- */

    suspend fun addReservation(
        date: String,
        time: String,
        guests: Int,
        store: String,
        note: String
    ): Long {
        return reservationDao.insert(
            Reservation(
                createdAt = System.currentTimeMillis(),
                date = date,
                time = time,
                guests = guests,
                store = store,
                note = note.trim(),
                status = ReservationStatus.WAITING
            )
        )
    }

    suspend fun updateReservationStatus(id: Long, status: String) {
        reservationDao.updateStatus(id, status)
    }

    suspend fun deleteReservation(id: Long) {
        reservationDao.delete(id)
    }

    /* ---------------- 会员 ---------------- */

    suspend fun updateMemberProfile(name: String, phone: String) {
        memberDao.updateProfile(name.trim(), phone.trim())
    }

    /* ---------------- 设置 ---------------- */

    suspend fun apiConfig(): ApiConfig {
        val base = settingDao.get(SettingsKeys.AI_BASE_URL).orEmpty()
        val key = settingDao.get(SettingsKeys.AI_API_KEY).orEmpty()
        val model = settingDao.get(SettingsKeys.AI_MODEL).orEmpty()
        return ApiConfig(
            baseUrl = base.ifBlank { SettingsKeys.DEFAULT_BASE_URL },
            apiKey = key,
            model = model.ifBlank { SettingsKeys.DEFAULT_MODEL }
        )
    }

    suspend fun saveApiConfig(config: ApiConfig) {
        settingDao.put(Setting(SettingsKeys.AI_BASE_URL, config.baseUrl.trim()))
        settingDao.put(Setting(SettingsKeys.AI_API_KEY, config.apiKey.trim()))
        settingDao.put(Setting(SettingsKeys.AI_MODEL, config.model.trim()))
    }

    suspend fun setSetting(key: String, value: String) {
        settingDao.put(Setting(key, value))
    }

    /* ---------------- AI 日志 ---------------- */

    suspend fun logAi(log: AiLog) {
        aiLogDao.insert(log)
    }

    suspend fun clearAiLogs() {
        aiLogDao.clear()
    }

    /* ---------------- 数据重置 ---------------- */

    suspend fun resetDemoData() {
        db.withTransaction {
            cartDao.clear()
            orderDao.clearItems()
            orderDao.clearOrders()
            reservationDao.clear()
            aiLogDao.clear()
            reviewDao.clear()
            dishRatingDao.clear()
            couponDao.clear()
            memberDao.clear()
            dishDao.clear()
        }
        seedIfEmpty()
    }
}
