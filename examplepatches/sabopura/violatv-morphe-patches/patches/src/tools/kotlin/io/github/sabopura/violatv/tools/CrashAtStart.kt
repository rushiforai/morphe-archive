package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import io.github.sabopura.violatv.registry.Registry
import io.github.sabopura.violatv.violaTvPatch

/** Twitch's start screen's creation. */
private object CrashAtStartScreen : Fingerprint(
    definingClass = "Ltv/twitch/android/app/core/LandingActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Only in the gates' crash-loop check (gates/crashloop.py; it never ships): Twitch's start screen
 * throws while feature B1 runs, as a feature that broke Twitch's start would. ViolaTV's crash-loop
 * search (goal R5) must find B1, stop it, and let Twitch start again.
 */
@Suppress("unused")
val crashAtStartPatch = bytecodePatch(name = "ViolaTV gates: crash at start while B1 runs", default = false) {
    dependsOn(violaTvPatch)

    execute {
        val feature = Registry.features.indexOf(Registry.nativePlayer)
        val method = CrashAtStartScreen.match().method
        method.addInstructionsWithLabels(
            0,
            """
                const/16 v0, $feature
                invoke-static {v0}, Lio/github/sabopura/violatv/core/Guard;->failed(I)Z
                move-result v0
                if-nez v0, :violatv_gates_no_crash
                new-instance v0, Ljava/lang/IllegalStateException;
                const-string v1, "ViolaTV gates: simulated crash at start"
                invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V
                throw v0
            """,
            ExternalLabel("violatv_gates_no_crash", method.getInstruction(0)),
        )
    }
}
