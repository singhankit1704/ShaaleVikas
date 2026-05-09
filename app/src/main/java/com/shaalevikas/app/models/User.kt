package com.shaalevikas.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data model representing a user account.
 *
 * @author Ankit Singh (1MV22EC021)
 */
@Parcelize
data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val role: String = "user",          // "user", "admin"
    val isAlumni: Boolean = false,
    val graduationYear: Int = 0,
    val school: String = "",
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {

    fun isAdmin(): Boolean = role == "admin"

    companion object {
        const val ROLE_USER = "user"
        const val ROLE_ADMIN = "admin"
    }
}
