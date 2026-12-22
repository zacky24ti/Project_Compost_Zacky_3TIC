package com.example.zacky_3tic.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.zacky_3tic.data.entity.CompostEntity

@Dao
interface CompostDao {
    @Query("SELECT * FROM compost_table ORDER BY createdAt DESC")
    suspend fun getAllCompost(): List<CompostEntity>

    @Query("SELECT * FROM compost_table WHERE id = :compostId")
    suspend fun getCompostById(compostId: Int): CompostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompost(compost: CompostEntity)

    @Update
    suspend fun updateCompost(compost: CompostEntity)

    @Delete
    suspend fun deleteCompost(compost: CompostEntity)
}
