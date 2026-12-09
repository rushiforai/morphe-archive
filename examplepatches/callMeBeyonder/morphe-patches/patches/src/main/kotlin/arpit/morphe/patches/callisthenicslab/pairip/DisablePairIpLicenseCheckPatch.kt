package arpit.morphe.patches.callisthenicslab.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.callisthenicslab.shared.Constants.COMPATIBILITY_CALISTHENICSLAB

/**
 * Void `LicenseClient` methods that either start the paywall, show the error dialog
 * or shut the app down. They are unreachable once `checkLicense` is no-opped, but
 * they are one `return-void` each and cover any path that does not go through the
 * public entry point (for example a future build that declares
 * `LicenseContentProvider` in the manifest).
 */
private val LICENSE_TERMINATORS = listOf(
    "initializeLicenseCheck",
    "processResponse",
    "handleError",
    "startPaywallActivity",
    "startErrorDialogActivity",
    "scheduleAppShutdown",
)

/**
 * Disables the PairIP license check.
 *
 * Calisthenics Lab ships Google Play PairIP Variant A (license-only, with an
 * installer check): no DEX VM, no signature check, no native protection library.
 * The manifest application class is `com.pairip.application.Application`, whose
 * `attachBaseContext` calls `LicenseClient.checkLicense(Context)` before
 * delegating to the real `CalisthenicsLabApplication`.
 *
 * A re-signed build cannot pass that check: `performLocalInstallerCheck()` only
 * accepts `com.android.vending` as the installer (or a system app), and the Play
 * licensing service is bound to the original signature. The result is a Play Store
 * redirect (`LicenseActivity` paywall) or an error dialog followed by a scheduled
 * 30 s process shutdown.
 *
 * The patch no-ops `checkLicense`, so `Application.attachBaseContext` runs the
 * no-op and then chains to the real application, whose `onCreate` keeps
 * configuring RevenueCat natively. Nothing else needs patching:
 * - no class outside `com.pairip` references `com.pairip.*`, so no app code
 *   depends on the license state;
 * - `LicenseContentProvider` is not declared in the merged manifest, so its
 *   `checkLicense` call site is dead — and it would be covered anyway because the
 *   entry point itself is neutralised;
 * - the manifest is left untouched (the PairIP wrapper stays the application
 *   class), which keeps the patch to a single DEX edit.
 *
 * `performLocalInstallerCheck` is deliberately not force-returned `true`: it only
 * fabricates a passed installer check, and every caller is already unreachable
 * (`initializeLicenseCheck` is one of [LICENSE_TERMINATORS]).
 *
 * Required for every build of this app. The RevenueCat unlock patch does not
 * depend on it, so it can be applied (and tested) on its own.
 */
@Suppress("unused")
val disablePairIpLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables the PairIP Play licence and installer check so a re-signed " +
        "build launches instead of opening the Play Store listing or shutting itself " +
        "down after 30 seconds. Required for every build of this app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CALISTHENICSLAB)

    execute {
        val licenseClient = LicenseClientCheckLicenseFingerprint.classDef

        // Primary gate: the only public entry point. Everything below is defence in
        // depth and is unreachable while this returns immediately.
        LicenseClientCheckLicenseFingerprint.method.returnEarly()

        val terminators = licenseClient.methods
            .filter { it.name in LICENSE_TERMINATORS }
            .toList()

        check(terminators.size == LICENSE_TERMINATORS.size) {
            "Expected ${LICENSE_TERMINATORS.size} LicenseClient terminal methods but found " +
                "${terminators.map { it.name }}; the PairIP layout changed."
        }

        terminators.forEach { method ->
            check(method.returnType == "V") {
                "LicenseClient.${method.name} returns ${method.returnType}; expected V."
            }
            method.returnEarly()
        }
    }
}
