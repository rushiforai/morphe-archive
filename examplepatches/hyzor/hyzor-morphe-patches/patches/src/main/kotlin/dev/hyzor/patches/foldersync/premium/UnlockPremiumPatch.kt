/*
 * Copyright 2026 arandomhooman
 * https://github.com/arandomhooman/hoomans-morphe-patches
 *
 * Ported from the FolderSync 4.9.3 / 4.12.0 "Unlock Premium" patch in
 * hoomans-morphe-patches (GPLv3), re-resolved for 4.17.0.
 */

package dev.hyzor.patches.foldersync.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.foldersync.shared.Constants.FOLDERSYNC

/**
 * FolderSync decides premium from the booleans in `VersionFeaturesConfig`.
 *
 * ### The gate
 *
 * 4.17.0 replaced the old `maxAccounts`/`maxFolderPairs` `int` fields with two more premium
 * booleans, so the config now holds `b` (`isPaidVersion`), `c` (`webhooksAllowed`) and `d`
 * (`automationAllowed`). The lite build's account and folder-pair caps are hard-coded
 * `Int.MAX_VALUE` values in the list view models and no longer need a patch.
 *
 * `b` is what most surfaces read: `DashboardViewModel`, `AccountListViewModel`,
 * `FolderPairListViewModel`, the folder-pair screens, `AppViewModel`, and the Settings screen's
 * version row through `LicenseKeyManagerKt`. The About sheet header is the exception:
 * `AboutViewModel` reads the `"premium_version"` preference directly, not the config. `c`
 * gates folder-pair webhooks in the v1/v2 `FolderPairDetailsViewModel`s, and `d` gates
 * automation in `AutomationManagerImpl` and `AutomationViewModel`. Ads are decided
 * separately: `AdManagerAdMob` calls the preference getter directly, and
 * `MainViewModel$checkBillingState$1` reads `b` before enqueuing an interstitial, so forcing
 * both hooks keeps the dashboard ad-free.
 *
 * ### Why the constructor, not the preference
 *
 * `AppLiteVersionFeatures` (in the Android subpackage
 * `dk.tacit.android.foldersync.services`) is the only producer of a config, and it builds
 * two kinds:
 *
 * - the seed, `VersionFeaturesConfig(GOOGLE_PLAY_FREE, getPreference(), getPreference(),
 *   getPreference())`, i.e. three calls to the `"premium_version"` getter;
 * - a rebuild inside its `PreferenceState` collector, which passes the `PreferenceState`
 *   boolean fed by the premium preference (`h` in the obfuscated 4.17.0 build) for all
 *   three flags.
 *
 * The Play billing coroutine reports a failed/absent purchase with
 * `setPremiumVersionPurchased(false)`, which pushes a fresh `PreferenceState` and rebuilds
 * the config with every flag false. Forcing only the preference getter is therefore
 * overwritten a moment after startup.
 *
 * Forcing the constructor's boolean arguments instead means *every* config the app builds —
 * the initial seed and each rebuild — stores the three flags as `true`. The arguments are
 * `p2`, `p3` and `p4`; the fingerprint pins their three `iput-boolean` stores, so injecting
 * the constants at the top of the constructor cannot disturb another use of those
 * parameters.
 *
 * ### Belt and suspenders
 *
 * The preference getter is forced too. It seeds the initial config, backs the About sheet
 * header and the ad manager's own check, and it covers any future direct reader that does
 * not go through the config flow. Its writers are the Play Billing result and the no-billing
 * fallback, which only echo a purchase state; neither is `true` for a non-owner.
 *
 * Everything here is client side: the app's own premium checks change, the sync providers
 * and anything the FolderSync backend verifies do not.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks FolderSync's premium without the in-app purchase and removes the " +
        "ads, enabling the webhook and automation options.",
    default = true,
) {
    compatibleWith(FOLDERSYNC)

    execute {
        // p2/p3/p4 are isPaidVersion, webhooksAllowed and automationAllowed. The constructor's
        // first instruction is the Object.<init> call; none of the three parameters is read
        // before the iput-boolean stores pinned by the fingerprint.
        VersionFeaturesConfigCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x1
                const/4 p3, 0x1
                const/4 p4, 0x1
            """.trimIndent(),
        )

        // Replaces the SharedPreferences read with `return true`. v0 is an existing local of
        // the method (`.locals 2`), so the injected block is verifier-safe; the old body
        // becomes dead code.
        PremiumVersionPreferenceFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
