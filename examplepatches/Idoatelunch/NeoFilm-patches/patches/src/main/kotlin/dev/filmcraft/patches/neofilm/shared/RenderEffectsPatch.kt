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

private object FilmToneEngineOpticalPostPassesCoroutineFingerprint : Fingerprint(
    definingClass = FILTER_COROUTINE_CLASS,
    name = "invokeSuspend",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = FILTER_ENGINE_CLASS,
            name = "access\$applyOpticalPostPasses",
            returnType = "Ljava/lang/Object;"
        )
    )
)

internal val renderEffectsPatch = patch {
    dependsOn(neofilmExtensionPatch)

    execute {
        // Locate the post-processing point in the fast matrix, OpenGL, and CPU render paths.
        val legacyMatch = FilmToneEngineRenderCoroutineFingerprint.matchOrNull()
        val renderMethod = legacyMatch?.method
            ?: FilmToneEngineOpticalPostPassesCoroutineFingerprint.method
        val insns = renderMethod.implementation!!.instructions.toList()

        data class RenderBranchSite(
            val insertIndex: Int,
            val bitmapReg: Int,
            val thisReg: Int
        )

        val branchSites = mutableListOf<RenderBranchSite>()
        if (legacyMatch != null) {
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
        } else {
            // NeoFilm 1.7.1+: suspend helper access$applyOpticalPostPasses precedes the merge label
            // where move-object vBitmap, vSrc populates the bitmap right before $recipe -> getFrameBorder().
            for (i in insns.indices) {
                val insn = insns[i]
                if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn is ReferenceInstruction
                ) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass == FILTER_ENGINE_CLASS &&
                        ref.name == "access\$applyOpticalPostPasses"
                    ) {
                        var recipeIdx = -1
                        var thisReg = -1
                        for (j in (i + 1)..minOf(i + 25, insns.lastIndex)) {
                            val cand = insns[j]
                            if (cand.opcode == Opcode.IGET_OBJECT && cand is TwoRegisterInstruction && cand is ReferenceInstruction) {
                                val fRef = cand.reference as? FieldReference
                                if (fRef?.type == "Lcom/zerodev/neofilm/data/film/CustomRecipe;" &&
                                    fRef.definingClass == FILTER_COROUTINE_CLASS
                                ) {
                                    val followCall = (insns.getOrNull(j + 2) as? ReferenceInstruction)?.reference as? MethodReference
                                    if (followCall?.name == "getFrameBorder") {
                                        recipeIdx = j
                                        thisReg = cand.registerB
                                        break
                                    }
                                }
                            }
                        }
                        if (recipeIdx <= 0) {
                            throw PatchException("Could not locate post-optical-pass CustomRecipe merge label after index $i")
                        }
                        val prevMove = insns[recipeIdx - 1]
                        if (prevMove.opcode !in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16) ||
                            prevMove !is TwoRegisterInstruction
                        ) {
                            throw PatchException("Expected bitmap move-object before merge label at index $recipeIdx")
                        }
                        branchSites += RenderBranchSite(
                            insertIndex = recipeIdx,
                            bitmapReg = prevMove.registerA,
                            thisReg = thisReg
                        )
                    }
                }
            }
        }

        if (branchSites.size != 3) {
            throw PatchException("Expected 3 render branches in FilmToneEngine\$applyFilmFilter\$2, found ${branchSites.size}")
        }

        // The merge label runs whether NeoFilm applied optical post-passes/dust or skipped them, before frame borders.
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
