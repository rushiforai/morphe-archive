package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.HERMES_BUNDLE_PATH
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.hermesStringId
import me.toidicakhia.patches.locket.requireHermes96
import me.toidicakhia.patches.locket.stubHermesBoolGetter
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

private const val MUSIC_CAPTION_KEY = "android_music_caption_send_enabled"

/**
 * The stock getter reads `android_music_caption_send_enabled` from Remote
 * Config, whose shipped default hides the Now Playing caption card. Replacing
 * the getter with a constant true keeps the card available on every platform.
 */
private val MUSIC_CAPTION_GETTER_PREFIX =
    "2900002e000002360100015c76005102010037010202c56d7300".hexToByteArray()
private val MUSIC_CAPTION_GETTER_SUFFIX = "53000102005c00".hexToByteArray()

internal val locketMusicCaptionCodePatch = resourcePatch(
    description = "Forces Locket's Now Playing caption getter on."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        val bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        val keyId = bytecode.hermesStringId(MUSIC_CAPTION_KEY)
        val pattern = MUSIC_CAPTION_GETTER_PREFIX +
            byteArrayOf((keyId and 0xFF).toByte(), ((keyId ushr 8) and 0xFF).toByte()) +
            MUSIC_CAPTION_GETTER_SUFFIX
        bytecode.stubHermesBoolGetter(pattern, true, "androidMusicCaptionSendEnabled()")
        bundle.writeBytes(bytecode)
    }
}

/**
 * Music captions were gated to iOS by a Remote Config flag. This patch keeps
 * the Now Playing card in the Android caption picker.
 */
@Suppress("unused")
val locketMusicCaptionPatch = bytecodePatch(
    name = "Music caption",
    description = "Brings back the Now Playing caption card on Android. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    dependsOn(locketMusicCaptionCodePatch)
}
