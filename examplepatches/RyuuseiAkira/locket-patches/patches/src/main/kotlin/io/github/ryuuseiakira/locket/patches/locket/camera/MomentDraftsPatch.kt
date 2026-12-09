// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MomentDraftsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Post-capture Moment drafts save, badge, and reload patch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAMERA_MEDIA
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.MAIN_ACTIVITY_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PREVIEW_VIEW_MANAGER_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.applyPatchDefaultInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.ensureMainActivityTouchHooked
import io.github.ryuuseiakira.locket.patches.shared.ensurePreviewGridDrawableHooked
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: Hermes HBC v96 (`Home` captureStage/caption child closures, `HomeHeader` & `onDownloadPress`,
 * `HomeMediaPreview`, and `CommandChannel`) + idempotent `HybridPreviewViewManager` / `MainActivity`
 * viewfinder drawer hooks.
 * Mechanism:
 * 1. Renders a gold-accented `DRAFT` pill button on the left side of Locket's post-capture header to
 *    persist captured photos/videos and their live caption into `files/locket_patches_drafts/` via
 *    `LocketBridgeDispatcher` -> `LocketDraftStore`.
 * 2. Marks drafted moments with a non-captured top-left `DRAFT` badge on `HomeMediaPreview` and in the
 *    native `LocketDraftDialog` sheet, reloading them directly into `POSTCAPTURE` over `CommandChannel`.
 * 3. Adds a live-badged Saved Drafts shortcut to the viewfinder drawer and optionally auto-deletes a
 *    draft once it transitions to `SENT`.
 * Constraint: Leaves `Home` (`fn#52236`) bytecode untouched (`0` bytes added) so `Home.frameSize <= 127`
 * stays safe alongside all other camera mutations; toggleable via Akira Patches Settings (`Restart`).
 */
@Suppress("unused")
val momentDraftsPatch = patch(
    name = "Moment drafts",
    description = "Adds a post-capture DRAFT button to save captured photos & videos locally with caption, marks loaded drafts with a DRAFT badge on preview & in the Saved Drafts sheet, and adds a viewfinder drawer shortcut to reopen drafts anytime. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    val returnToCameraAfterSave by booleanOption(
        key = "returnToCameraAfterSave",
        default = true,
        title = "Return to camera after saving draft",
        description = "Returns cleanly to the live camera after tapping DRAFT. Disable to stay on the preview with the DRAFT badge shown.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val autoDeleteDraftOnSend by booleanOption(
        key = "autoDeleteDraftOnSend",
        default = true,
        title = "Remove draft after sending",
        description = "Automatically deletes a loaded draft from local storage once you send it to friends.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    val showDraftsQuickToggle by booleanOption(
        key = "showDraftsQuickToggle",
        default = true,
        title = "Show Saved drafts viewfinder button",
        description = "Displays a Saved drafts shortcut with a live gold count badge inside the camera viewfinder drawer.",
        required = false,
    ) { value -> value == null || value == true || value == false }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MOMENT_DRAFTS)

        applyPatchDefaultInMainApplication(
            PatchOptionId.DRAFTS_RETURN_TO_CAMERA,
            (returnToCameraAfterSave ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.DRAFTS_AUTO_DELETE_ON_SEND,
            (autoDeleteDraftOnSend ?: true).toString(),
        )
        applyPatchDefaultInMainApplication(
            PatchOptionId.DRAFTS_QUICK_TOGGLE,
            (showDraftsQuickToggle ?: true).toString(),
        )

        ensurePreviewGridDrawableHooked(mutableClassDefBy(PREVIEW_VIEW_MANAGER_CLASS))
        ensureMainActivityTouchHooked(mutableClassDefBy(MAIN_ACTIVITY_CLASS))

        queueBundleMutations(
            "Moment drafts",
            HermesMutation.ViewfinderDrawerStageSync,
            HermesMutation.MomentDrafts(
                configKey = "createDraft",
                returnToCameraValueKey = "finishDraft",
            ),
        )
    }
}
