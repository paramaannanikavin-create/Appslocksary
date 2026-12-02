package com.personal.tempgallery

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.util.LruCache
import android.util.Size
import android.widget.ImageView

/** Memory-only thumbnail loader. There is no disk cache. */
object ThumbnailLoader {

    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 8 / 1024).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount / 1024
    }

    fun load(context: Context, item: MediaItem, view: ImageView, sizePx: Int) {
        val key = item.uri.toString()
        view.tag = key

        val cached = cache.get(key)
        if (cached != null) {
            view.setImageBitmap(cached)
            return
        }
        view.setImageDrawable(null)

        val app = context.applicationContext
        ImageUtil.executor.execute {
            val bitmap = decode(app, item, sizePx)
            if (bitmap != null) {
                cache.put(key, bitmap)
                ImageUtil.main.post {
                    if (view.tag == key) view.setImageBitmap(bitmap)
                }
            }
        }
    }

    fun clear() {
        cache.evictAll()
    }

    private fun decode(context: Context, item: MediaItem, sizePx: Int): Bitmap? {
        // Preferred: the system's own thumbnail for the picked item.
        try {
            return context.contentResolver.loadThumbnail(item.uri, Size(sizePx, sizePx), null)
        } catch (_: Exception) {
            // fall through to manual decoding
        }
        return try {
            if (item.isVideo) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, item.uri)
                    retriever.getScaledFrameAtTime(
                        0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, sizePx, sizePx
                    )
                } finally {
                    retriever.release()
                }
            } else {
                ImageUtil.decodeScaled(context.contentResolver, item.uri, sizePx)
            }
        } catch (_: Exception) {
            null
        }
    }
}
