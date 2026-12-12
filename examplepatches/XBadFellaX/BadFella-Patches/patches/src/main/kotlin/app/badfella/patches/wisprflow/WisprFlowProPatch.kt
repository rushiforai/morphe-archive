package app.badfella.patches.wisprflow

import app.badfella.patches.wisprflow.Constants.COMPATIBILITY_WISPR_FLOW
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val PLAN_OVERRIDE_CLASS = "Lcom/wispr/payment/repository/PlanStateOverrideSourceKt;"
private const val PLAN_STATE_HIDDEN = "Lcom/wispr/payment/repository/PlanState\$PlanHidden;"
private const val PLAN_STATE_LOADED = "Lcom/wispr/payment/repository/PlanState\$PlanLoaded;"
private const val PLAN_ENUM = "Lcom/wispr/payment/repository/Plan;"
private const val SUBSCRIPTION_STORE = "Lcom/wispr/payment/model/SubscriptionStore;"

internal object PlanWithOverrideFingerprint : Fingerprint(
    definingClass = PLAN_OVERRIDE_CLASS,
    name = "withOverride",
    returnType = "Lcom/wispr/payment/repository/PlanState;",
    parameters = listOf(
        "Lcom/wispr/payment/repository/PlanState;",
        PLAN_STATE_LOADED,
    ),
)

/**
 * Makes Wispr Flow report an active Pro subscription across plan/account UI and repositories.
 */
@Suppress("unused")
val wisprFlowProPatch = bytecodePatch(
    name = "Unlock Pro status",
    description = "Makes Wispr Flow report an active Pro subscription.",
) {
    compatibleWith(COMPATIBILITY_WISPR_FLOW)

    execute {
        val method = PlanWithOverrideFingerprint.method
        val cls = PlanWithOverrideFingerprint.classDef

        val body = MutableMethodImplementation(18)
        val ctorRef = ImmutableMethodReference(
            PLAN_STATE_LOADED,
            "<init>",
            listOf(
                "Ljava/lang/String;", "Z", "Z", "Z", "Z",
                "Ljava/lang/String;", "Ljava/lang/Long;", "Ljava/lang/String;",
                PLAN_ENUM, "Z", "Z", "Ljava/lang/Long;",
                SUBSCRIPTION_STORE, "Ljava/lang/Boolean;", "Z",
            ),
            "V",
        )
        // p0 = v16 (PlanState), p1 = v17 (PlanState$PlanLoaded).
        body.addInstruction(BuilderInstruction22x(Opcode.MOVE_OBJECT_FROM16, 0, 16))
        body.addInstruction(BuilderInstruction22c(Opcode.INSTANCE_OF, 0, 0, ImmutableTypeReference(PLAN_STATE_HIDDEN)))
        val branchIdx = 2
        body.addInstruction(BuilderInstruction10x(Opcode.NOP)) // replaced with IF_NEZ -> hiddenIdx
        body.addInstruction(BuilderInstruction21c(Opcode.NEW_INSTANCE, 0, ImmutableTypeReference(PLAN_STATE_LOADED)))
        body.addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 1, ImmutableStringReference("Pro"))) // plan
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 2, 0)) // isEnterprise = false
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 3, 1)) // isProOrProTrial = true
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 4, 1)) // isPro = true
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 5, 0)) // isBasic = false
        body.addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 6, ImmutableStringReference("revenuecat"))) // subscriptionSource
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 7, 0)) // renewsAtEpochSeconds = null
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 8, 0)) // tier = null
        body.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 9, ImmutableFieldReference(PLAN_ENUM, "ProYearly", PLAN_ENUM)))
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 10, 0)) // isTrialing = false
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 11, 1)) // hasActiveStatus = true
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 12, 0)) // trialEndsAtEpochSeconds = null
        body.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 13, ImmutableFieldReference(SUBSCRIPTION_STORE, "Play", SUBSCRIPTION_STORE)))
        body.addInstruction(BuilderInstruction21c(Opcode.SGET_OBJECT, 14, ImmutableFieldReference("Ljava/lang/Boolean;", "FALSE", "Ljava/lang/Boolean;")))
        body.addInstruction(BuilderInstruction11n(Opcode.CONST_4, 15, 0)) // isStudent = false
        body.addInstruction(BuilderInstruction3rc(Opcode.INVOKE_DIRECT_RANGE, 0, 16, ctorRef))
        body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
        val hiddenIdx = 21
        body.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 16))
        body.replaceInstruction(branchIdx, BuilderInstruction21t(Opcode.IF_NEZ, 0, body.newLabelForIndex(hiddenIdx)))

        val mutableCls = mutableClassDefBy(cls.type)
        mutableCls.methods.remove(method)
        mutableCls.methods.add(
            MutableMethod(
                ImmutableMethod(
                    method.definingClass, method.name, method.parameters, method.returnType,
                    method.accessFlags, method.annotations, method.hiddenApiRestrictions, body,
                ),
            ),
        )
    }
}
