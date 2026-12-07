/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.FONT_SIZE
import app.fakh.patches.shared.register
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val fontSizePatch = patch(
    name = "Font size",
    description = "Makes the text of the app smaller or larger than your system font size.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(FONT_SIZE)

        // Every activity puts the scale in its override configuration as it attaches.
        appCompatActivity().methods.first { it.name == "attachBaseContext" }.addInstructions(
            0,
            "invoke-static { p0, p1 }, Lapp/fakh/extension/github/FontSize;->attach(Landroid/app/Activity;Landroid/content/Context;)V",
        )

        // Issue and pull request bodies, comments and READMEs are a WebView, which sizes its text in CSS pixels.
        withMarkdownView("Lapp/fakh/extension/github/FontSize;->markdownView")
    }
}
