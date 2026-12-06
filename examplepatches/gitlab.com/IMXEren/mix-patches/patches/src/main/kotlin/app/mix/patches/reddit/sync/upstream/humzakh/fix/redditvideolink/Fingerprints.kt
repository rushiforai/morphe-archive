/*
 * Copyright 2026 humzakh, IMXEren.
 * https://github.com/humzakh/HK-Morphe-Patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.humzakh.fix.redditvideolink

import app.morphe.patcher.Fingerprint

internal object LinkHandlerOpenLinkFingerprint : Fingerprint(
    strings = listOf("Opening strange reddit video link", "Opening link: ")
)
