package com.example.miprimeraaplicacion.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        CouponEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        UserEntity::class,
        FavoriteEntity::class,
        CartItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SupermercadoDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun productDao(): ProductDao
    abstract fun couponDao(): CouponDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: SupermercadoDatabase? = null

        private const val DATABASE_NAME = "supermercado_v2.db"
        private const val OLD_DATABASE_NAME = "supermercado_database"

        fun getDatabase(context: Context): SupermercadoDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: run {
                    context.applicationContext.deleteDatabase(OLD_DATABASE_NAME)

                    Room.databaseBuilder(
                        context.applicationContext,
                        SupermercadoDatabase::class.java,
                        DATABASE_NAME
                    )
                        .addCallback(SeedCallback)
                        .build()
                }.also {
                    INSTANCE = it
                }
            }
        }
    }
}

private object SeedCallback : RoomDatabase.Callback() {

    override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)

        // Usuarios de prueba (inicio de sesión)
        db.execSQL(
            "INSERT INTO users (id, name, email) VALUES " +
                    "(1, 'Alecsandra Valencia', 'alecsandra@avas.com'), " +
                    "(2, 'Carlos Gómez', 'carlos@avas.com'), " +
                    "(3, 'María Rodríguez', 'maria@avas.com')"
        )

        db.execSQL(
            "INSERT INTO categories (id, name, emoji) VALUES " +
                    "(1, 'Frutas', '🍉'), " +
                    "(2, 'Bebidas', '🥤'), " +
                    "(3, 'Lácteos', '🥛'), " +
                    "(4, 'Granos', '🍚'), " +
                    "(5, 'Panadería', '🍞'), " +
                    "(6, 'Despensa', '🥚')"
        )

        db.execSQL(
            "INSERT INTO products " +
                    "(name, categoryId, price, rating, onSale, imageName) VALUES " +
                    "('Leche entera 1L', 3, 4200, 4.7, 1, 'leche'), " +
                    "('Huevos x30', 6, 16500, 3.9, 0, 'huevos'), " +
                    "('Arroz 500g', 4, 3100, 4.8, 1, 'arroz'), " +
                    "('Pan tajado', 5, 6900, 4.4, 0, 'pantajado'), " +
                    "('Manzana roja 1kg', 1, 7800, 4.6, 1, 'manzanas'), " +
                    "('Banano 1kg', 1, 3500, 4.5, 0, 'bananos'), " +
                    "('Frijol 500g', 4, 4350, 4.2, 0, 'frijoles'), " +
                    "('Jugo de naranja 1L', 2, 6500, 4.4, 1, 'jugo')"
        )

        db.execSQL(
            "INSERT INTO coupons (code, discountPercent, isActive) VALUES ('AVAS10', 10, 1)"
        )
    }
}
