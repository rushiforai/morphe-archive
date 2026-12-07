/*
 * Copyright (C) 2026 morphe-instaprime contributors
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.instaprime.name

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.instaprime.core.arm64Availability
import app.morphe.patches.instaprime.core.instaPrimeCompatibility
import org.w3c.dom.Element

@Suppress("unused")
val instaPrimeNamePatch = patch(
    name = "App name: Instagram",
    description = "Shows the app as \"Instagram\" in the launcher instead of \"InstaPrime\".",
    default = false,
) {
    compatibleWith(instaPrimeCompatibility())
    availability(arm64Availability(defaultEnabled = false))

    val useInstagramName by booleanOption(
        key = "useInstagramName",
        default = false,
        title = "Use the name Instagram",
        description = "When on, the launcher label is \"Instagram\".",
        required = false,
    )

    execute {
        if (useInstagramName != true) return@execute

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:label", "Instagram")
        }
    }
}
