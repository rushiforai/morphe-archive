package app.yologurt.patches.rsexplorer.startup

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.yologurt.patches.rsexplorer.shared.Constants.COMPATIBILITY_RS_EXPLORER
import org.w3c.dom.Element

private const val SPLASH_ACTIVITY = "com.edili.filemanager.module.activity.FirstActivity"
private const val MAIN_ACTIVITY = "com.edili.filemanager.MainActivity"

/**
 * The launcher opens the main screen instead of the splash screen. If storage access hasn't been
 * granted yet, the main screen still sends you through the splash screen to ask for it.
 */
@Suppress("unused")
val skipSplashScreenPatch = patch(
    name = "Skip splash screen",
    description = "Opens straight to your files instead of the splash screen and its ad.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RS_EXPLORER)
    category("Other")

    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity").let { list ->
                (0 until list.length).map { list.item(it) as Element }
            }
            fun activity(name: String) = activities.firstOrNull { it.getAttribute("android:name") == name }
                ?: throw PatchException("Could not find $name in the manifest")

            val splash = activity(SPLASH_ACTIVITY)
            val main = activity(MAIN_ACTIVITY)

            val launcherFilter = splash.getElementsByTagName("intent-filter").let { list ->
                (0 until list.length).map { list.item(it) as Element }
            }.firstOrNull { filter ->
                val actions = filter.getElementsByTagName("action")
                (0 until actions.length).any {
                    (actions.item(it) as Element).getAttribute("android:name") == "android.intent.action.MAIN"
                }
            } ?: throw PatchException("Could not find the launcher entry of the splash screen")

            splash.removeChild(launcherFilter)
            main.insertBefore(launcherFilter, main.firstChild)
        }
    }
}
