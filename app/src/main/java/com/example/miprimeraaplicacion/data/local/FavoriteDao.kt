package com.example.miprimeraaplicacion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    @Query("SELECT productId FROM favorites WHERE userId = :userId")
    fun observeProductIds(userId: Int): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM favorites WHERE userId = :userId AND productId = :productId")
    suspend fun count(userId: Int, productId: Int): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND productId = :productId")
    suspend fun delete(userId: Int, productId: Int)
}
