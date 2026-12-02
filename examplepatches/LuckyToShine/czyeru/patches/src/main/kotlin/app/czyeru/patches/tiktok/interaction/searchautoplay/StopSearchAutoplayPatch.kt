/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed (https://github.com/SysAdminDoc/hushfeed) at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.interaction.searchautoplay

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.extension.sharedExtensionPatch
import app.czyeru.patches.tiktok.misc.settings.SettingsStatusLoadFingerprint
import app.czyeru.patches.tiktok.misc.settings.settingsPatch
import app.czyeru.patches.tiktok.shared.guardAtEntry
import app.czyeru.util.addInstruction
import com.android.tools.smali.dexlib2.AccessFlags

private const val EXTENSION = "Lapp/czyeru/extension/tiktok/search/SearchAutoplay;"

/**
 * The search results list's autoplay check, which picks the visible result to play and starts
 * it. Renamed on every build (0J9I.LIZIZ on 47.0.3, 0JFz.LIZIZ on 47.1.3, 0JG3.LIZIZ on 47.1.4),
 * and the only method that carries its main-thread assertion message. It already returns
 * early while the list is hidden, so returning at entry is a state TikTok handles: nothing in
 * the results starts by itself.
 */
internal object SearchAutoplayCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Z", "L"),
    strings = listOf("checkLogic() is not called on main thread"),
)

@Suppress("unused")
val stopSearchAutoplayPatch = bytecodePatch(
    name = "Stop search autoplay",
    description = "Stops videos in search results from playing by themselves. Each one shows " +
        "its cover until you open it, so searching stays quiet. Starts off. Turn it on in " +
        "Erudite settings > Hushfeed features.",
) {
    category("Search")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        val check = SearchAutoplayCheckFingerprint.method
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/czyeru/extension/tiktok/settings/SettingsStatus;->enableSearchAutoplay()V",
        )
        check.guardAtEntry(
            "Stop search autoplay",
            "invoke-static {}, $EXTENSION->shouldSkip()Z",
            "return-void",
        )
    }
}
