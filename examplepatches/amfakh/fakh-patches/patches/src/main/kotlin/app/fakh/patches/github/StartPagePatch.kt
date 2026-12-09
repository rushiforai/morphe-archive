/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.github

import app.fakh.patches.github.shared.Constants.COMPATIBILITY_GITHUB
import app.fakh.patches.github.shared.Constants.START_PAGE
import app.fakh.patches.shared.register
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/** `MainActivity.onCreate(Bundle)`: the launcher activity, which also receives every link. */
private object MainActivityCreateFingerprint : Fingerprint(
    definingClass = "Lcom/github/android/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val startPagePatch = patch(
    name = "Start page",
    description = "Lets you open the app on Issues or Pull requests instead of Home.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)
    category("Feature")
    dependsOn(githubSettingsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(START_PAGE)

        MainActivityCreateFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p1 }, Lapp/fakh/extension/github/StartPage;->open(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )
    }
}
