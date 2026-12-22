package com.youriptv.app.ui

import com.youriptv.app.data.ItemKind
import com.youriptv.app.data.MediaItem

/** Browsing position is independent of the channel playing in the preview. */
data class LiveListingReturn(
    val playlistId: Long,
    val sourceIdentity: String,
    val categoryKey: String,
    val focusedUrl: String?,
) {
    fun matches(id: Long, identity: String): Boolean = playlistId > 0 && playlistId == id &&
        sourceIdentity.isNotBlank() && sourceIdentity == identity

    fun categoryIndex(visibleKeys: List<String>): Int = visibleKeys.indexOf(categoryKey)

    companion object {
        /** A missing/hidden row falls back normally; an old list position never selects another channel. */
        fun focusedIndex(items: List<MediaItem>, playlistId: Long, url: String): Int =
            if (playlistId <= 0 || url.isBlank()) -1 else items.indexOfFirst {
                it.playlistId == playlistId && it.url == url && it.kind == ItemKind.LIVE && !it.isCatchup && !it.isLocal
            }
    }
}
