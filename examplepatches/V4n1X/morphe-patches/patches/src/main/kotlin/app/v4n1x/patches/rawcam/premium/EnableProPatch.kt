package app.v4n1x.patches.rawcam.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.v4n1x.patches.rawcam.shared.Constants.COMPATIBILITY_RAWCAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREMIUM_KEY = "is_premium"

// SharedPreferences, String, Z is the app's own boolean-pref helper shape. The getter returns
// the StateFlow, the setter returns void and persists the value.
private val PREFS_HELPER_PARAMS = listOf(
    "Landroid/content/SharedPreferences;",
    "Ljava/lang/String;",
    "Z",
)

/** Index of the first static (SharedPreferences, String, Z) helper call after "is_premium". */
private fun MutableMethod.prefsHelperCallAfterKey(returnsVoid: Boolean): Int {
    val instructions = implementation!!.instructions.toList()
    val keyIndex = instructions.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == PREMIUM_KEY
    }
    check(keyIndex >= 0) { "\"$PREMIUM_KEY\" not found in $name" }

    val callIndex = (keyIndex + 1 until instructions.size).firstOrNull { index ->
        val instruction = instructions[index]
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_STATIC &&
            reference != null &&
            reference.parameterTypes.map(CharSequence::toString) == PREFS_HELPER_PARAMS &&
            (reference.returnType == "V") == returnsVoid
    }
    checkNotNull(callIndex) { "No SharedPreferences helper call after \"$PREMIUM_KEY\" in $name" }
    return callIndex
}

@Suppress("unused")
val enableProPatch = bytecodePatch(
    name = "Unlock Native Camera Pro",
    description = "Unlocks the Native Camera Pro features (10-bit HLG video, Exposure Boost, custom bitrate " +
        "and the premium experimental settings) by forcing the premium state on at startup. Billing answers " +
        "cannot revoke it. The PairIP license check is disabled as well, so a re-signed build keeps running " +
        "instead of being sent back to Play.",
) {
    compatibleWith(COMPATIBILITY_RAWCAM)

    execute {
        // The manifest Application is com.pairip.application.Application, which calls
        // LicenseClient.checkLicense(Context) from attachBaseContext. LicenseContentProvider
        // calls the same method. Re-signed APKs fail that check, so short-circuit it once here.
        val licenseCheck = PairIpCheckLicenseFingerprint.method
        check(licenseCheck.implementation != null) {
            "PairIP LicenseClient.checkLicense(Context) has no implementation."
        }
        licenseCheck.addInstructions(0, "return-void")

        // The premium setter h0(boolean) both updates the StateFlow and persists "is_premium"
        // through the app's own SharedPreferences helper. Take that helper from the setter so
        // the patch does not depend on the obfuscated helper name.
        val setter = PremiumStateSetterFingerprint.method
        val persistIndex = setter.prefsHelperCallAfterKey(returnsVoid = true)
        val persist = (setter.getInstruction(persistIndex) as ReferenceInstruction).reference as MethodReference
        val persistSignature =
            "${persist.definingClass}->${persist.name}(${persist.parameterTypes.joinToString("")})V"

        // The constructor builds the premium StateFlow from G0.c(prefs, "is_premium", false).
        // Persist true right before that read, so the StateFlow starts unlocked even when an
        // earlier run stored false. The default register is restored afterwards because the
        // compiler reuses it as the default for the following preference reads.
        val constructor = PremiumStateConstructorFingerprint.method
        val readIndex = constructor.prefsHelperCallAfterKey(returnsVoid = false)
        val read = constructor.getInstruction(readIndex) as? FiveRegisterInstruction
            ?: error("Unexpected is_premium read form in q2/I.<init>: ${constructor.getInstruction(readIndex)}")
        val defaultRegister = read.registerE
        val defaultLiteral = constructor.implementation!!.instructions.toList()
            .subList(0, readIndex)
            .lastOrNull { it is OneRegisterInstruction && it.registerA == defaultRegister }
            .let { it as? NarrowLiteralInstruction }
            ?.narrowLiteral
            ?: error("The is_premium read default is not a constant.")
        constructor.addInstructions(
            readIndex,
            """
                const/16 v$defaultRegister, 0x1
                invoke-static {v${read.registerC}, v${read.registerD}, v$defaultRegister}, $persistSignature
                const/16 v$defaultRegister, $defaultLiteral
            """.trimIndent(),
        )

        // Billing sync, purchase restore and the debug mock all update the same h0(boolean)
        // method. Pin its argument so a "not owned" answer from Google Play cannot turn Pro
        // off again. const/16 is required because the method has 24 registers (p1 = v23).
        setter.addInstructions(0, "const/16 p1, 0x1")
    }
}
