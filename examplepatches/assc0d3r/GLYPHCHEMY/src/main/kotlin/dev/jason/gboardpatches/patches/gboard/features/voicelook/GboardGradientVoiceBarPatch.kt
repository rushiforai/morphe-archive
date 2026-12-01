package dev.jason.gboardpatches.patches.gboard.features.voicelook

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.jason.gboardpatches.patches.shared.Constants

// Gboard's Rambler listening bar is an AGSL RuntimeShader that starts from the theme accent. The
// "Gboard Default (Gradient)" look keeps that whole bar - geometry, fades, visibility - and only
// swaps the paint step for the GLIF colour wheel the AGSL program already defines for its gradient
// path. The swap happens on the bar Drawable's first Canvas draw call, so everything Gboard decides
// about when the bar is on screen still applies.

private const val RUNTIME = "Ldev/jason/gboardpatches/extension/voicelook/GboardGradientBarRuntime;"
private const val SHADER_SUPER = "Landroid/graphics/RuntimeShader;"
private const val DRAWABLE_SUPER = "Landroid/graphics/drawable/Drawable;"
private const val CANVAS_TYPE = "Landroid/graphics/Canvas;"
private const val GRADIENT_CALL =
    "invoke-static {p0, p1}, $RUNTIME->draw(Landroid/graphics/drawable/Drawable;Landroid/graphics/Canvas;)V"

val gboardGradientVoiceBarPatch = bytecodePatch(
    name = "Gboard Default (Gradient) Listening Bar",
    // Exclusive with Rambler Waveform Animation: both own the same draw(Canvas).
    description = "Paints Gboard's own Rambler listening bar with the GLIF colour wheel instead " +
        "of the flat theme accent: blue, purple, pink, red, orange, yellow, green, teal and blue, " +
        "faded at both ends. The bar keeps Gboard's own geometry, fade and visibility. " +
        "Owns the bar exclusively: turn off Rambler Waveform Animation first.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)

    execute {
        fun mentions(type: String, needle: String): Boolean {
            val cls = mutableClassDefBy(type)
            return cls.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference
                    ref is StringReference && ref.string.contains(needle)
                } == true
            }
        }

        var shaderType: String? = null
        classDefForEach { cls ->
            if (shaderType != null || cls.superclass != SHADER_SUPER) return@classDefForEach
            if (mentions(cls.type, "featuredRoundedRect") && mentions(cls.type, "globalAlpha")) {
                shaderType = cls.type
            }
        }
        val shader = shaderType ?: throw PatchException(
            "Could not find Gboard's Rambler light-bar RuntimeShader (AGSL featuredRoundedRect/globalAlpha)",
        )

        var barType: String? = null
        classDefForEach { cls ->
            if (barType != null || cls.superclass != DRAWABLE_SUPER) return@classDefForEach
            if (cls.instanceFields.none { it.type == shader }) return@classDefForEach
            barType = cls.type
        }
        val bar = barType ?: throw PatchException(
            "Could not find the Drawable that owns Gboard's $shader light bar",
        )

        val barClass = mutableClassDefBy(bar)
        val drawMethod = barClass.methods.singleOrNull { method ->
            method.name == "draw" &&
                method.parameterTypes.map { it.toString() } == listOf(CANVAS_TYPE) &&
                method.returnType == "V"
        } ?: throw PatchException("Could not find $bar->draw(Landroid/graphics/Canvas;)V")

        val instructions = drawMethod.implementation?.instructions?.toList()
            ?: throw PatchException("$bar->draw has no implementation")
        // Only one patch may own this bar. Rambler Waveform Animation draws into the very same
        // draw(Canvas) and would paint over the gradient (or the gradient over its animation), so
        // the second owner fails closed instead of silently double-patching.
        val waveformOwnsBar = instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == "Ldev/abotmaker/ramblerenhancements/RamblerWaveformRuntime;"
        }
        if (waveformOwnsBar) {
            throw PatchException(
                "Rambler Waveform Animation already owns Gboard's Rambler light bar; turn that " +
                    "patch off to paint the bar with the GLIF gradient.",
            )
        }
        // Gboard paints the band, its glow and its core in separate Canvas passes; every one of
        // them is replaced, otherwise a later solid pass would paint over the gradient.
        val canvasDraws = instructions.withIndex().filter { (_, insn) ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == CANVAS_TYPE && ref.name.startsWith("draw")
        }.map { it.index }
        if (canvasDraws.isEmpty()) throw PatchException("$bar->draw never calls a Canvas draw method")

        canvasDraws.forEach { index -> drawMethod.replaceInstruction(index, GRADIENT_CALL) }
    }
}