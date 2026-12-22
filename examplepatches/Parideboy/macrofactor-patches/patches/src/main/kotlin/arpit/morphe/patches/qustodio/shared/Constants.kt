package arpit.morphe.patches.qustodio.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/**
 * Qustodio (`com.qustodio.family.parental.control.app.screentime`) — the parents app.
 *
 * Pinned to the installed 182.43.0 build because the patch edits the hashed React bundle in
 * `assets/www/static/js/`, whose minified layout changes between releases.
 */
val COMPATIBILITY_QUSTODIO = Compatibility(
    name = "Qustodio",
    packageName = "com.qustodio.family.parental.control.app.screentime",
    appIconColor = 0x1E88E5,
    targets = listOf(
        AppTarget(
            version = "182.43.0",
            isExperimental = false,
        )
    )
)
