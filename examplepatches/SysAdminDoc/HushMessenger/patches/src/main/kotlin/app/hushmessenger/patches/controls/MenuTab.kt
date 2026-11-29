package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

/**
 * #207: Show Menu tab. Messenger gives an account either the Menu tab (MORE in its tab enum) or the side menu, and one
 * method decides which: a server flag that must be on, and a second one that must be off. The tab-list builder, the side
 * menu's sections, the Menu screen and about seventy other places ask that method, so the switch answers yes there and
 * every one of them sees an account with the Menu tab. The flag is the same on every 588 build, and no other method
 * reads it.
 */
internal const val TAB_MENU_FLAG = "tab_menu_flag"
internal const val MENU_TAB_FLAG = 0x101010e00001612L
internal const val MENU_TAB_HELPER = "$SETTINGS->menuTab(I)Z"

private fun menuTabChanged(detail: String): Nothing =
    throw PatchException("Messenger controls: the Menu tab check no longer matches the tested build ($detail)")

private fun Instruction.readsMenuTabFlag() = opcode == Opcode.CONST_WIDE && (this as WideLiteralInstruction).wideLiteral == MENU_TAB_FLAG

private fun Instruction.isConst4(register: Int, value: Int) = opcode == Opcode.CONST_4 &&
    (this as OneRegisterInstruction).registerA == register && (this as NarrowLiteralInstruction).narrowLiteral == value

/** Every method that loads the Menu tab flag. On 588 that's the one check. */
internal fun findMenuTabFlag(classes: Iterable<ClassDef>): List<Method> = classes.flatMap { it.methods }.filter { method ->
    method.implementation?.instructions?.any { it.readsMenuTabFlag() } == true
}

/** Where the check hands back its answer: the index of its one return and the register it returns. */
internal class MenuTabAnswer(val index: Int, val register: Int)

/**
 * The check as every 588 build writes it, an instance `(FbUserSession)Z` that loads the flag once, starts its answer as
 * no and turns it yes just ahead of its one return, where both of its "no" branches land too:
 *
 *     const/4 vA, 0x0
 *     ...                          (the flag, then the hold-back flag, each read through the config)
 *     const/4 vA, 0x1
 *     return vA                    <- the answer goes through the extension here
 *
 * Null for any other shape.
 */
internal fun Method.menuTabAnswer(): MenuTabAnswer? {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" ||
        parameterTypes.map { it.toString() } != listOf(FB_USER_SESSION)) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.count { it.readsMenuTabFlag() } != 1) return null
    val at = code.indices.singleOrNull { code[it].opcode == Opcode.RETURN } ?: return null
    val register = (code[at] as OneRegisterInstruction).registerA
    // move-result takes an eight-bit register.
    if (register > 255 || !code.first().isConst4(register, 0) || code.getOrNull(at - 1)?.isConst4(register, 1) != true) return null
    return MenuTabAnswer(at, register)
}

internal fun MutableMethod.validateMenuTabFlag(): MenuTabAnswer = menuTabAnswer() ?: menuTabChanged(hookId())

/**
 * The answer passes through the extension right before it's returned, which can only turn a no into a yes. The branches
 * that land on the return land on the call instead, so every path's answer goes through it.
 */
internal fun MutableMethod.injectMenuTabFlag() {
    val answer = validateMenuTabFlag()
    addInstructionsAtControlFlowLabel(answer.index, """
        invoke-static/range {v${answer.register} .. v${answer.register}}, $MENU_TAB_HELPER
        move-result v${answer.register}
    """.trimIndent())
}
