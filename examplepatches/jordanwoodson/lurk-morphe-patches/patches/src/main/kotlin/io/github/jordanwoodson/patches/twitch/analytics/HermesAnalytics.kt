package io.github.jordanwoodson.patches.twitch.analytics

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesFunction

/**
 * The React Native code's Spade reporter: `createSpadeReporter` makes one closure that adds an event to its queue
 * (`enqueue`) and one that sends the queue (`flush`). Both are synchronous and their results are dropped, so with
 * [key] on they return undefined at once; the reporter object and its page and session functions stay available.
 */
internal fun HermesBundle.stopSpadeReporter(key: String) = spadeSinks().forEach { returnUndefined(it, key) }

internal fun HermesBundle.spadeSinks(): List<HermesFunction> {
    val made = closures(function("createSpadeReporter"))
    return listOf("enqueue", "flush").map { name ->
        made.singleOrNull { it.name == name } ?: throw PatchException("Twitch: expected one $name in createSpadeReporter")
    }
}
