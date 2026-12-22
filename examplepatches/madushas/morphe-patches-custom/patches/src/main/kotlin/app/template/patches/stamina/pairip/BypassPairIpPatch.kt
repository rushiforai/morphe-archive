package app.template.patches.stamina.pairip

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.STAMINA_COMPATIBILITY
import app.template.patches.shared.killPairIpFull
import app.template.patches.shared.pairIPManifestPatch
import app.template.patches.shared.requirePairIpLicenseCheck

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

/**
 * Extra LicenseClient entry points beyond the shared [killPairIpFull] defaults.
 *
 * Stamina's PairIP is the **license-check-only** variant (no `VMRunner`,
 * `SignatureCheck`, `StartupLauncher` VM and no `libpairipcore.so` in any split):
 * `com.pairip.application.Application` is a thin subclass of the real
 * `com.shuowang.stamina.MainApplication` whose only job is to call
 * `LicenseClient.checkLicense(context)` from `attachBaseContext`.
 *
 *  - `checkLicense`          the Application entry point itself (belt and braces once
 *                            the manifest class is restored).
 *  - `bindToLicensingService` R8 renamed the binder path that older PairIP builds
 *                            called `connectToLicensingService`; the shared list
 *                            misses it.
 *  - `startErrorDialogActivity` / `handleError` / `scheduleAppShutdown`
 *                            the "Something went wrong" dialog and its eventual
 *                            `exitApp` failsafe.
 */
private val STAMINA_PAIRIP_EXTRA_NO_OPS = arrayOf(
    LICENSE_CLIENT to "checkLicense",
    LICENSE_CLIENT to "bindToLicensingService",
    LICENSE_CLIENT to "startErrorDialogActivity",
    LICENSE_CLIENT to "handleError",
    LICENSE_CLIENT to "scheduleAppShutdown",
)

/**
 * Bypasses Stamina's PairIP (Google Play application-licensing) launch gate.
 *
 * A re-signed/sideloaded APK fails PairIP's local installer check (it requires
 * `com.android.vending` as the installer) and the Play licensing bind, so the app
 * would show the PairIP error dialog and exit without this patch.
 *
 *  • [pairIPManifestPatch] restores `com.shuowang.stamina.MainApplication` as
 *    `android:name` and removes `LicenseActivity` plus `CHECK_LICENSE`.
 *  • [requirePairIpLicenseCheck] fails closed if the license anchors move.
 *  • [killPairIpFull] forces `licenseCheckState = LOCAL_CHECK_OK`, no-ops
 *    `processResponse` / `startPaywallActivity` / `performLocalInstallerCheck`
 *    (→ true), disables repeated background checks and no-ops the extras above.
 */
@Suppress("unused")
val staminaBypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP license check",
    description = "Disables Stamina's PairIP / Play licence verification so the app runs " +
        "after Morphe re-signs it. Restores the real Application class " +
        "(com.shuowang.stamina.MainApplication).",
    default = true,
) {
    compatibleWith(STAMINA_COMPATIBILITY)

    dependsOn(
        pairIPManifestPatch("com.shuowang.stamina.MainApplication"),
    )

    execute {
        requirePairIpLicenseCheck(*STAMINA_PAIRIP_EXTRA_NO_OPS)
        killPairIpFull(*STAMINA_PAIRIP_EXTRA_NO_OPS)
    }
}
