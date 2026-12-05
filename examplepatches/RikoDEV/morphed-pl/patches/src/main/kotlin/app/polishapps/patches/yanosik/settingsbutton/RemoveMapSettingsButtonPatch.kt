package app.polishapps.patches.yanosik.settingsbutton

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.shared.Constants.COMPATIBILITY_YANOSIK_26_11_0
import app.polishapps.patches.shared.Constants.YANOSIK_26_11_0
import app.polishapps.patches.shared.MethodTarget
import app.polishapps.patches.shared.replaceBody
import app.polishapps.patches.shared.targetsFor

/** Map settings cog button composable. */
private val targetsByVersion = mapOf(
    YANOSIK_26_11_0 to MethodTarget("Lygj;", "c", listOf("Lwfj;", "Lwvc;", "Lop3;", "I"), "V"),
)

/**
 * Removes the settings cog button from the map.
 *
 * The button composable renders nothing. The settings sheet it opens is left as it is.
 */
@Suppress("unused")
val removeMapSettingsButtonPatch = bytecodePatch(
    name = "Remove map settings button",
    description = "Removes the settings cog button from the map.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YANOSIK_26_11_0)

    execute {
        targetsFor(targetsByVersion).fingerprint().method.replaceBody("return-void")
    }
}
