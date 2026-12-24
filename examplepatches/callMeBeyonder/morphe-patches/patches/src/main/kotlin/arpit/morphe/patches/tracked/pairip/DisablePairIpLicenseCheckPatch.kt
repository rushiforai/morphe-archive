package arpit.morphe.patches.tracked.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.tracked.shared.Constants.COMPATIBILITY_TRACKED

/**
 * Disables the PairIP license check.
 *
 * Tracked 8.6.3 ships Google Play PairIP Variant A (license-only): the manifest
 * application class is `com.pairip.application.Application`, whose `attachBaseContext`
 * calls `LicenseClient.checkLicense(Context)` before delegating to the real
 * `com.tracked.mobile.MainApplication`. There is no DEX VM, no signature check and no
 * native protection library (`libpairipcore.so` is absent from the arm64-v8a split).
 *
 * A re-signed build cannot pass the Play licensing check: the Play licensing service is
 * bound to the original signature, and the local installer check never sees
 * `com.android.vending`. On launch the client would start its paywall activity (Play
 * Store redirect) and schedule a process shutdown.
 *
 * The patch prepends `return-void` to `LicenseClient.checkLicense`, so
 * `Application.attachBaseContext` runs the no-op and then chains to the real
 * application, whose `onCreate` keeps configuring React Native / Expo and RevenueCat
 * normally. Nothing else needs patching:
 * - the only other caller is `LicenseContentProvider.onCreate`, and the provider is not
 *   declared in the manifest — even if it were, it calls the same neutralised entry
 *   point;
 * - no class outside `com.pairip` references `com.pairip.*`, so no app code reads the
 *   licence state;
 * - the manifest is left untouched (the PairIP wrapper stays the application class),
 *   which keeps this patch to a single DEX edit.
 *
 * The optional `processResponse` / `validateResponse` / `repeatedCheckEnabled`
 * belt-and-braces hooks are unreachable once the only entry point is a no-op and are
 * deliberately not patched.
 *
 * Required for every re-signed build of this app. The premium patch does not depend on
 * it, so it can be applied and tested on its own.
 */
@Suppress("unused")
val disablePairIpLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables the PairIP Play licence check so a re-signed build launches " +
        "instead of opening the Play Store listing or shutting itself down. Required for " +
        "every re-signed build of this app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TRACKED)

    execute {
        // Primary gate: the only public entry point, called by the PairIP Application
        // wrapper and by LicenseContentProvider.
        LicenseClientCheckLicenseFingerprint.method.returnEarly()
    }
}
