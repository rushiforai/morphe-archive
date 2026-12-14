package app.template.patches.adguard.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD_TV
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val HELPER_NAME = "getPaidLicense"

/**
 * AdGuard keeps its license state in PlusManager. This patch closes every path that can produce
 * a non-premium state:
 *
 *  1. injects a static getPaidLicense() helper returning a lifetime family PaidLicense;
 *  2. getCachedPlusState() returns it;
 *  3. setPlusState(incoming) overwrites the argument, so a Free/Trial response cannot reach the
 *     cache or storage;
 *  4. fetchAndUpdatePlusState() returns it (license screen);
 *  5. fetchPlusStateForPromo() returns it (promo / check-license dialog);
 *  6. activateLicenseKey(key) returns early, skipping backend re-verification.
 *
 * The last layer is optional: it is resolved by shape inside PlusManager, so a build without it
 * (the Android TV build) still applies and layers 2-5 keep the premium state intact.
 */
@Suppress("unused")
val adGuardEnablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Opens the paid features and removes the license prompts.",
) {
    compatibleWith(COMPATIBILITY_ADGUARD, COMPATIBILITY_ADGUARD_TV)

    execute {
        // A re-patched APK already has the helper; appending the blocks again would grow the
        // methods without changing behaviour, so make a repeat run a no-op.
        val alreadyPatched = GetPlusState.classDef.methods.any { it.name == HELPER_NAME }
        if (alreadyPatched) return@execute

        val paidLicenseType = PaidLicenseCtor.classDef.type
        val paidLicenseCtor = PaidLicenseCtor.method

        // The second constructor parameter is the LicenseType enum.
        val licenseTypeClass = paidLicenseCtor.parameters[1].type

        // LicenseDuration.Lifetime is the singleton held by the only static field.
        val lifetimeField = LifetimeDuration.classDef.staticFields.first()

        val plusManagerType = GetPlusState.classDef.type
        val plusStateType = GetPlusState.method.returnType

        // PaidLicense("", Family, Lifetime, 1, 9, "")
        val helper = ImmutableMethod(
            plusManagerType,
            HELPER_NAME,
            null,
            plusStateType,
            AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(7),
        ).toMutable().apply {
            addInstructionsChecked(
                0,
                """
                    new-instance v0, $paidLicenseType
                    const-string v1, ""
                    sget-object v2, $licenseTypeClass->Family:$licenseTypeClass
                    sget-object v3, $lifetimeField
                    const/4 v4, 0x1
                    const/16 v5, 0x9
                    const-string v6, ""
                    invoke-direct/range {v0 .. v6}, $paidLicenseCtor
                    return-object v0
                """.trimIndent(),
            )
        }
        GetPlusState.classDef.methods.add(helper)

        val returnHelper = """
            invoke-static {}, $helper
            move-result-object v0
            return-object v0
        """.trimIndent()

        // getCachedPlusState
        GetPlusState.method.addInstructionsChecked(0, returnHelper)

        // setPlusState: replace the incoming state before it is written.
        SetPlusState.method.addInstructionsChecked(
            0,
            """
                invoke-static {}, $helper
                move-result-object p1
            """.trimIndent(),
        )

        // fetchAndUpdatePlusState
        FetchAndUpdatePlusState.method.addInstructionsChecked(0, returnHelper)

        // fetchPlusStateForPromo
        FetchPlusStateForPromo.method.addInstructionsChecked(0, returnHelper)

        // activateLicenseKey (optional). Deliberately NOT a Fingerprint: on morphe-patcher 2.3.0
        // matchOrNull() throws "Failed to match the fingerprint" when nothing matches, so a build
        // that simply lacks the method (the Android TV build of 4.16.1, issue #221) failed the whole
        // patch. The shape is stable and unique in PlusManager: one String parameter, void, and a
        // backend call through INVOKE_INTERFACE.
        GetPlusState.classDef.methods
            .filter { method ->
                method.implementation != null &&
                    method.returnType == "V" &&
                    method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                    method.implementation!!.instructions.any { it.opcode == Opcode.INVOKE_INTERFACE }
            }
            .forEach { method -> method.addInstructionsChecked(0, "return-void") }
    }
}
