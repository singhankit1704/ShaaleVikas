package com.shaalevikas.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.adapters.AdminNeedAdapter
import com.shaalevikas.app.databinding.ActivityAdminDashboardBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import com.shaalevikas.app.utils.toast
import kotlinx.coroutines.launch

/**
 * Admin-only dashboard for managing all school needs.
 * Provides add, edit, delete and real-time stats.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var adapter: AdminNeedAdapter
    private var needs: List<SchoolNeed> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Admin Dashboard"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupRecycler()
        loadNeeds()

        binding.fabAddNeed.setOnClickListener {
            startActivity(Intent(this, AddEditNeedActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadNeeds()
    }

    private fun setupRecycler() {
        adapter = AdminNeedAdapter(
            onEdit   = { need -> editNeed(need) },
            onDelete = { need -> confirmDelete(need) }
        )
        binding.rvNeeds.apply {
            layoutManager = LinearLayoutManager(this@AdminDashboardActivity)
            adapter = this@AdminDashboardActivity.adapter
        }
    }

    private fun loadNeeds() {
        binding.progressBar.show()
        lifecycleScope.launch {
            needs = FirebaseRepository.getAllNeeds()
            binding.progressBar.hide()

            if (needs.isEmpty()) {
                binding.tvEmpty.show()
                binding.rvNeeds.hide()
            } else {
                binding.tvEmpty.hide()
                binding.rvNeeds.show()
                adapter.submitList(needs)
            }
            updateStats()
        }
    }

    private fun updateStats() {
        val total     = needs.size
        val completed = needs.count { it.status == "Completed" }
        val inProgress = needs.count { it.status == "In Progress" }
        val open      = needs.count { it.status == "Open" }

        binding.tvTotalNeeds.text   = total.toString()
        binding.tvCompleted.text    = completed.toString()
        binding.tvInProgress.text   = inProgress.toString()
        binding.tvOpen.text         = open.toString()
    }

    private fun editNeed(need: SchoolNeed) {
        val intent = Intent(this, AddEditNeedActivity::class.java).apply {
            putExtra(AddEditNeedActivity.EXTRA_NEED, need)
        }
        startActivity(intent)
    }

    private fun confirmDelete(need: SchoolNeed) {
        AlertDialog.Builder(this)
            .setTitle("Delete Need?")
            .setMessage("Are you sure you want to delete \"${need.title}\"?")
            .setPositiveButton("Delete") { _, _ -> deleteNeed(need) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteNeed(need: SchoolNeed) {
        lifecycleScope.launch {
            FirebaseRepository.deleteNeed(need.id).fold(
                onSuccess = { toast("Deleted successfully"); loadNeeds() },
                onFailure = { toast("Error: ${it.message}") }
            )
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
