package io.github.sabopura.violatv.tools

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val PROBE = "Lio/github/sabopura/violatv/mvbase/MvBase;"

/**
 * Only in the multiview stage-1 base's device check (patches/src/tools/mvbase/mvbase.py; it never ships): starts the
 * probe of patches/src/tools/mvbase with the app (Twitch's Application start), which drives the product's Multiview
 * when the PC asks (open, sound, close) and logs its second stream and the stream on screen.
 */
@Suppress("unused")
val multiviewBaseProbePatch = bytecodePatch(name = "ViolaTV gates: multiview base probe", default = false) {
    extendWith("extensions/mvbase.mpe")
    execute {
        val start = mutableClassDefBy("Ltv/twitch/android/app/consumer/TwitchApplication;").methods
            .singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.implementation != null }
            ?: throw PatchException("no TwitchApplication.onCreate")
        start.addInstructions(0, "invoke-static {}, $PROBE->install()V")
    }
}
