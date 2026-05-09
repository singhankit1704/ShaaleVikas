package com.shaalevikas.app.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.shaalevikas.app.adapters.ImpactPhotoAdapter
import com.shaalevikas.app.databinding.ActivityImpactPhotosBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.FirebaseRepository
import com.shaalevikas.app.utils.hide
import com.shaalevikas.app.utils.show
import kotlinx.coroutines.launch

/**
 * Full-screen gallery of before/after impact photos.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ImpactPhotosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImpactPhotosBinding
    private lateinit var adapter: ImpactPhotoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImpactPhotosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Impact Photos"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupViewPager()
        loadImpactPhotos()
    }

    private fun setupViewPager() {
        adapter = ImpactPhotoAdapter()
        binding.viewPager.adapter = adapter
        binding.dotsIndicator.attachTo(binding.viewPager)
    }

    private fun loadImpactPhotos() {
        binding.progressBar.show()
        lifecycleScope.launch {
            val needs = FirebaseRepository.getAllNeeds()
            // Only include needs with both before and after images
            val impactNeeds = needs.filter {
                it.beforeImageUrl.isNotEmpty() && it.afterImageUrl.isNotEmpty()
            }
            binding.progressBar.hide()

            if (impactNeeds.isEmpty()) {
                binding.tvEmpty.show()
            } else {
                binding.tvEmpty.hide()
                adapter.submitList(impactNeeds)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean { finish(); return true }
}
