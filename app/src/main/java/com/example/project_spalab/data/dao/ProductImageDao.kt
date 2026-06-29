package com.example.project_spalab.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.project_spalab.data.entity.ProductImage

@Dao
interface ProductImageDao {

    @Query("SELECT * FROM product_images WHERE productId = :productId ORDER BY sortOrder ASC, id ASC")
    suspend fun getImagesByProduct(productId: Long): List<ProductImage>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(images: List<ProductImage>)
}
