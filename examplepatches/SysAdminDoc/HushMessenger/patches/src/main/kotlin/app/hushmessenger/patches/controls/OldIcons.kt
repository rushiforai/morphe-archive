package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Keep the old icons (#386). Messenger carries a second, redrawn icon set, its "nucleus" icons, beside the one people
 * know. For a logged-in account its icon lookup hands back the redrawn icon only while one MobileConfig flag says yes,
 * so Meta's server picks the set per account. The tab bar, both icon lookups and the colors that go with the new set
 * read that one flag, inline wherever Redex put a copy of the read and through the small static getter Redex kept for
 * the rest. The switch answers no at every read.
 */
internal const val OLD_ICONS = "keep_old_icons"

/** The flag every read asks, as 591 numbers it. */
internal const val OLD_ICONS_FLAG = 0x010100e6000e132dL

private const val OLD_ICONS_CONFIG = "Lcom/facebook/mobileconfig/factory/MobileConfigUnsafeContext;"

internal const val OLD_ICONS_HELPER = "$SETTINGS->redrawnIcons(Z)Z"

/** One read of the flag: the move-result that takes the answer, and the register it fills. */
internal class OldIconsSite(val result: Int, val register: Int)

private fun oldIconsChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the icon set's flag reads changed ($detail)")

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun Instruction.wide() = (this as? WideLiteralInstruction)?.wideLiteral

private fun Instruction.register() = (this as? OneRegisterInstruction)?.registerA

private fun Instruction.reads(): List<Int> =
    if (this is FiveRegisterInstruction) listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount) else emptyList()

private fun Instruction.method() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun List<Instruction>.loadsOldIconsFlag() =
    indices.filter { this[it].opcode == Opcode.CONST_WIDE && this[it].wide() == OLD_ICONS_FLAG }

private val OLD_ICONS_STEPS = setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.CHECK_CAST)

private val OLD_ICONS_MOVES = setOf(Opcode.MOVE_WIDE, Opcode.MOVE_WIDE_FROM16)

/**
 * Whether [call] asks the config for the flag in [pair]: the interface's own (long) check on its receiver, or the
 * config class's static check that takes the receiver as an Object. Both answer yes or no.
 */
private fun Instruction.asksOldIcons(pair: Int): Boolean {
    val called = method() ?: return false
    val args = reads()
    if (called.definingClass != OLD_ICONS_CONFIG || called.returnType != "Z" || args.size != 3) return false
    if (args[1] != pair || args[2] != pair + 1) return false
    val params = called.parameterTypes.map { it.toString() }
    return opcode == Opcode.INVOKE_INTERFACE && params == listOf("J") ||
        opcode == Opcode.INVOKE_STATIC && params == listOf("Ljava/lang/Object;", "J")
}

/**
 * Every read of the flag this switch can answer: the flag loaded into a pair, then nothing but a move or a cast of
 * another register, or the pair moved whole into another one, before the config's check of it, and the answer taken
 * straight into a register. What Messenger does with the answer next varies, a branch, a return or a store, and none of
 * it matters: the switch replaces the answer right after its move-result, so nothing may land there.
 */
internal fun Method.oldIconsSites(): List<OldIconsSite> {
    val code = code()
    val landings by lazy { jumpTargets() }
    return code.loadsOldIconsFlag().mapNotNull { at ->
        var pair = code[at].register() ?: return@mapNotNull null
        var read = -1
        for (step in at + 1..minOf(at + 4, code.lastIndex)) {
            val instruction = code[step]
            if (instruction.asksOldIcons(pair)) { read = step; break }
            when (instruction.opcode) {
                in OLD_ICONS_STEPS -> if (instruction.register() == pair || instruction.register() == pair + 1) return@mapNotNull null
                in OLD_ICONS_MOVES -> {
                    val moved = instruction as TwoRegisterInstruction
                    if (moved.registerB != pair) return@mapNotNull null
                    pair = moved.registerA
                }
                else -> return@mapNotNull null
            }
        }
        if (read < 0 || read + 2 > code.lastIndex) return@mapNotNull null
        val result = code[read + 1]
        if (result.opcode != Opcode.MOVE_RESULT || read + 2 in landings) return@mapNotNull null
        OldIconsSite(read + 1, result.register() ?: return@mapNotNull null)
    }
}

/**
 * Every method that reads the flag, but only while this switch can answer all of them. One read left alone would put
 * redrawn icons next to old ones, so a build whose reads don't all match gets no hook and the switch stays unapplied.
 * 591 reads it in 14 methods, or 15 on the builds where Redex copied the getter into one more caller.
 */
/** The methods that load the flag, from findControls' walk, which decodes each method once for every check. */
internal val oldIconsReaders = methodCheck { _, method -> method.code().loadsOldIconsFlag().isNotEmpty() }

internal fun findOldIcons(classes: Iterable<ClassDef>): List<Method> {
    val readers = oldIconsReaders.methods(classes)
    if (readers.isEmpty()) return emptyList()
    if (readers.any { it.oldIconsSites().size != it.code().loadsOldIconsFlag().size }) return emptyList()
    return readers
}

internal fun MutableMethod.validateOldIcons(): List<OldIconsSite> =
    oldIconsSites().takeIf { it.size == code().loadsOldIconsFlag().size && it.isNotEmpty() }
        ?: oldIconsChanged("no answerable flag read in ${hookId()}")

/**
 * While the switch is on, every read hears no, so the icon lookups hand back the old icons and the tab bar and colors
 * stay with them. Off, Pause and safe mode keep Meta's own answer. Screens built before a change keep the icons they
 * drew, so the switch says to restart Messenger.
 */
internal fun MutableMethod.injectOldIcons() {
    for (site in validateOldIcons().asReversed()) addInstructions(site.result + 1, """
        invoke-static/range {v${site.register} .. v${site.register}}, $OLD_ICONS_HELPER
        move-result v${site.register}
    """.trimIndent())
}
