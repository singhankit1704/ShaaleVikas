package com.shaalevikas.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.shaalevikas.app.R
import com.shaalevikas.app.activities.AuthActivity
import com.shaalevikas.app.databinding.FragmentProfileBinding
import com.shaalevikas.app.models.Donor
import com.shaalevikas.app.models.User
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.ThemeManager
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import kotlinx.coroutines.launch

/**
 * Profile Fragment – shows current user info, pledge history and settings.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadProfile()
        setupActions()
        setupThemeToggle()
    }

    private fun loadProfile() {
        val uid = auth.currentUser?.uid ?: return
        lifecycleScope.launch {
            val user  = FirebaseRepository.getUser(uid)
            val donor = FirebaseRepository.getTopDonors(100).find { it.id == uid }
            populateUI(user, donor)
        }
    }

    private fun populateUI(user: User?, donor: Donor?) {
        with(binding) {
            tvName.text  = user?.name ?: auth.currentUser?.displayName ?: "User"
            tvEmail.text = user?.email ?: auth.currentUser?.email ?: ""
            tvRole.text  = if (user?.isAdmin() == true) "👑 Admin" else
                           if (user?.isAlumni == true) "🎓 Alumni" else "👤 Community Member"

            if (user?.photoUrl?.isNotEmpty() == true) {
                Glide.with(this@ProfileFragment).load(user.photoUrl)
                    .placeholder(R.drawable.ic_person).into(ivAvatar)
            }

            // Donor stats
            tvPledgeCount.text  = "${donor?.pledgeCount ?: 0} Pledges Made"
            tvBadge.text        = "${donor?.getBadgeIcon() ?: "🌱"} ${donor?.badge ?: "Supporter"}"
            tvContribution.text = "₹${String.format("%,.0f", donor?.totalContribution ?: 0.0)} pledged"
        }
    }

    private fun setupActions() {
        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    private fun setupThemeToggle() {
        val ctx = requireContext()
        binding.switchDarkMode.isChecked = ThemeManager.isDarkMode(ctx)
        binding.switchDarkMode.setOnCheckedChangeListener { _, _ ->
            ThemeManager.toggleTheme(ctx)
            requireActivity().recreate()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
