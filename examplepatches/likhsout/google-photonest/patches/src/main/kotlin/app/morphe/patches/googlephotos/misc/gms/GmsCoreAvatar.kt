package app.morphe.patches.googlephotos.misc.gms

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.resource.*
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.googlephotos.misc.bento.bentoModelBuilderFingerprint
import app.morphe.util.*
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import java.util.logging.Logger

private const val AVATAR_HELPER = "Lapp/morphe/extension/shared/patches/GooglePhotosAccountAvatar;"
private const val BENTO_HELPER = "Lapp/morphe/extension/shared/patches/BentoDecorationPatch;"

internal fun BytecodePatchContext.applyGmsCoreAvatar() {
    HomeActivityOnCreateFingerprint.method.addInstructions(0, "invoke-static/range { p0 .. p0 }, $AVATAR_HELPER->install(Landroid/app/Activity;)V")

    // 1.1 OneGoogle Blue Aura Ring
    classDefByOrNull("Lcom/google/android/libraries/onegoogle/account/disc/AccountParticleDisc;")?.let { apd ->
        val mApd = mutableClassDefBy(apd)
        apd.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I", "Z", "Z")
        }?.let { init5 ->
            val mInit5 = mApd.findMutableMethodOf(init5)
            val superIdx = mInit5.implementation?.instructions?.indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT && it.getReference<MethodReference>()?.name == "<init>"
            } ?: -1
            mInit5.addInstructions(
                if (superIdx != -1) superIdx + 1 else 0,
                "invoke-static/range {p1 .. p1}, $AVATAR_HELPER->isBlueRingEnabled(Landroid/content/Context;)Z\nmove-result p5",
            )
        }
        apd.methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.toList() == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I", "Z")
        }?.let { init4 ->
            val csyaRef = init4.implementation?.instructions?.firstOrNull { ins ->
                ins.opcode == Opcode.INVOKE_STATIC && ins.getReference<MethodReference>()?.let {
                    it.parameterTypes.toList() == listOf("Landroid/content/Context;") && it.returnType == "Z"
                } == true
            }?.getReference<MethodReference>() ?: return@let
            classDefByOrNull(csyaRef.definingClass)?.methods?.firstOrNull { it.name == csyaRef.name }?.let { csyaM ->
                mutableClassDefBy(csyaRef.definingClass).findMutableMethodOf(csyaM).addInstructions(
                    0,
                    "invoke-static {p0}, $AVATAR_HELPER->isBlueRingEnabled(Landroid/content/Context;)Z\nmove-result v0\nreturn v0",
                )
            }
        }
    }

    // 2. Google One Bento Badge
    val aiTierResId = if (hasResourceId(ResourceType.STRING, "og_ai_tier_label_format")) resourceId(ResourceType.STRING, "og_ai_tier_label_format") else null
    val bentoTarget = aiTierResId?.let { bentoModelBuilderFingerprint(it).methodOrNull } ?: return
    val insns = bentoTarget.implementation?.instructions?.toList() ?: return
    val aiIdx = insns.indexOfFirst { it is NarrowLiteralInstruction && it.narrowLiteral.toLong() == aiTierResId }
    if (aiIdx == -1) return

    var accountReg = -1
    var isG1FieldName: String? = null
    for (i in (aiIdx - 1) downTo maxOf(0, aiIdx - 40)) {
        if (insns[i].opcode == Opcode.IGET_BOOLEAN) {
            accountReg = (insns[i] as TwoRegisterInstruction).registerB
            isG1FieldName = insns[i].getReference<FieldReference>()?.name
            break
        }
    }
    val strInitIdx = ((aiIdx + 1) until minOf(insns.size, aiIdx + 80)).firstOrNull {
        insns[it].opcode == Opcode.INVOKE_DIRECT && insns[it].getReference<MethodReference>()?.toString()?.contains("<init>(Ljava/lang/String;)V") == true
    } ?: return
    val valueOfIdx = ((strInitIdx + 1) until minOf(insns.size, strInitIdx + 15)).firstOrNull {
        insns[it].opcode == Opcode.INVOKE_STATIC && insns[it].getReference<MethodReference>()?.toString()?.contains("Integer;->valueOf(I)Ljava/lang/Integer;") == true
    } ?: return

    val strReg = (insns[strInitIdx] as? FiveRegisterInstruction)?.registerD ?: (insns[strInitIdx] as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
    val intReg = (insns[valueOfIdx] as? FiveRegisterInstruction)?.registerC ?: (insns[valueOfIdx] as? RegisterRangeInstruction)?.startRegister
    var entryIdx = -1
    for (i in strInitIdx - 1 downTo maxOf(0, strInitIdx - 6)) {
        if (insns[i].opcode == Opcode.NEW_INSTANCE) entryIdx = i else if (entryIdx != -1) break
    }
    val badgeReg = (insns.getOrNull(entryIdx) as? OneRegisterInstruction)?.registerA
    val ifEqzIdx = badgeReg?.let { br ->
        ((valueOfIdx + 1) until minOf(insns.size, valueOfIdx + 35)).firstOrNull {
            insns[it].opcode == Opcode.IF_EQZ && (insns[it] as? OneRegisterInstruction)?.registerA == br
        }
    }

    if (accountReg != -1 && entryIdx != -1 && badgeReg != null && strReg != null && intReg != null && ifEqzIdx != null &&
        badgeReg < 16 && strReg < 16 && intReg < 16
    ) {
        if (isG1FieldName != null) mutableClassDefBy(BENTO_HELPER).methods.firstOrNull { it.name == "getBoundIsG1FieldName" }?.returnEarly(isG1FieldName)
        Logger.getLogger("GmsCoreAvatar").info("Bound BentoDecorationPatch (method=${bentoTarget.definingClass}->${bentoTarget.name}, isG1Field=$isG1FieldName, badgeReg=v$badgeReg)")
        val mBento = mutableClassDefBy(bentoTarget.definingClass).findMutableMethodOf(bentoTarget)
        mBento.addInstructionsAtControlFlowLabel(
            ifEqzIdx,
            """
                if-nez v$badgeReg, :has_bento_badge
                invoke-static/range { v$accountReg .. v$accountReg }, $BENTO_HELPER->getBadgeText(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object v$strReg
                if-eqz v$strReg, :has_bento_badge
                const/4 v$intReg, 1
                goto :build_badge
                :has_bento_badge
                nop
            """.trimIndent(),
            ExternalLabel("build_badge", mBento.getInstruction(entryIdx)),
        )
    }
}
