package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import twitchster.patches.twitch.Constants.APPLICATION
import twitchster.patches.twitch.Constants.EXTENSION
import twitchster.patches.twitch.Constants.TWEAKS

internal fun applicationOnCreate(): MutableMethod =
    (mutableClassDefByOrNull(APPLICATION) ?: throw PatchException("Twitch application class not found"))
        .methods.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ?: throw PatchException("Twitch application onCreate not found")

/**
 * Starts the extension from the start of the app's Application.onCreate. The extension watches
 * the app's activities through Android's own callbacks, so no obfuscated code is touched.
 */
internal val applicationHookPatch = patch {
    extendWith(EXTENSION)

    execute {
        // onCreate has many locals, so "this" may sit above v15: the range form is needed.
        applicationOnCreate().addInstructions(
            0,
            "invoke-static/range {p0 .. p0}, $TWEAKS->install(Landroid/app/Application;)V",
        )
    }
}

/** Switches one feature of the extension on. */
internal fun enableFeature(method: String) =
    applicationOnCreate().addInstructions(0, "invoke-static {}, $TWEAKS->$method()V")
