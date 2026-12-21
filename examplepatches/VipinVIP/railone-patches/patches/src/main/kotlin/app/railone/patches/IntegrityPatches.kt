package app.railone.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import app.railone.patches.shared.Constants.COMPATIBILITY_RAILONE

/**
 * RailOne reports device integrity to the Flutter layer over a MethodChannel
 * (`com.railone.telsdk.bridge.TelSdkFlutterBridge`, `case "checkEmulator"` / `case "checkRoot"`).
 * Each case builds a map from a detector result object whose *shape* survives obfuscation -
 * `(boolean, int, ArrayList<String>)` - but whose class and method names do not:
 *
 *   2.1.71: `h7hyp3hu.OHS3ObJZ.bu72f()` -> `dueyu0.ZWrtU`
 *   2.1.82: `H6Oulv.plmFju()`           -> `Xh7DS`
 *   2.1.86: `rve5h90.LnfcKpr.nAoEwJ()`  -> `t570opwa.DJ8vuR`
 *
 * So one fingerprint set per known obfuscation is carried, and whichever resolves is applied. A set
 * that does not match is caught; only "nothing matched" fails the patch. Without that tolerance a
 * single stale set aborts the whole run for every patch, which is exactly what happened on 2.1.82.
 *
 * Why the verdicts, not the SDK: the Cyberfend SDK next door must keep loading. Stubbing its
 * `ContentProvider.onCreate()` to skip `System.loadLibrary` leaves its own sensor threads calling
 * native `SensorDataBuilder.encryptKeyN()`/`decryptN()`, which throw `UnsatisfiedLinkError` a few
 * seconds later and read as "the app crashed unexpectedly". The signature/attestation checks are
 * also left alone: the server can verify those, so faking them locally only moves the failure.
 *
 * Effect on the user: with a dirty verdict the app refuses phone-number login with its catch-all
 * "Oops! Something went wrong. Please try again later."
 */

private object EmulatorDetector2171 : Fingerprint(
    definingClass = "Lh7hyp3hu/OHS3ObJZ;",
    name = "bu72f",
    returnType = "Ldueyu0/ZWrtU;",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

private object RootDetector2171 : Fingerprint(
    definingClass = "Lh7hyp3hu/DKzA3;",
    name = "bu72f",
    returnType = "Ldueyu0/HUgeF;",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

private object EmulatorDetector2182 : Fingerprint(
    definingClass = "Lmybja/H6Oulv;",
    name = "plmFju",
    returnType = "Lof1sjtbx/Xh7DS;",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

private object RootDetector2182 : Fingerprint(
    definingClass = "Lmybja/UIiXA;",
    name = "plmFju",
    returnType = "Lof1sjtbx/Kp8H4xEd;",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

private object EmulatorDetector2186 : Fingerprint(
    definingClass = "Lrve5h90/LnfcKpr;",
    name = "nAoEwJ",
    returnType = "Lt570opwa/DJ8vuR;",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

private object RootDetector2186 : Fingerprint(
    definingClass = "Lrve5h90/Ipy2h5;",
    name = "nAoEwJ",
    returnType = "Lt570opwa/Lz2gM;",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/** Prefix both detector factories with `return new Result(false, 0, emptyList())`. */
@Suppress("unused")
private fun stubInstructions(result: String) = """
    new-instance v0, $result
    const/4 v1, 0x0
    const/4 v2, 0x0
    new-instance v3, Ljava/util/ArrayList;
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V
    invoke-direct {v0, v1, v2, v3}, $result-><init>(ZILjava/util/ArrayList;)V
    return-object v0
"""

@Suppress("unused")
val disableDeviceIntegrityChecksPatch = bytecodePatch(
    name = "Disable device-integrity checks",
    description = "Makes the app's emulator and root detectors report a clean result, which is what " +
        "unblocks phone-number login on a re-signed build. The Cyberfend SDK is left loading on " +
        "purpose: stopping it initialising crashes the app a few seconds later.",
    default = true
) {
    compatibleWith(COMPATIBILITY_RAILONE)

    execute {
        // One row per known obfuscation: (emulator fingerprint, root fingerprint, result types).
        val sets = listOf(
            Triple(EmulatorDetector2171, RootDetector2171, "Ldueyu0/ZWrtU;" to "Ldueyu0/HUgeF;"),
            Triple(EmulatorDetector2182, RootDetector2182, "Lof1sjtbx/Xh7DS;" to "Lof1sjtbx/Kp8H4xEd;"),
            Triple(EmulatorDetector2186, RootDetector2186, "Lt570opwa/DJ8vuR;" to "Lt570opwa/Lz2gM;")
        )

        var matched = 0
        for ((emulator, root, resultTypes) in sets) {
            // `Fingerprint.method` needs this patch context, so the stubbing has to stay inline.
            // A set that does not describe this version is expected to fail; that is not fatal.
            val applied = runCatching {
                emulator.method.addInstructions(0, stubInstructions(resultTypes.first))
                root.method.addInstructions(0, stubInstructions(resultTypes.second))
            }.isSuccess
            if (applied) matched++
        }

        if (matched == 0) {
            throw PatchException(
                "No detector fingerprint matched. Re-derive the emulator/root detector classes from " +
                    "TelSdkFlutterBridge's checkEmulator/checkRoot cases for this version."
            )
        }
    }
}
