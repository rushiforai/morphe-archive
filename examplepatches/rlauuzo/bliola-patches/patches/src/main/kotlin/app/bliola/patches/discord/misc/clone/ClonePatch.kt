// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.misc.clone

import app.bliola.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

private const val DISCORD_PACKAGE = "com.discord"

@Suppress("unused")
val clonePatch = patch(
    name = "Clone",
    description = "Changes the package name and the app name, so the patched app installs alongside Discord. " +
            "Purchases and linking a Samsung account may not work in the clone.",
    default = false
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    val packageName by stringOption(
        key = "packageName",
        default = "com.discord.bliola",
        title = "Package name",
        description = "The package name of the clone. Each clone on a phone needs its own.",
        required = true
    ) {
        it?.matches(Regex("""[a-zA-Z]\w*(\.[a-zA-Z]\w*)+""")) == true
    }

    val appName by stringOption(
        key = "appName",
        default = "Bliola",
        title = "App name",
        description = "The name of the clone on the home screen.",
        required = true
    ) {
        !it.isNullOrBlank()
    }

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.setAttribute("package", packageName!!)

            // Android refuses to install an app that declares a permission or provider of another app.
            listOf(
                "permission" to "android:name",
                "uses-permission" to "android:name",
                "provider" to "android:authorities"
            ).forEach { (element, attribute) ->
                manifest.elements(element).forEach {
                    val value = it.attribute(attribute)!!
                    if (value.startsWith("$DISCORD_PACKAGE.")) {
                        it.setAttribute(attribute, value.replaceFirst(DISCORD_PACKAGE, packageName!!))
                    }
                }
            }
        }

        resourceXml("res/values/strings.xml").use { it.resource("app_name").text = appName!! }
    }
}
