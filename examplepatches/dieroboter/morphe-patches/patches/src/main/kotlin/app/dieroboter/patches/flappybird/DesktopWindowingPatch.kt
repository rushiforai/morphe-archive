package app.dieroboter.patches.flappybird

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD
import org.w3c.dom.Element

/*
 * Lets the game run in resizable windows (desktop windowing, split screen, freeform).
 * "Modernize manifest and resources" marks the game activity non-resizable, so this
 * patch runs after it and turns resizing back on. It also handles the configuration
 * changes a window resize causes, so resizing doesn't restart the activity (which
 * would end the current round). The game keeps its aspect ratio inside the window.
 */
@Suppress("unused")
val desktopWindowingPatch = resourcePatch(
    name = "Desktop windowing",
    description = "Makes the game resizable in desktop windows, split screen and freeform windows without " +
        "restarting the current round. The game keeps its aspect ratio inside the window.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)
    // runs after it: that patch sets resizeableActivity="false" on the game activity
    dependsOn(modernizeResourcesPatch)

    execute {
        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            val game = (0 until activities.length).map { activities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == "com.dotgears.GameActivity" }
                ?: throw PatchException("GameActivity not found in the manifest")
            game.setAttribute("android:resizeableActivity", "true")
            val changes = game.getAttribute("android:configChanges").split('|').filter { it.isNotBlank() }.toSet() +
                // (no "density": the resource coder can't encode that API-24 flag name and would
                // then store the whole value as a string, which fails to install)
                setOf("keyboard", "keyboardHidden", "navigation", "orientation", "screenLayout",
                    "screenSize", "smallestScreenSize", "uiMode")
            game.setAttribute("android:configChanges", changes.sorted().joinToString("|"))
        }
    }
}
