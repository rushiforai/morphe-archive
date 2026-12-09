package arpit.morphe.patches.kbmh.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.kbmh.shared.Constants.COMPATIBILITY_KBMH

/**
 * Remaining `LicenseClient` methods that terminate the licence flow. Each one either starts
 * an activity, shows the error dialog or shuts the process down. They are unreachable while
 * [LicenseClientCheckLicenseFingerprint] returns immediately, but they are one `return-void`
 * each and cover any path that does not go through the public entry point (for example a
 * future build that declares `LicenseContentProvider` in the merged manifest).
 *
 * `processResponse` and `startPaywallActivity` are handled through their own fingerprints so
 * that a layout change names the broken target; the methods below have no stable string or
 * call shape of their own and are matched by name inside the class located by
 * [LicenseClientCheckLicenseFingerprint].
 */
private val REMAINING_TERMINATORS = listOf(
    "initializeLicenseCheck",
    "handleError",
    "startErrorDialogActivity",
    "scheduleAppShutdown",
)

/**
 * Disables the PairIP license check.
 *
 * KBMH+ ships Google Play PairIP Variant A (licence-only, with an installer check): no DEX
 * VM, no signature check, no native protection library. The manifest application class is
 * `com.pairip.application.Application`, whose `attachBaseContext` calls
 * `LicenseClient.checkLicense(Context)` before delegating to the real Flutter application.
 *
 * A re-signed build cannot pass that check: `performLocalInstallerCheck()` only accepts
 * `com.android.vending` as the installer (or a system app), and the Play licensing service
 * is bound to the original signature. The result is a Play Store redirect (`LicenseActivity`
 * paywall) or an error dialog followed by a scheduled 30 s process shutdown.
 *
 * The patch no-ops the entry point, so `Application.attachBaseContext` runs the no-op and
 * then chains to the real application, whose `onCreate` keeps configuring RevenueCat and the
 * rest of the Flutter engine. Nothing else needs patching:
 *
 * - no class outside `com.pairip` references `com.pairip.*`, so no app code depends on the
 *   licence state;
 * - `LicenseContentProvider` is not declared in the merged manifest, so its `checkLicense`
 *   call site is dead — and it would be covered anyway because the entry point itself is
 *   neutralised;
 * - the manifest is left untouched (the PairIP wrapper stays the application class), which
 *   keeps the patch to DEX edits and avoids split-manifest merging issues in the XAPK.
 *
 * `performLocalInstallerCheck` is deliberately not force-returned `true`: that would only
 * fabricate a passed installer check, and every caller is already unreachable.
 *
 * Required for every build of this app. The premium patch does not depend on it, so it can be
 * applied (and tested) on its own.
 */
@Suppress("unused")
val disablePairIpLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables the PairIP Play licence and installer check so a re-signed " +
        "build launches instead of opening the Play Store listing or shutting itself " +
        "down after 30 seconds. Required for every build of this app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_KBMH)

    execute {
        // Primary gate: the only public entry point.
        LicenseClientCheckLicenseFingerprint.method.returnEarly()

        // Defence in depth: a response that somehow reaches the handler cannot open the
        // paywall, show the error dialog or schedule the shutdown.
        listOf(
            LicenseClientProcessResponseFingerprint,
            LicenseClientStartPaywallFingerprint,
            LicenseResponseHelperValidateResponseFingerprint,
        ).forEach { fingerprint ->
            check(fingerprint.method.returnType == "V") {
                "${fingerprint.javaClass.simpleName} returns " +
                    "${fingerprint.method.returnType}; expected V (version-pinned 5.2.1 patch)."
            }
            fingerprint.method.returnEarly()
        }

        val licenseClient = LicenseClientCheckLicenseFingerprint.classDef
        val terminators = licenseClient.methods
            .filter { it.name in REMAINING_TERMINATORS }
            .toList()

        check(terminators.size == REMAINING_TERMINATORS.size) {
            "Expected ${REMAINING_TERMINATORS.size} LicenseClient terminal methods but found " +
                "${terminators.map { it.name }}; the PairIP layout changed " +
                "(version-pinned 5.2.1 patch)."
        }

        terminators.forEach { method ->
            check(method.returnType == "V") {
                "LicenseClient.${method.name} returns ${method.returnType}; expected V " +
                    "(version-pinned 5.2.1 patch)."
            }
            method.returnEarly()
        }
    }
}
