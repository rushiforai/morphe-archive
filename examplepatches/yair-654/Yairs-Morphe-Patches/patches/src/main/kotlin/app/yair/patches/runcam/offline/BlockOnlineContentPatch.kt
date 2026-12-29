package app.yair.patches.runcam.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.yair.patches.runcam.shared.Constants.COMPATIBILITY_RUNCAM
import app.yair.patches.runcam.shared.EXTENSION
import app.yair.patches.runcam.shared.TextSwap
import app.yair.patches.runcam.shared.sharedExtensionPatch
import app.yair.patches.runcam.shared.swapTextInDartCode

/** Must match LinkPolicy.java in the extension. Same lengths as the links they replace. */
private const val PATCHES_ITEM_APP_LINK = "patches://info/0"
private const val PATCHES_ITEM_WEB_LINK = "http://127.0.0.1:1/patches-info"

/**
 * Every internet address the app itself would load points at the phone itself instead (port 1: nothing listens).
 * The Facebook, Instagram, YouTube and Play Store links stay: they open in other apps, after a confirmation (LinkPolicy).
 */
private val DART_TEXT_SWAPS = listOf(
    // Placeholder pictures on the unfinished "works / comments" screens (7 addresses with this start).
    TextSwap("https://picsum.photos/", "http://127.0.0.1:1/pp/", expected = 7),
    // Sample video on the same screens. The app has no RunCam video built in, so it points at nothing.
    TextSwap("https://example.com/video.mp4", "http://127.0.0.1:1/video0.mp4"),
    // The Profile item "Like us on Facebook": its two links become our own addresses, which open the Privacy patches screen.
    TextSwap("fb://page/RunCam", PATCHES_ITEM_APP_LINK),
    TextSwap("https://www.facebook.com/RunCam", PATCHES_ITEM_WEB_LINK),
    // Profile -> More services: "Like us on Facebook" becomes "Privacy patches" (padded to the same length).
    TextSwap("Like us on Facebook", "Privacy patches".padEnd("Like us on Facebook".length)),
    TextSwap("在FACEBOOK点赞", "隐私补丁".padEnd("在FACEBOOK点赞".length), twoBytesPerChar = true),
)

@Suppress("unused")
val blockOnlineContentPatch = patch(
    name = "Block online content",
    description = "RunCam doesn't connect to the internet, but it still needs the Network permission: Android requires " +
        "it even to reach your camera over Wi-Fi. Facebook, Instagram, YouTube, Play Store and email links open in " +
        "other apps, only after you confirm. Demo pictures come from inside the app. " +
        "Profile's \"Like us on Facebook\" item becomes \"Privacy patches\", which lists what the patches changed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUNCAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // 1. Ask LinkPolicy (extension) about every link. It asks the user first, or blocks the link.
        fun Fingerprint.askLinkPolicy(policyMethod: String) = method.addInstructions(
            0,
            """
                iget-object t0, p0, Lio/flutter/plugins/urllauncher/UrlLauncher;->applicationContext:Landroid/content/Context;
                invoke-static { t0, p1 }, $EXTENSION/LinkPolicy;->$policyMethod(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/Boolean;
                move-result-object t0
                return-object t0
            """,
        )
        CanLaunchUrlFingerprint.askLinkPolicy("canLaunch")
        LaunchUrlFingerprint.askLinkPolicy("launch")
        OpenUrlInAppFingerprint.askLinkPolicy("launch")

        // 2. Point the internet addresses in the Dart code at the phone itself, and rename the Profile item.
        swapTextInDartCode(DART_TEXT_SWAPS)

        // 3. Put built-in RunCam photos into the image cache for the placeholder pictures, at every app start.
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION/OfflineContent;->prepare(Landroid/content/Context;)V",
        )

        //    LinkPolicy shows its confirmation on this screen.
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION/LinkPolicy;->attach(Landroid/app/Activity;)V",
        )

        // 4. Register the Privacy patches screen.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", "app.yair.extension.runcam.PatchInfoActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:label", "Privacy patches")
            }
        }
    }
}
