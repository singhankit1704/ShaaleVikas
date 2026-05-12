package com.shaalevikas.app

import android.app.Application
import com.cloudinary.android.MediaManager
import com.google.firebase.FirebaseApp
import com.shaalevikas.app.utils.ThemeManager

/**
 * Application class for Shaale-Vikas.
 * Initializes Firebase and global configurations.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ShaaleVikasApp : Application() {

    companion object {
        const val CLOUDINARY_PRESET = "ml_default" // Change this if your preset name is different
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        ThemeManager.applyTheme(this)

        // Initialize Cloudinary
        val config = mapOf(
            "cloud_name" to "dtek8n9sn", // REPLACE THIS with your Cloud Name
            "secure" to true
        )
        MediaManager.init(this, config)
    }
}
