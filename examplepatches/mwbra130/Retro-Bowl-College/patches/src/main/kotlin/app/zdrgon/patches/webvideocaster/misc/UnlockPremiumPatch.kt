package app.zdrgon.patches.webvideocaster.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.webvideocaster.shared.Constants.COMPATIBILITY_WEB_VIDEO_CASTER
import app.zdrgon.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Web Video Caster Premium: ad removal, ad block, bookmarks, queue and the other premium features. No real purchase is made.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEB_VIDEO_CASTER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        SetPremiumAccountFingerprint.method.apply {

            addInstructions(
                0,
                """
                    invoke-interface {v7}, Lt79;->c()Lub9;
                    move-result-object v0
                    invoke-interface {v7}, Lt79;->a()Lj89;
                    move-result-object v1
                    new-instance v2, Loc9;
                    const/4 v3, 0x0
                    const/4 v4, 0x1
                    invoke-direct {v2, v3, v3, v4, v3}, Loc9;-><init>(Ljava/lang/String;Ljava/lang/String;ZLcom/instantbits/cast/webvideo/premium/PremiumPurchase;)V
                    new-instance v5, Lr79;
                    invoke-direct {v5, v2, v0, v1, v8}, Lr79;-><init>(Lpc9;Lub9;Lj89;Ljava/lang/String;)V
                    move-object v7, v5
                """.trimIndent(),
            )

            val insns = instructions.toList()
            val valueOfIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<MethodReference>()
                ref != null && ref.definingClass == "Ljava/lang/Boolean;" && ref.name == "valueOf"
            }
            if (valueOfIndex < 0) {
                throw PatchException("Could not find the Boolean.valueOf store in the premium setter.")
            }
            val valueOf = insns[valueOfIndex] as? Instruction35c
                ?: throw PatchException("Boolean.valueOf call is not a 35c invoke.")
            val resultRegister = valueOf.registerC
            val falseMoves = insns.indices.filter { idx ->
                val insn = insns[idx]
                insn.opcode == Opcode.MOVE &&
                    (insn as? TwoRegisterInstruction)?.registerA == resultRegister
            }
            if (falseMoves.size != 1) {
                throw PatchException("Expected exactly one false assignment to the premium result register, found ${falseMoves.size}.")
            }
            replaceInstruction(falseMoves[0], "const/4 v$resultRegister, 0x1")
        }
        logger.info("Web Video Caster: premium setter now wraps every account as entitled and stores hasPremium = true.")

        PremiumManagerInitFingerprint.method.apply {
            val insns = instructions.toList()
            val falseIndex = insns.indexOfFirst { insn ->
                val ref = insn.getReference<FieldReference>()
                ref != null && ref.definingClass == "Ljava/lang/Boolean;" && ref.name == "FALSE"
            }
            if (falseIndex < 0) {
                throw PatchException("Could not find the Boolean.FALSE seed in the premium manager constructor.")
            }
            val register = (insns[falseIndex] as OneRegisterInstruction).registerA
            replaceInstruction(
                falseIndex,
                "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
            )
        }
        logger.info("Web Video Caster: hasPremium flow now starts as true.")
    }
}
