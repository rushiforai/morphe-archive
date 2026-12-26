package app.morphe.patches.music.performance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object GlideApplyOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/bumptech/glide/GeneratedAppGlideModuleImpl;",
    returnType = "V",
    strings = listOf(
        "Memory cache screens must be greater than or equal to 0",
        "Bitmap pool screens must be greater than or equal to 0",
    ),
)

@Suppress("unused")
val optimizeMemoryAndCachePatch = patch(
    name = "Optimize memory and image cache",
    description = "Scales YouTube Music's Glide memory cache and bitmap pool screen budgets (0.5x default) " +
        "and halves the hardcoded 30 MB / 5 MB Glide bitmap pool ceiling to reduce RAM (PSS/RSS) footprint " +
        "without affecting audio quality.",
    default = true,
) {
    category("Performance")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        val method = GlideApplyOptionsFingerprint.method
        val insns = method.instructions.toList()

        // 1. Halve hardcoded Glide LruBitmapPool sizes (30000 KiB -> 15000 KiB, 5000 KiB -> 2500 KiB).
        for (i in insns.indices) {
            val insn = insns[i]
            if (insn is NarrowLiteralInstruction && insn is OneRegisterInstruction) {
                val reg = insn.registerA
                when (insn.narrowLiteral) {
                    30000 -> method.replaceInstruction(i, "const/16 v$reg, 15000")
                    5000 -> method.replaceInstruction(i, "const/16 v$reg, 2500")
                }
            }
        }

        // 2. Scale dynamic memoryCacheScreens and bitmapPoolScreens float budgets via PatchLabMusicPrefs.
        val updatedInsns = method.instructions.toList()
        val targetIputs = mutableListOf<Int>()
        for (i in updatedInsns.indices) {
            if (updatedInsns[i].opcode == Opcode.IPUT && updatedInsns[i].getReference<FieldReference>()?.type == "F") {
                val hasMulBefore = (maxOf(0, i - 5) until i).any { j ->
                    updatedInsns[j].opcode == Opcode.MUL_FLOAT_2ADDR || updatedInsns[j].opcode == Opcode.MUL_FLOAT
                }
                if (hasMulBefore) {
                    targetIputs += i
                }
            }
        }
        if (targetIputs.size < 2) {
            throw PatchException(
                "Expected at least 2 Glide screen budget float IPUTs in ${method.definingClass}->${method.name}, found ${targetIputs.size}",
            )
        }

        for (iputIdx in targetIputs.sortedDescending()) {
            val valReg = (method.instructions[iputIdx] as TwoRegisterInstruction).registerA
            method.addInstructions(
                iputIdx,
                """
                    invoke-static/range { v$valReg .. v$valReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->scaleGlideScreens(F)F
                    move-result v$valReg
                """.trimIndent(),
            )
        }

        method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->init(Landroid/content/Context;)V",
        )
    }
}
