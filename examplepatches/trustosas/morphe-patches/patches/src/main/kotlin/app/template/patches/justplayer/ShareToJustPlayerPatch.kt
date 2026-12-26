package app.template.patches.justplayer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.application
import app.template.patches.shared.childElements

// Lives in the extension (ShareToPlayerActivity.java), declared in the manifest below.
private const val SHARE_ACTIVITY = "app.template.extension.justplayer.ShareToPlayerActivity"
// Short on purpose: the share sheet ellipsizes long labels.
private const val SHARE_LABEL = "Open Video"

private val COMPATIBILITY_JUST_PLAYER_SHARE = Compatibility(
    name = "Just (Video) Player",
    packageName = "com.brouken.player",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A1A1A, // Cosmetic only, change to taste.
    targets = listOf(
        // Only needs the manifest and PlayerActivity (a manifest component, so its name is never
        // obfuscated), so it is expected to keep working across versions.
        AppTarget(version = null, isExperimental = true)
    )
)

@Suppress("unused")
val shareToJustPlayerPatch = patch(
    name = "Open in Just Player share target",
    description = "Adds an \"$SHARE_LABEL\" entry to the Android share sheet so a video shared " +
        "from another app (Gallery, Files, Telegram, ...) plays in Just Player.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUST_PLAYER_SHARE)

    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.application()
            if (application.childElements("activity")
                    .any { it.getAttribute("android:name") == SHARE_ACTIVITY }
            ) return@use

            // Just Player's own SEND filter only takes text/plain (shared links), so a shared video
            // file never listed it. This trampoline accepts video/* and forwards it as a VIEW.
            val activity = manifest.createElement("activity").apply {
                setAttribute("android:name", SHARE_ACTIVITY)
                setAttribute("android:exported", "true")
                setAttribute("android:label", SHARE_LABEL)
                setAttribute("android:theme", "@android:style/Theme.NoDisplay")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:noHistory", "true")
            }

            val filter = manifest.createElement("intent-filter").apply {
                appendChild(manifest.createElement("action").apply {
                    setAttribute("android:name", "android.intent.action.SEND")
                })
                appendChild(manifest.createElement("category").apply {
                    setAttribute("android:name", "android.intent.category.DEFAULT")
                })
                appendChild(manifest.createElement("data").apply {
                    setAttribute("android:mimeType", "video/*")
                })
            }

            activity.appendChild(filter)
            application.appendChild(activity)
        }
    }
}
