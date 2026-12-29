package app.mapsvoice.patches.patchlog

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml

// "Patch log": an on/off log recorder for Maps, to check problems on the car.
// - A content provider (PatchLogStarter) starts recording when Maps starts, if it is turned on. Recording copies Maps'
//   own log lines (Android only gives an app its own) and crashes into a file in Maps' private storage.
// - A log screen (PatchLogActivity) gets its own icon in the app list, "Maps log", with a generic log icon (a page
//   with lines on grey), so it can't be mistaken for Maps itself. It turns recording on or off, shows the log, saves
//   it to the Download folder, shares or clears it. The Voice engine settings' Status dialog opens it too.
// Nothing is recorded until it is turned on.
//
// To remove it: delete this folder and extensions/.../extension/patchlog, and its README row.
// Nothing else uses it (Maps' Voice engine Status only shows its button when the log screen is in the app).

private const val EXTENSION = "app.mapsvoice.extension.patchlog"
private const val ICON = "mapsvoice_patch_log_icon"
private const val ICON_FOREGROUND = "mapsvoice_patch_log_foreground"
private const val ICON_BACKGROUND = "mapsvoice_patch_log_background"

private const val VECTOR = """xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108""""

// The page, its folded corner and its lines, inside the adaptive icon's safe zone (the middle 66 of 108).
private const val PAGE = """
    <path android:fillColor="#FFFFFFFF" android:pathData="M38,30 L62,30 L74,42 L74,78 L38,78 Z" />
    <path android:fillColor="#FFB0BEC5" android:pathData="M62,30 L62,42 L74,42 Z" />
    <path android:fillColor="#FF455A64" android:pathData="M44,50 h24 v3 h-24 Z M44,58 h24 v3 h-24 Z M44,66 h16 v3 h-16 Z" />"""

private const val BACKGROUND = """
    <path android:fillColor="#FF455A64" android:pathData="M0,0 h108 v108 h-108 Z" />"""

/** A new file in the app's resources (its folder made if needed). */
private fun newResource(path: String) = resourceFile(path, copy = false).apply { parentFile?.mkdirs() }

@Suppress("unused")
val patchLogPatch = patch(
    name = "Patch log",
    description = "For the developer only: don't select it unless the developer asks you to. Adds a \"Maps log\" " +
        "icon. From it you can turn on a log of what Maps and its patches do (and crashes), view it, and save it to " +
        "the Download folder to check problems.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        // The icon: an adaptive icon (Android 8 and newer), and the same picture as a plain drawable before that.
        newResource("res/drawable/$ICON_FOREGROUND.xml")
            .writeText("<vector $VECTOR>$PAGE\n</vector>\n")
        newResource("res/drawable/$ICON_BACKGROUND.xml")
            .writeText("<vector $VECTOR>$BACKGROUND\n</vector>\n")
        newResource("res/drawable/$ICON.xml")
            .writeText("<vector $VECTOR>$BACKGROUND$PAGE\n</vector>\n")
        newResource("res/drawable-anydpi-v26/$ICON.xml").writeText(
            """
            <adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
                <background android:drawable="@drawable/$ICON_BACKGROUND" />
                <foreground android:drawable="@drawable/$ICON_FOREGROUND" />
            </adaptive-icon>
            """.trimIndent() + "\n",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: "app"
            val application = manifest.elements("application").first()
            application.appendChild("provider") {
                setAttribute("android:name", "$EXTENSION.PatchLogStarter")
                setAttribute("android:authorities", "$packageName.mapsvoice.patchlog")
                setAttribute("android:exported", "false")
            }
            application.appendChild("activity") {
                setAttribute("android:name", "$EXTENSION.PatchLogActivity")
                setAttribute("android:label", "Maps log")
                setAttribute("android:icon", "@drawable/$ICON")
                setAttribute("android:roundIcon", "@drawable/$ICON")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttribute("android:exported", "true")
                // Its own task, so opening it doesn't bring up Maps, and it stays out of the recent apps.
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
