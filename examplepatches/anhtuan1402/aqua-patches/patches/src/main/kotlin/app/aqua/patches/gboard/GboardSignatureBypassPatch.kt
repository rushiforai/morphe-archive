package app.aqua.patches.gboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ARRAYS_EQUALS_DESCRIPTOR = "Ljava/util/Arrays;->equals([B[B)Z"
private const val MAX_CONST_4_REGISTER = 15
private val TARGET_PARAMS = listOf("Landroid/content/Context;", "Ljava/lang/String;")
private val TARGET_ACCESS_FLAGS = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

/**
 * Forces Gboard's internal signature whitelist verification to always return true.
 * Uses structural matching instead of version-pinned obfuscated class names so it works
 * across Gboard releases (including 18.8.3 where the class is `Lslk;`).
 */
@Suppress("unused")
val gboardSignatureBypassPatch = patch(
    name = "Gboard Signature Bypass",
    description = "Bypasses Gboard's internal APK signature whitelist check so renamed or re-signed builds work properly.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        val matches = mutableListOf<MutableMethod>()

        classDefForEach { classDef ->
            val siblingDigestMethods = classDef.methods
                .filter { m ->
                    m.returnType == "[B" &&
                        m.parameterTypes.map { it.toString() } == TARGET_PARAMS
                }
                .map { "${it.definingClass}->${it.name}(Landroid/content/Context;Ljava/lang/String;)[B" }
                .toSet()

            if (siblingDigestMethods.isEmpty()) return@classDefForEach

            for (method in classDef.methods) {
                if (method.accessFlags != TARGET_ACCESS_FLAGS) continue
                if (method.returnType != "Z") continue
                if (method.parameterTypes.map { it.toString() } != TARGET_PARAMS) continue

                val instructions = method.implementation?.instructions ?: continue
                val callsArraysEquals = instructions.any { ins ->
                    ins is ReferenceInstruction &&
                        ins.reference is MethodReference &&
                        ins.reference.toString() == ARRAYS_EQUALS_DESCRIPTOR
                }
                if (!callsArraysEquals) continue

                val callsSiblingDigest = instructions.any { ins ->
                    ins is ReferenceInstruction &&
                        ins.reference is MethodReference &&
                        ins.reference.toString() in siblingDigestMethods
                }
                if (!callsSiblingDigest) continue

                val hasReturn = instructions.any { it.opcode == Opcode.RETURN }
                if (!hasReturn) continue

                val mutableClass = mutableClassDefBy(classDef.type)
                val mutableMethod = mutableClass.methods.firstOrNull {
                    it.name == method.name &&
                        it.returnType == method.returnType &&
                        it.parameterTypes.map { p -> p.toString() } == method.parameterTypes.map { p -> p.toString() }
                } ?: continue
                matches.add(mutableMethod)
            }
        }

        if (matches.isEmpty()) {
            error("Could not find Gboard signature whitelist check method in target APK.")
        }

        matches.forEach { method ->
            val instructions = method.implementation?.instructions ?: return@forEach
            val returnIndices = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN }
            returnIndices.asReversed().forEach { returnIndex ->
                val reg = (instructions[returnIndex] as? OneRegisterInstruction)?.registerA ?: return@forEach
                if (reg <= MAX_CONST_4_REGISTER) {
                    method.replaceInstruction(returnIndex, "const/4 v$reg, 0x1")
                    method.addInstruction(returnIndex + 1, "return v$reg")
                }
            }
        }
    }
}
