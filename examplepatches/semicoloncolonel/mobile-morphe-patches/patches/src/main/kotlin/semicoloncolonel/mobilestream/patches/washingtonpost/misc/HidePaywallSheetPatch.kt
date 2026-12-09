package semicoloncolonel.mobilestream.patches.washingtonpost.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.washingtonpost.shared.Constants

// The native paywall bottom sheet is a BottomSheetDialogFragment (s2f in
// 7.19.0, bef in 7.21.1). Its show method (Q1 in both) stores the wall
// configuration, writes the "wallName" and "attributionInfo" fragment
// arguments, and calls show. Returning early from it prevents the sheet from
// ever being displayed.
//
// The class name and the obfuscated parameter types change between releases,
// so the fingerprint matches on the two argument keys, which only this method
// writes together, plus the parameter shape with obfuscated types left as "L".
// The only other method that reads both keys is onCreateView, which returns a
// View and takes three parameters.
//
// This only hides the UI overlay. Article content remains server-gated
// by the meter response from TetroApiService.evaluate.

internal object PaywallSheetShowFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Landroidx/fragment/app/l;",
        "Ljava/lang/String;",
        "L",
        "L",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/Integer;",
        "Ljava/lang/Boolean;",
        "Z",
        "Z",
        "L",
        "Ljava/lang/String;",
    ),
    strings = listOf("wallName", "attributionInfo"),
)

@Suppress("unused")
val hidePaywallSheetPatch = bytecodePatch(
    name = "Hide paywall sheet",
    description = "Prevents the Washington Post paywall bottom sheet from being shown.",
) {
    category("Interface")
    compatibleWith(Constants.V7_19_COMPATIBILITY)

    execute {
        val showMethod = PaywallSheetShowFingerprint.method
            ?: throw PatchException("Paywall sheet show method not found")

        showMethod.returnEarly("return-void")
    }
}