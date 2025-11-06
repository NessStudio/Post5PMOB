package com.nemesis.post5pmob

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "data_instagram")
data class DataInstagram(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,

    @ColumnInfo(name = "username")
    val username: String,

    @ColumnInfo(name = "user_avatar")
    val userAvatar: String,

    @ColumnInfo(name = "post_image")
    val postImage: String,

    @ColumnInfo(name = "caption")
    val caption: String,

    @ColumnInfo(name = "likes")
    val likes: String
)