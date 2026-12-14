package app.morphe.util.smalicheck

import app.morphe.patches.music.aidj.aiDjExtensionDex
import app.morphe.patches.music.playback.patchLabMusicAvSwitchDex
import app.morphe.patches.music.settings.patchLabMusicSettingsDex
import app.morphe.patches.obsidian.core.obsidianExtensionDex
import app.morphe.patches.youtube.ads.adsBlockHelperDex
import app.morphe.patches.youtube.layout.bottomBarHelperDex
import app.morphe.patches.youtube.player.playerEnhancementsHelperDex
import app.morphe.patches.youtube.privacy.sharePrivacyHelperDex
import app.morphe.patches.youtube.settings.patchLabSettingsDex
import app.morphe.patches.youtube.shorts.shortsBlockHelperDex
import app.morphe.patches.youtube.sponsorblock.sponsorBlockHelperDex
import app.morphe.patches.youtube.video.spoofVideoStreamsDex
import app.morphe.patches.youtubetv.core.youTubeTvExtensionDex
import java.io.InputStream

/**
 * Assembles the smali of every extension, the same way it is assembled when an app is patched.
 *
 * The extensions are smali sources in Kotlin strings, so a smali error is otherwise only found on the
 * device, when Morphe Manager patches the app. Run by the `checkExtensionSmali` Gradle task.
 */
internal fun main(@Suppress("UNUSED_PARAMETER") args: Array<String>) {
    val extensions: Map<String, () -> InputStream> = mapOf(
        "ads" to ::adsBlockHelperDex,
        "bottom bar" to ::bottomBarHelperDex,
        "player enhancements" to ::playerEnhancementsHelperDex,
        "share privacy" to ::sharePrivacyHelperDex,
        "settings" to ::patchLabSettingsDex,
        "Shorts" to ::shortsBlockHelperDex,
        "SponsorBlock" to ::sponsorBlockHelperDex,
        "spoof video streams" to ::spoofVideoStreamsDex,
        "Obsidian Advanced" to ::obsidianExtensionDex,
        "YouTube Music" to ::patchLabMusicSettingsDex,
        "YouTube Music AV switch" to ::patchLabMusicAvSwitchDex,
        "YouTube Music AI DJ" to ::aiDjExtensionDex,
        "YouTube for Android TV" to ::youTubeTvExtensionDex,
    )
    extensions.forEach { (name, assemble) ->
        val size = assemble().use { it.readBytes().size }
        check(size > 0) { "The $name extension assembled to an empty DEX file" }
        println("Assembled the $name extension: $size bytes")
    }
}
