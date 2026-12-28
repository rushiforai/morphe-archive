package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.hasResourceId
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.googlephotos.misc.bento.bentoModelBuilderFingerprint
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.findMutableMethodOf
import app.morphe.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

internal fun BytecodePatchContext.applyGmsCoreAvatar() {
    // 1. Account Avatar initialization
    HomeActivityOnCreateFingerprint.method.addInstructions(
        0,
        """
        invoke-static/range { p0 .. p0 }, Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;->install(Landroid/app/Activity;)V
        """.trimIndent(),
    )

    // 1.1 OneGoogle Blue Aura Ring for Avatar & Account Switcher
    classDefByOrNull("Lcom/google/android/libraries/onegoogle/account/disc/AccountParticleDisc;")?.let { apdClassDef ->
        val mutableApd = mutableClassDefBy(apdClassDef)

        // Hook 5-arg constructor: AccountParticleDisc(Context, AttributeSet, int, boolean, boolean)
        // Register p5 is the boolean flag for Aura Blue Ring (q).
        apdClassDef.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.toList() == listOf(
                "Landroid/content/Context;",
                "Landroid/util/AttributeSet;",
                "I",
                "Z",
                "Z",
            )
        }?.let { apdInit5 ->
            val mutableInit5 = mutableApd.findMutableMethodOf(apdInit5)
            val superIndex = mutableInit5.implementation?.instructions?.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT &&
                    (it as? ReferenceInstruction)?.reference is MethodReference &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == "<init>"
            } ?: -1
            val insertIndex = if (superIndex != -1) superIndex + 1 else 0
            mutableInit5.addInstructions(
                insertIndex,
                """
                invoke-static/range {p1 .. p1}, Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;->isBlueRingEnabled(Landroid/content/Context;)Z
                move-result p5
                """.trimIndent(),
            )
        }

        // Hook 4-arg constructor: AccountParticleDisc(Context, AttributeSet, int, boolean)
        // It calls csya.d(context) to pass z2 to the 5-arg constructor.
        // Dynamically locate csya.d(Context) from this call.
        apdClassDef.methods.firstOrNull { method ->
            method.name == "<init>" && method.parameterTypes.toList() == listOf(
                "Landroid/content/Context;",
                "Landroid/util/AttributeSet;",
                "I",
                "Z",
            )
        }?.let { apdInit4 ->
            val csyaCall = apdInit4.implementation?.instructions?.firstOrNull { instr ->
                val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
                instr.opcode == Opcode.INVOKE_STATIC &&
                    ref != null &&
                    ref.parameterTypes.toList() == listOf("Landroid/content/Context;") &&
                    ref.returnType == "Z"
            }
            val methodRef = (csyaCall as? ReferenceInstruction)?.reference as? MethodReference
            if (methodRef != null) {
                classDefByOrNull(methodRef.definingClass)?.let { csyaClassDef ->
                    val csyaMethod = csyaClassDef.methods.firstOrNull { it.name == methodRef.name }
                    if (csyaMethod != null) {
                        val mutableCsya = mutableClassDefBy(csyaClassDef).findMutableMethodOf(csyaMethod)
                        mutableCsya.addInstructions(
                            0,
                            """
                            invoke-static {p0}, Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;->isBlueRingEnabled(Landroid/content/Context;)Z
                            move-result v0
                            return v0
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }

    // OneGoogle resolves the ring separately from disc sizing. Match the two
    // empty states and the lazy style providers, without relying on obfuscated names.
    val ringModel = Fingerprint(
        parameters = listOf("I"),
        returnType = "L",
        custom = { method, owner ->
            val prefix = listOf(
                Opcode.IF_EQZ, Opcode.CONST_4, Opcode.IF_EQ, Opcode.IGET_BOOLEAN,
                Opcode.IF_EQZ, Opcode.IGET_OBJECT, Opcode.INVOKE_INTERFACE,
                Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST,
            )
            method.implementation?.instructions?.take(prefix.size)?.map { it.opcode } == prefix &&
                owner.methods.any {
                    it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/content/Context;", "Z")
                }
        },
    ).methodOrNull
    if (ringModel != null) {
        val owner = mutableClassDefBy(ringModel.definingClass)
        val constructor = owner.methods.single {
            it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/content/Context;", "Z")
        }
        constructor.addInstructions(
            0,
            """
            invoke-static/range {p1 .. p1}, Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;->isBlueRingEnabled(Landroid/content/Context;)Z
            move-result p2
            """.trimIndent(),
        )
        owner.findMutableMethodOf(ringModel).addInstructions(
            0,
            """
            invoke-static/range {p1 .. p1}, Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;->resolveRingStyle(I)I
            move-result p1
            """.trimIndent(),
        )
        Logger.getLogger("GmsCoreAvatar").info("Patched OneGoogle ring model: $ringModel")
    } else {
        Logger.getLogger("GmsCoreAvatar").warning("OneGoogle ring model not found")
    }

    // 2. Google One Bento Badge
    val aiTierResId = if (hasResourceId(ResourceType.STRING, "og_ai_tier_label_format")) {
        resourceId(ResourceType.STRING, "og_ai_tier_label_format")
    } else {
        null
    }
    val targetBentoMethod = aiTierResId?.let { bentoModelBuilderFingerprint(it).methodOrNull }
    if (targetBentoMethod != null) {
        val bentoClass = mutableClassDefBy(targetBentoMethod.definingClass)
        val bentoMethod = bentoClass.findMutableMethodOf(targetBentoMethod)
        val instructions = targetBentoMethod.implementation?.instructions?.toList()
        if (instructions != null) {
            val aiTierIdx = instructions.indexOfFirst { inst ->
                inst is NarrowLiteralInstruction && inst.narrowLiteral.toLong() == aiTierResId
            }
            if (aiTierIdx != -1) {
                var accountReg = -1
                var isG1FieldName: String? = null
                for (i in (aiTierIdx - 1) downTo maxOf(0, aiTierIdx - 40)) {
                    if (instructions[i].opcode == Opcode.IGET_BOOLEAN) {
                        accountReg = (instructions[i] as TwoRegisterInstruction).registerB
                        isG1FieldName = ((instructions[i] as? ReferenceInstruction)?.reference as? FieldReference)?.name
                        break
                    }
                }

                val stringInitIndex = ((aiTierIdx + 1) until minOf(instructions.size, aiTierIdx + 80)).firstOrNull { i ->
                    val inst = instructions[i]
                    inst.opcode == Opcode.INVOKE_DIRECT &&
                        (inst as? ReferenceInstruction)?.reference?.toString()?.contains("<init>(Ljava/lang/String;)V") == true
                }
                val valueOfIndex = stringInitIndex?.let { sIdx ->
                    ((sIdx + 1) until minOf(instructions.size, sIdx + 15)).firstOrNull { i ->
                        val inst = instructions[i]
                        inst.opcode == Opcode.INVOKE_STATIC &&
                            (inst as? ReferenceInstruction)?.reference?.toString()?.contains("Integer;->valueOf(I)Ljava/lang/Integer;") == true
                    }
                }

                if (accountReg != -1 && stringInitIndex != null && valueOfIndex != null) {
                    val stringReg = (instructions[stringInitIndex] as? FiveRegisterInstruction)?.registerD
                        ?: (instructions[stringInitIndex] as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
                    val intReg = (instructions[valueOfIndex] as? FiveRegisterInstruction)?.registerC
                        ?: (instructions[valueOfIndex] as? RegisterRangeInstruction)?.startRegister
                    var entryIndex = -1
                    for (i in stringInitIndex - 1 downTo maxOf(0, stringInitIndex - 6)) {
                        if (instructions[i].opcode == Opcode.NEW_INSTANCE) {
                            entryIndex = i
                        } else if (entryIndex != -1) {
                            break
                        }
                    }
                    val badgeReg = if (entryIndex != -1) {
                        (instructions[entryIndex] as? OneRegisterInstruction)?.registerA
                    } else {
                        null
                    }
                    val ifEqzIndex = if (badgeReg != null) {
                        ((valueOfIndex + 1) until minOf(instructions.size, valueOfIndex + 35)).firstOrNull { i ->
                            instructions[i].opcode == Opcode.IF_EQZ &&
                                (instructions[i] as? OneRegisterInstruction)?.registerA == badgeReg
                        }
                    } else {
                        null
                    }

                    if (entryIndex != -1 && badgeReg != null && stringReg != null && intReg != null && ifEqzIndex != null &&
                        badgeReg < 16 && stringReg < 16 && intReg < 16
                    ) {
                        if (isG1FieldName != null) {
                            mutableClassDefBy("Lapp/morphe/extension/shared/patches/BentoDecorationPatch;")
                                .methods.firstOrNull { it.name == "getBoundIsG1FieldName" }
                                ?.returnEarly(isG1FieldName)
                        }
                        Logger.getLogger("GmsCoreAvatar").info(
                            "Bound BentoDecorationPatch (method=${targetBentoMethod.definingClass}->${targetBentoMethod.name}, isG1Field=$isG1FieldName, badgeReg=v$badgeReg)",
                        )
                        bentoMethod.addInstructionsAtControlFlowLabel(
                            ifEqzIndex,
                            """
                            if-nez v$badgeReg, :has_bento_badge
                            invoke-static/range { v$accountReg .. v$accountReg }, Lapp/morphe/extension/shared/patches/BentoDecorationPatch;->getBadgeText(Ljava/lang/Object;)Ljava/lang/String;
                            move-result-object v$stringReg
                            if-eqz v$stringReg, :has_bento_badge
                            const/4 v$intReg, 1
                            goto :build_badge
                            :has_bento_badge
                            nop
                            """.trimIndent(),
                            ExternalLabel("build_badge", bentoMethod.getInstruction(entryIndex)),
                        )
                    }
                }
            }
        }
    }
}
