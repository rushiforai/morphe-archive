// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/KeepHolidayCaptionsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep seasonal & holiday Remote Config captions year-round
//
// Upstream concept & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (commit 79ee42de: Keep holiday captions isItemEnabled date-window bypass)

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_CAPTIONS
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `isItemEnabled` inside `assets/index.android.bundle` (HBC v96), structurally
 * anchored at the unique `GetById(..., "startDate")` check after the `source === "local"` branch.
 * Mechanism: Splices an `RNFBConfigModule["isItemEnabled"]` guard trampoline returning `true` when
 * enabled so dated/holiday Remote Config caption overlays stay available outside their seasonal
 * date and daily hour windows, composing bidirectionally with `UnlockAllCaptionOverlays`.
 * Constraint: Restart required after toggling in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val keepHolidayCaptionsPatch = patch(
    name = "Keep holiday captions",
    description = "Keeps holiday and other dated Remote Config captions available year-round outside their date and daily hour windows. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAPTIONS)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_HOLIDAY_CAPTIONS)

        queueBundleMutations(
            "Keep holiday captions",
            HermesMutation.KeepHolidayCaptions(configKey = "isItemEnabled"),
        )
    }
}
