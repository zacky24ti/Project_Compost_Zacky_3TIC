package com.example.zacky_3tic.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.zacky_3tic.data.entity.PerawatanEntity

@Dao
interface PerawatanDao {
    @Query("SELECT * FROM perawatan_table WHERE compostId = :compostId ORDER BY createdAt DESC")
    suspend fun getPerawatanByCompostId(compostId: Int): List<PerawatanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerawatan(perawatan: PerawatanEntity)

    @Delete
    suspend fun deletePerawatan(perawatan: PerawatanEntity)
}
