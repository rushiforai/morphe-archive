package app.mapsvoice.patches.patchlog

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

// "Patch log": an on/off log recorder for Maps, to check problems on the car.
// - A content provider (PatchLogStarter) starts recording when Maps starts, if it is turned on. Recording copies Maps'
//   own log lines (Android only gives an app its own) and crashes into a file in Maps' private storage.
// - "Patch log" in BYD Settings turns recording on or off, shows the log, saves it to the Download folder, shares or
//   clears it. The Voice engine settings' Status dialog opens it too. It has no icon in the app list; when Maps itself
//   doesn't open, Android's App info of Maps has the same menu (PatchLogActivity) as the settings in the app.
// Nothing is recorded until it is turned on.

private const val EXTENSION = "app.mapsvoice.extension.patchlog"

@Suppress("unused")
val patchLogPatch = patch(
    name = "Patch log",
    description = "Adds Patch log to BYD Settings: a log of what Maps and its patches do (and crashes), to view, " +
        "save or share when something goes wrong. It records nothing until you turn it on.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings("L${EXTENSION.replace('.', '/')}/PatchLog;")
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package") ?: "app"
            val application = manifest.elements("application").first()
            application.appendChild("provider") {
                setAttribute("android:name", "$EXTENSION.PatchLogStarter")
                setAttribute("android:authorities", "$packageName.mapsvoice.patchlog")
                setAttribute("android:exported", "false")
                setAttribute("android:grantUriPermissions", "true")   // for the file that Share gives to another app
            }
            application.appendChild("activity") {
                setAttribute("android:name", "$EXTENSION.PatchLogActivity")
                setAttribute("android:label", "Maps log")
                setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                setAttribute("android:exported", "true")
                // Its own task, so opening it doesn't bring up Maps, and it stays out of the recent apps.
                setAttribute("android:taskAffinity", "$packageName.mapsvoice.patchlog")
                setAttribute("android:excludeFromRecents", "true")
                setAttribute("android:launchMode", "singleTask")
                appendChild("intent-filter") {
                    appendChild("action") { setAttribute("android:name", "android.intent.action.APPLICATION_PREFERENCES") }
                    appendChild("category") { setAttribute("android:name", "android.intent.category.DEFAULT") }
                }
            }
        }
    }
}
