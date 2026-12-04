// SPDX-License-Identifier: AGPL-3.0-or-later

package app.edbfi.patches.rifisfun.layout.typedtext

import app.edbfi.patches.rifisfun.RifPatchStrings
import app.edbfi.patches.rifisfun.rifIsFun
import app.reseam.patch.patch
import app.reseam.patch.resourceRef

private const val PADDING = "android:padding"
private const val MARGIN = "android:layout_margin"

/** Every margin attribute a view's layout params read. */
private val MARGINS = listOf("", "Top", "Bottom", "Left", "Right", "Start", "End", "Horizontal", "Vertical").map { MARGIN + it }

/**
 * The reply box (also used to edit comments and self posts), the new message box and the two modmail boxes, each
 * with one compiled layout. Each holds its whole form in a ScrollView, padded on all sides, whose parent is a
 * FrameLayout, which lays out margins.
 */
private val LAYOUTS = listOf("comment_reply_dialog", "compose_message_dialog", "compose_modmail_dialog", "modmail_reply_dialog")

/**
 * Android's ScrollView ignores its own padding when it scrolls the cursor into view: once a reply is taller than the
 * space above the keyboard, the line being typed sits in the ScrollView's bottom padding, which clips it, so it is cut
 * off at the bottom edge of the box. As a margin instead, the space stays the same and the ScrollView's own area ends
 * where the box does, so the cursor's line stays whole.
 */
val keepTypedTextInView = patch(RifPatchStrings.keepTypedTextInView) {
    description(RifPatchStrings.keepTypedTextInViewDescription)
    compatibleWith(rifIsFun)
    execute {
        // rif's APK shortens resource paths, so each layout is found through the resource table.
        val paths = LAYOUTS.associateWith { name ->
            resources.paths("layout", name).distinct().singleOrNull() ?: error("Expected one compiled layout for $name")
        }
        // Each layout opened is closed, even if opening a later one fails.
        val closers = mutableListOf<() -> Unit>()
        try {
            val documents = paths.mapValues { (_, path) -> files.xml(path).also { closers += it::close } }
            // Check every layout before changing any.
            val scrollViews = documents.map { (name, document) ->
                val scrollView = document.findByTag("ScrollView").singleOrNull()
                    ?: error("Expected one ScrollView in $name")
                val padding = scrollView[PADDING] ?: error("The ScrollView in $name has no padding")
                val margins = MARGINS.filter { scrollView[it] != null }
                check(margins.isEmpty()) { "The ScrollView in $name already has $margins" }
                // The margin keeps the box as it was only if the box is drawn by something else and the
                // ScrollView's parent lays out margins.
                check(scrollView["android:background"] == null) { "The ScrollView in $name has a background of its own" }
                val parent = scrollView.parent?.tag
                check(parent == "FrameLayout") { "The ScrollView in $name sits in $parent, not a FrameLayout" }
                scrollView to padding
            }
            for ((scrollView, padding) in scrollViews) {
                // A reference stays the same resource; a literal such as compose message's 5.0dp stays a dimension.
                val reference = resourceRef(padding)
                if (reference != null) scrollView.setResourceRef(MARGIN, reference) else scrollView[MARGIN] = padding
                scrollView.removeAttribute(PADDING)
            }
        } finally {
            closers.forEach { it() }
        }
    }
}
