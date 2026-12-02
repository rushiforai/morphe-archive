/*
 * Copyright 2026 arandomhooman
 * https://github.com/arandomhooman/hoomans-morphe-patches
 *
 * Ported from the FolderSync "Unlock Premium" patch in hoomans-morphe-patches (GPLv3),
 * re-resolved for 4.17.0.
 */

package dev.hyzor.patches.foldersync.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import com.android.tools.smali.dexlib2.Opcode

private const val VERSION_FEATURES_CONFIG =
    "Ldk/tacit/foldersync/services/VersionFeaturesConfig;"

private const val PREFERENCE_MANAGER =
    "Ldk/tacit/foldersync/services/AppPreferenceManager;"

/**
 * `VersionFeaturesConfig(<init>)` — the one place the premium flags are written.
 *
 * 4.17.0 reshaped the data class. It used to carry `maxAccounts`/`maxFolderPairs` as `int`
 * fields; those are gone, and the lite build's unlimited caps are now hard-coded
 * `Int.MAX_VALUE` values in the list view models and the class's `hashCode`/`toString`. The
 * four remaining fields are:
 *
 *   `a: VersionIdentifier`   the build flavour (`GOOGLE_PLAY_FREE` in the lite APK)
 *   `b: boolean`             `isPaidVersion`, the main premium gate
 *   `c: boolean`             `webhooksAllowed` (folder-pair webhooks, read by the v1/v2
 *                            folder-pair detail view models)
 *   `d: boolean`             `automationAllowed` (read by `AutomationManagerImpl` and
 *                            `AutomationViewModel`)
 *
 * The single 4-arg constructor stores p2 into `b`, p3 into `c` and p4 into `d`. Pinning all
 * three boolean stores means a future field reshuffle fails here instead of forcing the
 * wrong boolean.
 */
object VersionFeaturesConfigCtorFingerprint : Fingerprint(
    definingClass = VERSION_FEATURES_CONFIG,
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ldk/tacit/foldersync/services/VersionIdentifier;",
        "Z",
        "Z",
        "Z",
    ),
    filters = listOf(
        // iput-boolean p2, p0, Ldk/tacit/foldersync/services/VersionFeaturesConfig;->b:Z
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = VERSION_FEATURES_CONFIG,
            name = "b",
        ),
        // iput-boolean p3, p0, Ldk/tacit/foldersync/services/VersionFeaturesConfig;->c:Z
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = VERSION_FEATURES_CONFIG,
            name = "c",
        ),
        // iput-boolean p4, p0, Ldk/tacit/foldersync/services/VersionFeaturesConfig;->d:Z
        fieldAccess(
            opcode = Opcode.IPUT_BOOLEAN,
            definingClass = VERSION_FEATURES_CONFIG,
            name = "d",
        ),
    ),
)

/**
 * `AppPreferenceManager.p()Z` — the `"premium_version"` preference.
 *
 * 4.17.0 obfuscated the getter's name (`getPremiumVersionPurchased` became `p`), so the
 * fingerprint deliberately omits `name` and anchors on the class, the no-arg `Z` signature
 * and the preference key instead. Only one method in `AppPreferenceManager` reads
 * `"premium_version"`; the only other literal use in the class is the setter, which is a
 * `void` method, and the billing service's occurrences are product IDs.
 *
 * The getter seeds the initial `VersionFeaturesConfig` (three calls, one per boolean) and
 * backs the direct readers that skip the config state flow (`AdManagerAdMob`, the About
 * screen's "(Premium)" suffix).
 */
object PremiumVersionPreferenceFingerprint : Fingerprint(
    definingClass = PREFERENCE_MANAGER,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("premium_version"),
)
