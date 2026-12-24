package app.drikpanchang.patches.pairip

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.drikpanchang.patches.shared.Constants.COMPATIBILITY_DRIKPANCHANG

internal object PairIpSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object PairIpSignatureMatchesFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifySignatureMatches",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

internal object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object PairIpLicenseInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf()
)

internal object PairIpLicenseStopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

internal object PairIpTrialStopTrialFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/TrialClient;",
    name = "stopTrial",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// Runs the PairIP VM startup program from DpApplication's static initializer.
// The program enforces integrity natively (pairipcore), so it must not run
// on a re-signed build. VMRunner.invoke itself is left alone: payload
// programs implement real receiver logic (widgets, reminders) in VM bytecode.
internal object PairIpStartupFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = listOf()
)

@Suppress("unused")
val disablePairIpPatch = patch(
    name = "Disable PairIP checks",
    description = "Disables PairIP signature verification, the Play license check entry points and the PairIP startup program. Required for the re-signed patched app to start; enable it together with the other patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_DRIKPANCHANG)

    execute {
        PairIpSignatureCheckFingerprint.method.returnEarly()
        PairIpSignatureMatchesFingerprint.method.returnEarly(true)
        PairIpLicenseCheckFingerprint.method.returnEarly()
        PairIpLicenseInitializeFingerprint.method.returnEarly()
        PairIpLicenseStopTrialFingerprint.method.returnEarly()
        PairIpTrialStopTrialFingerprint.method.returnEarly()
        PairIpStartupFingerprint.method.returnEarly()
    }
}
