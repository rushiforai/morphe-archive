package io.github.jordanwoodson.patches.kick.streams

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.chat.kickHttpPatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_DESCRIPTION
import io.github.jordanwoodson.patches.shared.apps.STREAM_FILTER_NAME
import io.github.jordanwoodson.patches.shared.apps.streamFilterSettings

/**
 * Kick's lists come from its API as JSON, so the extension takes hidden items out of the answers (KickHttp and
 * KickStreams) and Kick's own screens, paging and empty states stay as they are.
 */
@Suppress("unused")
val hideStreamsPatch = bytecodePatch(
    name = STREAM_FILTER_NAME,
    description = STREAM_FILTER_DESCRIPTION,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHttpPatch)

    execute {
        kickSettings.add(
            *streamFilterSettings(
                "Covers Home, Browse, category pages and streams in search, from the next time each list loads. " +
                    "Following and a channel's own page keep everything.",
            ),
        )
    }
}
