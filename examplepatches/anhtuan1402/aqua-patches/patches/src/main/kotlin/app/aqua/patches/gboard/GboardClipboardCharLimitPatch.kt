package app.aqua.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FLAG_NAME = "text_clip_item_char_limit"
private const val RUNTIME_CLASS =
    "Ldev/coloros17/gboard/extension/runtime/AquaClipboardRuntime;"

/**
 * Allows customizing Gboard's clipboard character limit (`text_clip_item_char_limit`)
 * dynamically from Aqua Settings without re-patching.
 */
@Suppress("unused")
val gboardClipboardCharLimitPatch = patch(
    name = "Clipboard Custom Character Limit",
    description = "Overrides Gboard's text_clip_item_char_limit flag using the limit configured in Aqua Settings inside Gboard.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    dependsOn(colorOs17SettingsResourcePatch)

    extendWith("extensions/coloros17-gboard.mpe")

    execute {
        var patchedCount = 0

        classDefForEach { classDef ->
            // Find the class that references the literal string "text_clip_item_char_limit".
            val flagFieldTargets = mutableSetOf<String>()
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val ins = insns[i]
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val ref = (ins as? ReferenceInstruction)?.reference as? StringReference ?: continue
                        if (ref.string != FLAG_NAME) continue

                        // Look ahead for the sput-* storing the created flag object, or direct return.
                        val limit = minOf(insns.size, i + 8)
                        for (j in i + 1 until limit) {
                            val next = insns[j]
                            if (next.opcode == Opcode.SPUT_OBJECT) {
                                val fRef = (next as? ReferenceInstruction)?.reference?.toString()
                                if (fRef != null) flagFieldTargets.add(fRef)
                                break
                            }
                        }
                    }
                }
            }

            if (flagFieldTargets.isEmpty()) return@classDefForEach

            val mutableClass = mutableClassDefBy(classDef.type)
            // Hook any Long-returning getter method that reads the flag field directly or calls Long->longValue().
            for (method in mutableClass.methods) {
                if (method.returnType != "J") continue
                val insns = method.implementation?.instructions?.toList() ?: continue
                val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_WIDE }
                if (returnIndices.isEmpty()) continue

                val referencesFlagField = insns.any { ins ->
                    ins is ReferenceInstruction && ins.reference.toString() in flagFieldTargets
                }
                if (!referencesFlagField) continue

                returnIndices.asReversed().forEach { retIdx ->
                    val reg = (insns[retIdx] as? OneRegisterInstruction)?.registerA ?: return@forEach
                    method.addInstructions(
                        retIdx,
                        """
                            invoke-static {v$reg, v${reg + 1}}, $RUNTIME_CLASS->resolveCharLimit(J)J
                            move-result-wide v$reg
                        """.trimIndent(),
                    )
                    patchedCount++
                }
            }
        }

        // Also check methods that return a boxed Long for the flag directly via `contains` of flag string.
        if (patchedCount == 0) {
            classDefForEach { classDef ->
                for (method in classDef.methods) {
                    if (method.returnType != "J") continue
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    val hasFlag = insns.any { ins ->
                        ins is ReferenceInstruction &&
                            ins.reference is StringReference &&
                            (ins.reference as StringReference).string == FLAG_NAME
                    }
                    if (!hasFlag) continue

                    val mutableClass = mutableClassDefBy(classDef.type)
                    val mutableMethod = mutableClass.methods.firstOrNull {
                        it.name == method.name &&
                            it.returnType == method.returnType &&
                            it.parameterTypes.map { p -> p.toString() } == method.parameterTypes.map { p -> p.toString() }
                    } ?: continue
                    val returnIndices = insns.indices.filter { insns[it].opcode == Opcode.RETURN_WIDE }
                    returnIndices.asReversed().forEach { retIdx ->
                        val reg = (insns[retIdx] as? OneRegisterInstruction)?.registerA ?: return@forEach
                        mutableMethod.addInstructions(
                            retIdx,
                            """
                                invoke-static {v$reg, v${reg + 1}}, $RUNTIME_CLASS->resolveCharLimit(J)J
                                move-result-wide v$reg
                            """.trimIndent(),
                        )
                        patchedCount++
                    }
                }
            }
        }

        // Also hook Gboard's standard flag getter if a class holds the static flag string directly.
        if (patchedCount == 0) {
            classDefForEach { classDef ->
                for (method in classDef.methods) {
                    if (method.returnType != "Ljava/lang/Object;" && method.returnType != "Ljava/lang/Long;") continue
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    val hasFlagAndLongValue = insns.any { ins ->
                        ins is ReferenceInstruction &&
                            ins.reference is StringReference &&
                            (ins.reference as StringReference).string == FLAG_NAME
                    } && insns.any { ins ->
                        ins is ReferenceInstruction &&
                            ins.reference is MethodReference &&
                            ins.reference.toString() == "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;"
                    }
                    if (!hasFlagAndLongValue) continue
                    // Safe no-op log marker: target uses boxed factory; avoid corrupting unknown register layout.
                }
            }
        }
    }
}
