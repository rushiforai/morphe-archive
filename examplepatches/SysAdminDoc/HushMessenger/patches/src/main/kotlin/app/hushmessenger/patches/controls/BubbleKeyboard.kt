package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * #249: in a chat bubble the gallery button opened the keyboard instead of the photo tray. Messenger's keyboard detector
 * (its thread is named SoftInputDetectorNoDi) takes the keyboard's height as the top of the window's visible frame plus
 * the screen's usable height minus the frame's bottom. A bubble's window starts a few hundred pixels down and ends well
 * above the bottom of the screen, so that sum reports a keyboard that isn't there, and the gallery button toggles the
 * keyboard to put it away, which opens it. In a bubble the extension hands the sum the height that makes it come out as
 * the keyboard Android reports. Part of Allow chat bubbles, and only there when its Android bubbles are.
 */
internal const val BUBBLE_KEYBOARD = "bubble_keyboard"

private const val BUBBLE_KEYBOARD_THREAD = "SoftInputDetectorNoDi"
private const val BUBBLE_KEYBOARD_VIEW = "Landroid/view/View;"
private const val BUBBLE_KEYBOARD_FRAME = "Landroid/view/View;->getWindowVisibleDisplayFrame(Landroid/graphics/Rect;)V"
private const val BUBBLE_KEYBOARD_TOP = "Landroid/graphics/Rect;->top:I"

/** Where the hook goes: the frame call's view and rect, the register holding the screen height, and the index it goes in at. */
internal data class BubbleKeyboardSite(val view: Int, val rect: Int, val height: Int, val at: Int)

private fun Instruction.bubbleKeyboardRef() = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.bubbleKeyboardWrites(register: Int): Boolean {
    if (!opcode.setsRegister()) return false
    val written = (this as? OneRegisterInstruction)?.registerA ?: return false
    return written == register || (opcode.setsWideRegister() && written + 1 == register)
}

/** The indexes something branches onto, read from each branch's code-unit offset. */
private fun List<Instruction>.bubbleKeyboardTargets(): Set<Int> {
    val addresses = runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val byAddress = addresses.withIndex().associate { (index, address) -> address to index }
    return indices.mapNotNull { index -> (this[index] as? OffsetInstruction)?.let { byAddress[addresses[index] + it.codeOffset] } }.toSet()
}

/**
 * The detector's measure step, as every 588 build writes it (5m0.A01 on arm64, 5pH.A01 on armv7):
 *
 *     invoke-virtual {v5, v3}, View->getWindowVisibleDisplayFrame(Rect)V
 *     ...
 *     invoke-static {v0}, Detector->A00(Context)I       (the screen's usable height)
 *     move-result v0
 *     iget v1, v3, Rect->top:I
 *     add-int/2addr v1, v0
 *
 * A static (View, its own class, I, Z)V method with one frame call, then one own (Context)I call whose result is added
 * to that rect's top straight away. Neither the view nor the rect is written in between, nothing branches onto the top
 * read and the method has no switch, so the hook goes in right before the read.
 */
internal fun Method.bubbleKeyboardSite(): BubbleKeyboardSite? {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "V") return null
    if (parameterTypes.map { it.toString() } != listOf(BUBBLE_KEYBOARD_VIEW, definingClass, "I", "Z")) return null
    val code = implementation?.instructions?.toList() ?: return null
    if (code.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) return null
    val frame = code.indices.singleOrNull { code[it].opcode == Opcode.INVOKE_VIRTUAL && code[it].bubbleKeyboardRef() == BUBBLE_KEYBOARD_FRAME }
        ?: return null
    val frameCall = code[frame] as FiveRegisterInstruction
    if (frameCall.registerCount != 2) return null
    val view = frameCall.registerC
    val rect = frameCall.registerD
    val height = (frame + 1 until code.size - 3).singleOrNull { at ->
        val call = (code[at] as? ReferenceInstruction)?.reference as? MethodReference
        code[at].opcode == Opcode.INVOKE_STATIC && call != null && call.definingClass == definingClass && call.returnType == "I" &&
            call.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
    } ?: return null
    val result = code[height + 1]
    if (result.opcode != Opcode.MOVE_RESULT) return null
    val register = (result as OneRegisterInstruction).registerA
    val top = code[height + 2]
    if (top.opcode != Opcode.IGET || top.bubbleKeyboardRef() != BUBBLE_KEYBOARD_TOP || (top as TwoRegisterInstruction).registerB != rect) return null
    val sum = code[height + 3]
    if (sum.opcode != Opcode.ADD_INT_2ADDR || (sum as TwoRegisterInstruction).registerB != register || sum.registerA != top.registerA) return null
    if (code.subList(frame + 1, height + 2).any { it.bubbleKeyboardWrites(view) || it.bubbleKeyboardWrites(rect) }) return null
    if (maxOf(view, rect, register) > 15 || height + 2 in code.bubbleKeyboardTargets()) return null
    return BubbleKeyboardSite(view, rect, register, height + 2)
}

private fun Method.loadsBubbleKeyboardThread() = implementation?.instructions?.any {
    it.opcode == Opcode.CONST_STRING && ((it as ReferenceInstruction).reference as? StringReference)?.string == BUBBLE_KEYBOARD_THREAD
} == true

/** The classes that name the detector's thread, from findControls' walk: its string index first, then the plain const-string. */
internal val bubbleKeyboardClasses = ClassCheck {
    val thread = StringMatch(BUBBLE_KEYBOARD_THREAD)
    val test: MethodTest = { _, method -> thread.inCode(method) && method.loadsBubbleKeyboardThread() }
    test
}

/** The detector's measure step in the class that names the detector's thread. Exactly one on each supported build (ControlProfiles.kt). */
internal fun findBubbleKeyboard(classes: Iterable<ClassDef>): List<Method> =
    bubbleKeyboardClasses.classes(classes).flatMap { cls -> cls.methods.filter { it.bubbleKeyboardSite() != null } }

internal fun Method.validateBubbleKeyboard(): BubbleKeyboardSite = bubbleKeyboardSite()
    ?: throw PatchException("Messenger controls: the keyboard check in ${hookId()} differs from the tested build")

/** After the screen height is read: `height = BubbleKeyboard.screenHeight(height, view, rect)`. */
internal fun MutableMethod.injectBubbleKeyboard() {
    val site = validateBubbleKeyboard()
    addInstructions(site.at, """
        invoke-static {v${site.height}, v${site.view}, v${site.rect}}, Lapp/hushmessenger/extension/BubbleKeyboard;->screenHeight(ILandroid/view/View;Landroid/graphics/Rect;)I
        move-result v${site.height}
    """.trimIndent())
}
