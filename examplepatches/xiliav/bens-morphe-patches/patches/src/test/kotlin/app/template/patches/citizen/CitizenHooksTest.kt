package app.template.patches.citizen

import app.morphe.patcher.Fingerprint
import app.template.patches.shared.Constants.CITIZEN_COMPATIBILITY
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import org.junit.Assert.*
import org.junit.Test

/** Minimal instruction fixtures for the signatures observed in Citizen 0.1323.0. */
class CitizenHooksTest {
    @Test
    fun `Citizen declares a concrete version for the Manager picker`() {
        assertEquals(listOf("0.1323.0"), CITIZEN_COMPATIBILITY.targets.map { it.version })
        assertTrue(CITIZEN_COMPATIBILITY.supports("0.1323.0", 1157L))
        assertFalse(CITIZEN_COMPATIBILITY.supports("0.9999.0", 9999L))
    }

    private fun classDef(method: ImmutableMethod, withOwner: Boolean = true) = ImmutableClassDef(
        method.definingClass, AccessFlags.PUBLIC.value, "Ljava/lang/Object;",
        null, null, null, listOf(
            ImmutableField(method.definingClass, "owner",
                "Lsp0n/citizen/social/safetynetwork/FamilyPlanBenefitActivity;",
                AccessFlags.FINAL.value, null, null, null)
        ).takeIf { withOwner }.orEmpty(), listOf(method)
    )

    private fun helper(
        purchase: Boolean,
        withPaywallCall: Boolean = true,
        booleanType: String = "Z",
        renamed: Boolean = false
    ): ImmutableMethod {
        val parameters = if (purchase) listOf(
            "Landroid/content/Context;", booleanType,
            "Lsp0n/citizen/data/variablesettings/VariableSettingsRepository;",
            "Lsp0n/citizen/analytics/premium/purchase/PurchaseAnalyticsApi\$ProtectPaywallOrigin;"
        ) else listOf(
            "Lsp0n/citizen/data/variablesettings/VariableSettingsRepository;",
            "Lsp0n/citizen/data/store/PreferenceStorage;",
            (if (renamed) "LfutureDependency;" else "Lwo;"), booleanType,
            (if (renamed) "LfutureCallback;" else "Lg57;"),
            "Lsp0n/citizen/premium/purchase/ui/ProtectFabOrigin;"
        )
        return ImmutableMethod(
            if (renamed) "LfutureHelper;" else if (purchase) "Lhyd;" else "Lgyd;",
            if (renamed) "renamedMethod" else "a",
            parameters.map { ImmutableMethodParameter(it, null, null) },
            if (purchase) "Landroid/content/Intent;" else "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            MutableMethodImplementation(if (purchase) 6 else 7).apply {
                if (withPaywallCall) addInstruction(BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, 4, 0, 1, 2, 3, 0,
                    ImmutableMethodReference(
                        "Lsp0n/citizen/paywall/superwall/MultimonthPaywallActivity\$a;", "a",
                        listOf("Landroid/content/Context;", "Ljava/lang/String;",
                            "Lsp0n/citizen/paywall/superwall/PlusFeature;", "I"),
                        "Landroid/content/Intent;"
                    )
                ))
                if (purchase) {
                    addInstruction(BuilderInstruction11n(Opcode.CONST_4, 0, 0))
                    addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
                } else {
                    addInstruction(BuilderInstruction10x(Opcode.RETURN_VOID))
                }
            }
        )
    }

    private fun familyCollector(
        continuation: String = "Lw04;",
        fields: List<String> = listOf("a", "b", "c"),
        renamed: Boolean = false
    ) = ImmutableMethod(
        if (renamed) "LfutureCollector;" else
            "Lsp0n/citizen/social/safetynetwork/FamilyPlanBenefitActivity\$a\$a\$a;", "emit",
        listOf("Ljava/lang/Object;", continuation).map { ImmutableMethodParameter(it, null, null) },
        "Ljava/lang/Object;", AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null,
        MutableMethodImplementation(4).apply {
            for (field in fields) addInstruction(BuilderInstruction22c(
                Opcode.IGET_BOOLEAN, 0, 2,
                ImmutableFieldReference("Lsp0n/citizen/social/safetynetwork/e\$b\$a;", field, "Z")
            ))
        }
    )

    private fun assertMatch(fingerprint: Fingerprint, method: ImmutableMethod, expected: Boolean) {
        fingerprint.clearMatch()
        try {
            val match = fingerprint.matchOrNull(method, classDef(method))
            if (expected) assertNotNull(method.toString(), match) else assertNull(method.toString(), match)
        } finally {
            fingerprint.clearMatch()
        }
    }

    @Test
    fun `helpers match the current signatures and reject a boxed boolean descriptor`() {
        for (purchase in listOf(true, false)) {
            val fingerprint = if (purchase) PurchasePremiumHelperFingerprint else ProtectFabHelperFingerprint
            assertMatch(fingerprint, helper(purchase), true)
            assertMatch(fingerprint, helper(purchase, renamed = true), true)
            assertMatch(fingerprint, helper(purchase, booleanType = "Ljava/lang/Boolean;"), false)
        }
    }

    @Test
    fun `historical Citizen signatures tolerate observed R8 renames`() {
        // Archived signatures from 0.1318.0, 0.1319.0, 0.1320.0 and 0.1321.1.
        val releases = listOf(
            listOf("Lbfd;", "Lafd;", "Lzn;", "Lk27;", "Lyx3;"),
            listOf("Lhcd;", "Lgcd;", "Lbo;", "Lf17;", "Lxx3;"),
            listOf("Ljfd;", "Lifd;", "Lao;", "Ld17;", "Lhx3;"),
            listOf("Lthd;", "Lshd;", "Lzn;", "Lx17;", "Lzx3;")
        )
        for (release in releases) {
            for (purchase in listOf(true, false)) {
                val original = helper(purchase)
                val parameters = original.parameterTypes.mapIndexed { index, type ->
                    when {
                        !purchase && index == 2 -> release[2]
                        !purchase && index == 4 -> release[3]
                        else -> type.toString()
                    }
                }
                val method = ImmutableMethod(
                    release[if (purchase) 0 else 1], original.name,
                    parameters.map { ImmutableMethodParameter(it, null, null) },
                    original.returnType, original.accessFlags,
                    null, null, original.implementation
                )
                assertMatch(
                    if (purchase) PurchasePremiumHelperFingerprint else ProtectFabHelperFingerprint,
                    method, true
                )
            }
            assertMatch(FamilyPlanBenefitFlowCollectorFingerprint, familyCollector(release[4]), true)
        }
    }

    @Test
    fun `obfuscated helper classes require the paywall method call anchor`() {
        assertMatch(PurchasePremiumHelperFingerprint, helper(true, withPaywallCall = false), false)
        assertMatch(ProtectFabHelperFingerprint, helper(false, withPaywallCall = false), false)
    }

    @Test
    fun `family collector rejects a class without its owning activity field`() {
        val fingerprint = FamilyPlanBenefitFlowCollectorFingerprint
        val method = familyCollector()
        fingerprint.clearMatch()
        try {
            assertNull(fingerprint.matchOrNull(method, classDef(method, withOwner = false)))
        } finally {
            fingerprint.clearMatch()
        }
    }

    @Test
    fun `family collector accepts renamed continuations and selects only the entitlement read`() {
        val method = familyCollector()
        val fingerprint = FamilyPlanBenefitFlowCollectorFingerprint
        fingerprint.clearMatch()
        try {
            val match = fingerprint.matchOrNull(method, classDef(method))
            assertNotNull(match)
            assertEquals(1, match!!.instructionMatches.single().index)
        } finally {
            fingerprint.clearMatch()
        }
        assertMatch(fingerprint, familyCollector("LfutureContinuation;", renamed = true), true)
        for (invalidContinuation in listOf("I", "Z")) {
            assertMatch(fingerprint, familyCollector(invalidContinuation), false)
        }
        assertMatch(fingerprint, familyCollector(fields = listOf("a", "c")), false)
    }
}
