package com.nemesis.post5pmob

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface InstagramDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(data: DataInstagram)

    @Update
    suspend fun update(data: DataInstagram)

    @Delete
    suspend fun delete(data: DataInstagram)

    @Query("SELECT * FROM data_instagram ORDER BY id DESC")
    fun getAllPosts(): LiveData<List<DataInstagram>>
}