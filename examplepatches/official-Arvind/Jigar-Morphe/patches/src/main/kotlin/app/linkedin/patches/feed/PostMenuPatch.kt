/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.linkedin.patches.feed

import app.linkedin.patches.shared.Constants.COMPATIBILITY_LINKEDIN
import app.linkedin.patches.shared.markIncluded
import app.linkedin.patches.shared.sduiComponentFilterPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val postMenuPatch = bytecodePatch(
    name = "Post menu items",
    description = "Adds Copy text, Download photos and videos, and Save document as PDF to the ⋯ menu of posts.",
    default = true
) {
    category("Feed")
    compatibleWith(COMPATIBILITY_LINKEDIN)

    // The menu is edited and the posts are remembered in the SDUI component hook.
    dependsOn(sduiComponentFilterPatch)

    execute { markIncluded("isPostMenuIncluded") }
}
