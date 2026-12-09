package app.mapsvoice.patches.patchlog

import app.mapsvoice.patches.files.COMPATIBILITY_FILES
import app.mapsvoice.patches.music.COMPATIBILITY_YOUTUBE_MUSIC
import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

// "Patch log": an on/off log recorder for every app these patches support, to check problems on the car.
// - A content provider (PatchLogStarter) starts recording when the app starts, if it is turned on. Recording copies the
//   app's own log lines (Android only gives an app its own) and crashes into a file in the app's private storage.
// - A log screen (PatchLogActivity) gets its own icon in the app list, "<App> log", with the app's icon. It turns
//   recording on or off, shows the log, saves it to the Download folder, shares or clears it. In Maps, the Voice
//   engine settings' Status dialog opens it too.
// Nothing is recorded until it is turned on.
//
// Temporary. To remove it: delete this folder and extensions/.../extension/patchlog, and its README / table rows.
// Nothing else uses it (Maps' Voice engine Status only shows its button when the log screen is in the app).

private const val EXTENSION = "app.mapsvoice.extension.patchlog"

@Suppress("unused")
val patchLogPatch = patch(
    name = "Patch log",
    description = "For the developer only: don't select it unless the developer asks you to. Adds a \"log\" icon " +
        "for the app. From it you can turn on a log of what the app and its patches do (and crashes), view it, and " +
        "save it to the Download folder to check problems.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE, COMPATIBILITY_YOUTUBE_MUSIC, COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: "app"
            val label = when {
                "youtube.music" in packageName -> "YT Music log"
                "nbu.files" in packageName -> "Files log"
                "android.apps.maps" in packageName -> "Maps log"
                else -> "Patch log"
            }
            val application = manifest.elements("application").first()
            application.appendChild("provider") {
                setAttribute("android:name", "$EXTENSION.PatchLogStarter")
                setAttribute("android:authorities", "$packageName.mapsvoice.patchlog")
                setAttribute("android:exported", "false")
            }
            application.appendChild("activity") {
                setAttribute("android:name", "$EXTENSION.PatchLogActivity")
                setAttribute("android:label", label)
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttribute("android:exported", "true")
                // Its own task, so opening it doesn't bring up the app, and it stays out of the recent apps.
                setAttribute("android:taskAffinity", "$packageName.mapsvoice.patchlog")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:launchMode", "singleTask")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.MAIN") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.LAUNCHER") }
                }
            }
        }
    }
}
