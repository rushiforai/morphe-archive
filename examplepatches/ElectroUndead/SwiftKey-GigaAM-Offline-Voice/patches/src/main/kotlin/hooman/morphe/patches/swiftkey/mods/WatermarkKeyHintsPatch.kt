package hooman.morphe.patches.swiftkey.mods

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.writeRegister
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import hooman.morphe.patches.swiftkey.swiftKeyCompatibility

// Adapted from gusruben/swiftkey-mods, GPL-3.0; Morphe integration by ElectroUndead.
private const val EXTENSION_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyHintWatermark;"
private const val SETTINGS_CLASS_DESCRIPTOR =
    "Lapp/morphe/extension/swiftkey/mods/settings/ModSettings;"
private const val EXTENSION_HINT_CONTENT_INTERFACE =
    "Lapp/morphe/extension/swiftkey/mods/visual/KeyHintWatermark\$HintContent;"

private const val DRAWABLE = "Landroid/graphics/drawable/Drawable;"
private const val OBJECT = "Ljava/lang/Object;"

private val Instruction.methodRef get() = (this as? ReferenceInstruction)?.reference as? MethodReference
private val Instruction.stringRef get() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private val Instruction.fieldRef get() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.isBooleanValue() = opcode == Opcode.INVOKE_VIRTUAL && methodRef?.let {
    it.definingClass == "Ljava/lang/Boolean;" && it.name == "booleanValue"
} == true

// Key content that stacks a top label (the long-press symbol) over a bottom one (the letter).
private object HintContentToString : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("{Bottom: ", ", Top: "),
)

// The "Long-press symbols" setting. While it's off, the layout drops every key's top label.
private object AlwaysShowTopTextPreference : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("pref_should_always_show_top_text"),
)

// Builds a key's drawable for the theme (same anchor as the key draw hook).
private object WatermarkKeyDrawableFactory : Fingerprint(strings = listOf("area", "styleId", "subStyle"))

/**
 * Finds the field written to the StringBuilder right after the given label in a
 * generated toString: walk back from the append that consumes the field value
 * to the instruction that wrote that register (Morphe's [writeRegister]).
 */
private fun Method.findFieldFromToString(fieldName: String): FieldReference {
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
val watermarkKeyHintsPatch = bytecodePatch(
    name = "Hint watermarks",
    description = "Draws each key's long-press symbol as a large translucent watermark behind the letter, clipped to the key, instead of a small corner hint. Works with any theme and replaces the Long-press symbols setting.",
    default = false,
) {
    compatibleWith(swiftKeyCompatibility)
    dependsOn(keyDrawHookPatch)
    extendWith("extensions/swiftkey.mpe")

    execute {
        mutableClassDefBy(EXTENSION_CLASS_DESCRIPTOR)
            .methods.singleOrNull { it.name == "isPatchEnabled" }
            ?.replaceInstructions(0, "const/4 v0, 0x1\nreturn v0")
            ?: throw PatchException("Could not find KeyHintWatermark.isPatchEnabled()")

        // With the setting off, the layout drops each key's top label before the key is built,
        // so there would be nothing to draw. The stock hint is hidden below instead. With the
        // watermark switched off in Mods, the user's own setting applies again.
        val alwaysShowTopText = mutableClassDefBy(AlwaysShowTopTextPreference.method.definingClass)
            .methods.single { it.toString() == AlwaysShowTopTextPreference.method.toString() }
        if (alwaysShowTopText.implementation!!.registerCount <=
            alwaysShowTopText.parameterTypes.size + 1) {
            throw PatchException("No free register in the long-press symbols setting getter")
        }
        alwaysShowTopText.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $SETTINGS_CLASS_DESCRIPTOR->watermarkHints()Z
                move-result v0
                if-eqz v0, :stock_setting
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("stock_setting", alwaysShowTopText.getInstruction(0)),
        )

        // Letter keys with a long-press symbol have content that stacks a top label over the letter.
        val hintContentToString = HintContentToString.method
        val contentType = hintContentToString.definingClass
        val topField = hintContentToString.findFieldFromToString(", Top: ")
        val contentClass = mutableClassDefBy(contentType)

        // Its render reads one boolean: whether the key's theme style shows top text. If so it
        // splits the key between both labels; if not it renders the letter alone, centred.
        val renderMethod = contentClass.methods.singleOrNull { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                method.implementation?.instructions?.any { it.isBooleanValue() } == true
        } ?: throw PatchException("Could not find the hint content's render method")
        val renderParameters = renderMethod.parameterTypes.map(CharSequence::toString)
        if (renderParameters.size != 3) throw PatchException("Unexpected render method $renderMethod")
        val renderInstructions = renderMethod.instructions.toList()

        // The last label render is the letter alone, in the main text style.
        val letterRenderIndex = renderInstructions.indexOfLast {
            it.opcode == Opcode.INVOKE_INTERFACE && it.methodRef?.let { reference ->
                reference.name == renderMethod.name && reference.returnType == renderMethod.returnType &&
                    reference.parameterTypes.map(CharSequence::toString) == renderParameters
            } == true
        }.takeIf { it > 0 } ?: throw PatchException("Could not find the letter's render call")
        val labelRenderMethod = renderInstructions[letterRenderIndex].methodRef!!
        val mainStyleField = renderInstructions[letterRenderIndex - 1].takeIf {
            it.opcode == Opcode.SGET_OBJECT && it.fieldRef?.type == renderParameters[2]
        }?.fieldRef ?: throw PatchException("Could not find the main text style")
        if (topField.type != labelRenderMethod.definingClass) {
            throw PatchException("The top label field $topField is not key content")
        }

        // Lets the extension render the top label like the letter, to read its text and font.
        (contentClass.interfaces as MutableList<String>).add(EXTENSION_HINT_CONTENT_INTERFACE)
        contentClass.methods.add(
            MutableMethod(
                ImmutableMethod(
                    contentType,
                    "patch_buildHint",
                    listOf(OBJECT, OBJECT).map { ImmutableMethodParameter(it, emptySet(), null) },
                    DRAWABLE,
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                    emptySet(),
                    emptySet(),
                    ImmutableMethodImplementation(5, emptyList(), emptyList(), emptyList()),
                ),
            ).apply {
                addInstructions(
                    0,
                    """
                        iget-object v0, p0, $topField
                        check-cast p1, ${renderParameters[0]}
                        check-cast p2, ${renderParameters[1]}
                        sget-object v1, $mainStyleField
                        invoke-interface { v0, p1, p2, v1 }, $labelRenderMethod
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                )
            },
        )

        val flagIndex = renderMethod.instructions.toList().indexOfFirst { it.isBooleanValue() }
        if (renderMethod.getInstruction<Instruction>(flagIndex + 1).opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Could not find the top text flag in $renderMethod")
        }
        val flagRegister = renderMethod.getInstruction<OneRegisterInstruction>(flagIndex + 1).registerA

        // Hide the stock corner hint: the letter renders alone and centred, as with the setting off.
        renderMethod.addInstructions(
            flagIndex + 2,
            """
                invoke-static/range { v$flagRegister .. v$flagRegister }, $EXTENSION_CLASS_DESCRIPTOR->showStockTopText(Z)Z
                move-result v$flagRegister
            """.trimIndent(),
        )

        // The renderer and style are untouched at entry.
        renderMethod.addInstructions(
            0,
            "invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS_DESCRIPTOR->onRenderHintContent($OBJECT$OBJECT$OBJECT)V",
        )

        // The content renders while the key drawable is built; hand its top label to that drawable.
        val factoryMethod = mutableClassDefBy(WatermarkKeyDrawableFactory.method.definingClass)
            .methods.single { it.toString() == WatermarkKeyDrawableFactory.method.toString() }
        factoryMethod.instructions.withIndex()
            .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }.reversed().forEach { index ->
                val register = factoryMethod.getInstruction<OneRegisterInstruction>(index).registerA
                factoryMethod.addInstructions(
                    index,
                    "invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS_DESCRIPTOR->onKeyDrawableCreated($DRAWABLE)V",
                )
            }

        factoryMethod.addInstructions(0, "invoke-static { }, $EXTENSION_CLASS_DESCRIPTOR->clearPendingHint()V")
    }
}
