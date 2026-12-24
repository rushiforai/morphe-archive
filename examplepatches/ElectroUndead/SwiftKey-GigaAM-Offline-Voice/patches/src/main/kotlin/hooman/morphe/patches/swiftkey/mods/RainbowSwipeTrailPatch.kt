package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.writeRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/visual/RainbowTrailPatch;"
private const val MOD_SETTINGS =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModSettings;"

private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.stringRef get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private object RenderPointToString : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("RenderPoint(point="),
)

private fun Instruction.isPaintSetColor() = opcode == Opcode.INVOKE_VIRTUAL && methodRef?.let {
    it.definingClass == "Landroid/graphics/Paint;" && it.name == "setColor" && it.returnType == "V" &&
        it.parameterTypes.map(CharSequence::toString) == listOf("I")
} == true

// Registers taken by a parameter list, plus p0 for `this`. Long and double take two.
private fun List<String>.parameterRegisterCount() = 1 + sumOf { if (it == "J" || it == "D") 2 else 1 }

/**
 * Finds the field written to the StringBuilder right after the given label in a
 * generated toString: walk back from the append that consumes the field value
 * to the instruction that wrote that register (Morphe's [writeRegister]).
 */
private fun Method.findDistanceField(fieldName: String): FieldReference {
    val instructions = instructions.toList()
    fun indexOfFirst(start: Int, predicate: (Instruction) -> Boolean): Int =
        (start until instructions.size).firstOrNull { predicate(instructions[it]) } ?: -1

    val stringIndex = instructions.indexOfFirst { it.stringRef?.contains(fieldName) == true }
    if (stringIndex < 0) throw PatchException("Could not find usage of string: '$fieldName' in $this")
    val stringRegister = getInstruction<OneRegisterInstruction>(stringIndex).registerA

    val stringUsageIndex = indexOfFirst(stringIndex) {
        it.methodRef?.definingClass == "Ljava/lang/StringBuilder;" &&
            (it as? FiveRegisterInstruction)?.registerD == stringRegister
    }
    if (stringUsageIndex < 0) throw PatchException("Could not find StringBuilder usage in: $this")

    val fieldUsageIndex = indexOfFirst(stringUsageIndex + 1) {
        val ref = it.methodRef
        ref?.definingClass == "Ljava/lang/StringBuilder;" && ref.name == "append"
    }
    if (fieldUsageIndex < 0) throw PatchException("Could not find StringBuilder append usage in: $this")
    val fieldUsageRegister = getInstruction<FiveRegisterInstruction>(fieldUsageIndex).registerD

    var fieldSetIndex = (fieldUsageIndex - 1 downTo 0)
        .firstOrNull { instructions[it].writeRegister == fieldUsageRegister } ?: -1
    if (fieldSetIndex < 0) throw PatchException("Could not find field write in: $this")

    val opcode = instructions[fieldSetIndex].opcode
    if (opcode == Opcode.MOVE_RESULT || opcode == Opcode.MOVE_RESULT_WIDE ||
        opcode == Opcode.MOVE_RESULT_OBJECT) {
        fieldSetIndex--
    }
    return (instructions[fieldSetIndex] as? ReferenceInstruction)?.reference as? FieldReference
        ?: throw PatchException("Field write is not a field reference in: $this")
}

@Suppress("unused")
val rainbowSwipeTrailPatch = bytecodePatch(
    name = "Rainbow swipe trail",
    description = "The Flow swipe trail shimmers in all rainbow colours along its entire length, regardless of the theme.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(modsToolbarPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find RainbowTrailPatch.isPatchEnabled()")

        // ModSettings is also inited by Capital I; init() is idempotent, and this
        // patch must work on a build where Capital I was not selected.
        mutableClassDefBy("Lcom/touchtype/KeyboardService;")
            .methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }
            .addInstructions(0, "invoke-static {p0}, $MOD_SETTINGS->init(Landroid/content/Context;)V")

        val renderPoint = RenderPointToString.method
        val renderPointType = renderPoint.definingClass
        val distanceField = renderPoint.findDistanceField(", distance=")

        fun Method.isTrailDrawMethod() = returnType == "V" &&
            !AccessFlags.STATIC.isSet(accessFlags) &&
            parameterTypes.firstOrNull()?.toString() == "Landroid/graphics/Canvas;" &&
            parameterTypes.any { it.toString() == renderPointType } &&
            implementation?.instructions?.any { it.isPaintSetColor() } == true

        // The trail view draws each stroke one call per segment (or per lone dot), passing the
        // render points involved. Every Flow trail type (LEGACY, SNOW, DEFAULT, LIGHT_DEFAULT) sets
        // the shared Paint's colour in those calls from the theme colours and the point's age.
        // Renderers that never call setColor there (the plain path one) are left alone.
        val drawMethods = mutableListOf<Pair<String, String>>()
        classDefForEach { cls ->
            cls.methods.filter { it.isTrailDrawMethod() }.forEach { drawMethods += cls.type to it.toString() }
        }
        if (drawMethods.isEmpty()) throw PatchException("Could not find the swipe trail draw methods")

        for ((type, signature) in drawMethods) {
            val method = mutableClassDefBy(type).methods.single { it.toString() == signature }
            val parameterTypes = method.parameterTypes.map(CharSequence::toString)
            if (method.implementation!!.registerCount <= parameterTypes.parameterRegisterCount()) {
                throw PatchException("No local register to use in $method")
            }

            // Keep the theme's alpha (the fade-out) but swap the colour for a hue from the extension.
            method.instructions.withIndex()
                .filter { (_, instruction) -> instruction.isPaintSetColor() }
                .map { it.index }.reversed().forEach { index ->
                    val colorRegister = method.getInstruction<FiveRegisterInstruction>(index).registerD
                    method.addInstructions(
                        index,
                        """
                            invoke-static { v$colorRegister }, $EXTENSION_CLASS_DESCRIPTOR->getTrailColor(I)I
                            move-result v$colorRegister
                        """,
                    )
                }

            // The last point parameter is the one being drawn to; its distance along the stroke picks the hue.
            // v0 is an unassigned local at entry. Parameter registers can be above v15, which iget can't address.
            val pointRegister = parameterTypes.take(parameterTypes.lastIndexOf(renderPointType)).parameterRegisterCount()
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p$pointRegister
                    iget v0, v0, $distanceField
                    invoke-static { v0 }, $EXTENSION_CLASS_DESCRIPTOR->setPointDistance(F)V
                """,
            )
        }
    }
}
