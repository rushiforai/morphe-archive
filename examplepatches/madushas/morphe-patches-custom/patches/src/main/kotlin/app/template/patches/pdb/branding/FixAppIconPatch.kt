package app.template.patches.pdb.branding

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import org.w3c.dom.Element

private val ICON_FILES = listOf(
    "res/mipmap-anydpi-v26/ic_logo.xml",
    "res/mipmap-anydpi-v26/ic_logo_round.xml",
)

/**
 * The base APK ships adaptive launcher icons whose `<foreground>` is `@null`
 * (the visible icon normally comes from a theme activity-alias enabled at
 * runtime). A freshly rebuilt / standalone install therefore has a blank icon.
 * Reuse Pdb's own brand bitmap `@drawable/img_big_logo` as the foreground; the
 * background stays the app's own `@color/bg_logo` white.
 */
@Suppress("unused")
val pdbFixAppIconPatch = resourcePatch(
    name = "Fix app icon",
    description = "Restores a visible launcher icon: points the base APK's adaptive " +
        "ic_logo/ic_logo_round foreground at Pdb's own brand logo bitmap (the stock " +
        "base ships a null foreground; theme aliases would normally supply the icon).",
    default = true,
) {
    category("Customisation")
    compatibleWith(PDB_COMPATIBILITY)

    execute {
        var changed = 0
        for (path in ICON_FILES) {
            document(path).use { doc ->
                val foregrounds = doc.getElementsByTagName("foreground")
                if (foregrounds.length == 0) {
                    throw PatchException("Pdb adaptive icon foreground missing in $path — re-audit")
                }
                for (i in 0 until foregrounds.length) {
                    val el = foregrounds.item(i) as? Element ?: continue
                    el.setAttribute("android:drawable", "@drawable/img_big_logo")
                    changed++
                }
            }
        }
        if (changed == 0) {
            throw PatchException("Pdb adaptive icon foreground elements not found — re-audit")
        }
    }
}
