package app.swiftbackup.patches.blacklist

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.swiftbackup.patches.shared.Constants.COMPATIBILITY_SWIFTBACKUP
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Keep the storage limit and UI guard aligned; removing only the guard would silently discard entries. */
@Suppress("unused")
val swiftBackupBlacklistLimitPatch = bytecodePatch(
    name = "Swift Backup Blacklist Limit",
    description = "Raises the shared blacklist limit from 100 to 1,000 apps.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SWIFTBACKUP)

    execute {
        // Resolve every entry point before modifying any, and reject an ambiguous APK layout.
        val storage = BlacklistStorageLimitFingerprint.method
        val add = BlacklistAddLimitFingerprint.method
        val appMenu = BlacklistAppMenuLimitFingerprint.method
        val selection = BlacklistSelectionLimitFingerprint.method
        val counters = BlacklistCounterFingerprint.matchAll().map { it.method }
        if (counters.size != 2) {
            throw PatchException("Blacklist counter: expected two selection counters, found ${counters.size}")
        }

        fun MutableMethod.limitIndex(): Int {
            val matches = implementation!!.instructions.withIndex().filter { (_, instruction) ->
                instruction.opcode == Opcode.CONST_16 &&
                    (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 100
            }
            if (matches.size != 1) throw PatchException("Blacklist: expected one 100-app limit in $definingClass->$name")
            return matches.single().index
        }

        val storageIndex = storage.limitIndex()
        val addIndex = add.limitIndex()
        val appMenuIndex = appMenu.limitIndex()
        val selectionIndex = selection.limitIndex()

        // Shared lambda methods contain unrelated percentage arithmetic, and R8 may hoist the 100 into a
        // register shared by every switch branch (5.1.1 toolbar). Never edit that shared constant: load 1,000
        // into the maximum register immediately before Const.p, which reads it once and is its last use.
        fun MutableMethod.counterCall(): Pair<Int, Int> {
            val instructions = implementation!!.instructions
            val calls = instructions.withIndex().filter { (_, instruction) ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                reference?.definingClass == "Lorg/swiftapps/swiftbackup/common/Const;" && reference.name == "p"
            }
            if (calls.size != 1) throw PatchException("Blacklist counter: expected one Const.p call in $definingClass->$name")
            val call = calls.single()
            val register = (call.value as FiveRegisterInstruction).registerE
            val hasLimit = instructions.take(call.index).any {
                it.opcode == Opcode.CONST_16 && (it as OneRegisterInstruction).registerA == register &&
                    (it as NarrowLiteralInstruction).narrowLiteral == 100
            }
            if (!hasLimit) throw PatchException("Blacklist counter: expected a 100-app maximum in v$register")
            val next = instructions.drop(call.index + 1).takeWhile {
                it.opcode != Opcode.RETURN_OBJECT && it.opcode != Opcode.RETURN_VOID && it.opcode != Opcode.GOTO
            }
            // Until the register is overwritten, nothing in this branch may read the maximum again.
            for (instruction in next) {
                if (reads(instruction, register)) {
                    throw PatchException("Blacklist counter: v$register is still read after Const.p")
                }
                if (instruction.opcode.setsRegister() && (instruction as? OneRegisterInstruction)?.registerA == register) break
            }
            return call.index to register
        }

        val counterCalls = counters.map { it to it.counterCall() }
        val message = add.implementation!!.instructions.withIndex().single { (_, instruction) ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == " (100/100)"
        }

        // Replace constants in place using the original registers so branch targets and register allocation stay valid.
        for ((method, index) in listOf(storage to storageIndex, add to addIndex, appMenu to appMenuIndex,
            selection to selectionIndex)) {
            val register = (method.implementation!!.instructions[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(index, "const/16 v$register, 0x3e8")
        }
        for ((method, call) in counterCalls) {
            method.addInstruction(call.first, "const/16 v${call.second}, 0x3e8")
        }
        val register = (message.value as OneRegisterInstruction).registerA
        add.replaceInstruction(message.index, "const-string v$register, \" (1000/1000)\"")
    }
}

/** Conservative register-read check for the short tail after Const.p (invoke args and one/two-register sources). */
private fun reads(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction, register: Int): Boolean = when (instruction) {
    is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE,
        instruction.registerF, instruction.registerG).take(instruction.registerCount).contains(register)
    is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction ->
        register in instruction.startRegister until instruction.startRegister + instruction.registerCount
    is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction ->
        instruction.registerB == register || (instruction.opcode.name.startsWith("iput") && instruction.registerA == register)
    is OneRegisterInstruction -> !instruction.opcode.setsRegister() && instruction.registerA == register
    else -> false
}
