package com.shaalevikas.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.firebase.auth.FirebaseAuth
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ActivityMainBinding
import com.shaalevikas.app.models.User
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.ThemeManager
import kotlinx.coroutines.launch

/**
 * Main Activity hosting the bottom-navigation + NavController.
 * Tabs: Dashboard | Hall of Fame | Progress | Profile
 *
 * @author Ankit Singh (1MV22EC021)
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    lateinit var currentUser: User

    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        setupNavigation()
        loadCurrentUser()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        val appBarConfig = AppBarConfiguration(
            setOf(
                R.id.dashboardFragment,
                R.id.hallOfFameFragment,
                R.id.progressFragment,
                R.id.profileFragment
            )
        )
        setupActionBarWithNavController(navController, appBarConfig)
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun loadCurrentUser() {
        val uid = auth.currentUser?.uid ?: return
        lifecycleScope.launch {
            currentUser = FirebaseRepository.getUser(uid) ?: User(
                uid   = uid,
                email = auth.currentUser?.email ?: "",
                name  = auth.currentUser?.displayName ?: "User"
            )
            // Show admin FAB only for admins
            if (currentUser.isAdmin()) {
                binding.fabAdmin.show()
                binding.fabAdmin.setOnClickListener {
                    startActivity(Intent(this@MainActivity, AdminDashboardActivity::class.java))
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_theme -> {
                ThemeManager.toggleTheme(this)
                recreate()
                true
            }
            R.id.action_logout -> {
                auth.signOut()
                startActivity(Intent(this, AuthActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp() || super.onSupportNavigateUp()
}
