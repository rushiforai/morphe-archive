/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gboard.patches.clone

import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.loki.patches.universal.OriginalApp
import app.loki.patches.universal.menuPatch
import app.loki.patches.universal.recordOriginalAppPatch
import app.loki.patches.universal.renamePackage
import app.loki.patches.universal.replaceStrings
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Gboard ships with most phones and cannot be removed, so the patched copy installs beside it. */
private const val SUFFIX = ".loki"

/** The name the copy shows in the keyboard picker and the app list. */
private const val LABEL = "Gboard (Loki)"

/** Gboard's own provider authorities, old name to new, as the manifest step renamed them. */
private val renamedAuthorities = mutableMapOf<String, String>()

private val renameManifest = resourcePatch {
    dependsOn(recordOriginalAppPatch)
    execute {
        renamedAuthorities.clear()
        renamedAuthorities.putAll(renamePackage(SUFFIX))
        val renamedPackage = OriginalApp.packageName + SUFFIX
        // Providers not named after the package would clash with the preinstalled Gboard and Android would refuse
        // the install, so every remaining authority gets the suffix too.
        document("AndroidManifest.xml").use { document ->
            // Two keyboards both called "Gboard" cannot be told apart in the keyboard picker, so the copy says so.
            (document.getElementsByTagName("application").item(0) as Element).setAttribute("android:label", LABEL)
            val services = document.getElementsByTagName("service")
            for (index in 0 until services.length) {
                val service = services.item(index) as Element
                if (service.getAttribute("android:permission") == "android.permission.BIND_INPUT_METHOD") {
                    service.setAttribute("android:label", LABEL)
                }
            }
            val providers = document.getElementsByTagName("provider")
            for (index in 0 until providers.length) {
                val provider = providers.item(index) as Element
                val authorities = provider.getAttribute("android:authorities")
                if (authorities.isEmpty()) continue
                provider.setAttribute(
                    "android:authorities",
                    authorities.split(";").joinToString(";") { authority ->
                        if (authority.startsWith(renamedPackage)) authority
                        else (authority + SUFFIX).also { renamedAuthorities[authority] = it }
                    },
                )
            }
        }
    }
}

/**
 * Install next to the original, on by default.
 *
 * The package becomes `com.google.android.inputmethod.latin.loki`, so the patched Gboard installs as a second
 * keyboard and the one that came with the phone stays untouched. Gboard names its own content providers in its code
 * (clipboard, stickers, its settings search), and those names are rewritten the same way so the copy talks to its
 * own providers rather than the original's. Pick the copy in Settings, Keyboards; the original keeps working.
 */
@Suppress("unused")
val gboardInstallAlongsidePatch = bytecodePatch(
    name = "Install next to the original (Gboard)",
    description = "Installs as a separate keyboard, \"Gboard (Loki)\", next to the Gboard that came with the " +
        "phone.",
    default = true,
) {
    category("Install")
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(menuPatch, gboardMenuEntryPatch, renameManifest)

    execute {
        if (renamedAuthorities.isEmpty()) return@execute
        replaceStrings { string ->
            renamedAuthorities[string]
                ?: renamedAuthorities.entries.firstOrNull { (old, _) ->
                    string == "content://$old" || string.startsWith("content://$old/")
                }?.let { (old, new) -> "content://$new" + string.removePrefix("content://$old") }
        }
    }
}
