package com.metrolist.desktop.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DesktopShareUrlsTest {
    @Test
    fun ownLinksResolveToMusicRoutes() {
        assertEquals("https://music.youtube.com/watch?v=abc1234dEFG", DesktopShareUrls.normalize(DesktopShareUrls.song("abc1234dEFG")))
        assertEquals("https://music.youtube.com/playlist?list=PL123", DesktopShareUrls.normalize(DesktopShareUrls.playlist("VLPL123")))
        assertEquals("https://music.youtube.com/browse/MPRE123", DesktopShareUrls.normalize("masgel-music://open?kind=album&id=MPRE123"))
        assertEquals("https://music.youtube.com/channel/UC123", DesktopShareUrls.normalize("masgel-music://open?kind=artist&id=UC123"))
        assertEquals("metrolist://party?r=ABC12345", DesktopShareUrls.normalize(DesktopShareUrls.room("ABC12345")))
        assertEquals("https://music.youtube.com/watch?v=abc1234dEFG&t=30s", DesktopShareUrls.normalize(DesktopShareUrls.song("abc1234dEFG", 30)))
    }

    @Test
    fun rejectOtherHostsAndInvalidInputs() {
        for (raw in listOf(
            "https://example.com/MasGel-Music-Desktop/open/?kind=song&id=abc",
            "masgel-music://open?kind=song&id=https://example.com",
            "masgel-music://open?kind=song&id=a&id=b",
            "masgel-music://open?kind=album&id=a&t=3",
            "masgel-music://open?kind=song&id=a&t=abc",
            "masgel-music://open?kind=other&id=a",
        )) assertNull(DesktopShareUrls.normalize(raw), raw)
    }
}
