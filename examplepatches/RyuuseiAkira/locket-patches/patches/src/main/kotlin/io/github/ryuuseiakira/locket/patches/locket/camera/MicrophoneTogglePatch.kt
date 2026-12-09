// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MicrophoneTogglePatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Live video recording microphone toggle patch
//
// Upstream inspiration & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (VideoOutputOptions.getEnableAudio() hook concept)
// - k4z3x0r/kazexor-patches (viewfinder drawer mic quick-toggle integration)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_MICROPHONE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_PATCHES_SETTINGS_CLASS
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.delegateOriginalBodyToSyntheticHelper
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.localRegisterCount
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

private val videoOutputGetEnableAudioFingerprint = Fingerprint(
    definingClass = "Lcom/margelo/nitro/camera/VideoOutputOptions;",
    name = "getEnableAudio",
    parameters = emptyList(),
    returnType = "Ljava/lang/Boolean;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * Attachment:
 * - Unobfuscated `Lcom/margelo/nitro/camera/VideoOutputOptions;->getEnableAudio()Ljava/lang/Boolean;`.
 * - `HybridPreviewViewManager` overlay attachment and `MainActivity.dispatchTouchEvent` touch
 *   interceptor (shared idempotently with `CameraGridOverlayPatch` and `VolumeZoomAndTimerPatch`).
 * Mechanism: Replaces `VideoOutputOptions.getEnableAudio()` with a call to
 * `LocketMicrophone.audioEnabled()`, which checks whether the feature is active and whether
 * `RECORD_AUDIO` permission is granted before enabling CameraX `PendingRecording.withAudioEnabled()`,
 * and exposes a live mute/unmute microphone button in the frosted camera viewfinder drawer and
 * `Akira Patches` Settings.
 * Constraint: Safe against `SecurityException` when `RECORD_AUDIO` is denied; live toggleable via
 * Settings or the viewfinder drawer without restart.
 */
@Suppress("unused")
val microphoneTogglePatch = patch(
    name = "Microphone toggle",
    description = "Adds a live microphone mute/unmute toggle in the camera viewfinder drawer and Settings to record videos with or without sound, and auto-requests RECORD_AUDIO permission. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val showMicQuickToggle by booleanOption(
        key = "showMicQuickToggle",
        default = true,
        title = "Show viewfinder mic button",
        description = "Shows the quick microphone mute/unmute button inside the camera viewfinder drawer (also toggleable live under Master -> Viewfinder icons in Akira Patches Settings).",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MICROPHONE_AUDIO)
        applyPatchDefaultInMainApplication(
            PatchOptionId.MIC_QUICK_TOGGLE,
            (showMicQuickToggle ?: true).toString(),
        )

        val rawGetEnableAudio = videoOutputGetEnableAudioFingerprint.method
        val targetMethod = if (rawGetEnableAudio.localRegisterCount() < 1) {
            rawGetEnableAudio.delegateOriginalBodyToSyntheticHelper(1)
        } else {
            rawGetEnableAudio
        }
        targetMethod.addInstructions(
            0,
            """
                const-string v0, "${PatchFeatureId.MICROPHONE_AUDIO}"
                invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :cond_stock_mic
                invoke-static {}, $LOCKET_MICROPHONE_CLASS->audioEnabled()Ljava/lang/Boolean;
                move-result-object v0
                return-object v0
                :cond_stock_mic
            """.trimIndent(),
        )

        // Attach the frosted viewfinder drawer & touch interceptor so the mic quick button is available
        // even if Grid / Timer patches are not selected (both helpers and stage sync are idempotent).
        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))

        queueBundleMutations(
            "Microphone toggle",
            HermesMutation.ViewfinderDrawerStageSync,
        )
    }
}
