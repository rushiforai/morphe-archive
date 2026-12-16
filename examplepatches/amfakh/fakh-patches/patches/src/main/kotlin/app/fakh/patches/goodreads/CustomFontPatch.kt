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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch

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
