package app.musescore.patches.protection

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.musescore.patches.shared.Constants

/**
 * PairIP (Google Play app protection) is active in this build:
 *
 *  - the manifest Application is com.pairip.application.Application, which calls
 *    VMRunner.setContext(), SignatureCheck.verifyIntegrity() and
 *    LicenseClient.checkLicense() from attachBaseContext();
 *  - verifyIntegrity() throws SignatureTamperedException when the installed
 *    certificate is not the stock MuseScore one, so a re-signed APK cannot boot;
 *  - checkLicense() binds the Play licensing service and eventually shuts the
 *    process down when the app was not installed by Play.
 *
 * Both checks are dependency-free static void methods, so an early return is
 * enough. The PairIP VM payload (StartupLauncher) is never launched by this app
 * and is left untouched.
 */
@Suppress("unused")
val disablePairIpPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Skips the PairIP app-signature and Play licensing checks so a re-signed APK can start.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_MUSESCORE)

    execute {
        SignatureCheckVerifyFingerprint.method.addInstructions(0, "return-void")
        LicenseClientCheckFingerprint.method.addInstructions(0, "return-void")
    }
}
