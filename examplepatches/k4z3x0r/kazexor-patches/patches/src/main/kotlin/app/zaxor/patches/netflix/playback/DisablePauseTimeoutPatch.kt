/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisablePauseTimeoutPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Keep player open while paused (live-toggleable)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

internal object PauseTimeoutRunnableFingerprint : Fingerprint(
    strings = listOf("pauseTimeout calling cleanupExit"),
)

@Suppress("unused")
val disablePauseTimeoutPatch = bytecodePatch(
    name = "Disable pause timeout",
    description = "Stops Netflix from closing the video player after several minutes of being paused, preserving your resume position. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.DISABLE_PAUSE_TIMEOUT)

        val run = PauseTimeoutRunnableFingerprint.methodOrNull
            ?: throw PatchException("Netflix pause-timeout runnable not found")
        if (run.name != "run" || run.returnType != "V" || run.parameterTypes.isNotEmpty()) {
            throw PatchException("Netflix pause-timeout runnable has unexpected signature")
        }

        run.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $RUNTIME_CLASS->shouldDisablePauseTimeout()Z
                move-result v0
                if-eqz v0, :zaxor_keep_timeout
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_keep_timeout", run.getInstruction(0)),
        )
    }
}
