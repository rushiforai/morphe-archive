package app.mapsvoice.patches.files

import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import java.util.logging.Logger

// Display size (Files). Ported from the Maps patch of the same name (based on fangkampanat's UI density).
//
// 1. Density: Files' Application (the manifest's; walking up from it, the last class of Files' code that has
//    attachBaseContext(Context), Files_Application) passes its context through DisplaySize first, and the activities
//    through ActivityContext (FilesActivityContext.kt), so Files' resources use the chosen density.
// 2. The choice: Settings › BYD Settings › Display size (settings/BydSettingsRow.kt adds the row).

private const val DISPLAY_SIZE = "Lapp/mapsvoice/extension/display/DisplaySize;"
private const val CONTEXT = "Landroid/content/Context;"
private val logger = Logger.getLogger("app.mapsvoice.patches.files.FilesDisplaySizePatch")

@Suppress("unused")
val filesDisplaySizePatch = patch(
    name = "Display size",
    description = "Lets you choose Files' display size, for Files only, in Settings › BYD Settings › " +
        "Display size: from 75% to 150% of the system's size. Files restarts to use it.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        wrapContexts()
        addToBydSettings(DISPLAY_SIZE)
    }
}

private fun wrapContexts() {
    val application = manifestNames().application
        ?: throw PatchException("Display size: Files' manifest has no Application")
    val found = attachBaseContextAbove(application)
        ?: throw PatchException("Display size: no attachBaseContext in Files' code above $application")
    mutableClassDefBy(found).methods.single { it.isAttachBaseContext() }.addInstructions(
        0,
        """
            invoke-static { p1 }, $DISPLAY_SIZE->wrap($CONTEXT)$CONTEXT
            move-result-object p1
        """,
    )
    logger.info("Display size: wrap in $found->attachBaseContext (from $application)")
    hookActivityContexts()
}
