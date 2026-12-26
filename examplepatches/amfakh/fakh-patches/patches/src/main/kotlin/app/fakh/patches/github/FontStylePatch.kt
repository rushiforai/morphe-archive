/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.FONT_STYLE
import app.fakh.patches.github.shared.Constants.MONOSPACE_FONT_STYLE
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The app's ResourcesCompat.getFont with all its arguments, which the shorter overloads call. R8 renames it, so it is
 * found by its signature.
 */
private object GetFontFingerprint : Fingerprint(
    returnType = "Landroid/graphics/Typeface;",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameters.size == 7 &&
            method.parameters[0].type == "Landroid/content/Context;" &&
            method.parameters[1].type == "I" &&
            method.parameters[2].type == "Landroid/util/TypedValue;" &&
            method.parameters[3].type == "I" &&
            method.parameters[5].type == "Z" &&
            method.parameters[6].type == "Z"
    },
)

/** The class of AppCompat's text setup, found by its text view field and the two methods the patch hooks. */
private fun isTextHelper(classDef: ClassDef) =
    classDef.fields.any { it.type == "Landroid/widget/TextView;" } &&
        classDef.methods.any { it.parameterTypes.map(Any::toString) == listOf("Landroid/util/AttributeSet;", "I") && it.returnType == "V" } &&
        classDef.methods.any { it.parameterTypes.map(Any::toString) == listOf("Landroid/content/Context;", "I") && it.returnType == "V" } &&
        classDef.methods.any { m -> m.implementation?.instructions?.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "Unknown auto-size text type: " } == true }

/** AppCompat's text setup when a TextView is inflated. */
private object LoadFromAttributesFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/util/AttributeSet;", "I"),
    custom = { _, classDef -> isTextHelper(classDef) },
)

/** AppCompat's text setup when a TextView gets a text appearance. */
private object SetTextAppearanceFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
    custom = { _, classDef -> isTextHelper(classDef) },
)

/** The web clients of the app, whose pages and requests the patch hooks. */
private object PageFinishedFingerprint : Fingerprint(
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    custom = { method, classDef -> classDef.superclass == "Landroid/webkit/WebViewClient;" && method.implementation != null },
)

private object InterceptRequestFingerprint : Fingerprint(
    name = "shouldInterceptRequest",
    returnType = "Landroid/webkit/WebResourceResponse;",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/WebResourceRequest;"),
    custom = { method, classDef -> classDef.superclass == "Landroid/webkit/WebViewClient;" && method.implementation != null },
)

/** The binding shared by the numbered lines of files and diffs. */
private object NumberedLineBindingFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    custom = { method, classDef ->
        method.parameterTypes.map(CharSequence::toString).drop(1) == listOf(
            "Landroid/view/View;", "Landroid/widget/TextView;",
            "Landroidx/constraintlayout/widget/ConstraintLayout;", "Landroid/widget/TextView;",
        ) && classDef.fields.count { it.type == "Landroid/widget/TextView;" } == 2
    },
)

internal val fontStyleHooks = patch {
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        val binding = NumberedLineBindingFingerprint.method
        val returns = binding.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
        if (returns.isEmpty()) throw PatchException("GitHub: numbered line binding has no return")
        returns.reversed().forEach { (index, _) ->
            binding.addInstructions(
                index,
                """
                    invoke-static/range { p3 .. p3 }, Lapp/fakh/extension/github/FontStyle;->monoLine(Landroid/widget/TextView;)V
                    invoke-static/range { p5 .. p5 }, Lapp/fakh/extension/github/FontStyle;->monoLine(Landroid/widget/TextView;)V
                """.trimIndent(),
            )
        }

        val base = GetFontFingerprint.method
        val getFont = mutableClassDefBy(base.definingClass).methods.first { it.name == base.name && it.parameterTypes == base.parameterTypes }
        if (getFont.implementation!!.registerCount - getFont.parameterTypes.size - 1 < 1) {
            throw PatchException("The app's getFont has no free register.")
        }

        // Text that names no font is given the picked one once AppCompat has set it up. The view is kept at the start,
        // since the setup reuses its own registers by the end, and the call replaces each return.
        listOf(LoadFromAttributesFingerprint, SetTextAppearanceFingerprint).forEach { fingerprint ->
            val method = fingerprint.method
            val view = fingerprint.classDef.fields.first { it.type == "Landroid/widget/TextView;" }
            val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            if (returns.isEmpty()) throw PatchException("AppCompat's text setup no longer ends with a return.")
            returns.reversed().forEach { (index, _) ->
                method.replaceInstruction(index, "invoke-static {}, Lapp/fakh/extension/github/FontStyle;->end()V")
                method.addInstruction(index + 1, "return-void")
            }
            method.addInstructions(
                0,
                """
                    move-object/from16 v0, p0
                    iget-object v0, v0, ${view.definingClass}->${view.name}:Landroid/widget/TextView;
                    invoke-static { v0 }, Lapp/fakh/extension/github/FontStyle;->begin(Landroid/widget/TextView;)V
                """.trimIndent(),
            )
        }

        // The markdown pages of the app (issues, pull requests, READMEs) get the font through one injected style rule.
        PageFinishedFingerprint.matchAllOrNull().orEmpty().forEach {
            it.method.addInstruction(0, "invoke-static { p1, p2 }, Lapp/fakh/extension/github/FontStyle;->page(Landroid/webkit/WebView;Ljava/lang/String;)V")
        }
        InterceptRequestFingerprint.matchAllOrNull().orEmpty().filter { it.method.implementation!!.registerCount - 3 >= 1 }.forEach {
            it.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static { p1, p2 }, Lapp/fakh/extension/github/FontStyle;->font(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;
                    move-result-object v0
                    if-eqz v0, :keep
                    return-object v0
                    :keep
                    nop
                """.trimIndent(),
            )
        }

        getFont.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, Lapp/fakh/extension/github/FontStyle;->override(Landroid/content/Context;I)Landroid/graphics/Typeface;
                move-result-object v0
                if-eqz v0, :keep
                return-object v0
                :keep
                nop
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val fontStylePatch = patch(
    name = "Font style",
    description = "Lets you use your system font or a font file you pick instead of the font the app comes with. Code keeps its monospace font.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(fontStyleHooks)
    execute { register(FONT_STYLE) }
}

@Suppress("unused")
val monospaceFontStylePatch = patch(
    name = "Monospace font style",
    description = "Lets you choose the system monospace font or a font file for code.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(fontStyleHooks)
    execute { register(MONOSPACE_FONT_STYLE) }
}
