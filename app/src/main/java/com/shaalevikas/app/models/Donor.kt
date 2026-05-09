package com.shaalevikas.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data model representing a donor/supporter.
 *
 * @author Ankit Singh (1MV22EC021)
 */
@Parcelize
data class Donor(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val pledgeCount: Int = 0,
    val totalContribution: Double = 0.0,
    val badge: String = "Supporter",    // "Supporter", "Champion", "Hero", "Legend"
    val isAlumni: Boolean = false,
    val graduationYear: Int = 0,
    val pledgedNeedIds: List<String> = emptyList(),
    val joinedAt: Long = System.currentTimeMillis()
) : Parcelable {

    fun getBadgeIcon(): String = when (badge) {
        "Supporter" -> "🌱"
        "Champion"  -> "⭐"
        "Hero"      -> "🏆"
        "Legend"    -> "👑"
        else        -> "🌱"
    }

    fun getRankLabel(): String = when {
        pledgeCount >= 20 -> "Legend"
        pledgeCount >= 10 -> "Hero"
        pledgeCount >= 5  -> "Champion"
        else              -> "Supporter"
    }
}
