package app.template.patches.adguard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val HELPER_NAME = "getPaidLicense"

/** PlusManager, the only source of truth for license state.
 *  Phone build uses LK0/b;, Android TV build uses LE0/b;. */
private val PLUS_MANAGER_TYPES = listOf("LK0/b;", "LE0/b;")

/**
 * AdGuard - premium unlock.
 *
 * PlusManager is the only source of truth for license state, so this patch
 * closes every path that can produce a non-premium state:
 *
 *   1. inject a static getPaidLicense() helper into PlusManager
 *   2. getCachedPlusState()       -> returns the helper
 *   3. setPlusState(incoming)     -> overwrites the argument, so a Free/Trial
 *                                    response never reaches cache or storage
 *   4. fetchAndUpdatePlusState()  -> returns the helper (license screen)
 *   5. fetchPlusStateForPromo()   -> returns the helper (promo dialog)
 *   6. activateLicenseKey(key)    -> returns early, skips backend re-check
 *
 * Layer 6 goes through runCatching: a build without that method still
 * applies, and layers 2-5 keep the premium state. The Android TV build
 * has no layer 6 method — it skips there.
 */
@Suppress("unused")
val adGuardPremiumPatch = bytecodePatch(
    name = "Unlock AdGuard Premium",
    description = "Opens the paid features and removes the license prompts. " +
        "The app then reports a lifetime family license, so no purchase screen appears.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_ADGUARD)

    execute {
        // Guard: the helper already exists = this APK was patched before.
        // Re-applying would stack a second copy of every injected block
        // (dexlib2 appends, it does not replace), so make the patch a no-op.
        //
        // Use classDefByOrNull, never GetPlusState.classDef here: resolving a
        // fingerprint binds the class for mutation, so even this read-only
        // check would make the patcher rewrite the class and emit a different
        // dex on a second run (classes4.dex/classes5.dex shuffle) with no
        // code added. classDefByOrNull is the read-only lookup.
        val alreadyPatched = PLUS_MANAGER_TYPES.any { type ->
            classDefByOrNull(type)?.methods?.any { it.name == HELPER_NAME } == true
        }
        if (alreadyPatched) return@execute

        val paidLicenseType = PaidLicenseCtor.classDef.type
        val paidLicenseCtor = PaidLicenseCtor.method

        // Second constructor parameter is the LicenseType enum type.
        val licenseTypeClass = paidLicenseCtor.parameters[1].type

        // LicenseDuration.Lifetime is the singleton held by the only static field.
        val lifetimeField = LifetimeDuration.classDef.staticFields.first()

        val plusManagerType = GetPlusState.classDef.type
        val plusStateType = GetPlusState.method.returnType

        // -- 1. inject: PaidLicense("", Family, Lifetime, 1, 9, "") --------------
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
            addInstructions(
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

        // -- 2. getCachedPlusState ----------------------------------------------
        GetPlusState.method.addInstructions(0, returnHelper)

        // -- 3. setPlusState: replace the incoming state -------------------------
        SetPlusState.method.addInstructions(
            0,
            """
            invoke-static {}, $helper
            move-result-object p1
            """.trimIndent(),
        )

        // -- 4. fetchAndUpdatePlusState -----------------------------------------
        FetchAndUpdatePlusState.method.addInstructions(0, returnHelper)

        // -- 5. fetchPlusStateForPromo ------------------------------------------
        FetchPlusStateForPromo.method.addInstructions(0, returnHelper)

        // -- 6. activateLicenseKey (optional) -----------------------------------
        // The Android TV build has no activateLicenseKey: PlusManager exists
        // there but the method does not, and methodOrNull still throws in that
        // case. Catch it, skip the layer — layers 2-5 keep premium state.
        runCatching { ActivateLicenseKey.method }.getOrNull()?.addInstructions(0, "return-void")
    }
}
