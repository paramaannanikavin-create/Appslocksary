package com.personal.tempgallery

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.RecyclerView
import com.personal.tempgallery.databinding.ActivityPhotoViewerBinding
import com.personal.tempgallery.databinding.ItemPhotoPageBinding
import kotlin.math.max

class PhotoViewerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPhotoViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val items = SessionStore.list(video = false)
        if (items.isEmpty()) {
            finish()
            return
        }

        // Full-screen: hide status and navigation bars (swipe from edge to peek).
        val controller = WindowCompat.getInsetsController(window, binding.root)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        binding.pager.adapter = PageAdapter(items)
        if (savedInstanceState == null) {
            val start = intent.getIntExtra(MainActivity.EXTRA_POSITION, 0)
            binding.pager.setCurrentItem(start.coerceIn(0, items.size - 1), false)
        }
    }

    private class PageAdapter(private val items: List<MediaItem>) :
        RecyclerView.Adapter<PageAdapter.Holder>() {

        class Holder(val binding: ItemPhotoPageBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val b = ItemPhotoPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return Holder(b)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val image = holder.binding.root
            val context = image.context.applicationContext
            val uri = items[position].uri
            val key = uri.toString()
            val metrics = image.resources.displayMetrics
            val target = max(metrics.widthPixels, metrics.heightPixels)

            image.tag = key
            image.setImageDrawable(null)

            ImageUtil.executor.execute {
                val bitmap = try {
                    ImageUtil.decodeScaled(context.contentResolver, uri, target)
                } catch (_: Exception) {
                    null
                }
                ImageUtil.main.post {
                    if (image.tag != key) return@post
                    if (bitmap != null) {
                        image.setImageBitmap(bitmap)
                    } else {
                        Toast.makeText(context, R.string.cannot_open, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        override fun onViewRecycled(holder: Holder) {
            holder.binding.root.setImageDrawable(null)
            holder.binding.root.tag = null
        }

        override fun getItemCount(): Int = items.size
    }
}
