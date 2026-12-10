package app.aqua.patches.zalo

import app.aqua.patches.shared.Constants.COMPATIBILITY_ZALO
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

private const val MAPS_API_KEY_META = "com.google.android.geo.API_KEY"

@Suppress("unused")
val customMapsApiKeyPatch = patch(
    name = "Custom Google Maps API key",
    description = "Replaces Zalo's Google Maps API key with your own so Maps and live location sharing keep " +
        "working after the app is re-signed. Create a Maps SDK for Android key in Google Cloud Console and " +
        "restrict it to package com.zing.zalo with the SHA-1 of the key that signs your patched app " +
        "(Morphe Manager shows it), or leave the key unrestricted. Does nothing while the key is empty.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    val apiKey by stringOption(
        key = "apiKey",
        default = "",
        title = "Google Maps API key",
        description = "Your own Maps SDK for Android API key (starts with \"AIza\"). Leave empty to keep Zalo's key.",
        required = false,
    )

    execute {
        val key = apiKey?.trim().orEmpty()
        if (key.isEmpty()) return@execute
        check(key.none { it.isWhitespace() || it == '"' || it == '<' || it == '>' }) {
            "Google Maps API key contains invalid characters"
        }

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val entries = (0 until application.childNodes.length)
                .map { application.childNodes.item(it) }
                .filterIsInstance<Element>()
                .filter { it.tagName == "meta-data" && it.getAttribute("android:name") == MAPS_API_KEY_META }
            check(entries.size <= 1) { "Multiple $MAPS_API_KEY_META entries in AndroidManifest.xml" }
            val entry = entries.singleOrNull() ?: document.createElement("meta-data").apply {
                setAttribute("android:name", MAPS_API_KEY_META)
                application.appendChild(this)
            }
            entry.setAttribute("android:value", key)
        }
    }
}
