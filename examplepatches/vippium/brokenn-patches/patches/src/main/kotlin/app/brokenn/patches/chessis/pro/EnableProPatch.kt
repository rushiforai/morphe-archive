package app.brokenn.patches.chessis.pro

import app.brokenn.patches.chessis.shared.Constants.COMPATIBILITY_CHESSIS
import app.brokenn.patches.chessis.shared.Constants.NOTICE_KEY
import app.brokenn.patches.chessis.shared.Constants.PAYWALL_EVENT
import app.brokenn.patches.chessis.shared.Constants.PAYWALL_FEATURE_ARG
import app.brokenn.patches.chessis.shared.Constants.PRO_KEY
import app.brokenn.patches.chessis.shared.Constants.SUBSCRIPTION_KEY
import app.brokenn.patches.shared.instrs
import app.brokenn.patches.shared.referenceText
import app.brokenn.patches.shared.stringConstants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22b
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

@Suppress("unused")
val enableProPatch = bytecodePatch(
    name = "Enable Pro",
    description = "Unlocks the Pro membership and every feature gated behind it."
) {
    compatibleWith(COMPATIBILITY_CHESSIS)

    execute {
        val gates = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (method.returnType != "Z") return@forEach
                if (method.parameterTypes.size != 1) return@forEach
                if (method.parameterTypes[0] != "Landroid/content/Context;") return@forEach

                val keys = method.stringConstants()
                if (PRO_KEY in keys || SUBSCRIPTION_KEY in keys) gates.add(classDef to method.name)
            }
        }

        if (gates.size != 2) {
            throw PatchException("Expected the pro and subscription getters, found ${gates.size}")
        }

        for ((classDef, name) in gates) {
            mutableClassDefBy(classDef).methods
                .filter { it.name == name && it.returnType == "Z" }
                .forEach { it.addInstructions(0, RETURN_TRUE) }
        }

        val noticeWriters = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (NOTICE_KEY !in method.stringConstants()) return@forEach
                val writesEditor = method.instrs().any {
                    it.referenceText()?.contains("SharedPreferences\$Editor;->putBoolean") == true
                }
                if (writesEditor) noticeWriters.add(classDef to method.name)
            }
        }

        if (noticeWriters.size != 1) {
            throw PatchException("Expected one writer of $NOTICE_KEY, found ${noticeWriters.size}")
        }

        val (noticeClass, noticeName) = noticeWriters.single()
        val noticeMethod = mutableClassDefBy(noticeClass).methods
            .firstOrNull { it.name == noticeName && it.parameterTypes.isEmpty() }
            ?: throw PatchException("$noticeName taking no arguments was not found")
        val instructions = noticeMethod.implementation?.instructions?.toList()
            ?: throw PatchException("$noticeName has no implementation")

        val keyIndex = instructions.indexOfFirst { insn ->
            val reference = (insn as? ReferenceInstruction)?.reference
            reference is StringReference && reference.string == NOTICE_KEY
        }
        if (keyIndex < 1) throw PatchException("$NOTICE_KEY is not loaded as a literal in $noticeName")

        val flagComputation = instructions[keyIndex - 1] as? Instruction22b
            ?: throw PatchException("$NOTICE_KEY is not computed right before it is stored")
        val literal = (flagComputation as NarrowLiteralInstruction).narrowLiteral
        if (flagComputation.opcode != Opcode.XOR_INT_LIT8 || literal != 1) {
            throw PatchException("$NOTICE_KEY is computed by ${flagComputation.opcode.name}, not a negation")
        }

        noticeMethod.replaceInstructions(keyIndex - 1, "const/4 v${flagComputation.registerA}, 0x0")

        val launchers = mutableListOf<Pair<ClassDef, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val keys = method.stringConstants()
                if (PAYWALL_FEATURE_ARG !in keys || PAYWALL_EVENT !in keys) return@forEach
                launchers.add(classDef to method.name)
            }
        }

        if (launchers.size != 1) {
            throw PatchException("Expected one paywall launcher, found ${launchers.size}")
        }

        val (launcherClass, launcherName) = launchers.single()
        mutableClassDefBy(launcherClass).methods
            .filter { it.name == launcherName }
            .forEach { it.returnEarly() }

        val activity = mutableClassDefBy("Lcom/chessimprovement/chessis/MainActivity;")
        val startup = activity.methods.firstOrNull { method ->
            method.implementation != null && PRO_KEY in method.stringConstants()
        } ?: throw PatchException("No start-up method clears $PRO_KEY")
        val startupInstructions = startup.implementation?.instructions?.toList()
            ?: throw PatchException("The start-up method has no implementation")

        val toastIndex = startupInstructions.indices.firstOrNull { index ->
            val reference = (startupInstructions[index] as? ReferenceInstruction)?.reference
            if (reference !is MethodReference) return@firstOrNull false
            if (reference.returnType != "V" || reference.parameterTypes.size != 3) return@firstOrNull false
            if (reference.parameterTypes[0] != "Landroid/content/Context;") return@firstOrNull false
            if (reference.parameterTypes[1] != "I" || reference.parameterTypes[2] != "I") return@firstOrNull false

            (index - 2..index - 1).any { previous ->
                val instruction = startupInstructions.getOrNull(previous) as? NarrowLiteralInstruction
                val literal = instruction?.narrowLiteral ?: 0
                literal in 0x7f000000..0x7fffffff
            }
        } ?: throw PatchException("The start-up toast was not found")

        startup.replaceInstructions(toastIndex, "nop")
    }
}
