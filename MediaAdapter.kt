package com.personal.tempgallery

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.personal.tempgallery.databinding.ItemMediaBinding

class MediaAdapter(
    private val thumbSizePx: () -> Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<MediaAdapter.Holder>() {

    private var items: List<MediaItem> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(newItems: List<MediaItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class Holder(val binding: ItemMediaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val binding = ItemMediaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = items[position]
        holder.binding.badge.visibility = if (item.isVideo) android.view.View.VISIBLE else android.view.View.GONE
        ThumbnailLoader.load(holder.itemView.context, item, holder.binding.thumb, thumbSizePx())
        holder.itemView.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) onClick(pos)
        }
    }

    override fun getItemCount(): Int = items.size
}
