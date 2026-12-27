package com.maison.dining.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DishDao {
    @Query(
        "SELECT * FROM dishes ORDER BY " +
            "CASE category WHEN 'starter' THEN 0 WHEN 'main' THEN 1 WHEN 'steak' THEN 2 " +
            "WHEN 'dessert' THEN 3 WHEN 'drink' THEN 4 ELSE 5 END, createdAt"
    )
    fun observeAll(): Flow<List<Dish>>

    @Query(
        "SELECT * FROM dishes WHERE available = 1 ORDER BY " +
            "CASE category WHEN 'starter' THEN 0 WHEN 'main' THEN 1 WHEN 'steak' THEN 2 " +
            "WHEN 'dessert' THEN 3 WHEN 'drink' THEN 4 ELSE 5 END, createdAt"
    )
    fun observeAvailable(): Flow<List<Dish>>

    @Query(
        "SELECT * FROM dishes WHERE available = 1 ORDER BY " +
            "CASE category WHEN 'starter' THEN 0 WHEN 'main' THEN 1 WHEN 'steak' THEN 2 " +
            "WHEN 'dessert' THEN 3 WHEN 'drink' THEN 4 ELSE 5 END, createdAt"
    )
    suspend fun availableList(): List<Dish>

    @Query("SELECT * FROM dishes WHERE id = :id")
    suspend fun find(id: String): Dish?

    @Query("SELECT * FROM dishes WHERE id IN (:ids)")
    suspend fun findAll(ids: List<String>): List<Dish>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(dish: Dish)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(dishes: List<Dish>)

    @Update
    suspend fun update(dish: Dish)

    @Delete
    suspend fun delete(dish: Dish)

    @Query("DELETE FROM dishes WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM dishes")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM dishes WHERE available = 1")
    suspend fun availableCount(): Int

    /** 老版本数据库升级后补齐菜品图片，只填空白记录，不覆盖用户自定义。 */
    @Query("UPDATE dishes SET imageAsset = :asset WHERE id = :id AND imageAsset = ''")
    suspend fun fillImageAsset(id: String, asset: String)

    /** 菜单改版时强制换成新版配图（会覆盖店长手动换的图，只在 menu_rev 升级时用）。 */
    @Query("UPDATE dishes SET imageAsset = :asset WHERE id = :id")
    suspend fun updateImageAsset(id: String, asset: String)

    /** 后厨「沽清」：卖完临时标记，菜单里仍显示但不可下单。 */
    @Query("UPDATE dishes SET price = :price WHERE id = :id")
    suspend fun updatePrice(id: String, price: Int)

    @Query("UPDATE dishes SET soldOut = :soldOut WHERE id = :id")
    suspend fun setSoldOut(id: String, soldOut: Boolean)

    @Query("SELECT id, detail FROM dishes")
    suspend fun allDetails(): List<DishDetailRow>

    @Query("UPDATE dishes SET detail = :detail WHERE id = :id AND detail = ''")
    suspend fun fillDetail(id: String, detail: String)

    @Query("DELETE FROM dishes")
    suspend fun clear()
}

@Dao
interface CartDao {
    @Transaction
    @Query("SELECT * FROM cart_items WHERE memberId = :memberId")
    fun observeLines(memberId: Long): Flow<List<CartLine>>

    @Transaction
    @Query("SELECT * FROM cart_items WHERE memberId = :memberId")
    suspend fun lines(memberId: Long): List<CartLine>

    @Query("SELECT COALESCE(SUM(qty), 0) FROM cart_items WHERE memberId = :memberId")
    fun observeQty(memberId: Long): Flow<Int>

    @Query("SELECT * FROM cart_items WHERE memberId = :memberId AND dishId = :dishId")
    suspend fun find(memberId: Long, dishId: String): CartItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItem)

    @Query("DELETE FROM cart_items WHERE memberId = :memberId AND dishId = :dishId")
    suspend fun remove(memberId: Long, dishId: String)

    /** 菜品被店长删除时，清掉所有账号购物车里的这道菜。 */
    @Query("DELETE FROM cart_items WHERE dishId = :dishId")
    suspend fun removeForAll(dishId: String)

    @Query("DELETE FROM cart_items WHERE memberId = :memberId")
    suspend fun clear(memberId: Long)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<OrderWithItems>>

    /** 某个账号自己的订单。 */
    @Transaction
    @Query("SELECT * FROM orders WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun observeByMember(memberId: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    fun observeOne(id: Long): Flow<OrderWithItems?>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun find(id: Long): OrderWithItems?

    @Insert
    suspend fun insert(order: Order): Long

    @Insert
    suspend fun insertItems(items: List<OrderItem>)

    @Query("UPDATE orders SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrder(id: Long)

    @Query("DELETE FROM order_items WHERE orderId = :id")
    suspend fun deleteItems(id: Long)

    @Query("SELECT COUNT(*) FROM orders")
    fun observeOrderCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM orders WHERE memberId = :memberId")
    fun observeOrderCountByMember(memberId: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status != '已取消'")
    fun observeRevenue(): Flow<Int>

    @Query("SELECT dishName, SUM(qty) AS qty FROM order_items GROUP BY dishName ORDER BY qty DESC LIMIT 3")
    fun observeTopDishes(): Flow<List<DishSales>>

    @Query(
        "SELECT strftime('%Y-%m-%d', createdAt / 1000, 'unixepoch', 'localtime') AS day, " +
            "SUM(total) AS total FROM orders " +
            "WHERE status != '已取消' AND createdAt >= :since GROUP BY day ORDER BY day"
    )
    fun observeDailyTotals(since: Long): Flow<List<DailyTotal>>

    /** 今日营业总额（不含已取消订单）。 */
    @Query("SELECT COALESCE(SUM(total), 0) FROM orders WHERE status != '已取消' AND createdAt >= :since")
    fun observeRevenueSince(since: Long): Flow<Int>

    /** 今日单品销量（按菜品聚合，不含已取消订单）。 */
    @Query(
        "SELECT oi.dishId AS dishId, oi.dishName AS dishName, SUM(oi.qty) AS qty " +
            "FROM order_items oi INNER JOIN orders o ON o.id = oi.orderId " +
            "WHERE o.status != '已取消' AND o.createdAt >= :since " +
            "GROUP BY oi.dishId, oi.dishName ORDER BY qty DESC"
    )
    fun observeSoldSince(since: Long): Flow<List<DishSold>>

    @Query("DELETE FROM orders")
    suspend fun clearOrders()

    @Query("DELETE FROM order_items")
    suspend fun clearItems()
}

@Dao
interface ReservationDao {
    @Query("SELECT * FROM reservations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Reservation>>

    @Query("SELECT * FROM reservations WHERE memberId = :memberId ORDER BY createdAt DESC")
    fun observeByMember(memberId: Long): Flow<List<Reservation>>

    @Insert
    suspend fun insert(reservation: Reservation): Long

    @Query("UPDATE reservations SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM reservations WHERE id = :id")
    suspend fun delete(id: Long)

    @Query(
        "SELECT * FROM reservations WHERE store = :store AND date = :date AND time = :time " +
            "AND status != '已取消'"
    )
    fun observeSlot(store: String, date: String, time: String): Flow<List<Reservation>>

    @Query("SELECT COUNT(*) FROM reservations WHERE status = '待到店'")
    fun observeWaitingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM reservations WHERE status = '待到店' AND memberId = :memberId")
    fun observeWaitingCountByMember(memberId: Long): Flow<Int>

    @Query("DELETE FROM reservations")
    suspend fun clear()
}

@Dao
interface MemberDao {
    /** 当前登录账号：由 settings 里的 current_member_id 指向 members.id。 */
    @Query(
        "SELECT m.* FROM members m INNER JOIN settings s " +
            "ON s.key = 'current_member_id' AND s.value = CAST(m.id AS TEXT)"
    )
    fun observeCurrent(): Flow<Member?>

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getById(id: Int): Member?

    @Query("SELECT * FROM members WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): Member?

    @Query("SELECT COALESCE(MAX(id), 0) FROM members")
    suspend fun maxId(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(member: Member)

    @Query("UPDATE members SET points = MAX(0, points + :points), totalSpend = MAX(0, totalSpend + :spend) WHERE id = :id")
    suspend fun addPoints(id: Int, points: Int, spend: Int)

    @Query("UPDATE members SET name = :name, phone = :phone WHERE id = :id")
    suspend fun updateProfile(id: Int, name: String, phone: String)

    @Query("UPDATE members SET passwordHash = :hash, passwordSalt = :salt WHERE id = :id")
    suspend fun updatePassword(id: Int, hash: String, salt: String)

    /** 老版本升级：给没有密码的账号补上默认密码（123456）。 */
    @Query("UPDATE members SET passwordHash = :hash, passwordSalt = :salt WHERE passwordHash = ''")
    suspend fun fillDefaultPassword(hash: String, salt: String)

    @Query("SELECT COUNT(*) FROM members")
    suspend fun count(): Int

    @Query("DELETE FROM members")
    suspend fun clear()
}

@Dao
interface AiLogDao {
    @Query("SELECT * FROM ai_logs ORDER BY createdAt DESC LIMIT 50")
    fun observe(): Flow<List<AiLog>>

    @Insert
    suspend fun insert(log: AiLog): Long

    @Query("DELETE FROM ai_logs")
    suspend fun clear()
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE orderId = :orderId LIMIT 1")
    fun observeForOrder(orderId: Long): Flow<Review?>

    @Query("SELECT * FROM reviews WHERE orderId = :orderId LIMIT 1")
    suspend fun forOrder(orderId: Long): Review?

    @Insert
    suspend fun insert(review: Review): Long

    @Query("SELECT AVG(rating) FROM reviews")
    fun observeAverage(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM reviews")
    fun observeCount(): Flow<Int>

    @Query("DELETE FROM reviews WHERE orderId = :orderId")
    suspend fun clearForOrder(orderId: Long)

    @Query("DELETE FROM reviews")
    suspend fun clear()
}

@Dao
interface DishRatingDao {
    @Query("SELECT dishId, AVG(rating) AS average, COUNT(*) AS count FROM dish_ratings GROUP BY dishId")
    fun observeSummaries(): Flow<List<DishRatingSummary>>

    @Query("SELECT dishId, AVG(rating) AS average, COUNT(*) AS count FROM dish_ratings WHERE dishId = :dishId GROUP BY dishId")
    fun observeSummary(dishId: String): Flow<DishRatingSummary?>

    @Insert
    suspend fun insert(rating: DishRating): Long

    @Query("DELETE FROM dish_ratings")
    suspend fun clear()
}

@Dao
interface CouponDao {
    @Query("SELECT * FROM coupons ORDER BY status = '可用' DESC, createdAt DESC")
    fun observeAll(): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE memberId = :memberId ORDER BY status = '可用' DESC, createdAt DESC")
    fun observeByMember(memberId: Long): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE status = :status ORDER BY createdAt DESC")
    fun observeByStatus(status: String): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE memberId = :memberId AND status = :status ORDER BY createdAt DESC")
    fun observeByMemberAndStatus(memberId: Long, status: String): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE id = :id")
    suspend fun find(id: Long): Coupon?

    @Insert
    suspend fun insert(coupon: Coupon): Long

    @Query("UPDATE coupons SET status = :status, usedAt = :usedAt WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, usedAt: Long)

    @Query("DELETE FROM coupons")
    suspend fun clear()
}

@Dao
interface SettingDao {
    @Query("SELECT * FROM settings")
    fun observeAll(): Flow<List<Setting>>

    @Query("SELECT value FROM settings WHERE key = :key")
    suspend fun get(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: Setting)

    @Query("DELETE FROM settings")
    suspend fun clear()
}
