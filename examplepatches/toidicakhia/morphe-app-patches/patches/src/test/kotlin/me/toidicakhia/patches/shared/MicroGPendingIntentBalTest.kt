package me.toidicakhia.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction21s
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.shared.gms.CREDENTIAL_HIDDEN_ACTIVITY_CLASSES
import me.toidicakhia.patches.shared.gms.PENDING_INTENT_BAL_HELPER_NAME
import me.toidicakhia.patches.shared.gms.PENDING_INTENT_BAL_MIN_SDK
import me.toidicakhia.patches.shared.gms.PENDING_INTENT_BAL_START_MODE
import me.toidicakhia.patches.shared.gms.createPendingIntentBalOptionsMethod
import me.toidicakhia.patches.shared.gms.patchPendingIntentBalCallsites
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MicroGPendingIntentBalTest {
    private val startIntentSender7ArgRef = ImmutableMethodReference(
        "Landroid/app/Activity;",
        "startIntentSenderForResult",
        listOf(
            "Landroid/content/IntentSender;",
            "I",
            "Landroid/content/Intent;",
            "I",
            "I",
            "I",
            "Landroid/os/Bundle;",
        ),
        "V",
    )

    private val startIntentSender6ArgRef = ImmutableMethodReference(
        "Landroid/app/Activity;",
        "startIntentSenderForResult",
        listOf(
            "Landroid/content/IntentSender;",
            "I",
            "Landroid/content/Intent;",
            "I",
            "I",
            "I",
        ),
        "V",
    )

    private fun buildSmaliMethod(
        definingClass: String,
        name: String,
        registerCount: Int,
        smaliBody: String,
    ): MutableMethod {
        val method = MutableMethod(
            ImmutableMethod(
                definingClass,
                name,
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    registerCount,
                    listOf(ImmutableInstruction10x(Opcode.NOP)),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        method.addInstructionsWithLabels(0, smaliBody)
        method.removeInstruction(method.implementation!!.instructions.lastIndex)
        return method
    }

    @Test
    fun `targets all three AndroidX Credential hidden activities and uses shared helper name`() {
        assertEquals(
            listOf(
                "Landroidx/credentials/playservices/HiddenActivity;",
                "Landroidx/credentials/playservices/controllers/identityauth/HiddenActivity;",
                "Landroidx/credentials/playservices/controllers/identitycredentials/IdentityCredentialApiHiddenActivity;",
            ),
            CREDENTIAL_HIDDEN_ACTIVITY_CLASSES,
        )
        assertEquals("microgPendingIntentBalOptions", PENDING_INTENT_BAL_HELPER_NAME)
        assertEquals(34, PENDING_INTENT_BAL_MIN_SDK)
        assertEquals(1, PENDING_INTENT_BAL_START_MODE)
    }

    @Test
    fun `helper guards API 34+, sets BAL start mode 1, merges non-null Bundle, and returns p0 on legacy API`() {
        val helper = createPendingIntentBalOptionsMethod(CREDENTIAL_HIDDEN_ACTIVITY_CLASSES.first())
        val impl = helper.implementation!!
        val insns = impl.instructions.toList()

        assertEquals(PENDING_INTENT_BAL_HELPER_NAME, helper.name)
        assertTrue(AccessFlags.PRIVATE.isSet(helper.accessFlags))
        assertTrue(AccessFlags.STATIC.isSet(helper.accessFlags))
        assertEquals(listOf("Landroid/os/Bundle;"), helper.parameterTypes.map { it.toString() })
        assertEquals("Landroid/os/Bundle;", helper.returnType)
        assertEquals(3, impl.registerCount)
        assertEquals(Opcode.RETURN_OBJECT, insns.last().opcode)
        assertTrue(insns.none { it.opcode == Opcode.NOP })

        val sdkSget = insns.firstOrNull { it.opcode == Opcode.SGET } as? ReferenceInstruction
        assertNotNull(sdkSget)
        val sdkField = sdkSget.reference as FieldReference
        assertEquals("Landroid/os/Build\$VERSION;", sdkField.definingClass)
        assertEquals("SDK_INT", sdkField.name)

        val minSdkConst = insns.firstOrNull { it.opcode == Opcode.CONST_16 } as? NarrowLiteralInstruction
        assertEquals(34, minSdkConst?.narrowLiteral)
        assertTrue(insns.any { it.opcode == Opcode.IF_LT })

        val methodCalls = insns
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .map { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" }
        assertEquals(
            listOf(
                "Landroid/app/ActivityOptions;->makeBasic()Landroid/app/ActivityOptions;",
                "Landroid/app/ActivityOptions;->setPendingIntentBackgroundActivityStartMode(I)Landroid/app/ActivityOptions;",
                "Landroid/app/ActivityOptions;->toBundle()Landroid/os/Bundle;",
                "Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V",
                "Landroid/os/Bundle;->putAll(Landroid/os/Bundle;)V",
            ),
            methodCalls,
        )

        val modeIdx = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name ==
                "setPendingIntentBackgroundActivityStartMode"
        }
        assertEquals(1, (insns[modeIdx - 1] as NarrowLiteralInstruction).narrowLiteral)

        val nullCheck = insns.firstOrNull { it.opcode == Opcode.IF_EQZ } as? OneRegisterInstruction
        assertNotNull(nullCheck)
        assertEquals(2, nullCheck.registerA) // p0 == v2

        val newBundle = insns.firstOrNull { it.opcode == Opcode.NEW_INSTANCE } as? ReferenceInstruction
        assertNotNull(newBundle)
        assertEquals("Landroid/os/Bundle;", (newBundle.reference as TypeReference).type)
        assertEquals(1, (newBundle as OneRegisterInstruction).registerA)

        val bundleInit = insns.first {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "<init>"
        } as FiveRegisterInstruction
        assertEquals(1, bundleInit.registerC) // v1
        assertEquals(2, bundleInit.registerD) // p0

        val putAll = insns.first {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "putAll"
        } as FiveRegisterInstruction
        assertEquals(1, putAll.registerC) // v1
        assertEquals(0, putAll.registerD) // v0

        val returnRegs = insns
            .filter { it.opcode == Opcode.RETURN_OBJECT }
            .map { (it as OneRegisterInstruction).registerA }
        assertEquals(listOf(1, 0, 2), returnRegs) // merged v1, null-input v0, legacy p0
    }

    @Test
    fun `callsite patcher emits invoke-static-range for low v8 and high v20 registers and restores reused zero`() {
        val cls = CREDENTIAL_HIDDEN_ACTIVITY_CLASSES[1]

        // Case 1: v1..v8 (optionsReg = 8) followed by return-void -> no restore
        val lowRegMethod = MutableMethod(
            ImmutableMethod(
                cls,
                "onCreate",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    10,
                    listOf(
                        ImmutableInstruction11n(Opcode.CONST_4, 8, 0),
                        ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 1, 8, startIntentSender7ArgRef),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        assertEquals(1, patchPendingIntentBalCallsites(lowRegMethod, cls))
        val lowInsns = lowRegMethod.implementation!!.instructions.toList()
        assertEquals(5, lowInsns.size)
        assertEquals(Opcode.CONST_4, lowInsns[0].opcode)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, lowInsns[1].opcode)
        val lowInvoke = lowInsns[1] as RegisterRangeInstruction
        assertEquals(8, lowInvoke.startRegister)
        assertEquals(1, lowInvoke.registerCount)
        val lowHelperRef = (lowInsns[1] as ReferenceInstruction).reference as MethodReference
        assertEquals(cls, lowHelperRef.definingClass)
        assertEquals(PENDING_INTENT_BAL_HELPER_NAME, lowHelperRef.name)
        assertEquals(listOf("Landroid/os/Bundle;"), lowHelperRef.parameterTypes.map { it.toString() })
        assertEquals("Landroid/os/Bundle;", lowHelperRef.returnType)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, lowInsns[2].opcode)
        assertEquals(8, (lowInsns[2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.INVOKE_VIRTUAL_RANGE, lowInsns[3].opcode)
        assertEquals(Opcode.RETURN_VOID, lowInsns[4].opcode)

        // Case 2: v13..v20 (optionsReg = 20 >= 16) followed by non-return -> restores 0 via const/16
        val highRegMethod = MutableMethod(
            ImmutableMethod(
                cls,
                "onCreateHighReg",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    24,
                    listOf(
                        ImmutableInstruction21s(Opcode.CONST_16, 20, 0),
                        ImmutableInstruction3rc(Opcode.INVOKE_SUPER_RANGE, 13, 8, startIntentSender7ArgRef),
                        ImmutableInstruction10x(Opcode.NOP),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        assertEquals(1, patchPendingIntentBalCallsites(highRegMethod, cls))
        val highInsns = highRegMethod.implementation!!.instructions.toList()
        assertEquals(7, highInsns.size)
        assertEquals(Opcode.INVOKE_STATIC_RANGE, highInsns[1].opcode)
        val highInvoke = highInsns[1] as RegisterRangeInstruction
        assertEquals(20, highInvoke.startRegister)
        assertEquals(1, highInvoke.registerCount)
        assertEquals(Opcode.MOVE_RESULT_OBJECT, highInsns[2].opcode)
        assertEquals(20, (highInsns[2] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.INVOKE_SUPER_RANGE, highInsns[3].opcode)
        assertEquals(Opcode.CONST_16, highInsns[4].opcode)
        assertEquals(20, (highInsns[4] as OneRegisterInstruction).registerA)
        assertEquals(0, (highInsns[4] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.NOP, highInsns[5].opcode)
        assertEquals(Opcode.RETURN_VOID, highInsns[6].opcode)
    }

    @Test
    fun `shouldRestoreZeroAfterCall stops at label and branch basic-block boundaries`() {
        val cls = CREDENTIAL_HIDDEN_ACTIVITY_CLASSES.last()

        // Branch target label between const/4 v8, 0x0 and call -> must NOT restore zero
        val labelBetweenMethod = buildSmaliMethod(
            cls,
            "withLabelBoundary",
            10,
            """
            if-eqz v0, :merge
            const/4 v8, 0x0
            :merge
            nop
            invoke-virtual/range {v1 .. v8}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V
            nop
            return-void
            """.trimIndent(),
        )
        assertEquals(1, patchPendingIntentBalCallsites(labelBetweenMethod, cls))
        val labelBetweenInsns = labelBetweenMethod.implementation!!.instructions.toList()
        val labelBetweenCallIdx = labelBetweenInsns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        assertEquals(Opcode.NOP, labelBetweenInsns[labelBetweenCallIdx + 1].opcode)

        // Branch target label directly on call -> must NOT restore zero
        val labelOnCallMethod = buildSmaliMethod(
            cls,
            "withLabelOnCall",
            10,
            """
            const/4 v8, 0x0
            if-eqz v0, :call
            const/4 v8, 0x0
            :call
            invoke-virtual/range {v1 .. v8}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V
            nop
            return-void
            """.trimIndent(),
        )
        assertEquals(1, patchPendingIntentBalCallsites(labelOnCallMethod, cls))
        val labelOnCallInsns = labelOnCallMethod.implementation!!.instructions.toList()
        val labelOnCallIdx = labelOnCallInsns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        assertEquals(Opcode.NOP, labelOnCallInsns[labelOnCallIdx + 1].opcode)

        // Branch opcode between const/4 v8, 0x0 and call -> must NOT restore zero
        val branchBetweenMethod = buildSmaliMethod(
            cls,
            "withBranchBetween",
            10,
            """
            const/4 v8, 0x0
            if-eqz v0, :exit
            nop
            invoke-virtual/range {v1 .. v8}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V
            nop
            :exit
            return-void
            """.trimIndent(),
        )
        assertEquals(1, patchPendingIntentBalCallsites(branchBetweenMethod, cls))
        val branchBetweenInsns = branchBetweenMethod.implementation!!.instructions.toList()
        val branchBetweenCallIdx = branchBetweenInsns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        assertEquals(Opcode.NOP, branchBetweenInsns[branchBetweenCallIdx + 1].opcode)

        // Label on const/4 v8, 0x0 itself in same block -> DOES restore zero via const/4
        val sameBlockMethod = buildSmaliMethod(
            cls,
            "sameBasicBlock",
            10,
            """
            if-eqz v0, :start
            nop
            :start
            const/4 v8, 0x0
            invoke-virtual/range {v1 .. v8}, Landroid/app/Activity;->startIntentSenderForResult(Landroid/content/IntentSender;ILandroid/content/Intent;IIILandroid/os/Bundle;)V
            nop
            return-void
            """.trimIndent(),
        )
        assertEquals(1, patchPendingIntentBalCallsites(sameBlockMethod, cls))
        val sameBlockInsns = sameBlockMethod.implementation!!.instructions.toList()
        val sameBlockCallIdx = sameBlockInsns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        assertEquals(Opcode.CONST_4, sameBlockInsns[sameBlockCallIdx + 1].opcode)
        assertEquals(8, (sameBlockInsns[sameBlockCallIdx + 1] as OneRegisterInstruction).registerA)
        assertEquals(0, (sameBlockInsns[sameBlockCallIdx + 1] as NarrowLiteralInstruction).narrowLiteral)
    }

    @Test
    fun `ignores non-matching startIntentSenderForResult overloads and unrelated calls`() {
        val cls = CREDENTIAL_HIDDEN_ACTIVITY_CLASSES.first()
        val otherMethodRef = ImmutableMethodReference(
            "Landroid/app/Activity;",
            "startActivityForResult",
            listOf(
                "Landroid/content/IntentSender;",
                "I",
                "Landroid/content/Intent;",
                "I",
                "I",
                "I",
                "Landroid/os/Bundle;",
            ),
            "V",
        )
        val method = MutableMethod(
            ImmutableMethod(
                cls,
                "nonMatching",
                emptyList(),
                "V",
                AccessFlags.PUBLIC.value,
                emptySet(),
                emptySet(),
                ImmutableMethodImplementation(
                    12,
                    listOf(
                        ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 1, 7, startIntentSender6ArgRef),
                        ImmutableInstruction3rc(Opcode.INVOKE_VIRTUAL_RANGE, 1, 8, otherMethodRef),
                        ImmutableInstruction10x(Opcode.RETURN_VOID),
                    ),
                    emptyList(),
                    emptyList(),
                ),
            ),
        )
        assertEquals(0, patchPendingIntentBalCallsites(method, cls))
        assertEquals(3, method.implementation!!.instructions.size)
    }
}
