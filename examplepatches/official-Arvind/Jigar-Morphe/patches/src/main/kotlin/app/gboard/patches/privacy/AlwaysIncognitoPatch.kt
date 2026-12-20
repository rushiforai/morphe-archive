/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.privacy

import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val IME_SERVICE = "Landroid/inputmethodservice/InputMethodService;"

/**
 * Gboard's own keyboard service: the one class that extends InputMethodService. The framework calls these two
 * methods by name, so R8 keeps them, and every text box Gboard opens passes through them first.
 */
private fun startInput(name: String) = Fingerprint(
    name = name,
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    custom = { _, classDef -> classDef.superclass == IME_SERVICE },
)

private val onStartInput = startInput("onStartInput")
private val onStartInputView = startInput("onStartInputView")

/**
 * Incognito is Gboard's own mode: it is what turns on in a browser's private tab, when the app sets the
 * "no personalised learning" flag on the text box. Gboard then stops learning words and stops saving them to its
 * history, but still suggests and corrects from what it already knows. This sets that flag on every text box, so
 * the mode is on everywhere once the switch on the Jigar Morphe screen is turned on. It starts off: Gboard blocks
 * voice typing (and Rambler) in incognito.
 */
/** The app picker on the Jigar Morphe screen lists the launcher's apps; Android 11+ hides them without this. */
private val launcherQuery = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val queries = document.createElement("queries")
            val intent = document.createElement("intent")
            intent.appendChild(document.createElement("action").also { it.setAttribute("android:name", "android.intent.action.MAIN") })
            intent.appendChild(
                document.createElement("category").also { it.setAttribute("android:name", "android.intent.category.LAUNCHER") },
            )
            queries.appendChild(intent)
            document.documentElement.appendChild(queries)
        }
    }
}

val gboardAlwaysIncognitoPatch = bytecodePatch(
    name = "Incognito (Gboard)",
    description = "Keeps incognito on in the apps you pick, or in all apps: nothing typed there is learned or " +
        "saved. Off to start. Voice typing is off in incognito.",
) {
    category("Feature")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(menuPatch, gboardMenuEntryPatch, launcherQuery, menuFlagPatch("app.jigar.menu.gboardincognito"))
    execute {
        for (fingerprint in listOf(onStartInput, onStartInputView)) {
            fingerprint.method.addInstructions(
                0,
                "invoke-static/range {p1 .. p1}, Lapp/jigar/extension/GboardIncognito;->apply(Landroid/view/inputmethod/EditorInfo;)V",
            )
        }
    }
}
