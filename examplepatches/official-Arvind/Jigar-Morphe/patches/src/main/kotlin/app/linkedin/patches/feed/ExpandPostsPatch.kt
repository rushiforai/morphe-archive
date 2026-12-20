/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.linkedin.patches.feed

import app.linkedin.patches.shared.Constants.COMPATIBILITY_LINKEDIN
import app.linkedin.patches.shared.Constants.EXTENSION_PACKAGE
import app.linkedin.patches.shared.markIncluded
import app.linkedin.patches.shared.settingsPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

private const val STATE = "Lcom/linkedin/sdui/viewdata/text/ExpansionBehaviorState;"

/**
 * ExpandableTextState(initialText, ellipsis, collapsedText, maxLines, onlyWhenNecessary, ExpansionBehaviorState[, ...]).
 * Matched on the state parameter wherever it sits: 4.1.1283 appended an int after it, so "last parameter" broke.
 */
private val expandableTextState = Fingerprint(
    definingClass = "Lcom/linkedin/android/infra/sdui/components/text/expandableText/ExpandableTextState;",
    name = "<init>",
    custom = { method, _ -> method.parameterTypes.any { it.toString() == STATE } },
)

@Suppress("unused")
val expandPostsPatch = bytecodePatch(
    name = "Expand posts",
    description = "Adds a switch (off by default) that opens long posts already expanded.",
    default = true
) {
    category("Feed")
    compatibleWith(COMPATIBILITY_LINKEDIN)
    dependsOn(settingsPatch)

    execute {
        markIncluded("isExpandPostsIncluded")

        // The state's register is found from its position (p0 is `this`; every parameter before it is one register
        // wide: objects, int and boolean). The range form keeps it safe when it sits above v15.
        val method = expandableTextState.method
        val types = method.parameterTypes.map { it.toString() }
        val before = types.subList(0, types.indexOf(STATE))
        if (before.any { it == "J" || it == "D" }) throw PatchException("LinkedIn: ExpandableTextState has a wide parameter before the state")
        val state = "p${before.size + 1}"
        method.addInstructions(
            0,
            """
                invoke-static/range { $state .. $state }, $EXTENSION_PACKAGE/ExpandPostsPatch;->initialState(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $state
                check-cast $state, $STATE
            """
        )
    }
}
