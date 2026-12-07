/*
 * Copyright (C) 2026 fyfixCOM
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.remoteconfig

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val REMOTE_CONFIG_MARKER_ASSET = "assets/hx_block_remote_config"

@Suppress("unused")
val blockRemoteConfigPatch = patch(
    name = "Block remote config",
    description = "Drops hot patch descriptors and promotion overrides from the app/config responses, " +
        "so the server cannot switch back on what the other patches turned off. Hot patches are " +
        "already disabled by the Playback patch.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(REMOTE_CONFIG_MARKER_ASSET, copy = false).writeText("blocked")
    }
}
