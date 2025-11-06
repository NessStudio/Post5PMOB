package com.nemesis.post5pmob

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Post(
    val username: String,
    val profileImage: Int,
    val postImage: Int,
    val caption: String
) : Parcelable
