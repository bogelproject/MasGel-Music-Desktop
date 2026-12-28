package com.metrolist.desktop.utils

import com.metrolist.desktop.auth.linuxDiscordDesktopEntry
import com.metrolist.desktop.auth.linuxDiscordLauncher
import com.metrolist.desktop.auth.runRegistrationCommand
import com.metrolist.shared.utils.OsUtil
import com.metrolist.shared.utils.XdgUtils
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

internal fun registerMasGelLinuxLinks() {
    if (!OsUtil.isLinux || !System.getenv("FLATPAK_ID").isNullOrBlank()) return
    runCatching {
        val launcher = linuxDiscordLauncher(System.getenv("APPIMAGE"),
            System.getProperty("jpackage.app-path") ?: ProcessHandle.current().info().command().orElse(null),
            System.getenv("METROLIST_DESKTOP_LAUNCHER")) ?: return
        val mime = "x-scheme-handler/masgel-music"
        val desktopId = "com.bogelproject.music.desktop.links.desktop"
        val destination = File(XdgUtils.getSystemXdgDataHome(), "applications/$desktopId")
        destination.parentFile.mkdirs()
        val temp = Files.createTempFile(destination.parentFile.toPath(), ".masgel-link-", ".tmp")
        try {
            Files.writeString(temp, linuxDiscordDesktopEntry(launcher.absolutePath, "MasGel Music", mime))
            Files.move(temp, destination.toPath(), REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temp)
        }
        runRegistrationCommand(listOf("xdg-mime", "default", desktopId, mime))
    }.onFailure { AppLogger.warning("MasGelLinks", "Unable to register link handler", it) }
}
