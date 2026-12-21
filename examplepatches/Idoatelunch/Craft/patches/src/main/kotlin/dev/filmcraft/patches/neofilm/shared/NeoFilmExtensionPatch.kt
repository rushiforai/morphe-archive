package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import dev.filmcraft.patches.shared.Constants

internal const val NEOFILM_PREFS_CLASS = "Ldev/filmcraft/extension/neofilm/NeoFilmPrefs;"

internal object NeoFilmApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zerodev/neofilm/NeoFilmApplication;",
    name = "onCreate",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(name = "onCreate", parameters = emptyList(), returnType = "V")
    )
)

/**
 * Shared internal patch that merges the FilmCraft runtime extension DEX and
 * initializes [dev.filmcraft.extension.neofilm.NeoFilmPrefs] during Application startup.
 */
internal val neofilmExtensionPatch = patch {
    dependsOn(pairIpCompatibilityPatch)
    extendWith(Constants.NEOFILM_EXTENSION_PATH)

    execute {
        val superOnCreateIndex = NeoFilmApplicationOnCreateFingerprint.instructionMatches.first().index
        NeoFilmApplicationOnCreateFingerprint.method.addInstructions(
            superOnCreateIndex + 1,
            "invoke-static { p0 }, $NEOFILM_PREFS_CLASS->init(Landroid/content/Context;)V"
        )
    }
}
