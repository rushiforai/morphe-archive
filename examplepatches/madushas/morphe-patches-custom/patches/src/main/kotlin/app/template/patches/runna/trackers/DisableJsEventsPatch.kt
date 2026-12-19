package app.template.patches.runna.trackers

import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply

/**
 * Runna ships a pure-JavaScript event tracker that no native patch reaches:
 * `EventsTracker.doFlush` batches app events and POSTs them to a hardcoded
 * endpoint (verified in the decompiled 9.0.0 Hermes bundle:
 * `https://www.runna.com/events`).
 *
 * Snowplow (`@snowplow/react-native-tracker`, namespace "Runna") also sends
 * self-describing events — but its collector endpoint is resolved at runtime
 * (no static URL literal in the bundle), so it cannot be neutralized by a
 * same-length byte rewrite. The gap is recorded in docs/runna.md.
 *
 * The rewrite overwrites the endpoint host with a same-length dead domain
 * (RFC 6761 .invalid) — offsets, string-table lengths and the Hermes footer
 * hash stay intact, so the bundle loads exactly as before and the POST fails
 * fast without retry loops.
 */
private const val EVENTS_URL = "https://www.runna.com/events"
private const val EVENTS_URL_BLOCKED = "https://127.0.0.1.invalid/xx"

@Suppress("unused")
val neutralizeJsEventTrackersPatch = patch(
    name = "Neutralize JavaScript event trackers",
    description = "Points Runna's in-app JavaScript event uploader at a dead endpoint " +
        "so app events never leave the device. The Snowplow endpoint is resolved at " +
        "runtime and cannot be rewritten statically. Works as soon as you patch it in, " +
        "with no switch.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        hermesApply(
            setOf(
                EVENTS_URL.toByteArray(Charsets.UTF_8) to
                    EVENTS_URL_BLOCKED.toByteArray(Charsets.UTF_8),
            ),
            "$HERMES_BUNDLE_PATH (JS event tracker endpoint)",
        )
    }
}
