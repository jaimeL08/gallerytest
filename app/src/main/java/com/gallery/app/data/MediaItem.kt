package com.gallery.app.data

import android.net.Uri

/**
 * Represents a single media item (image or video) from the device storage.
 */
data class MediaItem(
    val id: Long,
    val uri: Uri,
    val name: String,
    val mimeType: String,
    val dateAdded: Long,          // Unix timestamp (seconds)
    val dateModified: Long,        // Unix timestamp (seconds)
    val size: Long,                // File size in bytes
    val width: Int = 0,
    val height: Int = 0,
    val duration: Long = 0L,       // Duration in ms (video only)
    val bucketId: Long = 0L,
    val bucketName: String = "",
) {
    val isVideo: Boolean get() = mimeType.startsWith("video/")
    val isImage: Boolean get() = mimeType.startsWith("image/")
}

/**
 * Represents a folder/album containing media items.
 */
data class MediaBucket(
    val id: Long,
    val name: String,
    val coverUri: Uri?,
    val itemCount: Int,
)
