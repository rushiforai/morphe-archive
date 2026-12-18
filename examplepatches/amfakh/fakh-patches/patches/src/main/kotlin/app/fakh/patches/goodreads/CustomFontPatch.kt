/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.goodreads.shared.Constants.CUSTOM_FONT
import app.fakh.patches.goodreads.shared.themeSwitchesPatch
import app.fakh.patches.shared.featuresPatch
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The ResourcesCompat.loadFont that every font resource of the app goes through, with the callback of async loads. */
private object LoadFontFingerprint : Fingerprint(
    definingClass = "Landroidx/core/content/res/ResourcesCompat;",
    name = "loadFont",
    returnType = "Landroid/graphics/Typeface;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroid/content/res/Resources;",
        "Landroid/util/TypedValue;",
        "I",
        "I",
        "Landroidx/core/content/res/ResourcesCompat${'$'}FontCallback;",
        "Landroid/os/Handler;",
        "Z",
        "Z",
    ),
)

/** AppCompat's text setup when a TextView is inflated. */
private object LoadFromAttributesFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/widget/AppCompatTextHelper;",
    name = "loadFromAttributes",
)

/** AppCompat's text setup when a TextView gets a text appearance. */
private object SetTextAppearanceFingerprint : Fingerprint(
    definingClass = "Landroidx/appcompat/widget/AppCompatTextHelper;",
    name = "onSetTextAppearance",
)

/** The span that sets the font of a part of a text, such as a user name, over the font of its view. */
private object TextAppearanceSpanFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/CustomTextAppearanceSpan;",
    name = "updateMeasureState",
)

@Suppress("unused")
val customFontPatch = patch(
    name = "Custom font",
    description = "Lets you use your system font or a font file you pick for the app's text, in the Settings screen under Theme.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Theme")
    dependsOn(themeSwitchesPatch, featuresPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(CUSTOM_FONT)

        // Most text names no font, so it is given the picked one once AppCompat has set it up. The view is kept at the
        // start, since the setup reuses its own registers by the end, and the call replaces each return, so a branch
        // that lands on it runs the call too.
        listOf(LoadFromAttributesFingerprint, SetTextAppearanceFingerprint).forEach { fingerprint ->
            val method = fingerprint.method
            val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (returns.isEmpty()) throw PatchException("Goodreads: AppCompat's text setup no longer ends with a return.")
            returns.reversed().forEach { (index, _) ->
                method.replaceInstruction(index, "invoke-static {}, Lapp/fakh/extension/goodreads/CustomFont;->end()V")
                method.addInstruction(index + 1, "return-void")
            }
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v0, v0, Landroidx/appcompat/widget/AppCompatTextHelper;->mView:Landroid/widget/TextView;
                    invoke-static { v0 }, Lapp/fakh/extension/goodreads/CustomFont;->begin(Landroid/widget/TextView;)V
                """.trimIndent(),
            )
        }

        // The span builds the font it draws a part of a text in, which replaces the view's, so that font is swapped too.
        val span = TextAppearanceSpanFingerprint.method
        val created = span.implementation!!.instructions.withIndex().firstOrNull {
            val reference = (it.value as? ReferenceInstruction)?.reference as? MethodReference
            it.value.opcode == Opcode.INVOKE_STATIC && reference?.definingClass == "Landroid/graphics/Typeface;" && reference.name == "create"
        } ?: throw PatchException("Goodreads: the text appearance span no longer creates its font.")
        val register = (span.implementation!!.instructions.elementAt(created.index + 1) as OneRegisterInstruction).registerA
        span.addInstructions(
            created.index + 2,
            """
                invoke-static { v$register }, Lapp/fakh/extension/goodreads/CustomFont;->restyle(Landroid/graphics/Typeface;)Landroid/graphics/Typeface;
                move-result-object v$register
            """.trimIndent(),
        )

        // The arguments sit above v15, so they are copied to low registers for the calls.
        LoadFontFingerprint.method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                move-object/from16 v1, p2
                move/from16 v2, p4
                invoke-static { v0, v1, v2 }, Lapp/fakh/extension/goodreads/CustomFont;->override(Landroid/content/Context;Landroid/util/TypedValue;I)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :keep
                move-object/from16 v1, p5
                if-eqz v1, :done
                move-object/from16 v2, p6
                invoke-virtual { v1, v0, v2 }, Landroidx/core/content/res/ResourcesCompat${'$'}FontCallback;->callbackSuccessAsync(Landroid/graphics/Typeface;Landroid/os/Handler;)V
                :done
                return-object v0
                :keep
                nop
            """.trimIndent(),
        )
    }
}
