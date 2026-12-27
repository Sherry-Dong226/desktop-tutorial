package com.maison.dining.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        Dish::class,
        CartItem::class,
        Order::class,
        OrderItem::class,
        Reservation::class,
        Member::class,
        Review::class,
        DishRating::class,
        Coupon::class,
        AiLog::class,
        Setting::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dishDao(): DishDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun reservationDao(): ReservationDao
    abstract fun memberDao(): MemberDao
    abstract fun reviewDao(): ReviewDao
    abstract fun dishRatingDao(): DishRatingDao
    abstract fun couponDao(): CouponDao
    abstract fun aiLogDao(): AiLogDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        /** v1 → v2：菜品新增「沽清」标记，并新增订单评价表。老数据完整保留。 */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dishes ADD COLUMN soldOut INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `reviews` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`orderId` INTEGER NOT NULL, " +
                        "`rating` INTEGER NOT NULL, " +
                        "`tags` TEXT NOT NULL, " +
                        "`comment` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
            }
        }

        /** v2 → v3：菜品新增「详细介绍」字段，并新增菜品星级评分表。 */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dishes ADD COLUMN detail TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `dish_ratings` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`dishId` TEXT NOT NULL, " +
                        "`rating` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL)"
                )
            }
        }

        /** v3 → v4：订单增加优惠字段，并新增优惠券表。 */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE orders ADD COLUMN discount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE orders ADD COLUMN couponId INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `coupons` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`code` TEXT NOT NULL, " +
                        "`title` TEXT NOT NULL, " +
                        "`type` TEXT NOT NULL, " +
                        "`value` INTEGER NOT NULL, " +
                        "`minSpend` INTEGER NOT NULL, " +
                        "`pointsCost` INTEGER NOT NULL, " +
                        "`status` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "`usedAt` INTEGER NOT NULL)"
                )
            }
        }

        /**
         * v4 → v5：多账号。
         * - 会员增加密码哈希 / 盐；老会员手机号去掉空格（默认密码 123456，由启动时补齐）；
         * - 订单、优惠券、订座加 memberId，老数据全部归属 id=1 的账号；
         * - 购物车改为「账号 + 菜品」联合主键，每个账号各有一份购物车。
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `members` ADD COLUMN `passwordHash` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `members` ADD COLUMN `passwordSalt` TEXT NOT NULL DEFAULT ''")
                db.execSQL("UPDATE `members` SET phone = REPLACE(REPLACE(phone, ' ', ''), '-', '')")
                db.execSQL("ALTER TABLE `orders` ADD COLUMN `memberId` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `coupons` ADD COLUMN `memberId` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `reservations` ADD COLUMN `memberId` INTEGER NOT NULL DEFAULT 1")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `cart_items_new` (" +
                        "`memberId` INTEGER NOT NULL, " +
                        "`dishId` TEXT NOT NULL, " +
                        "`qty` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`memberId`, `dishId`))"
                )
                db.execSQL("INSERT OR REPLACE INTO `cart_items_new` (`memberId`, `dishId`, `qty`) SELECT 1, `dishId`, `qty` FROM `cart_items`")
                db.execSQL("DROP TABLE `cart_items`")
                db.execSQL("ALTER TABLE `cart_items_new` RENAME TO `cart_items`")
            }
        }

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "maison.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { instance = it }
            }
    }
}
