package app.morphe.patches.zona

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object ThemePaletteFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        if (instructions == null) {
            false
        } else {
            val wideLiterals = instructions
                .filterIsInstance<WideLiteralInstruction>()
                .map { it.wideLiteral }
                .toSet()

            wideLiterals.contains(0xFF1F1F1FL) &&
                wideLiterals.contains(0xFF3E2723L) &&
                wideLiterals.contains(0xFF03DAC5L) &&
                wideLiterals.contains(0xFFCF6679L)
        }
    },
)

private const val COLOR_MAIN_BG = 0xFF1E252B
private const val COLOR_DARK_BG = 0xFF171E23
private const val COLOR_CARD_BG = 0xFF262F36
private const val COLOR_CONTAINER_BG = 0xFF2C353E
private const val COLOR_BORDER_BG = 0xFF3A4652

private sealed interface ThemeEdit {
    val index: Int
}

private data class ReplaceWideConst(
    override val index: Int,
    val register: Int,
    val argb: Long,
) : ThemeEdit

private data class InjectColorOverride(
    override val index: Int,
    val register: Int,
    val argb: Long,
) : ThemeEdit

@Suppress("unused")
val amoledThemePatch = bytecodePatch(
    name = "AMOLED theme",
    description = "Replaces dark slate app backgrounds with true black (#000000) for AMOLED displays.",
    default = false,
) {
    compatibleWith(ZONA_COMPATIBILITY)

    val pureBlackSurfacesOption = booleanOption(
        key = "pureBlackSurfaces",
        default = false,
        title = "Pure black cards & containers",
        description = "Also turn card and container surfaces pure black (#000000) instead of subtle dark gray.",
    )

    execute {
        val pureBlackSurfaces = pureBlackSurfacesOption.value ?: false
        val colorMap = mapOf(
            COLOR_MAIN_BG.toInt() to 0xFF000000L,
            COLOR_DARK_BG.toInt() to 0xFF000000L,
            COLOR_CARD_BG.toInt() to if (pureBlackSurfaces) 0xFF000000L else 0xFF0C0C0CL,
            COLOR_CONTAINER_BG.toInt() to if (pureBlackSurfaces) 0xFF000000L else 0xFF161616L,
            COLOR_BORDER_BG.toInt() to if (pureBlackSurfaces) 0xFF1A1A1AL else 0xFF222222L,
        )

        val method = ThemePaletteFingerprint.method
        val instructions = method.implementation!!.instructions.toList()

        // Find the Compose Color(long) helper called right after const-wide 0xFF1F1F1F.
        val bgLiteralIndex = instructions.indexOfFirst {
            it is WideLiteralInstruction && it.wideLiteral == 0xFF1F1F1FL
        }
        val colorFromLongRef = instructions
            .drop(bgLiteralIndex + 1)
            .firstNotNullOf { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                if (ref != null && ref.parameterTypes == listOf("J") && ref.returnType == "J") {
                    ref
                } else {
                    null
                }
            }
        val colorFromLongSig = "${colorFromLongRef.definingClass}->${colorFromLongRef.name}(J)J"

        val edits = mutableListOf<ThemeEdit>()
        val registers = IntArray(method.implementation!!.registerCount)

        for (index in instructions.indices) {
            val insn = instructions[index]
            when (insn.opcode) {
                Opcode.CONST_4,
                Opcode.CONST_16,
                Opcode.CONST,
                Opcode.CONST_HIGH16,
                -> {
                    if (insn is OneRegisterInstruction && insn is NarrowLiteralInstruction) {
                        registers[insn.registerA] = insn.narrowLiteral
                    }
                }

                Opcode.CONST_WIDE -> {
                    if (insn is WideLiteralInstruction && insn is OneRegisterInstruction && insn.wideLiteral == 0xFF1F1F1FL) {
                        edits += ReplaceWideConst(index, insn.registerA, 0xFF000000L)
                    }
                }

                Opcode.INVOKE_STATIC -> {
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.parameterTypes != listOf("I", "I", "I") || ref.returnType != "J") continue
                    if (insn !is FiveRegisterInstruction) continue

                    val r = registers[insn.registerC] and 0xFF
                    val g = registers[insn.registerD] and 0xFF
                    val b = registers[insn.registerE] and 0xFF
                    val argb = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                    val replacement = colorMap[argb] ?: continue

                    val moveResult = instructions.getOrNull(index + 1) ?: continue
                    if (moveResult.opcode == Opcode.MOVE_RESULT_WIDE && moveResult is OneRegisterInstruction) {
                        edits += InjectColorOverride(index + 2, moveResult.registerA, replacement)
                    }
                }

                else -> Unit
            }
        }

        // Apply edits in descending index order so instruction indices remain valid.
        edits.sortedByDescending { it.index }.forEach { edit ->
            when (edit) {
                is ReplaceWideConst -> {
                    val hex = "0x${edit.argb.toString(16)}L"
                    method.replaceInstruction(edit.index, "const-wide v${edit.register}, $hex")
                }

                is InjectColorOverride -> {
                    val r = edit.register
                    val hex = "0x${edit.argb.toString(16)}L"
                    method.addInstructions(
                        edit.index,
                        """
                            const-wide v$r, $hex
                            invoke-static/range {v$r .. v${r + 1}}, $colorFromLongSig
                            move-result-wide v$r
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
