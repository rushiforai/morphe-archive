package app.mapsvoice.patches.maps.display

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.atBaseContext
import app.mapsvoice.patches.maps.mapsEntryClasses
import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import java.util.logging.Logger

// Display size (Maps): Maps' own density (dpi), for Maps only, chosen in BYD Settings → Display (DisplaySize in the
// extension). Android hands an app's parts a context when it makes them (attachBaseContext); DisplaySize.fit may put one
// with another density in its place. That is done for Maps' Application and for the activity its icon opens; Maps' other
// activities inherit it from the same class as that one.

private const val FIT = "Lapp/mapsvoice/extension/maps/display/DisplaySize;->fit(Landroid/content/Context;)Landroid/content/Context;"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.display.DisplaySizePatch")

@Suppress("unused")
val displaySizePatch = patch(
    name = "Display size",
    description = "Lets you choose Maps' display density (dpi) for Maps only, in Settings → BYD Settings → " +
        "Display size: smaller text and buttons and more map, or the system's size.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        addToBydSettings("Lapp/mapsvoice/extension/maps/display/DisplaySize;")
        val entry = mapsEntryClasses()
        val changed = listOf("Application" to entry.application, "launcher activity" to entry.launcher).map { (what, name) ->
            atBaseContext(name ?: throw PatchException("Maps' manifest names no $what"), "invoke-static { p1 }, $FIT\nmove-result-object p1")
        }
        logger.info("Display size: contexts of ${entry.application} and ${entry.launcher} fitted in ${changed.joinToString()}")
    }
}
