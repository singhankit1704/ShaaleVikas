package com.shaalevikas.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.shaalevikas.app.adapters.DonorAdapter
import com.shaalevikas.app.databinding.FragmentHallOfFameBinding
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import kotlinx.coroutines.launch

/**
 * Hall of Fame Fragment – showcases top donors and supporters.
 * Shows badge system: Supporter → Champion → Hero → Legend.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class HallOfFameFragment : Fragment() {

    private var _binding: FragmentHallOfFameBinding? = null
    private val binding get() = _binding!!
    private lateinit var donorAdapter: DonorAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHallOfFameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        loadDonors()
    }

    private fun setupRecycler() {
        donorAdapter = DonorAdapter()
        binding.rvDonors.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = donorAdapter
        }
    }

    private fun loadDonors() {
        binding.progressBar.show()
        lifecycleScope.launch {
            val donors = FirebaseRepository.getTopDonors(50)
            binding.progressBar.hide()

            if (donors.isEmpty()) {
                binding.tvEmpty.show()
                binding.rvDonors.hide()
            } else {
                binding.tvEmpty.hide()
                binding.rvDonors.show()
                donorAdapter.submitList(donors)

                // Update top-3 podium
                if (donors.size >= 1) {
                    binding.tvFirst.text  = donors[0].name
                    binding.tvPledgeFirst.text = "${donors[0].pledgeCount} pledges"
                }
                if (donors.size >= 2) {
                    binding.tvSecond.text = donors[1].name
                    binding.tvPledgeSecond.text = "${donors[1].pledgeCount} pledges"
                }
                if (donors.size >= 3) {
                    binding.tvThird.text  = donors[2].name
                    binding.tvPledgeThird.text = "${donors[2].pledgeCount} pledges"
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
