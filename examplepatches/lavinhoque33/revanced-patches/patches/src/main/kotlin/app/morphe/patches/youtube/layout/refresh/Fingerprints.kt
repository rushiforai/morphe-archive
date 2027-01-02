/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Copyright (C) 2026 lavin33
 * Written by lavin33, 2026-12-04.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.layout.refresh

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/**
 * Creates the circle and adds it as the first child.
 */
internal object SwipeRefreshLayoutConstructorFingerprint : Fingerprint(
    definingClass = "Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;",
    name = "<init>",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        methodCall(name = "addView", parameters = listOf("Landroid/view/View;"))
    )
)
