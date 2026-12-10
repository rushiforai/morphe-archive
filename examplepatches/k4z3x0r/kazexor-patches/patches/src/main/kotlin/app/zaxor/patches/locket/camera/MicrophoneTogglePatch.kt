/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/MicrophoneTogglePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Live video recording microphone toggle & viewfinder drawer icon

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LOCKET_MICROPHONE_CLASS
import app.zaxor.patches.locket.shared.MAIN_ACTIVITY_CLASS
import app.zaxor.patches.locket.shared.PREVIEW_VIEW_MANAGER_CLASS
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureMainActivityTouchHooked
import app.zaxor.patches.locket.shared.ensurePreviewGridDrawableHooked
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.AccessFlags

private val videoOutputGetEnableAudioFingerprint = Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/VideoOutputOptions;",
    name = "getEnableAudio",
    parameters = emptyList(),
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Controls whether VisionCamera opens an audio track for the next recorded video via a live
 * toggle in Locket Patches Settings and a quick mic icon inside the frosted viewfinder drawer.
 * Also requests `RECORD_AUDIO` permission automatically so video recording with audio never
 * crashes with a `SecurityException`.
 */
@Suppress("unused")
val microphoneTogglePatch = patch(
    name = "Microphone toggle",
    description = "Adds a live microphone mute/unmute toggle in the camera viewfinder drawer and Settings to record videos with or without sound, and auto-requests RECORD_AUDIO permission. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MICROPHONE_AUDIO)

        videoOutputGetEnableAudioFingerprint.method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                    invoke-static {}, $LOCKET_MICROPHONE_CLASS->audioEnabled()Ljava/lang/Boolean;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }

        // Attach the frosted viewfinder drawer & touch interceptor so the mic quick button is available
        // even if Grid / Timer patches are not selected (both helpers are idempotent).
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))
    }
}
