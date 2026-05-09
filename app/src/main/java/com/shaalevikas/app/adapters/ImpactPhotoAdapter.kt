package com.shaalevikas.app.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.shaalevikas.app.R
import com.shaalevikas.app.databinding.ItemImpactPhotoBinding
import com.shaalevikas.app.models.SchoolNeed

/**
 * ViewPager2 adapter for the Impact Photos gallery.
 * Each slide shows before/after comparison for a completed need.
 *
 * @author Ankit Singh (1MV22EC021)
 */
class ImpactPhotoAdapter : ListAdapter<SchoolNeed, ImpactPhotoAdapter.PhotoViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemImpactPhotoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class PhotoViewHolder(private val binding: ItemImpactPhotoBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(need: SchoolNeed) {
            with(binding) {
                tvTitle.text  = need.title
                tvSchool.text = need.schoolName

                Glide.with(root.context)
                    .load(need.beforeImageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(ivBefore)

                Glide.with(root.context)
                    .load(need.afterImageUrl)
                    .placeholder(R.drawable.placeholder_image)
                    .into(ivAfter)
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
