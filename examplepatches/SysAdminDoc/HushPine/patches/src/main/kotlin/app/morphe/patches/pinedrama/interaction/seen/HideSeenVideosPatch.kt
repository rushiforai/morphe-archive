/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 * Follows BlueDragon4251/tiktok-patches-for-morphe.
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.interaction.seen

import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinedrama.feedfilter.feedFilterPatch
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerProgressAidFingerprint
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method

internal const val SEEN_VIDEO_HISTORY = "Lapp/morphe/extension/pinedrama/seen/SeenVideoHistory;"

/**
 * The registers the history hook hands over: `p1 .. p5` is the video id, then the wide position
 * and the wide duration, only while the progress callback is an instance method. The fingerprint
 * holds the (String, long, long) parameters, and a static callback would shift them all by one.
 */
internal fun seenHookProblem(method: Method): String? =
    if (AccessFlags.STATIC.isSet(method.accessFlags)) "the progress callback is static, so p1 is no longer the video id"
    else null

/**
 * Records what has been watched and drops it from later feed pages.
 *
 * Only the recording side needs bytecode. The filtering rides on the feed filter's own list, so
 * every feed path that patch already covers gets it, instead of a second pass over the same
 * responses. The record, its age limit and the clear row were already in the extension.
 */
@Suppress("unused")
val hideSeenVideosPatch = bytecodePatch(
    name = "Hide already seen videos",
    description = "Remembers the videos you've watched and hides them when the feed sends them again, " +
        "so you only see new ones. The record stays on your phone. Starts off. Turn it on in HushPine " +
        "settings > Feed filter.",
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch, feedFilterPatch)

    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val progress = PlayerProgressAidFingerprint.method
        seenHookProblem(progress)?.let { throw PatchException("Hide already seen videos: $it") }
        progress.addInstruction(0,
            "invoke-static/range { p1 .. p5 }, $SEEN_VIDEO_HISTORY->onPlayProgressChange(Ljava/lang/String;JJ)V")
        SettingsStatusLoadFingerprint.method.addInstruction(0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableSeenVideoFilter()V")
    }
}
