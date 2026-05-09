package com.shaalevikas.app.models

import android.os.Parcelable
import com.google.firebase.Timestamp
import kotlinx.parcelize.Parcelize

/**
 * Data model representing a school infrastructure need.
 *
 * @author Ankit Singh (1MV22EC021)
 */
@Parcelize
data class SchoolNeed(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",          // e.g. "Classroom", "Sanitation", "Electricity"
    val priority: String = "Medium",    // "Low", "Medium", "High", "Critical"
    val targetAmount: Double = 0.0,
    val raisedAmount: Double = 0.0,
    val pledgeCount: Int = 0,
    val status: String = "Open",        // "Open", "In Progress", "Completed"
    val beforeImageUrl: String = "",
    val afterImageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val schoolId: String = "",
    val schoolName: String = "",
    val location: String = ""
) : Parcelable {

    /**
     * Returns progress as a percentage (0-100).
     */
    fun getProgressPercent(): Int {
        if (targetAmount <= 0) return 0
        val percent = ((raisedAmount / targetAmount) * 100).toInt()
        return percent.coerceIn(0, 100)
    }

    /**
     * Returns a human-readable status label.
     */
    fun getStatusLabel(): String = when (status) {
        "Open" -> "Needs Support"
        "In Progress" -> "Work In Progress"
        "Completed" -> "Completed ✓"
        else -> status
    }

    companion object {
        const val CATEGORY_CLASSROOM = "Classroom"
        const val CATEGORY_SANITATION = "Sanitation"
        const val CATEGORY_ELECTRICITY = "Electricity"
        const val CATEGORY_WATER = "Water"
        const val CATEGORY_LIBRARY = "Library"
        const val CATEGORY_SPORTS = "Sports"
        const val CATEGORY_COMPUTER = "Computer Lab"
        const val CATEGORY_OTHER = "Other"

        val CATEGORIES = listOf(
            CATEGORY_CLASSROOM, CATEGORY_SANITATION, CATEGORY_ELECTRICITY,
            CATEGORY_WATER, CATEGORY_LIBRARY, CATEGORY_SPORTS,
            CATEGORY_COMPUTER, CATEGORY_OTHER
        )

        val PRIORITIES = listOf("Low", "Medium", "High", "Critical")
        val STATUSES = listOf("Open", "In Progress", "Completed")
    }
}
