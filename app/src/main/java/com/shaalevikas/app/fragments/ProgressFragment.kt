package com.shaalevikas.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.activities.ImpactPhotosActivity
import com.shaalevikas.app.activities.NeedDetailActivity
import com.shaalevikas.app.adapters.ProgressNeedAdapter
import com.shaalevikas.app.databinding.FragmentProgressBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import kotlinx.coroutines.launch

/**
 * Progress Fragment – shows all needs with their progress bars.
 * Includes a button to launch the full Impact Photos gallery.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ProgressFragment : Fragment() {

    private var _binding: FragmentProgressBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ProgressNeedAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProgressBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        loadData()

        binding.btnImpactPhotos.setOnClickListener {
            startActivity(Intent(requireContext(), ImpactPhotosActivity::class.java))
        }
    }

    private fun setupRecycler() {
        adapter = ProgressNeedAdapter { need ->
            val intent = Intent(requireContext(), NeedDetailActivity::class.java).apply {
                putExtra(NeedDetailActivity.EXTRA_NEED, need)
            }
            startActivity(intent)
        }
        binding.rvProgress.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ProgressFragment.adapter
        }
    }

    private fun loadData() {
        binding.progressBar.show()
        lifecycleScope.launch {
            val needs = FirebaseRepository.getAllNeeds()
            binding.progressBar.hide()

            val totalRaised = needs.sumOf { it.raisedAmount }
            val totalTarget = needs.sumOf { it.targetAmount }
            val overallPct  = if (totalTarget > 0) ((totalRaised / totalTarget) * 100).toInt() else 0

            binding.progressOverall.progress = overallPct
            binding.tvOverallPercent.text    = "Overall Progress: $overallPct%"
            binding.tvTotalRaised.text       = "Total Pledged: ₹${String.format("%,.0f", totalRaised)}"

            if (needs.isEmpty()) {
                binding.tvEmpty.show()
                binding.rvProgress.hide()
            } else {
                binding.tvEmpty.hide()
                binding.rvProgress.show()
                adapter.submitList(needs)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
