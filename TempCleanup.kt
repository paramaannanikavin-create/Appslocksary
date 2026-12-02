package com.personal.tempgallery

import android.content.Context

/**
 * The app never writes imported media to disk. These helpers make sure that
 * nothing is left behind anyway (in-memory lists, thumbnail cache, cache dirs).
 */
object TempCleanup {

    /** Empties the app's internal and external cache directories. */
    fun clearDisk(context: Context) {
        listOfNotNull(context.cacheDir, context.externalCacheDir).forEach { dir ->
            dir.listFiles()?.forEach { it.deleteRecursively() }
        }
    }

    /** Forgets every selected item and clears all memory + disk caches. */
    fun clearAll(context: Context) {
        SessionStore.clear()
        ThumbnailLoader.clear()
        clearDisk(context)
    }
}
