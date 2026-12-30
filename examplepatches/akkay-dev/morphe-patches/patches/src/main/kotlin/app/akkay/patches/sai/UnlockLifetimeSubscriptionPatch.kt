package app.akkay.patches.sai

import app.akkay.patches.shared.Constants.COMPATIBILITY_SAI
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val unlockLifetimeSubscriptionPatch = patch(
    name = "Unlock Lifetime Subscription",
    description = "Unlocks SAI Lifetime subscription status across all features and settings without contacting RevenueCat.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SAI)

    execute {
        // 1. Always return true for synchronous cached subscription checks.
        HasActiveSubscriptionCachedFingerprint.method.returnEarly(true)

        // 2. Dynamically resolve PremiumSubscriptionStatus and its plan enum LIFETIME field.
        val statusClass = PremiumSubscriptionStatusToStringFingerprint.originalClassDef
        val statusType = statusClass.type
        val primaryStatusCtor = statusClass.methods.first {
            it.name == "<init>" &&
                it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "Ljava/lang/Boolean;" &&
                it.parameterTypes[2].toString() == "Ljava/lang/String;"
        }
        val planEnumType = primaryStatusCtor.parameterTypes[1].toString()

        val lifetimeEnumField = Fingerprint(
            definingClass = planEnumType,
            name = "<clinit>",
            filters = listOf(
                string("LIFETIME"),
                fieldAccess(
                    definingClass = planEnumType,
                    type = planEnumType,
                    opcode = Opcode.SPUT_OBJECT,
                    location = InstructionLocation.MatchAfterWithin(5)
                )
            )
        ).instructionMatches.last().getFieldAccessed()

        // 3. Repurpose the subscription manager's reset method to emit active Lifetime status
        //    and persist has_active_subscription=true to SharedPreferences + DataStore.
        val resetMatches = SubscriptionResetStatusFingerprint.instructionMatches
        val resetMethod = SubscriptionResetStatusFingerprint.method

        val boolReg = resetMatches[0].getInstruction<OneRegisterInstruction>().registerA
        val planReg = resetMatches[1].getInstruction<OneRegisterInstruction>().registerA
        val nullReg = resetMatches[2].getInstruction<OneRegisterInstruction>().registerA
        val statusInstanceReg = resetMatches[3].getInstruction<FiveRegisterInstruction>().registerC
        val persistBoolReg = resetMatches[4].getInstruction<OneRegisterInstruction>().registerA

        resetMethod.replaceInstruction(
            resetMatches[0].index,
            "sget-object v$boolReg, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
        )
        resetMethod.replaceInstruction(
            resetMatches[1].index,
            "sget-object v$planReg, $planEnumType->${lifetimeEnumField.name}:$planEnumType"
        )
        resetMethod.replaceInstruction(
            resetMatches[3].index,
            "invoke-direct {v$statusInstanceReg, v$boolReg, v$planReg, v$nullReg}, $statusType-><init>(Ljava/lang/Boolean;${planEnumType}Ljava/lang/String;)V"
        )
        resetMethod.replaceInstruction(
            resetMatches[4].index,
            "const/4 v$persistBoolReg, 0x1"
        )

        // 4. Short-circuit both RevenueCat refresh and CustomerInfo application to invoke the
        //    repurposed Lifetime emitter directly.
        val managerType = SubscriptionApplyCustomerInfoFingerprint.originalClassDef.type
        val applyLifetimeSmali = """
            invoke-virtual {p0}, $managerType->${resetMethod.name}()V
            return-void
        """.trimIndent()

        val refreshMethod = Fingerprint(
            definingClass = managerType,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = "V",
            parameters = emptyList(),
            filters = listOf(methodCall(SubscriptionResetStatusFingerprint.originalMethod))
        ).method

        refreshMethod.addInstructions(0, applyLifetimeSmali)
        SubscriptionApplyCustomerInfoFingerprint.method.addInstructions(0, applyLifetimeSmali)
    }
}
