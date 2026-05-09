package com.shaalevikas.app

import android.app.Application
import com.google.firebase.FirebaseApp
import com.shaalevikas.app.utils.ThemeManager

/**
 * Application class for Shaale-Vikas.
 * Initializes Firebase and global configurations.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ShaaleVikasApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        ThemeManager.applyTheme(this)
    }
}
