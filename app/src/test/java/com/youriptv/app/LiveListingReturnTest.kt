package com.youriptv.app

import com.youriptv.app.data.ItemKind
import com.youriptv.app.data.MediaItem
import com.youriptv.app.data.Playlist
import com.youriptv.app.data.SourceType
import com.youriptv.app.ui.LiveListingReturn
import com.youriptv.app.ui.LiveStreamMemory
import org.junit.Assert.*
import org.junit.Test

class LiveListingReturnTest {
    private val first = MediaItem(playlistId = 7, kind = ItemKind.LIVE, name = "First", group = "News", url = "first")
    private val playing = first.copy(name = "Playing", url = "playing")
    private val focused = first.copy(name = "Focused", url = "focused")
    private val source = Playlist(id = 7, name = "Provider", type = SourceType.XTREAM, url = "https://provider.test")
    private val saved = LiveListingReturn(7, "account-identity", "group:News", focused.url)

    @Test fun categoryAndChannelReorderingPreserveTheirIdentitiesRatherThanOldPositions() {
        assertEquals(2, saved.categoryIndex(listOf("special:all", "group:Sports", "group:News")))
        assertEquals(0, saved.categoryIndex(listOf("group:News", "special:all")))
        assertEquals(2, LiveListingReturn.focusedIndex(listOf(first, playing, focused.copy(id = 900)), 7, saved.focusedUrl!!))
        assertEquals(0, LiveListingReturn.focusedIndex(listOf(focused.copy(name = "Fresh label"), first), 7, saved.focusedUrl))
    }

    @Test fun removedOrHiddenCategoriesDoNotReuseAnUnrelatedCategoryAtTheOldIndex() {
        assertEquals(-1, saved.categoryIndex(listOf("special:all", "group:Sports")))
        assertEquals(-1, saved.categoryIndex(emptyList()))
        val favorites = saved.copy(categoryKey = "special:favorites")
        assertEquals(0, favorites.categoryIndex(listOf("special:favorites", "special:all", "group:News")))
    }

    @Test fun missingOrHiddenFocusedChannelsFallBackWithoutSubstitutingAnotherSourceOrFiniteItem() {
        assertEquals(-1, LiveListingReturn.focusedIndex(listOf(first, playing), 7, focused.url))
        for (item in listOf(focused.copy(playlistId = 8), focused.copy(kind = ItemKind.MOVIE),
            focused.copy(isCatchup = true), focused.copy(isLocal = true))) {
            assertEquals(-1, LiveListingReturn.focusedIndex(listOf(item), 7, focused.url))
        }
    }

    @Test fun aNewPlaylistOrChangedAccountCannotRestoreOldBrowsingState() {
        assertTrue(saved.matches(7, "account-identity"))
        assertFalse(saved.matches(8, "account-identity"))
        assertFalse(saved.matches(7, "changed-account"))
        assertFalse(saved.matches(7, ""))
        assertFalse(saved.copy(playlistId = 0).matches(0, "account-identity"))
        assertFalse(saved.copy(sourceIdentity = "").matches(7, ""))
    }

    @Test fun focusedChannelAndPreviewRemainIndependentAndThePreviewQueueUsesFreshRows() {
        val preview = LiveStreamMemory()
        preview.remember(playing, listOf(first, playing, focused), source)
        val freshPlaying = playing.copy(id = 800, name = "Fresh playing label")
        assertEquals(2, LiveListingReturn.focusedIndex(listOf(first, freshPlaying, focused), 7, saved.focusedUrl!!))
        assertEquals(freshPlaying, preview.resolve(source.copy(lastUpdated = 123), freshPlaying))
        // A refreshed database may reorder rows or remove one. Retain the tuned queue's surviving order.
        assertEquals(listOf(first, freshPlaying), preview.queue(freshPlaying, listOf(freshPlaying, first)))
        assertNotEquals(saved.focusedUrl, preview.key?.url)
    }

    @Test fun changedOrDeletedSourcesAndRemovedPreviewChannelsCannotResumeOldCredentials() {
        for ((newSource, item) in listOf(source.copy(password = "changed") to playing,
            source.copy(url = "https://other.test") to playing, null to playing, source to null)) {
            val preview = LiveStreamMemory()
            preview.remember(playing, listOf(first, playing), source)
            assertNull(preview.resolve(newSource, item))
            assertNull(preview.key)
        }
    }
}
