package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemProgressNeedBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.categoryEmoji

/**
 * Adapter for Progress Fragment – shows needs with animated progress bars.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ProgressNeedAdapter(
    private val onClick: (SchoolNeed) -> Unit
) : ListAdapter<SchoolNeed, ProgressNeedAdapter.ProgressViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
        val binding = ItemProgressNeedBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProgressViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProgressViewHolder(private val binding: ItemProgressNeedBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(need: SchoolNeed) {
            with(binding) {
                tvTitle.text   = "${need.category.categoryEmoji()} ${need.title}"
                tvSchool.text  = need.schoolName
                tvStatus.text  = need.getStatusLabel()
                tvPercent.text = "${need.getProgressPercent()}%"

                // Set progress (ProgressBar animates natively)
                progressBar.progress = need.getProgressPercent()

                tvRaised.text  = "₹${String.format("%,.0f", need.raisedAmount)}"
                tvTarget.text  = "/ ₹${String.format("%,.0f", need.targetAmount)}"

                root.setOnClickListener { onClick(need) }
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<SchoolNeed>() {
            override fun areItemsTheSame(old: SchoolNeed, new: SchoolNeed) = old.id == new.id
            override fun areContentsTheSame(old: SchoolNeed, new: SchoolNeed) = old == new
        }
    }
}
