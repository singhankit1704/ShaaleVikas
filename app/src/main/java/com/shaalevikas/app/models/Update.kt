package com.shaalevikas.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data model representing an update/progress post for a need.
 *
 * @author Ankit Singh (1MV22EC021)
 */
@Parcelize
data class Update(
    val id: String = "",
    val needId: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val progressPercent: Int = 0,
    val postedBy: String = "",
    val postedAt: Long = System.currentTimeMillis()
) : Parcelable
