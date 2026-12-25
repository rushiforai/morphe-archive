package io.github.forsigh.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

/**
 * Resume drive prompt.
 *
 * Waze offers to pick the last trip back up when it comes back to life - on the phone start screen
 * and on the Android Auto card ("Resume drive" / "No"). The offer is driven from native: Waze's
 * native layer calls `ResumeDriveNativeManagerBase.handleResumeDriveCallbackResultJNI([B)`, the
 * parsed place lands in `mutableResumeDriveFlow`, and the start-screen view model
 * (`com.waze.main_screen.u.n`) and the car presenter (`com.waze.car_lib.m.c.k`) turn it into the
 * card.
 *
 * `hide` returns from that callback before it parses anything, so the flow never emits and no
 * surface has a card to draw. Manual navigation is untouched: the user picks the destination as
 * usual.
 *
 * Known limitation: the same flow feeds Waze's own "this place is in recents, resume it quietly"
 * attempt, so hiding the prompt also drops that silent resume. Nothing else changes.
 */
@Suppress("unused")
val resumeDrivePromptPatch = bytecodePatch(
    name = "Resume drive prompt",
    description = "Adds a switch to hide Waze's offer to resume the last trip.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Driving & Voice")

    dependsOn(featureFlagPatch("resume_drive_prompt"))

    // The row is read at runtime, so the settings extension has to be in the APK.
    dependsOn(forsighSettingsPatch)

    val mode by stringOption(
        "mode", "hide",
        mapOf(
            "Never ask (hide the prompt)" to "hide",
            "Leave it alone (stock)" to "stock",
        ),
        title = "When Waze offers to resume the last trip",
        description = "Hide: installs the switch (prompt stays until you turn it off). Stock: no switch.",
    )

    execute {
    markPresent("resume-drive-prompt")
        val chosen = mode ?: "hide"
        requireChoice("resumeDrivePromptPatch", "mode", chosen, setOf("hide", "stock"))
        if (chosen == "stock") {
            patchLog("resumeDrivePromptPatch: stock selected, nothing to do")
            return@execute
        }

        val fingerprint = Fingerprint(
            definingClass = "Lcom/waze/resume_drive/ResumeDriveNativeManagerBase;",
            name = "handleResumeDriveCallbackResultJNI",
            returnType = "V",
        )
        // `fingerprint.method` throws when the class or method is gone, so a moved anchor fails the
        // run loudly instead of reporting a prompt that was never hidden.
        val method = fingerprint.method

        val body = method.implementation
        if (body == null || body.registerCount < 2) {
            throw app.morphe.patcher.patch.PatchException(
                "resumeDrivePromptPatch: the resume callback has no room for a local register - " +
                    "refusing to gate it"
            )
        }
        // The switch starts ON (prompt offered, stock Waze) and is read on every callback, so a
        // change applies right away without a restart. Hiding resolves the flow as "nothing to
        // resume" through the no-result hook instead of returning silently.
        method.addInstructions(
            0,
            """
                invoke-static {}, Lio/github/forsigh/waze/extension/audioapps/settings/ForsighSettings;->resumeDrivePromptHidden()Z
                move-result v0
                if-eqz v0, :keep_resume
                invoke-virtual {p0}, Lcom/waze/resume_drive/ResumeDriveNativeManagerBase;->handleNoResumeDriveResultJNI()V
                return-void
                :keep_resume
            """.trimIndent(),
        )
                patchLog(
            "resumeDrivePromptPatch: resume callback gated on the Forsigh Waze Settings switch, " +
                "answering no-result while hidden at ${method.definingClass}->${method.name}"
        )
    }
}
