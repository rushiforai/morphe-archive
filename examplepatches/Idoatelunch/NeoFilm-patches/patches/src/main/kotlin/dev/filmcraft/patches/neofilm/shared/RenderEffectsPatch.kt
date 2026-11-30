package dev.filmcraft.patches.neofilm.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EFFECTS_HOOK_CLASS = "Ldev/filmcraft/extension/neofilm/RenderEffectsHook;"
private const val FILTER_ENGINE_CLASS = "Lcom/zerodev/neofilm/data/film/FilmToneEngine;"
private const val FILTER_COROUTINE_CLASS = "Lcom/zerodev/neofilm/data/film/FilmToneEngine\$applyFilmFilter\$2;"

private object FilmToneEngineRenderCoroutineFingerprint : Fingerprint(
    definingClass = FILTER_COROUTINE_CLASS,
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = FILTER_ENGINE_CLASS,
            name = "applyDustAndScratches",
            parameters = listOf("Landroid/graphics/Bitmap;", "I", "J"),
            returnType = "V"
        )
    )
)

internal val renderEffectsPatch = patch {
    dependsOn(neofilmExtensionPatch)

    execute {
        // Locate the post-processing point in the fast matrix, OpenGL, and CPU render paths.
        val renderMethod = FilmToneEngineRenderCoroutineFingerprint.method
        val insns = renderMethod.implementation!!.instructions.toList()

        data class RenderBranchSite(
            val insertIndex: Int,
            val bitmapReg: Int,
            val thisReg: Int
        )

        val branchSites = mutableListOf<RenderBranchSite>()
        for (i in insns.indices) {
            val insn = insns[i]
            if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                insn is ReferenceInstruction
            ) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.definingClass == FILTER_ENGINE_CLASS &&
                    ref.name == "applyDustAndScratches"
                ) {
                    val bitmapReg = insn.registersUsed[1]
                    val nextIdx = i + 1
                    val nextInsn = insns.getOrNull(nextIdx)
                    if (nextInsn == null || nextInsn.opcode != Opcode.IGET_OBJECT || nextInsn !is TwoRegisterInstruction) {
                        throw PatchException("Unexpected instruction following applyDustAndScratches at index $i")
                    }
                    val fieldRef = (nextInsn as ReferenceInstruction).reference as? FieldReference
                    if (fieldRef?.type != "Lcom/zerodev/neofilm/data/film/CustomRecipe;" || fieldRef.definingClass != FILTER_COROUTINE_CLASS) {
                        throw PatchException("Expected captured CustomRecipe read after applyDustAndScratches at index $i, found ${fieldRef?.name}")
                    }
                    branchSites += RenderBranchSite(
                        insertIndex = nextIdx,
                        bitmapReg = bitmapReg,
                        thisReg = nextInsn.registerB
                    )
                }
            }
        }

        if (branchSites.size != 3) {
            throw PatchException("Expected 3 render branches in FilmToneEngine\$applyFilmFilter\$2, found ${branchSites.size}")
        }

        // The merge label runs whether NeoFilm applied dust or skipped it, before frame borders.
        for (site in branchSites.asReversed()) {
            val regProvider = renderMethod.getFreeRegisterProvider(
                site.insertIndex,
                2,
                site.bitmapReg,
                site.thisReg
            )
            val tsReg = regProvider.getFreeRegister4Bit()
            val seedReg = regProvider.getFreeRegister4Bit()

            renderMethod.addInstructionsAtControlFlowLabel(
                site.insertIndex,
                """
                    iget-object v$tsReg, v${site.thisReg}, $FILTER_COROUTINE_CLASS->${'$'}timestamp:Ljava/lang/Long;
                    iget v$seedReg, v${site.thisReg}, $FILTER_COROUTINE_CLASS->${'$'}grainSeed:I
                    invoke-static { v${site.bitmapReg}, v$tsReg, v$seedReg }, $EFFECTS_HOOK_CLASS->apply(Landroid/graphics/Bitmap;Ljava/lang/Long;I)V
                """
            )
        }
    }
}
