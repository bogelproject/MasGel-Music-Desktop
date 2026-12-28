package com.metrolist.desktop.utils

import com.metrolist.shared.utils.ShareUrls
import java.net.URI

internal object DesktopShareUrls {
    const val BASE = "https://bogelproject.github.io/MasGel-Music-Desktop/open/"
    private val idPattern = Regex("[A-Za-z0-9_-]{1,160}")
    private val kinds = setOf("song", "playlist", "album", "artist", "podcast", "room")
    private fun build(kind: String, id: String, startSeconds: Long? = null): String {
        require(kind in kinds && idPattern.matches(id)) { "Invalid media identifier" }
        return "$BASE?kind=$kind&id=$id" + (startSeconds?.let { "&t=${it.coerceAtLeast(0)}" } ?: "")
    }

    fun song(videoId: String, startSeconds: Long? = null): String =
        if (idPattern.matches(videoId)) build("song", videoId, startSeconds) else ShareUrls.youtubeMusicSong(videoId, startSeconds)
    fun playlist(playlistId: String) = playlistId.removePrefix("VL").let { if (idPattern.matches(it)) build("playlist", it) else ShareUrls.playlist(playlistId) }
    fun album(albumId: String) = if (idPattern.matches(albumId)) build("album", albumId) else ShareUrls.album(albumId)
    fun artist(artistId: String) = if (idPattern.matches(artistId)) build("artist", artistId) else ShareUrls.artist(artistId)
    fun podcast(podcastId: String) = if (idPattern.matches(podcastId)) build("podcast", podcastId) else ShareUrls.podcast(podcastId)
    fun room(roomCode: String) = build("room", roomCode)
    fun youtubeMusicSong(videoId: String, startSeconds: Long? = null) = ShareUrls.youtubeMusicSong(videoId, startSeconds)

    /** Accept only our own HTTPS page or registered scheme, and known media kinds; no arbitrary URL forwarding. */
    fun normalize(input: String): String? {
        val uri = runCatching { URI(input) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase()
        val isDeepLink = scheme == "masgel-music" && uri.host == "open" && uri.path.isNullOrEmpty()
        val isShareLink = scheme == "https" && uri.host == "bogelproject.github.io" &&
            uri.path == "/MasGel-Music-Desktop/open/"
        if (!(isDeepLink || isShareLink) || uri.userInfo != null || uri.port != -1 || uri.fragment != null) return null
        val parts = uri.rawQuery?.split('&') ?: return null
        val pairs = parts.map { it.split('=', limit = 2) }
        if (pairs.any { it.size != 2 } || pairs.map { it[0] }.toSet().size != pairs.size) return null
        val values = pairs.associate { it[0] to it[1] }
        if (values.keys.any { it !in setOf("kind", "id", "t") }) return null
        val id = values["id"]?.takeIf(idPattern::matches) ?: return null
        val timestamp = values["t"]?.toLongOrNull()?.takeIf { it >= 0 }
        if ("t" in values && (timestamp == null || values["kind"] != "song")) return null
        return when (values["kind"]) {
            "song" -> ShareUrls.youtubeMusicSong(id, timestamp)
            "playlist" -> ShareUrls.playlist(id)
            "album" -> ShareUrls.album(id)
            "artist" -> ShareUrls.artist(id)
            "podcast" -> ShareUrls.podcast(id)
            "room" -> id.takeIf { it.length <= 64 }?.let { "metrolist://party?r=$it" }
            else -> null
        }
    }
}
