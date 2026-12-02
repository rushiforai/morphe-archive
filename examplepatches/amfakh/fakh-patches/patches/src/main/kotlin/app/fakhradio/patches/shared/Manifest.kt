/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches.shared

import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Sets `android:enabled="false"` on the manifest entries of type [tag] (`provider`, `receiver`, `service`) named in
 * [names], so Android never instantiates them.
 */
fun Document.disableComponents(tag: String, vararg names: String) {
    val components = getElementsByTagName(tag)
    (0 until components.length).map { components.item(it) as Element }
        .filter { it.getAttribute("android:name") in names }
        .forEach { it.setAttribute("android:enabled", "false") }
}

/** [disableComponents] for `<provider>` entries, which start at process start. */
fun Document.disableProviders(vararg names: String) = disableComponents("provider", *names)
