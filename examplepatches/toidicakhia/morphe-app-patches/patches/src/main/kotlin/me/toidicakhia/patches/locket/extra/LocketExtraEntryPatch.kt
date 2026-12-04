package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.hexToByteArray

/**
 * Adds a second "Locket Extra" row to the Support section of Locket's profile
 * menu. Locket's settings are rendered by React Native/Hermes, so the row is
 * inserted into the `AccountManagementSheet` bytecode: the existing hidden
 * beta-features row keeps its label, gift icon and beta URL, and a copy of its
 * Cell block is appended as an additional child.
 *
 * - `betaFeaturesEnabled()` is stubbed to true so the original beta row (and
 *   therefore the inserted row) is always rendered.
 * - The unused "logo-trapeze" icon name becomes the "Locket Extra" raw title.
 *   The unused "credit-card-wireless-outline" icon name becomes the
 *   `com.locket.locket://x/extras` deep link that the row's Linking handler
 *   opens. Both strings own their storage range, so replacing them cannot
 *   corrupt a neighbouring Hermes string, and neither has bytecode references,
 *   so no locale table or displayed text is touched. Hermes shares bytes
 *   between packed strings: the previous source string overlapped
 *   `eventCounts` and `_updatePropsMap`, which broke React Native's prop
 *   updates and left the native message box populated after sending.
 *
 * The row keeps the compact Cell layout and position directly after the beta
 * row. No new Activity, permission or network access is introduced.
 *
 * The bundle edit runs in `finalize` rather than `execute`. `LocketGoldBadgePatch`
 * checks the SHA-1 of the untouched 1.247.3 bundle, and this unnamed dependency
 * would otherwise run before it. Finalize runs after every patch, so the Gold
 * badge and Gold unlock patches still see the bundle they expect.
 */
internal val locketExtraEntryPatch = resourcePatch(
    description = "Adds a Locket Extra row after Locket's beta-features row."
) {
    compatibleWith(LOCKET_COMPATIBILITY)

    finalize {
        val bundle = get(HERMES_BUNDLE_PATH)
        var bytecode = bundle.readBytes()
        bytecode.requireHermes96(HERMES_BUNDLE_PATH)

        // betaFeaturesEnabled() reads the beta_features_enabled Remote Config
        // flag. The row is the only caller, so forcing it true only makes the
        // beta entry (and the inserted row after it) visible.
        bytecode.stubHermesBoolGetter(
            BETA_FEATURES_ENABLED_METHOD,
            value = true,
            label = "betaFeaturesEnabled"
        )

        // The title string is internal build metadata with no bytecode
        // references, so repurposing it cannot change any other UI text.
        val titleId = bytecode.hermesStringId(EXTRA_ROW_TITLE_SOURCE)
        if (titleId != EXTRA_ROW_TITLE_STRING_ID) {
            throw PatchException(
                "Unexpected \"$EXTRA_ROW_TITLE_SOURCE\" string id $titleId in " +
                    "$HERMES_BUNDLE_PATH."
            )
        }
        bytecode.replaceHermesString(
            oldValue = EXTRA_ROW_TITLE_SOURCE,
            newValue = EXTRA_ROW_TITLE,
            label = "the \"$EXTRA_ROW_TITLE_SOURCE\" title string"
        )
        val urlId = bytecode.hermesStringId(EXTRA_ROW_URL_SOURCE)
        if (urlId != EXTRA_ROW_URL_STRING_ID) {
            throw PatchException(
                "Unexpected \"$EXTRA_ROW_URL_SOURCE\" string id $urlId in " +
                    "$HERMES_BUNDLE_PATH."
            )
        }
        bytecode.replaceHermesString(
            oldValue = EXTRA_ROW_URL_SOURCE,
            newValue = EXTRA_ROW_URL,
            label = "the \"$EXTRA_ROW_URL_SOURCE\" deep-link string"
        )
        bytecode.rehashHermes()

        bytecode = bytecode.withLocketExtraRow()
        bundle.writeBytes(bytecode)
    }
}

/** betaFeaturesEnabled() in the Locket 1.247.3 Hermes bundle. */
private val BETA_FEATURES_ENABLED_METHOD =
    "2900002e000002360100015c76005102010037010202c56d7300472d53000102005c00".hexToByteArray()
