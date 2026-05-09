package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemAdminNeedBinding
import com.shaalevikas.app.models.SchoolNeed
import com.shaalevikas.app.utils.categoryEmoji

/**
 * Adapter for Admin Dashboard need list with edit/delete actions.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class AdminNeedAdapter(
    private val onEdit:   (SchoolNeed) -> Unit,
    private val onDelete: (SchoolNeed) -> Unit
) : ListAdapter<SchoolNeed, AdminNeedAdapter.AdminViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminViewHolder {
        val binding = ItemAdminNeedBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AdminViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AdminViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AdminViewHolder(private val binding: ItemAdminNeedBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(need: SchoolNeed) {
            with(binding) {
                tvTitle.text    = "${need.category.categoryEmoji()} ${need.title}"
                tvSchool.text   = need.schoolName
                tvStatus.text   = need.getStatusLabel()
                tvPriority.text = need.priority
                tvPledges.text  = "${need.pledgeCount} pledges"
                progressBar.progress = need.getProgressPercent()

                btnEdit.setOnClickListener   { onEdit(need) }
                btnDelete.setOnClickListener { onDelete(need) }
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
