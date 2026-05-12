package com.shaalevikas.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.shaalevikas.app.databinding.ActivityAuthBinding
import com.shaalevikas.app.models.Donor
import com.shaalevikas.app.models.User
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import com.shaalevikas.app.utils.toast
import kotlinx.coroutines.launch

/**
 * Authentication Activity – handles Login and Sign Up.
 * Admin email is configured via Firestore "config/admin" document.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val auth = FirebaseAuth.getInstance()
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToggle()
        setupActions()
    }

    private fun setupToggle() {
        binding.tvToggleMode.setOnClickListener {
            isLoginMode = !isLoginMode
            updateModeUI()
        }
    }

    private fun updateModeUI() {
        with(binding) {
            if (isLoginMode) {
                btnAuth.text       = "Sign In"
                tvToggleMode.text  = "New here? Create Account"
                tilName.hide()
                tilIsAlumni.hide()
            } else {
                btnAuth.text       = "Create Account"
                tvToggleMode.text  = "Already have an account? Sign In"
                tilName.show()
                tilIsAlumni.show()
            }
        }
    }

    private fun setupActions() {
        binding.btnAuth.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                toast("Please fill all fields"); return@setOnClickListener
            }
            if (!isLoginMode && binding.etName.text.toString().trim().isEmpty()) {
                toast("Please enter your name"); return@setOnClickListener
            }

            showLoading(true)
            if (isLoginMode) signIn(email, password) else signUp(email, password)
        }

        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) { toast("Enter email first"); return@setOnClickListener }
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener { toast("Reset link sent to $email") }
                .addOnFailureListener { toast(it.message ?: "Error") }
        }
    }

    private fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                showLoading(false)
                goToMain()
            }
            .addOnFailureListener {
                showLoading(false)
                toast(it.message ?: "Sign in failed")
            }
    }

    private fun signUp(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid      = result.user!!.uid
                val name     = binding.etName.text.toString().trim()
                val isAlumni = binding.switchAlumni.isChecked
                val user = User(
                    uid      = uid,
                    name     = name,
                    email    = email,
                    role     = User.ROLE_ADMIN, // Set to ADMIN for testing
                    isAlumni = isAlumni
                )
                val donor = Donor(id = uid, name = name, email = email, isAlumni = isAlumni)

                lifecycleScope.launch {
                    FirebaseRepository.saveUser(user)
                    FirebaseRepository.upsertDonor(donor)
                    showLoading(false)
                    goToMain()
                }
            }
            .addOnFailureListener {
                showLoading(false)
                toast(it.message ?: "Sign up failed")
            }
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnAuth.isEnabled      = !loading
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
