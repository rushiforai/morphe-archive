package app.leoo0x1.patches.discord.misc

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Files that are only useful to a development build of the React Native app:
 *
 * - `assets/sample_assets.html` is the asset-loader sample page.
 * - `DebugProbesKt.bin` is a coroutines debug resource.
 * - The `react_native_dev_server_ip` string leaks an internal build host address.
 */
private val DEBUG_ARTIFACTS = listOf(
    "assets/sample_assets.html",
    "DebugProbesKt.bin",
)

/**
 * Removes development-only files that ship in the release build, and blanks the
 * development server IP address.
 */
@Suppress("unused")
val removeDebugArtifactsPatch = patch(
    name = "Remove debug artifacts",
    description = "Deletes React Native development sample pages and coroutines debug " +
        "resources that ship in the release build, and clears the internal build server " +
        "address that is exposed as a string resource."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        DEBUG_ARTIFACTS.forEach { deleteResource(it) }

        resourceXml("res/values/strings.xml").use { strings ->
            strings.resourceOrNull("react_native_dev_server_ip")?.text = ""
        }
    }
}
