package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * #282: recent themes first. Two hooks:
 *
 * theme_history, in the delta handler that logs as DeltaUpdateThreadThemeHandler (a merged handler class on 591,
 * LX/IUG;->A0W(ThreadSummary, LX/Izm;)Bundle, whose theme branch turns the delta's ThreadKey and theme into a
 * ThreadThemeInfo). Right after the chat's theme is built, the extension gets the chat and the theme:
 *
 *     invoke-virtual {..}, LX/J7M;->A01(LX/les;)ThreadKey
 *     move-result-object vK
 *     ...
 *     invoke-static {vD, vL, vL+1}, LX/IUE;->A00(LX/lgO;J)ThreadThemeInfo
 *     move-result-object vT
 *     invoke-static {vK, vT}, ThemeHistory.changed(Object, Object)V      <- added
 *
 * theme_history_picker, at the top of ThemeCustomizationPickerFragment's static method that draws the theme list it got
 * from Meta's server (A05 on 591, taking the fragment, the chat's ThreadThemeInfo and the list side by side). The list is
 * handed to the extension, which only moves the chat's recent themes to the front, and the method goes on with what
 * comes back:
 *
 *     invoke-static/range {pF .. pL}, ThemeHistory.picking(Object, Object, Object)Object   <- added
 *     move-result-object pL                                                                 <- added
 *     check-cast pL, ImmutableList                                                          <- added
 *
 * Nothing goes into the list that the server didn't send, so a theme Meta took away or one it charges for never comes
 * back this way, and picking a theme is still Messenger's own tap.
 */
internal const val THEME_HISTORY = "theme_history"
internal const val THEME_HISTORY_PICKER = "theme_history_picker"

internal const val THEME_HANDLER_TAG = "DeltaUpdateThreadThemeHandler"
internal const val THREAD_THEME_INFO = "Lcom/facebook/xapp/messaging/threadview/theme/custom/model/ThreadThemeInfo;"
internal const val THEME_PICKER_FRAGMENT = "Lcom/facebook/messaging/msys/thread/customization/theme/fragment/ThemeCustomizationPickerFragment;"
internal const val THEME_CHANGED_CALL = "Lapp/hushmessenger/extension/ThemeHistory;->changed(Ljava/lang/Object;Ljava/lang/Object;)V"
internal const val THEME_PICKING_CALL =
    "Lapp/hushmessenger/extension/ThemeHistory;->picking(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"

/** Where the chat's theme is built, the register it's moved to and the register holding the chat's ThreadKey. */
internal data class ThemeChangeSite(val call: Int, val theme: Int, val key: Int)

private fun Instruction.methodTarget() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.themeCode(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

private fun List<Instruction>.loadsThemeTag() = any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == THEME_HANDLER_TAG }

/**
 * The first static call that takes an object and a long and answers a ThreadThemeInfo, moved right after, with the
 * ThreadKey moved out of the last call before it and not written again up to the theme's move.
 */
internal fun Method.themeChangeSite(): ThemeChangeSite? {
    val code = themeCode()
    val call = code.indices.firstOrNull { i ->
        val target = code[i].methodTarget()
        val params = target?.parameterTypes?.map { it.toString() }.orEmpty()
        code[i].opcode == Opcode.INVOKE_STATIC && target != null && target.returnType == THREAD_THEME_INFO &&
            params.size == 2 && params[0].startsWith("L") && params[1] == "J" &&
            code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT
    } ?: return null
    val keyAt = (call - 1 downTo 1).firstOrNull { j ->
        code[j].opcode == Opcode.MOVE_RESULT_OBJECT && code[j - 1].methodTarget()?.returnType == THREAD_KEY_TYPE
    } ?: return null
    val key = (code[keyAt] as OneRegisterInstruction).registerA
    if ((keyAt + 1..call + 1).any { code[it].writesRegister(key) }) return null
    return ThemeChangeSite(call, (code[call + 1] as OneRegisterInstruction).registerA, key)
}

/** The one method that loads the theme handler's tag and builds a chat's theme with its ThreadKey at hand. */
internal fun findThemeHistory(classes: Iterable<ClassDef>): List<Method> =
    themeDeltaHandlers.methods(classes).let { if (it.size == 1) it else emptyList() }

internal val themeDeltaHandlers = MethodCheck {
    val tag = StringMatch(THEME_HANDLER_TAG)
    val test: MethodTest = { _, method -> tag.inCode(method) && method.themeChangeSite() != null }
    test
}

/** Where the fragment, the chat's theme and the list sit among the picker method's parameters, or -1. */
private fun Method.pickerFragmentAt(): Int {
    val params = parameterTypes.map { it.toString() }
    val at = params.indexOf(THEME_PICKER_FRAGMENT)
    return if (at >= 0 && params.getOrNull(at + 1) == THREAD_THEME_INFO && params.getOrNull(at + 2) == IMMUTABLE_LIST) at else -1
}

internal fun Method.isThemePicker() = definingClass == THEME_PICKER_FRAGMENT && AccessFlags.STATIC.isSet(accessFlags) &&
    returnType == "V" && implementation != null && pickerFragmentAt() >= 0

/** ThemeCustomizationPickerFragment's one static void method taking the fragment, the chat's theme and the theme list. */
internal fun findThemeHistoryPicker(classes: Iterable<ClassDef>): List<Method> =
    classes.classesByType()[THEME_PICKER_FRAGMENT]?.methods?.filter { it.isThemePicker() }
        ?.let { if (it.size == 1) it else emptyList() }.orEmpty()

private fun themeChanged(detail: String): Nothing = throw PatchException("Messenger controls: the chat theme code changed ($detail)")

private fun Method.callsExtension(call: String) = themeCode().any { it.methodTarget()?.toString() == call }

internal fun MutableMethod.validateThemeHistory(): ThemeChangeSite {
    if (!themeCode().loadsThemeTag()) themeChanged("no theme handler tag in ${hookId()}")
    val site = themeChangeSite() ?: themeChanged("no chat theme with its chat in ${hookId()}")
    if (site.key > 15 || site.theme > 15) themeChanged("no room for the theme history call in ${hookId()}")
    if (site.call + 2 in jumpTargets()) themeChanged("something branches past the theme's move in ${hookId()}")
    return site
}

/** Right after the chat's theme is moved, the extension gets the chat and the theme. */
internal fun MutableMethod.injectThemeHistory() {
    val site = validateThemeHistory()
    if (callsExtension(THEME_CHANGED_CALL)) return
    addInstructions(site.call + 2, "invoke-static {v${site.key}, v${site.theme}}, $THEME_CHANGED_CALL")
}

internal fun MutableMethod.validateThemeHistoryPicker(): Int {
    if (!isThemePicker()) themeChanged("${hookId()} isn't the theme picker's list")
    if (0 in jumpTargets()) themeChanged("${hookId()} branches back to its start")
    // A static method's parameters start at p0; a long or a double before the fragment takes two registers.
    var register = 0
    for (type in parameterTypes.take(pickerFragmentAt())) register += if (type.toString() == "J" || type.toString() == "D") 2 else 1
    return register
}

/** First thing, the theme list goes through the extension, which may only reorder it. */
internal fun MutableMethod.injectThemeHistoryPicker() {
    val fragment = validateThemeHistoryPicker()
    if (callsExtension(THEME_PICKING_CALL)) return
    addInstructions(0, """
        invoke-static/range {p$fragment .. p${fragment + 2}}, $THEME_PICKING_CALL
        move-result-object p${fragment + 2}
        check-cast p${fragment + 2}, $IMMUTABLE_LIST
    """.trimIndent())
}
