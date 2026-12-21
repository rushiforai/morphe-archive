package app.template.patches.runna.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.patchLog
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val STRINGS_XML = "res/values/strings.xml"
private const val MAPS_KEY_NAME = "google_maps_api_key_android"
private val MAPS_KEY_FORMAT = Regex("AIza[0-9A-Za-z_-]{35}")

/**
 * Replaces Runna's Google Maps API key (`google_maps_api_key_android`) with a key
 * the user registered for the re-signed build.
 *
 * Runna ships its key as a string resource referenced by the manifest
 * (`com.google.android.geo.API_KEY` -> `@string/google_maps_api_key_android`).
 * After Morphe re-signs the APK, the stock key fails Google's package +
 * signing-certificate restriction. The Google Maps SDK prints the new certificate
 * while real GMS rejects the token with `INVALID_ARGUMENT`; app-process signature
 * spoofing cannot change that out-of-process check (Runna 9.1.0 / GMS 26.49.34,
 * device P-B). A billing-enabled Maps SDK for Android key restricted to
 * package `com.runbuddy.prod` and the signing certificate's SHA-1 is the known
 * working path (P-D).
 *
 * Pattern adapted for Runna from HushTelegram's `Use registered Maps API key`
 * (SysAdminDoc/HushTelegram, GPL-3.0-only): patch-time Morphe option, default off,
 * strict key validation, fail-closed XML shape validation, no environment variable,
 * no placeholder fallback, and never log/echo the key. Off by default; leaving the
 * option empty keeps Runna's original key.
 */
@Suppress("unused")
val customGoogleMapsKeyPatch = resourcePatch(
    name = "Custom Google Maps API key",
    description = "Replaces Runna's Google Maps API key with your own billing-enabled Google " +
        "Cloud Maps SDK for Android key, restricted to package com.runbuddy.prod and the " +
        "SHA-1 of the signing certificate this patched build uses. Without a matching key " +
        "the map shows only the Google watermark after re-signing because the stock key " +
        "is tied to Runna's certificate. Enter the key in the apiKey option; leave it " +
        "empty to keep Runna's original key. Off by default.",
    default = false,
) {
    category("Fixes")
    compatibleWith(COMPATIBILITY_RUNNA)

    val apiKey by stringOption(
        key = "apiKey",
        default = "",
        title = "Google Maps API key",
        description = "Optional billing-enabled Google Maps SDK for Android key for this " +
            "re-signed Runna build. Leave empty to keep Runna's original key. Create it " +
            "in your own Google Cloud project and restrict it to package com.runbuddy.prod " +
            "plus the signing certificate's SHA-1; do not use the stock key or another " +
            "app's key.",
        required = false,
    ) { value ->
        value == null || value.isBlank() || MAPS_KEY_FORMAT.matches(value.trim())
    }

    execute {
        val key = checkedMapsApiKey(apiKey)
        if (key == null) {
            patchLog("Custom Google Maps API key: apiKey empty — keeping the original key")
            return@execute
        }

        document(STRINGS_XML).use { doc ->
            replaceMapsKeyString(doc, key)
        }
        patchLog(
            "Custom Google Maps API key: replaced $MAPS_KEY_NAME " +
                "(key not logged; length=${key.length})",
        )
    }
}

/** Returns the trimmed key, null for null/blank input, or throws without echoing the input. */
internal fun checkedMapsApiKey(raw: String?): String? {
    val key = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    if (!MAPS_KEY_FORMAT.matches(key)) {
        throw PatchException(
            "Custom Google Maps API key: apiKey must be a 39-character Google API key " +
                "starting with AIza and using only letters, digits, '-' or '_'.",
        )
    }
    return key
}

private fun requireSingleMapsKeyString(document: Document): Element {
    if (document.doctype != null) {
        throw PatchException(
            "Custom Google Maps API key: $STRINGS_XML contains a DOCTYPE declaration; " +
                "refusing to rewrite resources.",
        )
    }
    val root = document.documentElement
    if (root == null || root.tagName != "resources") {
        throw PatchException(
            "Custom Google Maps API key: $STRINGS_XML root is not <resources>; refusing to edit.",
        )
    }
    val nodes = document.getElementsByTagName("string")
    val matches = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
        .filter { it.getAttribute("name") == MAPS_KEY_NAME }
    if (matches.size != 1) {
        throw PatchException(
            "Custom Google Maps API key: expected exactly one <string name=\"$MAPS_KEY_NAME\"> " +
                "in $STRINGS_XML, found ${matches.size}; refusing to edit.",
        )
    }
    val target = matches.single()
    if (target.parentNode !== root || target.getElementsByTagName("*").length != 0) {
        throw PatchException(
            "Custom Google Maps API key: $MAPS_KEY_NAME is not a direct literal string " +
                "under <resources>; refusing to edit.",
        )
    }
    return target
}

/** Applies the key to an in-memory/parsed strings.xml, keeping every other element untouched. */
internal fun replaceMapsKeyString(document: Document, key: String) {
    val cleanKey = checkedMapsApiKey(key)
        ?: throw PatchException("Custom Google Maps API key: apiKey is empty.")
    requireSingleMapsKeyString(document).textContent = cleanKey
}
