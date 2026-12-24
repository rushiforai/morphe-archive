package app.darkbyte.patches.habitkit

import app.darkbyte.patches.shared.Constants.HABITKIT_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXT = "Lapp/darkbyte/extension/habitkit/HabitKitExtension;"

private val forceActiveSubscriptionsSubPatch = patch {
    execute {
        // Force EntitlementInfo.isActive (parameter p2) to true in the constructor
        EntitlementInfoConstructorFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x1
            """,
        )

        // Force SubscriptionInfo.isActive to true right before it is stored in the constructor
        val subCtor = SubscriptionInfoConstructorFingerprint.method
        val isActiveStore = subCtor.instructions.withIndex().firstOrNull { (_, instruction) ->
            instruction.opcode == Opcode.IPUT_BOOLEAN &&
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == "Lcom/revenuecat/purchases/SubscriptionInfo;" &&
                        it.name == "isActive"
                } == true
        } ?: throw PatchException("HabitKit: SubscriptionInfo.isActive store was not found.")
        val register = (isActiveStore.value as TwoRegisterInstruction).registerA
        subCtor.addInstructions(isActiveStore.index, "const/4 v$register, 0x1")
    }
}

private val injectEntitlementMapSubPatch = patch {
    execute {
        val method = EntitlementInfosMapFingerprint.method
        val insns = method.instructions.toList()

        // Find `const-string vX, "entitlements"` (supports jumbo too)
        val entitlementsKeyIndex = insns.withIndex().firstOrNull { (_, instruction) ->
            (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                ((instruction as ReferenceInstruction).reference as? StringReference)?.string == "entitlements"
        }?.index ?: throw PatchException("HabitKit: 'entitlements' key string was not found.")

        // Find the `Lkotlin/Pair;-><init>(Object, Object)` call right after it
        val pairInit = insns.withIndex().firstOrNull { (index, instruction) ->
            index > entitlementsKeyIndex &&
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                    it.definingClass == "Lkotlin/Pair;" &&
                        it.name == "<init>" &&
                        it.parameterTypes.size == 2
                } == true
        } ?: throw PatchException("HabitKit: 'entitlements' Pair.<init> was not found.")

        val pairInvoke = pairInit.value as? FiveRegisterInstruction
            ?: throw PatchException("HabitKit: 'entitlements' Pair.<init> uses unexpected registers.")
        val mapReg = pairInvoke.registerE

        // Inject fake active entitlements directly into the inner "entitlements" map
        method.addInstructions(
            pairInit.index,
            """
                invoke-static {v$mapReg}, $EXT->injectEntitlement(Ljava/util/Map;)Ljava/util/Map;
                move-result-object v$mapReg
            """.trimIndent(),
        )
    }
}

private val injectNonSubscriptionsJsonSubPatch = patch {
    execute {
        val ctor = CustomerInfoConstructorFingerprint.method
        val insns = ctor.instructions.toList()

        // Find the `iput-object pX, p0, CustomerInfo->subscriberJSONObject` store
        val jsonStore = insns.withIndex().firstOrNull { (_, instruction) ->
            instruction.opcode == Opcode.IPUT_OBJECT &&
                ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let {
                    it.definingClass == "Lcom/revenuecat/purchases/CustomerInfo;" &&
                        it.name == "subscriberJSONObject"
                } == true
        } ?: throw PatchException("HabitKit: CustomerInfo.subscriberJSONObject store was not found.")

        val register = (jsonStore.value as TwoRegisterInstruction).registerA

        // Rewrite the register that's about to be stored, passing it through
        // the extension first so the fake non_subscriptions entry lands
        // inside the JSONObject before it's ever read downstream.
        ctor.addInstructions(
            jsonStore.index,
            """
                invoke-static {v$register}, $EXT->injectNonSubscriptionsJson(Lorg/json/JSONObject;)Lorg/json/JSONObject;
                move-result-object v$register
            """.trimIndent(),
        )
    }
}

// ─── Top-level exported patch ────────────────────────────────────────────────

@Suppress("unused")
val habitKitPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks lifetime subscription.",
    default = true,
) {
    compatibleWith(HABITKIT_COMPATIBILITY)
    extendWith("extensions/habitkit.mpe")

    dependsOn(forceActiveSubscriptionsSubPatch)
    dependsOn(injectEntitlementMapSubPatch)
    dependsOn(injectNonSubscriptionsJsonSubPatch)
}