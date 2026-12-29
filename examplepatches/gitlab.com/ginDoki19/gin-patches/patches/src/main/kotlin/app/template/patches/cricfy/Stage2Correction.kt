package app.template.patches.cricfy

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

/** Scoped corrections for the original 7.6 card, guarded against changed stock bytecode. */
object Stage2Correction {
    private fun ref(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
    private fun field(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference

    @JvmStatic fun hideAfterFullscreen(method: MutableMethod, label: String) {
        val xs = method.instructions.toList()
        val r = method.implementation!!.registerCount
        val expectedRegisters = when (label) { "onResume" -> 4; "onConfigurationChanged" -> 3; else -> error("Unexpected lifecycle method: $label") }
        check(method.name == label && r == expectedRegisters && method.definingClass == "Lcom/android/vending/player/PlayerActivity;") { "Changed lifecycle register layout: $label" }
        val sites = xs.indices.filter { i ->
            val mr = ref(xs[i]); val ins = xs[i] as? FiveRegisterInstruction
            xs[i].opcode == Opcode.INVOKE_VIRTUAL && mr?.definingClass == "Lcom/android/vending/player/a;" && mr.name == "a0" && mr.returnType == "V" && mr.parameterTypes.map { it.toString() } == listOf("Z") && ins?.registerCount == 2 && ins.registerC == if (label == "onResume") 3 else 1
        }
        check(sites.size == 1) { "Expected one safe fullscreen call in $label" }
        val at = sites.single()
        val inv = xs[at] as FiveRegisterInstruction
        check(inv.registerD == if (label == "onResume") 0 else 2)
        if (label == "onResume") {
            val next = xs.getOrNull(at + 1) ?: error("Missing resume continuation")
            check(next.opcode == Opcode.IGET_OBJECT && (next as? TwoRegisterInstruction)?.registerA == 0 && (next as? TwoRegisterInstruction)?.registerB == 3 && field(next)?.name == "L") { "Unexpected resume continuation" }
        } else check(xs.getOrNull(at + 1)?.opcode == Opcode.RETURN_VOID) { "Unexpected configuration continuation" }
        method.addInstructions(at + 1, """
            invoke-virtual {p0}, Lcom/android/vending/player/PlayerActivity;->Z()Lcom/android/vending/player/CricfyPlayerView;
            move-result-object v0
            invoke-virtual {v0}, Landroidx/media3/ui/PlayerView;->c()V
        """.trimIndent())
    }

    @JvmStatic fun categorySearch(context: BytecodePatchContext, enabled: Boolean) {
        if (!enabled) return
        val holder = context.mutableClassDefBy("Lir;")
        val method = holder.methods.single { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Lkr;", "Lcom/cricfytv/sports/databinding/CatItemBinding;") }
        val xs = method.instructions.toList()
        val target = "Lcom/cricfytv/sports/Utf8SafeTextView;"
        if (xs.indices.any { i -> i >= 2 && ref(xs[i])?.let { it.definingClass == target && it.name == "setKeepMarquee" } == true && ref(xs[i-2])?.let { it.definingClass == "Landroid/view/View;" && it.name == "setSelected" } == true && (xs[i-1] as? NarrowLiteralInstruction)?.narrowLiteral == 0 }) return
        val sites = xs.indices.filter { i ->
            val mr = ref(xs[i]); val inv = xs[i] as? FiveRegisterInstruction
            i >= 2 && xs[i].opcode == Opcode.INVOKE_VIRTUAL && mr?.definingClass == target && mr.name == "setKeepMarquee" && mr.parameterTypes.map { it.toString() } == listOf("Z") && mr.returnType == "V" && inv?.registerCount == 2 && xs[i-1].opcode == Opcode.CONST_4 && (xs[i-1] as? NarrowLiteralInstruction)?.narrowLiteral == 1 && (xs[i-1] as? OneRegisterInstruction)?.registerA == inv.registerD && xs[i-2].opcode == Opcode.IGET_OBJECT && field(xs[i-2])?.definingClass == "Lcom/cricfytv/sports/databinding/CatItemBinding;" && field(xs[i-2])?.name == "c" && field(xs[i-2])?.type == target && (xs[i-2] as? OneRegisterInstruction)?.registerA == inv.registerC
        }
        check(sites.size == 1) { "Expected one verified category marquee call" }
        val at = sites.single(); val inv = xs[at] as FiveRegisterInstruction
        // A prior application adds exactly these two instructions directly before the stock call.
        if (at >= 2 && ref(xs[at-2])?.let { it.definingClass == "Landroid/view/View;" && it.name == "setSelected" } == true && (xs[at-1] as? NarrowLiteralInstruction)?.narrowLiteral == 0) return
        check(inv.registerC < 16 && inv.registerD < 16 && inv.registerC != inv.registerD)
        method.addInstructions(at, """
            invoke-virtual {v${inv.registerC}, v${inv.registerD}}, Landroid/view/View;->setSelected(Z)V
            const/4 v${inv.registerD}, 0x0
        """.trimIndent())
    }
}
