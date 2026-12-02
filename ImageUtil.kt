package com.personal.tempgallery

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors
import kotlin.math.max

object ImageUtil {
    val executor = Executors.newFixedThreadPool(3)
    val main = Handler(Looper.getMainLooper())

    /**
     * Decodes straight from the original file into memory, down-sampled so the
     * longest side is roughly [targetMax] pixels. EXIF rotation is applied by
     * ImageDecoder. Nothing is written to disk.
     */
    fun decodeScaled(resolver: ContentResolver, uri: Uri, targetMax: Int): Bitmap {
        val source = ImageDecoder.createSource(resolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            val longest = max(info.size.width, info.size.height)
            decoder.setTargetSampleSize(max(1, longest / targetMax))
        }
    }
}
