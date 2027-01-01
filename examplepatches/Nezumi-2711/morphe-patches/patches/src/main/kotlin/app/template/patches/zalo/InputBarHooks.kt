package app.template.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val INPUT_BAR = "Lcom/zing/zalo/ui/chat/widget/inputbar/ChatInputBar;"
private const val FRAME_LAYOUT = "Landroid/widget/FrameLayout;"

/**
 * `ChatInputBar.onMeasure`, which Zalo does not override in 26.12.01: added once, calling super, for the patches that
 * adjust the bar before it is measured. Patches insert their calls at index 0, so any of them can be first; Modern UI's
 * floating composer inserts right before the call to super instead, so that it measures what the others changed
 * (Collapse composer buttons hides buttons it sums the widths of), whatever order the patches apply in. The method has
 * two locals, v0 and v1, for those calls to write before they read.
 */
internal fun inputBarOnMeasure(): MutableMethod {
    val bar = mutableClassDefBy(INPUT_BAR)
    check(bar.superclass == FRAME_LAYOUT) { "ChatInputBar extends ${bar.superclass}" }
    bar.methods.firstOrNull { it.name == "onMeasure" }?.let { added ->
        // Only calls to super and to the extension: ours, not one a newer Zalo brought.
        check(added.instructionList().mapNotNull { methodOf(it) }.all {
            it.definingClass == FRAME_LAYOUT || it.definingClass.startsWith("Lapp/template/extension/")
        }) { "ChatInputBar already has onMeasure" }
        return added
    }
    val method = ImmutableMethod(
        INPUT_BAR, "onMeasure",
        listOf("I", "I").map { ImmutableMethodParameter(it, null, null) },
        "V", AccessFlags.PROTECTED.value, null, null, MutableMethodImplementation(5),
    ).toMutable()
    method.addInstructions(0, """
        invoke-super {p0, p1, p2}, $FRAME_LAYOUT->onMeasure(II)V
        return-void
    """.trimIndent())
    bar.methods.add(method)
    return method
}
