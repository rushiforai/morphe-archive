package io.github.jordanwoodson.patches.kick.home

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesOp
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "no_feed_refresh"

@Suppress("unused")
val noFeedRefreshPatch = bytecodePatch(
    name = "No automatic feed refresh",
    description = "Keeps Kick's lists as you left them when you come back to the app." + OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch)

    execute {
        neverStale()
        kickSettings.add(
            SwitchSetting(
                KEY,
                "No automatic feed refresh",
                "Kick reloads its lists and pages when you return after five minutes or more. This keeps them as " +
                    "you left them until you pull down to refresh.",
                Section.INTERFACE,
                default = false,
                restart = true,
            ),
        )
    }
}

/**
 * RefreshOnForegroundHandler, mounted once for the whole app, listens to React Native's AppState:
 *
 *     if (wasInBackground && state === 'active') {
 *         if (getNow() - leftAt > 300000) queryClient.invalidateQueries();
 *     }
 *     appState.current = state;
 *
 * Without a filter that reloads every query on screen, so a list jumps to its new top. It is the only reload Kick
 * does by itself: React Query's own refetch on focus, mount, reconnect and interval are off in Kick's client. With the
 * switch on, the time check compares the limit with itself and always takes its way out, past the reload.
 */
private fun neverStale() {
    val handler = kickHermes.functionUsing(
        "refresh on foreground",
        reads = listOf("getNow", "match", "invalidateQueries"),
        loads = listOf("background", "active"),
    )
    val code = kickHermes.instructions(handler)
    val index = code.indices.singleOrNull { code[it].opcode == HermesOp.J_NOT_GREATER }
        ?: throw PatchException("Kick: the refresh on return no longer checks the time once")
    val check = code[index]
    // Past the check: load the query client, read invalidateQueries, call it. The jump goes right behind the call.
    if (code.getOrNull(index + 2)?.propertyId() != kickHermes.stringId("invalidateQueries") ||
        code.getOrNull(index + 4)?.offset != check.target()
    ) {
        throw PatchException("Kick: the refresh on return does something else after its time check")
    }
    val limit = check.bytes[3]
    kickHermes.replaceInstruction(
        handler, KEY, check,
        byteArrayOf(HermesOp.J_STRICT_EQUAL.toByte(), check.bytes[1], limit, limit),
        defaultEnabled = false,
    )
}
