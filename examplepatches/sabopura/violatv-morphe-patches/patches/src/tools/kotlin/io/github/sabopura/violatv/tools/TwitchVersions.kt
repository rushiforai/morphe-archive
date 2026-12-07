package io.github.sabopura.violatv.tools

import io.github.sabopura.violatv.supportedTwitch
import java.io.File

/**
 * Writes the Twitch versions ViolaTV declares and the features each leaves out, for gate S2 (gates/versions.py):
 * `[{"version":"32.2.0","leftOut":[]},…]`, newest first.
 *
 * usage: twitchVersions <out.json>
 */
fun main(args: Array<String>) {
    File(args[0]).apply { parentFile.mkdirs() }.writeText(versionsJson() + "\n")
}

fun versionsJson(): String = supportedTwitch.joinToString(",", "[", "]") { version ->
    "{\"version\":\"${version.version}\",\"leftOut\":" + version.leftOut.joinToString(",", "[", "]") { "\"${it.id}\"" } + "}"
}
