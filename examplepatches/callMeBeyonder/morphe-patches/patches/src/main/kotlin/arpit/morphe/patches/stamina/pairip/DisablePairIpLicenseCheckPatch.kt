package arpit.morphe.patches.stamina.pairip

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.stamina.shared.Constants.COMPATIBILITY_STAMINA

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val CONTEXT = "Landroid/content/Context;"
private const val BUNDLE = "Landroid/os/Bundle;"

/**
 * Stops PairIP's Play licensing verdict from killing a re-signed build.
 *
 * Stamina 1.24.2 ships PairIP in its license-only variant (Variant A: `LicenseClient`,
 * `LicenseActivity`, `TrialClient`; no `VMRunner`, no signature check, no
 * `libpairipcore`), verified in `analysis/stamina/notes/pairip.md` against
 * `smali/classes/com/pairip/licensecheck/LicenseClient.smali`. On a re-signed APK
 * the Play licence query no longer resolves and the local installer check can
 * never pass (the installing package is never `com.android.vending`), so the
 * client would bounce the user to the Play Store, show an error dialog, and
 * schedule a shutdown 30 seconds after launch.
 *
 * Three hooks, all verified in smali:
 *
 * 1. `LicenseClient.checkLicense(Landroid/content/Context;)V` (`public static`,
 *    `LicenseClient.smali:514`) — the single public entry point. Its only
 *    callers are `com.pairip.application.Application` (`:19`) and
 *    `LicenseContentProvider.onCreate` (`:95`), so prepending `return-void`
 *    removes the whole verdict pipeline for both entry points.
 * 2. `LicenseClient.processResponse(ILandroid/os/Bundle;)V` (`private`,
 *    `:2148`) — the paywall/verdict dispatcher, as defence in depth against
 *    any callback path already in flight. Deliberately a full no-op rather
 *    than forcing response code 0: the code-0 path validates the payload and
 *    throws on a null/forged one, which lands in the error dialog + shutdown.
 * 3. `LicenseClient.performLocalInstallerCheck()Z` (`private`, `:1833`) —
 *    the installer check (the APKiD "Google Automatic Integrity" hit). It
 *    returns true only for system apps or a `com.android.vending` installer,
 *    which a re-signed sideload never is, so it is forced to true.
 *
 * Deliberately not touched: `LicenseActivity` (only reachable when the client
 * decides the licence is invalid, which hook 1 prevents), `TrialClient` /
 * `TrialStatus` (internal trial state with no app callers), and the manifest
 * (the PairIP `Application` wrapper and `LicenseContentProvider` become
 * harmless once `checkLicense` is a no-op). Fail loudly if any hook shape
 * changes.
 */
@Suppress("unused")
val disablePairIpLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Neutralises PairIP's Play licence verification, so a re-signed build does " +
        "not open the Play Store listing, show a licence error, or shut down on launch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_STAMINA)

    execute {
        val licenseClient = mutableClassDefByOrNull(LICENSE_CLIENT)
        check(licenseClient != null) {
            "$LICENSE_CLIENT is missing. Stamina no longer ships PairIP as a plain " +
                "com.pairip.licensecheck package (or the app dropped PairIP); re-verify " +
                "the protection before trusting this patch."
        }

        fun hook(name: String, returnType: String, parameters: List<String>, instructions: String) {
            val method = licenseClient.methods.firstOrNull { candidate ->
                candidate.name == name &&
                    candidate.returnType == returnType &&
                    candidate.parameterTypes == parameters
            }
            check(method != null) {
                "$LICENSE_CLIENT->$name(${parameters.joinToString("")})$returnType is " +
                    "missing; the PairIP client layout changed and this patch needs revisiting."
            }
            // The patch technique needs a real body: prepending a return to a
            // native method would silently do nothing.
            check(method.implementation != null) {
                "$LICENSE_CLIENT->$name is no longer a plain Dalvik method (it has no " +
                    "body). Rewrite this hook before shipping the patch."
            }
            method.addInstructions(0, instructions)
        }

        // 1. The public entry point of the licence client (both entry points).
        hook("checkLicense", "V", listOf(CONTEXT), "return-void")

        // 2. The verdict dispatcher (paywall / error dialog / shutdown).
        hook("processResponse", "V", listOf("I", BUNDLE), "return-void")

        // 3. The local installer check: report a Play install.
        hook("performLocalInstallerCheck", "Z", emptyList(), "const/4 v0, 0x1\nreturn v0")
    }
}
