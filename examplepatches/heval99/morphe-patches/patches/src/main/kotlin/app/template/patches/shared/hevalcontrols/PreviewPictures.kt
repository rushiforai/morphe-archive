package app.template.patches.shared.hevalcontrols

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

/** Where the settings screen looks for the pictures (`ui/PreviewPictures.java`). */
internal const val PREVIEW_ASSETS = "assets/heval_previews"

/** One picture per theme and state; the four files of an option are `<name>_<theme>_<state>.webp`. */
internal val PREVIEW_VARIANTS = listOf("light_off", "light_on", "dark_off", "dark_on")

/**
 * Real Off / On pictures for the info pop-up of an option (issue #275), as assets, which are copied raw. A feature
 * patch depends on it, so an app only carries the pictures of the patches that were picked.
 *
 * The files are in `resources/previews/<app>/`. A name is the option's id after the app (`hide_team_logos`), or its
 * start for options that share a picture (`hide_main_tab` for every `hide_main_tab_...`). They show the app's own
 * screens with made-up teams and without club or betting logos.
 */
internal fun previewPicturesPatch(app: String, vararg names: String): Patch = resourcePatch {
    execute {
        val loader = HevalControlsHost::class.java.classLoader
        names.flatMap { name -> PREVIEW_VARIANTS.map { "${name}_$it.webp" } }.forEach { file ->
            val bytes = loader.getResourceAsStream("previews/$app/$file")?.use { it.readBytes() }
                ?: throw PatchException("The bundle has no preview picture $app/$file")
            get("$PREVIEW_ASSETS/$file", false).apply { parentFile?.mkdirs() }.writeBytes(bytes)
        }
    }
}
