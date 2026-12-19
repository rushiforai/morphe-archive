package app.larptok.patches.custom

import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FONT = "Lapp/larptok/extension/custom/LarptokFont;"
private const val TYPEFACE = "Landroid/graphics/Typeface;"
/** TikTok's own UI font, which its font engine names. */
private const val ENGINE_MARKER = "font/TikTokSans-VF.otf"
/** The variable-font build: (axes, weight, italic) -> Typeface. */
private val VARIATION = listOf("[Landroid/graphics/fonts/FontVariationAxis;", "I", "Z")
/** The static build from an asset path: (path) -> Typeface. */
private val ASSET = listOf("Ljava/lang/String;")

private fun Method.parameters() = parameterTypes.map(CharSequence::toString)

private fun ClassDef.isFontEngine(): Boolean =
    methods.any { m -> m.returnType == TYPEFACE && m.parameters() == VARIATION } &&
        methods.any { m -> m.returnType == TYPEFACE && m.parameters() == ASSET } &&
        methods.any { m ->
            m.implementation?.instructions?.any { it.getReference<StringReference>()?.string == ENGINE_MARKER } == true
        }

/**
 * Every interface typeface TikTok's font engine builds passes LarptokFont.apply on its way out,
 * which swaps in the chosen font in the same weight. The variable build first hands over the
 * weight and italic it was asked for.
 */
internal fun BytecodePatchContext.hookFonts() {
    val engines = mutableListOf<ClassDef>()
    classDefForEach { if (it.isFontEngine()) engines += it }
    if (engines.isEmpty()) throw PatchException("Customization: no font engine naming $ENGINE_MARKER found.")
    var hooked = 0
    engines.forEach { engine ->
        val owner = mutableClassDefBy(engine)
        owner.methods.filter { it.returnType == TYPEFACE && (it.parameters() == VARIATION || it.parameters() == ASSET) }
            .forEach { method ->
                val returns = method.implementation!!.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }.map { it.index }
                for (index in returns.asReversed()) {
                    val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                    method.addInstructionsAtControlFlowLabel(
                        index,
                        """
                            invoke-static/range { v$register .. v$register }, $FONT->apply($TYPEFACE)$TYPEFACE
                            move-result-object v$register
                        """,
                    )
                }
                if (method.parameters() == VARIATION) {
                    // The weight and italic flag are the second and third parameters, side by side.
                    val first = if (AccessFlags.STATIC.isSet(method.accessFlags)) 1 else 2
                    method.addInstructions(
                        0,
                        "invoke-static/range { p$first .. p${first + 1} }, $FONT->style(IZ)V",
                    )
                }
                hooked++
            }
    }
    if (hooked == 0) throw PatchException("Customization: the font engine has no typeface builders.")
}
