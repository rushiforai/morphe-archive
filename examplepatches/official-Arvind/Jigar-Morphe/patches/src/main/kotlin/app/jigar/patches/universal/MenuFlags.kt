/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.jigar.patches.universal

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Marks a patch as applied in the manifest, where the Jigar Morphe screen reads it. Every patch that
 * has something to say about itself calls this so the screen can list it as applied.
 */
internal fun Document.addMenuFlag(name: String) {
    val application = getElementsByTagName("application").item(0) as? Element ?: return
    val existing = application.getElementsByTagName("meta-data")
    for (index in 0 until existing.length) {
        val node = existing.item(index) as Element
        if (node.getAttribute("android:name") == name) return
    }
    application.appendChild(createElement("meta-data").also {
        it.setAttribute("android:name", name)
        it.setAttribute("android:value", "true")
    })
}

/** A patch that only writes the manifest flag the Jigar Morphe screen reads to list another patch as applied. */
internal fun menuFlagPatch(name: String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag(name) }
    }
}
