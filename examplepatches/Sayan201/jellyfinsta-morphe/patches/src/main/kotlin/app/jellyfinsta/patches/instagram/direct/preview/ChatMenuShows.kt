/*
 * Copyright (C) 2026 Jellyfinsta / HushGram contributors
 *
 * Derived from SysAdminDoc/HushGram ChatMenuShows (GPLv3).
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.direct.preview

import app.jellyfinsta.patches.instagram.utils.Constants.PATCHES_DESCRIPTOR
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CHAT_MENU_PLACEMENT = "$PATCHES_DESCRIPTOR/direct/ChatMenuPlacement;"
internal const val MENU_SHOW = "$CHAT_MENU_PLACEMENT->show(Landroid/widget/PopupWindow;Landroid/view/View;II)V"

private const val MENU_POPUP_BASE = "Landroid/widget/PopupWindow;"
private const val SHOW_AS_DROP_DOWN = "showAsDropDown"
private const val SET_HEIGHT = "setHeight"
private val DROP_DOWN_PARAMETERS = listOf("Landroid/view/View;", "I", "I")
private val MENU_POPUP_INIT = listOf(
    "Landroid/content/Context;",
    USER_SESSION,
    "Ljava/lang/Integer;",
    "Z",
)

private const val HEIGHT_REACH = 12
private const val MEASURE_REACH = 8

private fun Instruction.menuCall(): MethodReference? =
    (this as? ReferenceInstruction)?.reference as? MethodReference

internal fun isChatMenuShowAt(
    code: List<Instruction>,
    at: Int,
    isMenu: (String) -> Boolean,
): Boolean {
    val show = code.getOrNull(at)?.menuCall() ?: return false
    if (code[at].opcode != Opcode.INVOKE_VIRTUAL ||
        show.name != SHOW_AS_DROP_DOWN ||
        show.returnType != "V" ||
        show.parameterTypes.map(Any::toString) != DROP_DOWN_PARAMETERS
    ) {
        return false
    }
    val showReg = (code[at] as? FiveRegisterInstruction)?.registerC ?: return false
    val heightAt = (at - 1 downTo maxOf(0, at - HEIGHT_REACH)).firstOrNull { back ->
        val call = code[back].menuCall()
        call != null &&
            call.name == SET_HEIGHT &&
            call.parameterTypes.map(Any::toString) == listOf("I") &&
            (code[back] as? FiveRegisterInstruction)?.registerC == showReg
    } ?: return false
    return (heightAt - 1 downTo maxOf(0, heightAt - MEASURE_REACH)).any { back ->
        val call = code[back].menuCall()
        code[back].opcode == Opcode.INVOKE_VIRTUAL &&
            call != null &&
            isMenu(call.definingClass) &&
            (code[back] as? FiveRegisterInstruction)?.registerC == showReg
    }
}

internal fun placeChatMenus() {
    val known = HashMap<String, Boolean>()
    val isMenu: (String) -> Boolean = { type ->
        known.getOrPut(type) {
            val popup = runCatching { classDefBy(type) }.getOrNull()
            popup?.superclass == MENU_POPUP_BASE &&
                popup.methods.any {
                    it.name == "<init>" && it.parameterTypes.map(Any::toString) == MENU_POPUP_INIT
                }
        }
    }

    Fingerprint(
        filters = listOf(
            methodCall(
                definingClass = MENU_POPUP_BASE,
                name = SHOW_AS_DROP_DOWN,
                parameters = DROP_DOWN_PARAMETERS,
                returnType = "V",
            ),
        ),
    ).matchAllMethodIndicesForEach(requireMatches = false) { index ->
        val code = instructions.toList()
        if (!isChatMenuShowAt(code, index, isMenu)) return@matchAllMethodIndicesForEach
        val call = code[index] as? FiveRegisterInstruction ?: return@matchAllMethodIndicesForEach
        val regs = listOf(call.registerC, call.registerD, call.registerE, call.registerF)
        if (regs.any { it > 15 }) {
            // PopupWindow.showAsDropDown is invoke-virtual 35c, so its original registers are already <= v15.
            return@matchAllMethodIndicesForEach
        }
        val argList = regs.joinToString { "v$it" }
        replaceInstruction(index, "invoke-static { $argList }, $MENU_SHOW")
    }
}
