/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.clone

import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants.COMPATIBILITY_GBOARD
import app.jigar.patches.universal.OriginalApp
import app.jigar.patches.universal.menuPatch
import app.jigar.patches.universal.recordOriginalAppPatch
import app.jigar.patches.universal.renamePackage
import app.jigar.patches.universal.replaceStrings
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** Gboard ships with most phones and cannot be removed, so the patched copy installs beside it. */
private const val SUFFIX = ".jigar"

/** The name the copy shows in the keyboard picker and the app list unless the user types their own. */
private const val LABEL = "Gboard (Jigar)"

/** Resolved when the manifest is rewritten, so it sees the name typed on the patching screen. */
private var labelProvider: () -> String = { LABEL }

/** Also resolved late: whether the copy keeps an icon in the app drawer. Off unless the user asks for it. */
private var showIconProvider: () -> Boolean = { false }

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
            val label = labelProvider()
            (document.getElementsByTagName("application").item(0) as Element).setAttribute("android:label", label)
            val services = document.getElementsByTagName("service")
            for (index in 0 until services.length) {
                val service = services.item(index) as Element
                if (service.getAttribute("android:permission") == "android.permission.BIND_INPUT_METHOD") {
                    service.setAttribute("android:label", label)
                }
            }
            // Gboard ships a launcher entry gated by bool/show_launcher_icon, which is true in this version, so the
            // copy would otherwise appear in the app drawer beside the original. The icon is off unless asked for;
            // the keyboard is still chosen in Settings, System, Languages and input.
            if (!showIconProvider()) {
                val activities = document.getElementsByTagName("activity")
                for (index in 0 until activities.length) {
                    val activity = activities.item(index) as Element
                    if (!activity.getAttribute("android:name").endsWith(".launcher.LauncherActivity")) continue
                    activity.setAttribute("android:enabled", "false")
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
 * The package becomes `com.google.android.inputmethod.latin.jigar`, so the patched Gboard installs as a second
 * keyboard and the one that came with the phone stays untouched. Gboard names its own content providers in its code
 * (clipboard, stickers, its settings search), and those names are rewritten the same way so the copy talks to its
 * own providers rather than the original's. Pick the copy in Settings, Keyboards; the original keeps working.
 */
@Suppress("unused")
val gboardInstallAlongsidePatch = bytecodePatch(
    name = "Install next to the original (Gboard)",
    description = "Installs as a separate keyboard next to the Gboard that came with the phone, under a name of " +
        "your choosing.",
    default = true,
) {
    category("Install")
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(menuPatch, gboardMenuEntryPatch, renameManifest)

    // A second keyboard called "Gboard" cannot be told from the original in the picker, so the copy may be named.
    val appName = stringOption(
        "gboardAppName",
        LABEL,
        null,
        "App name",
        "The name the patched copy shows in the keyboard picker and the app list.",
        false,
    )
    labelProvider = { appName.value?.takeIf { it.isNotBlank() } ?: LABEL }
    val appIcon by booleanOption(
        key = "gboardShowIcon",
        default = false,
        title = "Show in the app drawer",
        description = "Puts the copy in the app list with its own icon, next to the Gboard that came with the phone. " +
            "Off by default: it is still chosen in Settings, System, Languages and input.",
    )
    showIconProvider = { appIcon == true }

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
