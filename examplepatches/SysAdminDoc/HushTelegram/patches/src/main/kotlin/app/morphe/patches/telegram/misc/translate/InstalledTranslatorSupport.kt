/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** The Translator app somebody can pick as their translation service (InstalledTranslator.java). */
internal const val TRANSLATOR_APP = "dev.davidv.translator"

/** Android 11 and newer hide an installed app from one that doesn't name it. */
internal val translatorVisibilityPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val root = document.documentElement
            val existing = document.getElementsByTagName("queries")
            if (existing.length > 1 || existing.length == 1 && existing.item(0).parentNode != root) {
                throw PatchException("Translate with an outside service: ambiguous package-visibility declarations (before editing)")
            }
            val queries = existing.item(0) as? Element ?: document.createElement("queries").also(root::appendChild)
            val packages = queries.getElementsByTagName("package")
            if ((0 until packages.length).none { (packages.item(it) as Element).getAttribute("android:name") == TRANSLATOR_APP }) {
                queries.appendChild(document.createElement("package").apply { setAttribute("android:name", TRANSLATOR_APP) })
            }
        }
    }
}
