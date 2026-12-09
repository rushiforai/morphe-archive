/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.patches.instagram.misc.extension

import app.jellyfinsta.patches.instagram.misc.extension.hooks.instagramInitHook
import app.morphe.patches.all.misc.extension.sharedExtensionPatch

val sharedExtensionPatch =
    sharedExtensionPatch(
        listOf("shared", "instagram"),
        instagramInitHook,
    )
