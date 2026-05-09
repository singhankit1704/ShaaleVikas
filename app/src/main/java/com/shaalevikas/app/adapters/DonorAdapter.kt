package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemDonorBinding
import com.shaalevikas.app.models.Donor

/**
 * RecyclerView adapter for the Hall of Fame donor list.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class DonorAdapter : ListAdapter<Donor, DonorAdapter.DonorViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val binding = ItemDonorBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DonorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    inner class DonorViewHolder(private val binding: ItemDonorBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(donor: Donor, rank: Int) {
            with(binding) {
                tvRank.text         = "#$rank"
                tvName.text         = donor.name
                tvBadge.text        = "${donor.getBadgeIcon()} ${donor.getRankLabel()}"
                tvPledgeCount.text  = "${donor.pledgeCount} pledges"
                tvContribution.text = "₹${String.format("%,.0f", donor.totalContribution)}"
                tvAlumni.text       = if (donor.isAlumni) "🎓 Alumni" else "👥 Community"
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Donor>() {
            override fun areItemsTheSame(old: Donor, new: Donor) = old.id == new.id
            override fun areContentsTheSame(old: Donor, new: Donor) = old == new
        }
    }
}
