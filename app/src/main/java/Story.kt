package com.nemesis.post5pmob

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Story(
    val username: String,
    val profileImage: Int
) : Parcelable
