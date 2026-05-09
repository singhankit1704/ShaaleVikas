package com.shaalevikas.app.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.shaalevikas.app.R
import com.shaalevikas.app.activities.NeedDetailActivity
import com.shaalevikas.app.adapters.NeedAdapter
import com.shaalevikas.app.databinding.FragmentDashboardBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import kotlinx.coroutines.launch

/**
 * Dashboard Fragment – main screen showing all school needs.
 * Features: search, category filter, swipe-to-refresh, animated cards.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var needAdapter: NeedAdapter
    private var allNeeds: List<SchoolNeed> = emptyList()
    private var currentFilter = "All"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupSearch()
        setupFilter()
        setupSwipeRefresh()
        loadNeeds()
    }

    private fun setupRecycler() {
        needAdapter = NeedAdapter { need ->
            val intent = Intent(requireContext(), NeedDetailActivity::class.java).apply {
                putExtra(NeedDetailActivity.EXTRA_NEED, need)
            }
            startActivity(intent)
        }
        binding.rvNeeds.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = needAdapter
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                filterNeeds(s.toString(), currentFilter)
            }
        })
    }

    private fun setupFilter() {
        val categories = listOf("All") + SchoolNeed.CATEGORIES
        val adapter = ArrayAdapter(requireContext(),
            android.R.layout.simple_spinner_dropdown_item, categories)
        binding.spinnerFilter.adapter = adapter

        binding.spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                currentFilter = categories[pos]
                filterNeeds(binding.etSearch.text.toString(), currentFilter)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary)
        binding.swipeRefresh.setOnRefreshListener { loadNeeds() }
    }

    private fun loadNeeds() {
        binding.progressBar.show()
        lifecycleScope.launch {
            allNeeds = FirebaseRepository.getAllNeeds()
            binding.progressBar.hide()
            binding.swipeRefresh.isRefreshing = false
            filterNeeds(binding.etSearch.text.toString(), currentFilter)
            updateStats()
        }
    }

    private fun filterNeeds(query: String, category: String) {
        var filtered = allNeeds
        if (category != "All") {
            filtered = filtered.filter { it.category == category }
        }
        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.schoolName.contains(query, ignoreCase = true)
            }
        }

        if (filtered.isEmpty()) {
            binding.tvEmpty.show()
            binding.rvNeeds.hide()
        } else {
            binding.tvEmpty.hide()
            binding.rvNeeds.show()
            needAdapter.submitList(filtered)
        }
    }

    private fun updateStats() {
        val totalNeeds  = allNeeds.size
        val totalPledges = allNeeds.sumOf { it.pledgeCount }
        val completed   = allNeeds.count { it.status == "Completed" }

        binding.tvStatNeeds.text   = totalNeeds.toString()
        binding.tvStatPledges.text = totalPledges.toString()
        binding.tvStatDone.text    = completed.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
