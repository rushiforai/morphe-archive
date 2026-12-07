// patches/src/main/kotlin/app/zaxor/patches/locket/privacy/KeepDeletedMomentsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Keep deleted Lockets in History (Anti-Delete Moments)
// Clean-room dynamic patch inspired by toidicakhia/morphe-app-patches (GPL-3.0).

package app.zaxor.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Attachment: Dynamically locates both anonymous `deletedMoments` splice mutators inside Locket's
 * History reducer (`deletedMoments` + `moments` + `splice`, starting with `OP_CREATE_ENVIRONMENT`).
 * Mechanism: Wraps both mutators behind `RNFBConfigModule["deletedMoments"]` so cached History
 * Moments remain visible even after the sender deletes them.
 * Constraint: Toggleable via `Locket Patches` Settings (Restart); media not yet cached on disk may
 * no longer load if removed server-side.
 */
@Suppress("unused")
val keepDeletedMomentsPatch = patch(
    name = "Keep deleted Lockets",
    description = "Prevents History from removing cached Moments when senders delete them (Anti-Delete Moments). [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.KEEP_DELETED_MOMENTS)

        queueBundleMutations(
            "Keep deleted Lockets",
            HermesMutation.KeepDeletedMoments(
                configKey = "deletedMoments",
            ),
        )
    }
}
