/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.imagepostselftext

import app.morphe.patcher.Fingerprint

internal object CardSelftextPreviewTextViewExpandedBindFingerprint : Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/cards/CardSelftextPreviewTextView;",
    parameters = listOf("L", "Z"),
    returnType = "V",
)

internal object SimpleSelftextPreviewTextViewExpandedBindFingerprint : Fingerprint(
    definingClass = "Lcom/laurencedawson/reddit_sync/ui/views/posts/simple/SimpleSelftextPreviewTextView;",
    parameters = listOf("L", "Z"),
    returnType = "V",
)
