// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/UsernameInFriendListsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Always display @username in friend search & suggestions
//
// Upstream inspiration & attribution (GPL-3.0):
// - toidicakhia/morphe-app-patches (AddFriendFromContact @username visibility concept)
// - k4z3x0r/kazexor-patches (patch integration & metadata)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `AddFriendFromContact` inside Hermes HBC v96 (`assets/index.android.bundle`).
 * Mechanism: Removes the `mutualFriends == 0` branch guard via structural `HbcDecoder` matching
 * (`HermesMutation.ShowUsernamesInFriendLists`) so every friend search result and contact
 * suggestion always shows the account's `@username` under their display name.
 * Constraint: Patch-time only (non-toggleable in Locket Patches Settings).
 */
@Suppress("unused")
val usernameInFriendListsPatch = patch(
    name = "Show usernames in friend lists",
    description = "Always displays each account's @username under their display name in friend search results and suggestions. [Patch-time only]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.USERNAME_IN_FRIEND_LISTS)

        queueBundleMutations(
            "Show usernames in friend lists",
            HermesMutation.ShowUsernamesInFriendLists,
        )
    }
}
