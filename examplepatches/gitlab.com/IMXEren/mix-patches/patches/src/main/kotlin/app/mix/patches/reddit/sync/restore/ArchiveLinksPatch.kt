/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.restore

import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.patch.patch

private const val ARCHIVE_LINKS = "Lapp/mix/extension/syncforreddit/restore/ArchiveLinks;"

private val archiveLinksResources = patch {
    execute {
        addPostMenuRows(
            "more_external",
            Triple("mix_wayback", "Open in Wayback Machine", "@drawable/outline_history_24"),
            Triple("mix_archive_is", "Open in archive.is", "@drawable/outline_link_24"),
        )
    }
}

@Suppress("unused")
val archiveLinksPatch = patch(
    name = "Add archive links to post menu",
    default = true,
) {
    dependsOn(archiveLinksResources)
    compatibleWith(COMPATIBILITY_SYNC)
    execute {
        onPostMenuShown("$ARCHIVE_LINKS->attach")
    }
}
