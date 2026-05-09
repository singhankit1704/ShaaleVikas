package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.shaalevikas.app.databinding.ItemUpdateBinding
import com.shaalevikas.app.models.Update
import com.shaalevikas.app.utils.formatDateTime

/**
 * Adapter for progress update timeline in NeedDetailActivity.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class UpdateAdapter : ListAdapter<Update, UpdateAdapter.UpdateViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UpdateViewHolder {
        val binding = ItemUpdateBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return UpdateViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UpdateViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UpdateViewHolder(private val binding: ItemUpdateBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(update: Update) {
            with(binding) {
                tvTitle.text       = update.title
                tvDescription.text = update.description
                tvPostedBy.text    = "By: ${update.postedBy}"
                tvDate.text        = update.postedAt.formatDateTime()
                progressBar.progress = update.progressPercent
                tvPercent.text     = "${update.progressPercent}%"
            }
        }
    }

    companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Update>() {
            override fun areItemsTheSame(old: Update, new: Update) = old.id == new.id
            override fun areContentsTheSame(old: Update, new: Update) = old == new
        }
    }
}
