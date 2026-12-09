package app.jofslash.patches.googledrive.navigation

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The preference Drive keeps the last opened tab in. */
private const val LAST_TAB = "navigation_last_tab"

/** The tabs, by the names Drive saves in that preference. */
private val TABS = mapOf("Files" to "Drives", "Home" to "Home", "Starred" to "Starred", "Shared" to "Shared")

private fun Instruction.isLastTabName() =
    (opcode == Opcode.CONST_STRING || opcode == Opcode.CONST_STRING_JUMBO) &&
            ((this as ReferenceInstruction).reference as StringReference).string == LAST_TAB

private fun Instruction.isGetString() =
    (opcode == Opcode.INVOKE_INTERFACE || opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
            ((this as ReferenceInstruction).reference as MethodReference).let {
                it.definingClass == "Landroid/content/SharedPreferences;" && it.name == "getString"
            }

@Suppress("unused")
val startTabPatch = bytecodePatch(
    name = "Start tab",
    description = "Always opens Drive on the Files tab, instead of the tab that was open last (Home at first). " +
            "Another tab can be chosen in the patch's options.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    val tab by stringOption(
        key = "tab",
        default = "Drives",
        values = TABS,
        title = "Tab",
        description = "The tab Drive opens on.",
        required = true,
    ) { it in TABS.values }

    execute {
        val readers = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.isLastTabName() } == true }) {
                readers += classDef
            }
        }

        var reads = 0
        readers.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                val names = instructions.indices.filter { instructions[it].isLastTabName() }
                instructions.indices.filter { i ->
                    instructions[i].isGetString() && readsKey(instructions, names, i)
                }.sortedDescending().forEach { i ->
                    val result = instructions[i + 1]
                    if (result.opcode != Opcode.MOVE_RESULT_OBJECT) return@forEach
                    val register = (result as OneRegisterInstruction).registerA
                    method.addInstruction(i + 2, "const-string v$register, \"$tab\"")
                    reads++
                }
            }
        }
        if (reads == 0) throw PatchException("Couldn't find where Drive reads the last opened tab")
    }
}

/** Whether the getString at [call] reads the key that an instruction in [names] put in a register. */
private fun readsKey(instructions: List<Instruction>, names: List<Int>, call: Int): Boolean {
    val key = when (val insn = instructions[call]) {
        is FiveRegisterInstruction -> insn.registerD
        is RegisterRangeInstruction -> insn.startRegister + 1
        else -> return false
    }
    // The last constant put in that register before the call.
    val source = (call - 1 downTo 0).firstOrNull {
        val insn = instructions[it]
        insn.opcode.setsRegister() && insn is OneRegisterInstruction && insn.registerA == key
    }
    return source != null && source in names
}
