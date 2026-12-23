/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026: a kept tap is answered in the home pager, so it covers
 * every tab above the feed.
 */
package app.morphe.patches.pinedrama.misc.navigation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.pinedrama.shared.requireLocals
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH_NAME = "Keep the feed in place"
private const val EXTENSION = "Lapp/morphe/extension/pinedrama/navigation/FeedRefresh;"

private fun MethodReference.smali() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

/** Posts PineDrama's refresh-end event, with v0 free to use. */
private fun RefreshEnding.smali() = """
    new-instance v0, ${eventInit.definingClass}
    invoke-direct { v0 }, ${eventInit.smali()}
    invoke-static { v0 }, ${post.smali()}
"""

/** A tap the switch keeps ends here, as a refresh that was handled. */
internal fun MutableMethod.keepHomeTap(ending: RefreshEnding) = guardAtEntry(
    PATCH_NAME,
    "invoke-static/range { p2 .. p2 }, $EXTENSION->keepTap(Ljava/lang/String;)Z",
    ending.smali() + "const/4 v0, 0x1\nreturn v0",
)

/** A pull the switch keeps stops the spinner and ends before any listener loads the feed. */
internal fun MutableMethod.keepPullDown(ending: RefreshEnding) {
    requireLocals(PATCH_NAME, 2)
    val panel = refreshPanelField() ?: throw PatchException("$PATCH_NAME: the pull listener has no refresh panel.")
    guardAtEntry(
        PATCH_NAME,
        "invoke-static {}, $EXTENSION->keepPull()Z",
        """
            iget-object v0, p0, ${panel.definingClass}->${panel.name}:${panel.type}
            const/4 v1, 0x0
            invoke-virtual { v0, v1 }, $REFRESH_PANEL->setRefreshing(Z)V
        """ + ending.smali() + "return-void",
    )
}

@Suppress("unused")
val keepFeedInPlacePatch = bytecodePatch(
    name = "Keep the feed in place",
    description = "Stops a tap on Home or a pull down from reloading the feed, so the video " +
        "you're on stays. Each has its own switch. Starts off. Turn it on in HushPine settings " +
        "> Feed tabs.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        val ending = ForYouRefreshFingerprint.method.refreshEnding()
            ?: throw PatchException("$PATCH_NAME: the feed's refresh no longer posts an end for one it skips.")
        HomeTapRefreshFingerprint.method.keepHomeTap(ending)
        PullRefreshListenerFingerprint.method.keepPullDown(ending)

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableKeepFeedInPlace()V",
        )
    }
}
