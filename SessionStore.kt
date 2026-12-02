package com.personal.tempgallery

import android.net.Uri

/** A reference to an original file. Only the URI is kept, never the bytes. */
data class MediaItem(val uri: Uri, val isVideo: Boolean)

/**
 * Lives only in memory. It is lost when the process ends, and URI read access
 * granted by the picker is never made persistent, so nothing survives a close.
 */
object SessionStore {
    private val photos = mutableListOf<MediaItem>()
    private val videos = mutableListOf<MediaItem>()

    fun list(video: Boolean): List<MediaItem> = if (video) videos else photos

    fun add(uris: List<Uri>, video: Boolean) {
        val target = if (video) videos else photos
        uris.forEach { uri ->
            if (target.none { it.uri == uri }) target.add(MediaItem(uri, video))
        }
    }

    fun clear() {
        photos.clear()
        videos.clear()
    }
}
