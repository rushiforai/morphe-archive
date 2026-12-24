package semicoloncolonel.mobilestream.patches.seveneleven.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.seveneleven.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Disable tracking SDKs (OPT-IN, default OFF).
//
// 7-Eleven starts Kochava (attribution/install tracking) and New Relic (app
// telemetry) through module initializers. Each extends IModuleInitializer and
// does its work in the one-argument void override (the SDK keys come from
// remote config, so the initializer is the only seam). Both overrides are made
// no-ops, so neither SDK starts.
//
// This does not touch Salesforce Marketing Cloud, which also drives push
// notifications; the shared "Hide marketing pop-ups" patch handles its in-app
// messages. Firebase/GMS analytics identifiers are handled by the shared
// "Hide device identifiers" patch.
//
// The override method name is obfuscated (it matches the abstract method), so
// it is matched by shape: the initializer's only non-static, single-argument
// void method. The no-argument void path and the List-returning method are
// left alone.
// ─────────────────────────────────────────────────────────────────────────────

internal object KochavaInitFingerprint : Fingerprint(
    definingClass = "Lcom/sei/android/core/initializers/KochavaInitializer;",
    returnType = "V",
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
            method.parameterTypes.size == 1 &&
            method.name != "<init>"
    },
)

internal object NewRelicInitFingerprint : Fingerprint(
    definingClass = "Lcom/sei/android/core/initializers/NewRelicInitializer;",
    returnType = "V",
    custom = { method, _ ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
            method.parameterTypes.size == 1 &&
            method.name != "<init>"
    },
)

@Suppress("unused")
val disableTrackingPatch = bytecodePatch(
    name = "Disable tracking (experimental)",
    description = "Experimental. Stops the Kochava and New Relic tracking SDKs from starting.",
    default = false,
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        var count = 0
        KochavaInitFingerprint.methodOrNull?.let { it.returnEarly("return-void"); count++ }
        NewRelicInitFingerprint.methodOrNull?.let { it.returnEarly("return-void"); count++ }
        if (count == 0) throw PatchException("No tracking initializer was found.")
    }
}
