/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Document
import org.w3c.dom.Element

// Package visibility for the extension's link opener (shared/Browser.java): without these
// <queries> entries Android 11+ hides browsers and link handlers from queryIntentActivities, so
// the explicit-browser fallback would find nothing.

private const val VIEW = "android.intent.action.VIEW"
private const val BROWSABLE = "android.intent.category.BROWSABLE"
private val BROWSER_SCHEMES = listOf("https", "http")

private fun Element.childElements(tag: String) =
    (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }

/** The manifest's `<queries>` element, created when the app has none. */
internal fun Document.manifestQueries(): Element =
    documentElement.childElements("queries").firstOrNull()
        ?: createElement("queries").also { documentElement.appendChild(it) }

/** Adds `<intent>` VIEW + BROWSABLE queries for http(s); skips any that are already declared. */
internal fun addBrowserQueries() {
    document("AndroidManifest.xml").use { document ->
        val queries = document.manifestQueries()
        BROWSER_SCHEMES.forEach { scheme ->
            val declared = queries.childElements("intent").any { intent ->
                intent.childElements("action").any { it.getAttribute("android:name") == VIEW } &&
                    intent.childElements("category").any { it.getAttribute("android:name") == BROWSABLE } &&
                    intent.childElements("data").any { it.getAttribute("android:scheme") == scheme }
            }
            if (!declared) queries.appendChild(document.createElement("intent").apply {
                appendChild(document.createElement("action").apply { setAttribute("android:name", VIEW) })
                appendChild(document.createElement("category").apply { setAttribute("android:name", BROWSABLE) })
                appendChild(document.createElement("data").apply { setAttribute("android:scheme", scheme) })
            })
        }
    }
}

/** Internal dependency of every patch whose extension code opens web pages through `Browser.open`. */
internal val browserQueriesPatch = patch {
    execute {
        addBrowserQueries()
    }
}
