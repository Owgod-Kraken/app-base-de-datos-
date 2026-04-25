package com.example.mediaplayer.data.model

import android.net.Uri

enum class MediaType {
    AUDIO, VIDEO
}

data class MediaFile(
    val id: Long,
    val title: String,
    val artist: String,
    val duration: Long,
    val size: Long,
    val uri: Uri,
    val mediaType: MediaType,
    val album: String = "",
    val mimeType: String = "",
    val dateAdded: Long = 0
) {
    val formattedDuration: String
        get() {
            val totalSeconds = duration / 1000
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return if (hours > 0) {
                String.format("%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%d:%02d", minutes, seconds)
            }
        }

    val formattedSize: String
        get() {
            val mb = size / (1024.0 * 1024.0)
            return if (mb >= 1) {
                String.format("%.1f MB", mb)
            } else {
                String.format("%.0f KB", size / 1024.0)
            }
        }
}
