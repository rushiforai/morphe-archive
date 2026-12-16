/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.FONT_STYLE
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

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

@Suppress("unused")
val fontStylePatch = patch(
    name = "Font style",
    description = "Lets you use your system font or a font file you pick instead of the font the app comes with. Code keeps its monospace font.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(FONT_STYLE)

        val base = GetFontFingerprint.method
        val getFont = mutableClassDefBy(base.definingClass).methods.first { it.name == base.name && it.parameterTypes == base.parameterTypes }
        if (getFont.implementation!!.registerCount - getFont.parameterTypes.size - 1 < 1) {
            throw PatchException("The app's getFont has no free register.")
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
