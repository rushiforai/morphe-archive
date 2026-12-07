package io.github.sabopura.violatv.tools

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import io.github.sabopura.violatv.violaTvPatch

/** Twitch's start screen's creation. */
private object ExtraHostAtStartScreen : Fingerprint(
    definingClass = "Ltv/twitch/android/app/core/LandingActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Only in the gates' check of gate G6 (gates/hostcanary.py; it never ships): Twitch's start screen runs ViolaTV's
 * new version check (core.update_notice, which reaches raw.githubusercontent.com) as it opens, as a feature that
 * reached one more host while switched off would. G6 must see the host and fail.
 */
@Suppress("unused")
val extraHostAtStartPatch = bytecodePatch(name = "ViolaTV gates: one more host at start", default = false) {
    dependsOn(violaTvPatch)

    execute {
        ExtraHostAtStartScreen.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, Lio/github/sabopura/violatv/core/Update;->check(Landroid/content/Context;)V
            """,
        )
    }
}
