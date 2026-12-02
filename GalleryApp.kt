package com.personal.tempgallery

import android.app.Application
import android.content.ComponentCallbacks2

class GalleryApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // If the process was killed last time (swiped away from recents) the
        // in-app cleanup may not have run, so wipe anything left over now.
        TempCleanup.clearDisk(this)
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        // When the app's UI is no longer visible, drop cached thumbnails.
        if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            ThumbnailLoader.clear()
        }
    }
}
