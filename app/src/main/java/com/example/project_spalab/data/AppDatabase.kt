package com.example.project_spalab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.project_spalab.R
import com.example.project_spalab.data.dao.CategoryDao
import com.example.project_spalab.data.dao.OrderDao
import com.example.project_spalab.data.dao.OrderItemDao
import com.example.project_spalab.data.dao.ProductDao
import com.example.project_spalab.data.dao.ProductImageDao
import com.example.project_spalab.data.dao.ProductVariantDao
import com.example.project_spalab.data.dao.ServiceDao
import com.example.project_spalab.data.dao.UserDao
import com.example.project_spalab.data.entity.Category
import com.example.project_spalab.data.entity.Order
import com.example.project_spalab.data.entity.OrderItem
import com.example.project_spalab.data.entity.Product
import com.example.project_spalab.data.entity.ProductImage
import com.example.project_spalab.data.entity.ProductVariant
import com.example.project_spalab.data.entity.Service
import com.example.project_spalab.data.entity.User


@Database(
    entities = [Product::class, ProductImage::class, ProductVariant::class, Category::class, Order::class, OrderItem::class, User::class, Service::class],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun productImageDao(): ProductImageDao
    abstract fun productVariantDao(): ProductVariantDao
    abstract fun categoryDao(): CategoryDao
    abstract fun orderDao(): OrderDao
    abstract fun orderItemDao(): OrderItemDao
    abstract fun userDao(): UserDao
    abstract fun serviceDao(): ServiceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "spa_lab_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seedDatabase(db)
        }

        private fun seedDatabase(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT OR REPLACE INTO categories (id, name, description, imageRes) VALUES (1, 'Tất cả', 'Tất cả sản phẩm', ${R.drawable.banner_1})")
            db.execSQL("INSERT OR REPLACE INTO categories (id, name, description, imageRes) VALUES (2, 'Chăm sóc da', 'Sản phẩm chăm sóc da mặt', ${R.drawable.banner_1})")
            db.execSQL("INSERT OR REPLACE INTO categories (id, name, description, imageRes) VALUES (3, 'Chăm sóc tóc', 'Sản phẩm chăm sóc tóc', ${R.drawable.banner_2})")
            db.execSQL("INSERT OR REPLACE INTO categories (id, name, description, imageRes) VALUES (4, 'Massage', 'Sản phẩm massage và thư giãn', ${R.drawable.banner_1})")
            db.execSQL("INSERT OR REPLACE INTO categories (id, name, description, imageRes) VALUES (5, 'Spa Set', 'Bộ sản phẩm spa', ${R.drawable.banner_2})")

            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (1, 'Facial Lotion', 'Kem dưỡng da mặt cao cấp', 5.0, 34.0, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=900&q=80', 5.0, 98, 2, 50)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (2, 'Lightening Night Cream', 'Kem dưỡng trắng ban đêm', 3.0, NULL, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?auto=format&fit=crop&w=900&q=80', 5.0, NULL, 2, 30)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (3, 'Hair Growth Serum', 'Serum kích thích mọc tóc', 12.0, 25.0, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1556228453-efd6c1ff04f6?auto=format&fit=crop&w=900&q=80', 4.0, 52, 3, 20)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (4, 'Body Massage Oil', 'Dầu massage toàn thân', 8.0, NULL, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1515377905703-c4788e51af15?auto=format&fit=crop&w=900&q=80', 4.0, NULL, 4, 40)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (5, 'Herbal Face Wash', 'Sữa rửa mặt thảo dược', 7.0, 15.0, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1512496015851-a90fb38ba796?auto=format&fit=crop&w=900&q=80', 4.0, 30, 2, 60)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (6, 'Spa Relaxing Set', 'Bộ sản phẩm spa thư giãn', 20.0, 35.0, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1612817288484-6f916006741a?auto=format&fit=crop&w=900&q=80', 5.0, 20, 5, 15)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (7, 'Hydrating Toner', 'Nước cân bằng da cấp ẩm sâu', 9.0, 14.0, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1526947425960-945c6e7287f0?auto=format&fit=crop&w=900&q=80', 5.0, 35, 2, 25)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (8, 'Silky Hair Mask', 'Mặt nạ tóc phục hồi mềm mượt', 11.0, 18.0, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1522335789203-aabd1fc54bc9?auto=format&fit=crop&w=900&q=80', 4.5, 40, 3, 18)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (9, 'Massage Candle Oil', 'Dầu massage dạng nến thư giãn', 13.0, NULL, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1618354691373-d851c5c3a990?auto=format&fit=crop&w=900&q=80', 4.0, NULL, 4, 22)")
            db.execSQL("INSERT OR REPLACE INTO products (id, name, description, price, oldPrice, imageRes, imageUrl, rating, discountPercent, categoryId, stock) VALUES (10, 'Spa Gift Combo', 'Combo quà tặng spa cao cấp', 25.0, 39.0, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1511215117940-c3fe7a67cf78?auto=format&fit=crop&w=900&q=80', 5.0, 25, 5, 10)")

            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (1, 'Facial Care Treatment', 'Liệu trình chăm sóc da mặt chuyên sâu', 'Face Care', 'SpaLab', ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1515377905703-c4788e51af15?auto=format&fit=crop&w=900&q=80', 'Jun 29 2023', 2, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (2, 'Body Relax Massage', 'Massage thư giãn toàn thân, giảm căng thẳng', 'Body Care', 'SpaLab', ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1519823551278-64ac92734fb1?auto=format&fit=crop&w=900&q=80', 'Jul 02 2023', 3, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (3, 'Hair Repair Therapy', 'Phục hồi tóc hư tổn, chăm sóc da đầu', 'Hair Care', 'SpaLab', ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1522337660859-02fbefca4702?auto=format&fit=crop&w=900&q=80', 'Jul 10 2023', 1, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (4, 'Glow Skin Package', 'Gói chăm sóc da giúp sáng mịn và đều màu', 'Skin Care', 'SpaLab', ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?auto=format&fit=crop&w=900&q=80', 'Jul 18 2023', 4, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (5, 'Deep Cleansing Facial', 'Làm sạch sâu và tái tạo làn da', 'Face Care', 'SpaLab', ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1552693673-1bf958298935?auto=format&fit=crop&w=900&q=80', 'Aug 01 2023', 5, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (6, 'Aromatherapy Relax', 'Thư giãn tinh dầu, giảm stress', 'Body Care', 'SpaLab', ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1544161515-4ab6ce6db874?auto=format&fit=crop&w=900&q=80', 'Aug 05 2023', 2, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (7, 'Hair Spa Recovery', 'Phục hồi tóc hư tổn chuyên sâu', 'Hair Care', 'SpaLab', ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1521590832167-7bcbfaa6381f?auto=format&fit=crop&w=900&q=80', 'Aug 10 2023', 3, 1)")
            db.execSQL("INSERT OR REPLACE INTO services (id, title, description, category, author, imageRes, imageUrl, dateText, commentCount, isActive) VALUES (8, 'Luxury Body Polish', 'Tẩy tế bào chết toàn thân và dưỡng ẩm', 'Body Care', 'SpaLab', ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1507652313519-d4e9174996dd?auto=format&fit=crop&w=900&q=80', 'Aug 18 2023', 4, 1)")

            db.execSQL("INSERT OR REPLACE INTO product_images (id, productId, imageRes, imageUrl, sortOrder, isPrimary) VALUES (1, 1, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=900&q=80', 0, 1)")
            db.execSQL("INSERT OR REPLACE INTO product_images (id, productId, imageRes, imageUrl, sortOrder, isPrimary) VALUES (2, 1, ${R.drawable.banner_2}, 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?auto=format&fit=crop&w=900&q=80', 1, 0)")
            db.execSQL("INSERT OR REPLACE INTO product_images (id, productId, imageRes, imageUrl, sortOrder, isPrimary) VALUES (3, 1, ${R.drawable.banner_1}, 'https://images.unsplash.com/photo-1526947425960-945c6e7287f0?auto=format&fit=crop&w=900&q=80', 2, 0)")

            db.execSQL("INSERT OR REPLACE INTO product_variants (id, productId, flavourName, weightLabel, price, oldPrice, stock, imageUrl, imageRes, isActive) VALUES (1, 1, 'Lavender', '100g', 5.0, 8.0, 20, 'https://images.unsplash.com/photo-1571781926291-c477ebfd024b?auto=format&fit=crop&w=900&q=80', ${R.drawable.banner_1}, 1)")
            db.execSQL("INSERT OR REPLACE INTO product_variants (id, productId, flavourName, weightLabel, price, oldPrice, stock, imageUrl, imageRes, isActive) VALUES (2, 1, 'Lavender', '200g', 9.5, 14.0, 16, 'https://images.unsplash.com/photo-1556228578-8c89e6adf883?auto=format&fit=crop&w=900&q=80', ${R.drawable.banner_2}, 1)")
            db.execSQL("INSERT OR REPLACE INTO product_variants (id, productId, flavourName, weightLabel, price, oldPrice, stock, imageUrl, imageRes, isActive) VALUES (3, 1, 'Rose', '100g', 5.5, 8.5, 14, 'https://images.unsplash.com/photo-1526947425960-945c6e7287f0?auto=format&fit=crop&w=900&q=80', ${R.drawable.banner_1}, 1)")
            db.execSQL("INSERT OR REPLACE INTO product_variants (id, productId, flavourName, weightLabel, price, oldPrice, stock, imageUrl, imageRes, isActive) VALUES (4, 1, 'Rose', '200g', 10.0, 14.5, 10, 'https://images.unsplash.com/photo-1512496015851-a90fb38ba796?auto=format&fit=crop&w=900&q=80', ${R.drawable.banner_2}, 1)")

            db.execSQL("INSERT OR REPLACE INTO users (id, fullName, email, password, phone, role, isLoggedIn, createdAt) VALUES (1, 'Nguyễn Văn A', 'admin@spalab.com', '123456', '0901234567', 'admin', 0, ${System.currentTimeMillis()})")
            db.execSQL("INSERT OR REPLACE INTO users (id, fullName, email, password, phone, role, isLoggedIn, createdAt) VALUES (2, 'Trần Thị B', 'user@spalab.com', '123456', '0912345678', 'user', 0, ${System.currentTimeMillis()})")
        }
    }
}
