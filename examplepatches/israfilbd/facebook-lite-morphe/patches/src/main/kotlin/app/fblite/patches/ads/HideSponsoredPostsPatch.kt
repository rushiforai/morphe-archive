package app.fblite.patches.ads

import app.fblite.patches.font.AttachBaseContextFingerprint
import app.fblite.patches.settings.morpheSettingsPatch
import app.fblite.patches.shared.Constants.COMPATIBILITY_FACEBOOK_LITE
import app.fblite.patches.shared.Constants.requireSupportedFacebookLite
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val EXTENSION_CLASS = "Lapp/fblite/extension/hideads545/HideSponsoredPostsPatch;"

/**
 * Sponsored posts are inserted by the server into the feed's component tree, which is decoded by
 * X.155 in the secondary dex of 545. The extension adds a class with the same name that delegates to the
 * original and hides sponsored posts afterwards. This loads it at startup, before the secondary dex
 * exists, so it takes precedence. A replacement named for another version would replace an unrelated
 * class and crash the app, so the patch refuses other versions.
 */
@Suppress("unused")
val hideSponsoredPostsPatch = bytecodePatch(
    name = "Hide sponsored posts",
    description = "Hides sponsored posts in the news feed, and skips sponsored reels " +
        "and reel video ads.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FACEBOOK_LITE)

    // The settings screen holds the debug log switch and the "Hide sponsored reels" switch this patch reads.
    dependsOn(morpheSettingsPatch)

    extendWith("extensions/hideads545.mpe")

    execute {
        requireSupportedFacebookLite()

        AttachBaseContextFingerprint.method.addInstructions(
            0,
            // attachBaseContext has many locals, so p0 and p1 are above v15 and need the range form.
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->loadDecoder(Landroid/content/Context;)V
                invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->installReels(Landroid/app/Application;)V
            """
        )
    }
}
