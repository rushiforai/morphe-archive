/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.misc.system

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.media.threadsBitmapCompressPatch
import app.zaxor.patches.threads.media.threadsExifInterfacePatch
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.settingsPatch

@Suppress("unused")
val threadsAntiDoomscrollTimerPatch = bytecodePatch(
    name = "Anti-doomscroll session budget & break reminder",
    description = "Tracks continuous foreground reading time locally and surfaces a mindful break reminder when your session budget is reached, resetting cleanly when paused or OFF.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("threadsAntiDoomscrollTimer")
        enableStatus("threadsAntiDoomscrollTimer")
    }
}

@Suppress("unused")
val threadsOfflinePostVaultPatch = bytecodePatch(
    name = "Offline private post bookmark vault (JSON)",
    description = "Stores up to 150 private post bookmarks and thread excerpts strictly on-device in UTF-8 JSON with search and export, excluded from cloud and settings backups.",
    default = true,
) {
    category("Posts")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("threadsOfflinePostVault")
        enableStatus("threadsOfflinePostVault")
    }
}

@Suppress("unused")
val threadsHighContrastTimestampsPatch = bytecodePatch(
    name = "High-contrast post timestamps & replies (WCAG AA)",
    description = "Boosts post timestamps and reply counters to WCAG AA/AAA contrast ratios for crisp legibility and restores original typography cleanly when OFF.",
    default = true,
) {
    category("Display")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("threadsHighContrastTimestamps")
        enableStatus("threadsHighContrastTimestamps")
    }
}

@Suppress("unused")
val threadsMeteredMediaGuardPatch = bytecodePatch(
    name = "Metered cellular auto-mute & video preload guard",
    description = "Detects metered 4G/5G cellular connections to suppress aggressive feed video preloading and default video audio to muted while leaving Wi-Fi playback untouched.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("threadsMeteredMediaGuard")
        enableStatus("threadsMeteredMediaGuard")
    }
}

@Suppress("unused")
val threadsPreUploadExifStripPatch = bytecodePatch(
    name = "Pre-upload photo EXIF & GPS metadata stripper",
    description = "Losslessly strips EXIF, GPS coordinates, XMP, IPTC, and motion-photo trailers from outgoing JPEG photos before upload while preserving color ICC profiles.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    dependsOn(threadsBitmapCompressPatch)
    dependsOn(threadsExifInterfacePatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("threadsPreUploadExifStrip")
        enableStatus("threadsPreUploadExifStrip")
    }
}
