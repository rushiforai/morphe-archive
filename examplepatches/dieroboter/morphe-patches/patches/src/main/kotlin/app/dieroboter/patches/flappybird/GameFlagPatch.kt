package app.dieroboter.patches.flappybird

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FLAPPY_BIRD
import org.w3c.dom.Element

/*
 * Declares the app as a game (android:isGame), so Android lists it with games and can
 * apply the system's game settings (Game Mode / Game Dashboard) to it.
 * android:appCategory="game" would be the newer way, but the resource coder can't
 * encode that API-26 attribute name into this app's manifest (like roundIcon and
 * windowLayoutInDisplayCutoutMode, see "Modernize manifest and resources").
 */
@Suppress("unused")
val gameFlagPatch = resourcePatch(
    name = "Mark as game",
    description = "Declares the app as a game, so Android lists it with games and can apply its game " +
        "settings (Game Mode, Game Dashboard).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLAPPY_BIRD)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("No application element in AndroidManifest.xml")
            application.setAttribute("android:isGame", "true")
        }
    }
}
