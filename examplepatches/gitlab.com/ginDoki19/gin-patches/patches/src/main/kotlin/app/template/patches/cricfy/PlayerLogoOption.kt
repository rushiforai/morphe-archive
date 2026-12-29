package app.template.patches.cricfy

import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*

/** Adds an independently selectable 7.6 player-watermark alpha change to the existing card. */
object PlayerLogoOption {
    @JvmStatic
    fun install(builder: BytecodePatchBuilder, previous: (BytecodePatchContext) -> Unit) {
        val hideLogo = builder.booleanOption(
            key = "hidePlayerLogo", default = true,
            title = "Hide player app logo",
            description = "Hides the CricFy watermark over the player while retaining the view and its initialization."
        )
        builder.execute {
            previous(this)
            if (hideLogo.value == true) hidePlayerLogo(this)
        }
    }

    private fun hidePlayerLogo(context: BytecodePatchContext) {
        val type = "Lcom/android/vending/player/CricfyPlayerView;"
        val cls = context.mutableClassDefBy(type)
        val ctor = cls.methods.single { m -> m.name == "<init>" && m.returnType == "V" &&
            m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I") }
        check(ctor.implementation?.registerCount == 10) { "Unexpected player constructor register layout" }
        val xs = ctor.instructions.toList()
        fun method(i: Instruction) = (i as? ReferenceInstruction)?.reference as? MethodReference
        fun field(i: Instruction) = (i as? ReferenceInstruction)?.reference as? FieldReference
        check(xs.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "watermark" }) { "Missing watermark preference context" }
        check(xs.any { field(it)?.let { f -> f.definingClass == "Lcom/cricfytv/sports/databinding/ExoPlayerViewBinding;" && f.name == "l" && f.type == "Landroid/widget/TextView;" } == true }) { "Missing watermark text binding" }
        val hits = xs.indices.filter { i -> method(xs[i])?.let { m -> xs[i].opcode == Opcode.INVOKE_VIRTUAL && m.definingClass == "Landroid/view/View;" && m.name == "setAlpha" && m.parameterTypes.map { it.toString() } == listOf("F") && m.returnType == "V" } == true }
        check(hits.size == 1) { "Expected one watermark alpha call, found ${hits.size}" }
        val i = hits.single(); check(i > 1 && i + 1 < xs.size)
        val call = xs[i] as? FiveRegisterInstruction ?: error("Unexpected alpha invoke format")
        val before = xs[i-1]
        val viewReg = call.registerC
        val alphaReg = call.registerD
        check(call.registerCount == 2 && viewReg != alphaReg && alphaReg in 0..65535 &&
            before.opcode == Opcode.CONST_HIGH16 && (before as? OneRegisterInstruction)?.registerA == alphaReg) {
            "Unexpected watermark alpha/register sequence"
        }
        val setText = xs[i-2] as? FiveRegisterInstruction
        val setVisibility = xs[i+1] as? FiveRegisterInstruction
        check(method(xs[i-2])?.let { it.definingClass == "Landroid/widget/TextView;" &&
            it.name == "setText" && it.returnType == "V" } == true &&
            setText?.registerC == viewReg &&
            method(xs[i+1])?.let { it.definingClass == "Landroid/view/View;" &&
                it.name == "setVisibility" && it.returnType == "V" } == true &&
            setVisibility != null && setVisibility.registerC == viewReg &&
            setVisibility.registerD != alphaReg) {
            "Unexpected watermark initialization sequence"
        }
        // The zeroed value must only feed this setAlpha call. If a later instruction on the same
        // path reads alphaReg before overwriting it, changing the constant would alter that code.
        val following = xs.drop(i + 1).takeWhile {
            it.opcode !in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32) &&
                it.opcode != Opcode.RETURN_VOID
        }
        check(following.none { alphaReg in it.registers() }) {
            "The watermark alpha register is live after setAlpha; refusing a fixed-register edit"
        }
        val value = (before as? NarrowLiteralInstruction)?.narrowLiteral
        if (value == 0) return
        check(value == 0x3f000000) { "Unexpected watermark alpha" }
        ctor.replaceInstruction(i - 1, "const/high16 v$alphaReg, 0x0")
    }
}
