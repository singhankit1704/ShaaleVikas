package com.shaalevikas.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.shaalevikas.app.R
import com.shaalevikas.app.adapters.UpdateAdapter
import com.shaalevikas.app.databinding.ActivityNeedDetailBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.models.Update
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.formatCurrency
import com.shaalevikas.app.utils.formatDate
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.categoryEmoji
import com.shaalevikas.app.utils.show
import com.shaalevikas.app.utils.toast
import kotlinx.coroutines.launch

/**
 * Displays full detail of a school need including:
 * - Before/After images
 * - Progress bar
 * - Pledge button
 * - Updates timeline
 *
 * @author Ankit Singh (1MV22EC021)
 */
class NeedDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_NEED = "extra_need"
    }

    private lateinit var binding: ActivityNeedDetailBinding
    private lateinit var need: SchoolNeed
    private lateinit var updateAdapter: UpdateAdapter
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNeedDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        need = intent.getParcelableExtra(EXTRA_NEED)!!
        supportActionBar?.title = need.title
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        populateUI()
        setupRecycler()
        loadUpdates()
        setupPledgeButton()
    }

    private fun populateUI() {
        with(binding) {
            tvTitle.text        = "${need.category.categoryEmoji()} ${need.title}"
            tvSchool.text       = "📍 ${need.schoolName}, ${need.location}"
            tvDescription.text  = need.description
            tvPledgeCount.text  = "${need.pledgeCount} supporters pledged"
            tvTarget.text       = "Goal: ${need.targetAmount.formatCurrency()}"
            tvRaised.text       = "Raised: ${need.raisedAmount.formatCurrency()}"
            tvStatus.text       = need.getStatusLabel()
            tvDate.text         = "Posted: ${need.createdAt.formatDate()}"

            // Priority chip color
            chipPriority.text = need.priority

            // Progress bar
            progressBar.progress = need.getProgressPercent()
            tvPercent.text = "${need.getProgressPercent()}%"

            // Before image
            if (need.beforeImageUrl.isNotEmpty()) {
                Glide.with(this@NeedDetailActivity)
                    .load(need.beforeImageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(ivBefore)
                cardBefore.show()
            }

            // After image
            if (need.afterImageUrl.isNotEmpty()) {
                Glide.with(this@NeedDetailActivity)
                    .load(need.afterImageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(ivAfter)
                cardAfter.show()
            }

            // Show impact section if both images available
            if (need.beforeImageUrl.isNotEmpty() && need.afterImageUrl.isNotEmpty()) {
                tvImpactLabel.show()
            }
        }
    }

    private fun setupRecycler() {
        updateAdapter = UpdateAdapter()
        binding.rvUpdates.apply {
            layoutManager = LinearLayoutManager(this@NeedDetailActivity)
            adapter = updateAdapter
        }
    }

    private fun loadUpdates() {
        lifecycleScope.launch {
            val updates = FirebaseRepository.getUpdatesForNeed(need.id)
            if (updates.isEmpty()) {
                binding.tvNoUpdates.show()
                binding.rvUpdates.hide()
            } else {
                binding.tvNoUpdates.hide()
                binding.rvUpdates.show()
                updateAdapter.submitList(updates)
            }
        }
    }

    private fun setupPledgeButton() {
        if (need.status == "Completed") {
            binding.btnPledge.text = "✓ Completed"
            binding.btnPledge.isEnabled = false
            return
        }

        binding.btnPledge.setOnClickListener {
            showPledgeDialog()
        }
    }

    private fun showPledgeDialog() {
        val amounts = arrayOf("₹500", "₹1,000", "₹2,500", "₹5,000", "Custom")
        var selectedAmount = 500.0

        AlertDialog.Builder(this, R.style.Theme_ShaaleVikas_Dialog)
            .setTitle("🤝 Pledge Your Support")
            .setMessage("Choose your pledge amount (symbolic commitment):")
            .setSingleChoiceItems(amounts, 0) { _, which ->
                selectedAmount = when (which) {
                    0 -> 500.0
                    1 -> 1000.0
                    2 -> 2500.0
                    3 -> 5000.0
                    else -> 1000.0
                }
            }
            .setPositiveButton("Confirm Pledge") { _, _ ->
                submitPledge(selectedAmount)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun submitPledge(amount: Double) {
        val uid = auth.currentUser?.uid ?: run { toast("Please sign in"); return }
        binding.btnPledge.isEnabled = false
        binding.pledgeProgress.show()

        lifecycleScope.launch {
            val result = FirebaseRepository.pledgeSupport(need.id, uid, amount)
            binding.pledgeProgress.hide()
            result.fold(
                onSuccess = {
                    binding.btnPledge.text = "✓ Pledged! Thank you"
                    binding.tvPledgeCount.text = "${need.pledgeCount + 1} supporters pledged"
                    showThankYouDialog()
                },
                onFailure = {
                    binding.btnPledge.isEnabled = true
                    toast("Could not pledge: ${it.message}")
                }
            )
        }
    }

    private fun showThankYouDialog() {
        AlertDialog.Builder(this, R.style.Theme_ShaaleVikas_Dialog)
            .setTitle("🎉 Thank You!")
            .setMessage("Your pledge has been recorded. Together we're building better schools for our children!")
            .setPositiveButton("Great!") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish(); return true
    }
}
