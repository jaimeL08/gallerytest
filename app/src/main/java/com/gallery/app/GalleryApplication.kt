package com.gallery.app

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.OkHttpClient

class GalleryApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Configure Coil image loader with memory and disk caching
        val imageLoader = ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25) // Use 25% of available memory
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02) // 2% of disk
                    .build()
            }
            .components {
                add(VideoFrameDecoder.Factory())  // For video thumbnails
            }
            .crossfade(true)
            .crossfade(300)
            .build()

        Coil.setImageLoader(imageLoader)
    }
}
