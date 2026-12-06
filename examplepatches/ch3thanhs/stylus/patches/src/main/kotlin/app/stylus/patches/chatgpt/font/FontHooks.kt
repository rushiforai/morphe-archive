package app.stylus.patches.chatgpt.font

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val EXTENSION = "Lapp/stylus/extension/chatgpt/patches/CustomFontPatch;"

internal val chatGptFontHooksPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        decode(PREVIEW_STYLESHEET)
        val application = mutableClassDefBy("Lcom/openai/chatgpt/app/MainApplication;")
        val applicationBase = application.superclass
            ?: throw PatchException("Could not find ChatGPT's application base class.")
        method(applicationBase, "attachBaseContext", "(Landroid/content/Context;)V")
            .addInstructions(0, "invoke-static {p1}, $EXTENSION->initialize(Landroid/content/Context;)V")

        patchComposeTypeface()
        patchValdiTypeface()
    }
}

// These hooks are resolved from method shape instead of the build's obfuscated names.
private fun patchComposeTypeface() {
    val hooks = resolveComposeTypefaceHooks()

    // The Android platform font implementations take the family name, weight, and style.
    for (hook in hooks.platform) {
        hook.method.returnCustomTypeface(
            """
                iget t0, p1, ${hook.weightField.definingClass}->${hook.weightField.name}:I
                invoke-static {p0, t0, p2}, $EXTENSION->composeTypeface(${STRING}II)$TYPEFACE
            """.trimIndent(),
        )
    }

    // The legacy generic-family branch specializes sans-serif before reaching its helper.
    for (hook in hooks.generic) {
        hook.method.returnCustomTypeface(
            """
                iget-object t0, p1, ${hook.familyField.definingClass}->${hook.familyField.name}:$STRING
                iget t1, p2, ${hook.weightField.definingClass}->${hook.weightField.name}:I
                invoke-static {t0, t1, p3}, $EXTENSION->composeTypeface(${STRING}II)$TYPEFACE
            """.trimIndent(),
        )
    }
}

internal fun patchComposeDesignTypeface() {
    // The design system also loads two bundled text faces through Compose resources.
    resolveComposeDesignTypefaceMethod().returnCustomTypeface(
        "invoke-static/range {p1 .. p1}, $EXTENSION->composeDesignTypeface($STRING)$TYPEFACE",
    )
}

private fun patchValdiTypeface() {
    val hooks = resolveValdiTypefaceHooks()

    // The registered-family path covers the C++ text renderer and weighted Android spans.
    hooks.weightedMethod.returnCustomTypeface(
        """
            iget-object t0, p0, ${hooks.descriptorField.definingClass}->${hooks.descriptorField.name}:${hooks.descriptorType}
            iget-object t1, t0, ${hooks.descriptorType}->${hooks.familyField.name}:$STRING
            iget-object t0, t0, ${hooks.descriptorType}->${hooks.nameField.name}:$STRING
            invoke-static {t0, t1, p1, p2}, $EXTENSION->valdiTypeface(${STRING}${STRING}FZ)$TYPEFACE
        """.trimIndent(),
    )

    // The named lookup is also used directly by Valdi's Android text views.
    hooks.namedMethod.returnCustomTypeface(
        """
            iget-object t0, p1, ${hooks.descriptorType}->${hooks.nameField.name}:$STRING
            iget-object t1, p1, ${hooks.descriptorType}->${hooks.enumField.name}:${hooks.enumField.type}
            iget-short t1, t1, ${hooks.weightField.definingClass}->${hooks.weightField.name}:S
            iget t2, p1, ${hooks.descriptorType}->${hooks.styleField.name}:I
            invoke-static {t0, t1, t2}, $EXTENSION->valdiNamedTypeface(${STRING}II)$TYPEFACE
        """.trimIndent(),
    )
}

internal fun patchVisualizationFontFamily(target: ChatGptFont) {
    val method = resolveSpacesVisualizationMethod(target)

    val fontValue = method.implementation!!.instructions.withIndex().singleOrNull { (_, instruction) ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == target.previewFallback
    } ?: throw PatchException("Could not find the Spaces ${target.previewVariable} value.")
    val register = (fontValue.value as OneRegisterInstruction).registerA
    method.replaceInstruction(
        fontValue.index,
        BuilderInstruction31c(
            Opcode.CONST_STRING_JUMBO,
            register,
            ImmutableStringReference("${target.previewFamily},${target.previewFallback}"),
        ),
    )
}

internal fun patchDirectMonospaceSpans() {
    val getMonospace = ImmutableMethodReference(EXTENSION, "monospaceTypeface", emptyList(), TYPEFACE)
    // Some code spans read Typeface.MONOSPACE directly instead of using Compose's resolver.
    for (span in resolveDirectMonospaceSpans()) {
        val fields = span.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction.opcode == Opcode.SGET_OBJECT &&
                    (instruction as? ReferenceInstruction)?.reference.toString() == "$TYPEFACE->MONOSPACE:$TYPEFACE"
            }
            .map { (index, instruction) ->
                index to (instruction as OneRegisterInstruction).registerA
            }
        for ((index, register) in fields.asReversed()) {
            span.replaceInstruction(
                index,
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, getMonospace),
            )
            span.addInstruction(index + 1, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, register))
        }
    }
}

internal fun patchFontFeatureCalls() {
    val paragraph = resolveComposeParagraphMethod()
    if (paragraph.replacePaintCalls() == 0) {
        throw PatchException("Could not find Compose font operations in the paragraph renderer.")
    }

    for (span in resolvePaintSpanMethods()) {
        span.replacePaintCalls()
    }

    for (classDef in resolveValdiPaintClasses()) {
        if (classDef.methods.sumOf { it.replacePaintCalls() } == 0) {
            throw PatchException("Could not find Valdi font operations in ${classDef.type}.")
        }
    }
}

private fun MutableMethod.replacePaintCalls(): Int {
    val instructions = implementation?.instructions ?: return 0
    var count = 0
    for ((index, instruction) in instructions.withIndex()) {
        val call = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        val extensionCall = when (call.toString()) {
            "$PAINT->setTypeface($TYPEFACE)$TYPEFACE" ->
                ImmutableMethodReference(EXTENSION, "setTypeface", listOf(PAINT, TYPEFACE), TYPEFACE)
            "$PAINT->setFontFeatureSettings($STRING)V" ->
                ImmutableMethodReference(EXTENSION, "setFontFeatureSettings", listOf(PAINT, STRING), "V")
            "$TEXT_VIEW->setTypeface($TYPEFACE)V" ->
                ImmutableMethodReference(EXTENSION, "setViewTypeface", listOf(TEXT_VIEW, TYPEFACE), "V")
            "$TEXT_VIEW->setFontFeatureSettings($STRING)V" ->
                ImmutableMethodReference(EXTENSION, "setViewFontFeatureSettings", listOf(TEXT_VIEW, STRING), "V")
            else -> continue
        }
        val replacement = when (instruction.opcode) {
            Opcode.INVOKE_VIRTUAL -> (instruction as FiveRegisterInstruction).run {
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC, registerCount, registerC, registerD, registerE, registerF, registerG,
                    extensionCall,
                )
            }
            Opcode.INVOKE_VIRTUAL_RANGE -> (instruction as RegisterRangeInstruction).run {
                BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, startRegister, registerCount, extensionCall)
            }
            else -> continue
        }
        replaceInstruction(index, replacement)
        count++
    }
    return count
}

private fun MutableMethod.returnCustomTypeface(loadTypeface: String) {
    addInstructions(
        0,
        """
            $loadTypeface
            move-result-object t0
            if-eqz t0, :original
            return-object t0
            :original
            nop
        """.trimIndent(),
    )
}

private fun method(owner: String, name: String, descriptor: String): MutableMethod =
    mutableClassDefBy(owner).methods.singleOrNull {
        it.name == name && it.parameterTypes.joinToString("", "(", ")") + it.returnType == descriptor
    } ?: throw PatchException("Could not find the ChatGPT font hook $owner->$name$descriptor.")
