// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.patches.baconreader.layout.quotes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.joancomasfdz.patches.baconreader.misc.extension.EXTENSION_PACKAGE
import io.github.joancomasfdz.patches.baconreader.misc.extension.sharedExtensionPatch
import io.github.joancomasfdz.patches.baconreader.misc.settings.markPatchIncluded
import io.github.joancomasfdz.patches.baconreader.misc.settings.settingsPatch
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER
import io.github.joancomasfdz.patches.shared.Constants.COMPATIBILITY_BACONREADER_PREMIUM

private const val EXTENSION_CLASS_DESCRIPTOR = "$EXTENSION_PACKAGE/quotes/ClearerQuotesPatch;"

// BaconReader draws a quote with Android's default QuoteSpan: a 2 px pure blue line, 2 px from
// the text, which almost disappears on the dark themes. The line is now thicker, set apart from
// the text, and in a color the user picks: one of the theme's (user names' by default, as
// BaconReader draws them in comments) or one of Account colors'.
@Suppress("unused")
val clearerQuotesPatch = bytecodePatch(
    name = "Clearer quotes",
    description = "Draws quotes in comments and posts with a thicker line set apart from the text, " +
        "in a color you pick, the color of user names by default.",
) {
    compatibleWith(COMPATIBILITY_BACONREADER, COMPATIBILITY_BACONREADER_PREMIUM)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        markPatchIncluded("clearerQuotes")

        // Right after the QuoteSpan's constructor, swap it for the extension's line, before the
        // method sets it over the quote's text.
        RedditSpannerBaseAppendElementInternalFingerprint.method.apply {
            val index = RedditSpannerBaseAppendElementInternalFingerprint.instructionMatches[0].index
            val span = getInstruction<FiveRegisterInstruction>(index).registerC
            addInstructions(
                index + 1,
                """
                    invoke-static { v$span }, $EXTENSION_CLASS_DESCRIPTOR->quoteBar(Landroid/text/style/QuoteSpan;)Landroid/text/style/QuoteSpan;
                    move-result-object v$span
                """,
            )
        }
    }
}
