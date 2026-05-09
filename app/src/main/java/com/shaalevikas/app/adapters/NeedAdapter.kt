package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ItemNeedCardBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.categoryEmoji
import com.shaalevikas.app.utils.formatCurrency
import com.shaalevikas.app.utils.priorityColor

/**
 * RecyclerView adapter for the main dashboard need cards.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class NeedAdapter(
    private val onClick: (SchoolNeed) -> Unit
) : ListAdapter<SchoolNeed, NeedAdapter.NeedViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val binding = ItemNeedCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NeedViewHolder(private val binding: ItemNeedCardBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(need: SchoolNeed) {
            with(binding) {
                tvTitle.text      = "${need.category.categoryEmoji()} ${need.title}"
                tvSchool.text     = need.schoolName
                tvLocation.text   = "📍 ${need.location}"
                tvPledges.text    = "${need.pledgeCount} supporters"
                tvStatus.text     = need.getStatusLabel()
                progressBar.progress = need.getProgressPercent()
                tvPercent.text    = "${need.getProgressPercent()}%"
                tvTarget.text     = need.targetAmount.formatCurrency()

                // Priority color indicator
                val priorityColor = need.priority.priorityColor(root.context)
                viewPriorityBar.setBackgroundColor(priorityColor)
                chipPriority.text = need.priority
                chipPriority.setChipBackgroundColorResource(
                    when (need.priority) {
                        "Critical" -> R.color.priority_critical
                        "High"     -> R.color.priority_high
                        "Medium"   -> R.color.priority_medium
                        else       -> R.color.priority_low
                    }
                )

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
