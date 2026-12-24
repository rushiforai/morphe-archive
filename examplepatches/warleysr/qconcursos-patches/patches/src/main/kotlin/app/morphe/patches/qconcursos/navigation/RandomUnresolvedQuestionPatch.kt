/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.qconcursos.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.qconcursos.shared.BRIDGE_EXTENSION_CLASS
import app.morphe.patches.qconcursos.shared.Constants.COMPATIBILITY_QCONCURSOS
import app.morphe.patches.qconcursos.shared.flutterSemanticsHookPatch
import app.morphe.util.returnEarly

@Suppress("unused")
val randomUnresolvedQuestionPatch = bytecodePatch(
    name = "Random unresolved question",
    description = "Adds a button on the notebook question resolution screen to jump to a random unresolved question using the notebook's own local data without making extra requests."
) {
    compatibleWith(COMPATIBILITY_QCONCURSOS)

    dependsOn(flutterSemanticsHookPatch)

    execute {
        Fingerprint(
            definingClass = BRIDGE_EXTENSION_CLASS,
            name = "isRandomButtonEnabled",
            returnType = "Z"
        ).method.returnEarly(true)
    }
}
