package com.example.project_spalab.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.project_spalab.data.entity.ProductVariant

@Dao
interface ProductVariantDao {

    @Query("SELECT * FROM product_variants WHERE productId = :productId AND isActive = 1 ORDER BY id ASC")
    suspend fun getVariantsByProduct(productId: Long): List<ProductVariant>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(variants: List<ProductVariant>)
}
