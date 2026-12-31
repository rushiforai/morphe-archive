/*
 * Rambler Bangla - Opt-in AndroidManifest versionCode spoof patch for original-package installs.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements.patches

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Document

internal const val SPOOF_VERSION_PATCH_NAME = "Spoof Version"
internal const val SPOOF_VERSION_CODE_OPTION_KEY = "version_code"
internal const val SPOOF_VERSION_CODE_DEFAULT = "2100000000"
internal val SPOOF_VERSION_CODE_PRESETS = linkedMapOf(
    "2100000000" to "2100000000",
    "2147483647" to "2147483647",
    "999999999" to "999999999",
)
private val SPOOF_VERSION_CODE_REGEX = Regex("^[1-9][0-9]{0,9}$")

internal fun parseValidSpoofVersionCode(value: String?): Int? {
    if (value == null || !SPOOF_VERSION_CODE_REGEX.matches(value)) return null
    val parsed = value.toLongOrNull() ?: return null
    return if (parsed in 1L..Int.MAX_VALUE.toLong()) parsed.toInt() else null
}

internal fun applySpoofVersionCode(manifestDocument: Document, versionCode: Int) {
    require(versionCode > 0) { "Spoof versionCode must be positive, got $versionCode" }
    val root = manifestDocument.documentElement
    check(root.tagName == "manifest") { "Expected <manifest> root element, found <${root.tagName}>" }
    val versionCodeAttr = root.getAttributeNodeNS(ANDROID_NS, "versionCode")
        ?: root.getAttributeNode("android:versionCode")
        ?: error("AndroidManifest.xml is missing android:versionCode")
    versionCodeAttr.value = versionCode.toString()
    root.getAttributeNodeNS(ANDROID_NS, "versionCodeMajor")?.let(root::removeAttributeNode)
    root.getAttributeNode("android:versionCodeMajor")?.let(root::removeAttributeNode)
}

@Suppress("unused")
val ramblerSpoofVersionPatch = resourcePatch(
    name = SPOOF_VERSION_PATCH_NAME,
    description = "Raises AndroidManifest android:versionCode (default 2100000000) while keeping android:versionName intact so Google Play Store stops offering Gboard updates when patching with the original package name (com.google.android.inputmethod.latin). Off by default so side-by-side com.aidev2024.ramblerbangla installs keep stock versionCode. Verified on Gboard 18.5.4; newer versions are best-effort and unverified.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    val versionCode = stringOption(
        key = SPOOF_VERSION_CODE_OPTION_KEY,
        default = SPOOF_VERSION_CODE_DEFAULT,
        values = SPOOF_VERSION_CODE_PRESETS,
        title = "Version code",
        description = "Positive 32-bit integer versionCode (1–2147483647). Default 2100000000 matches Google Play's maximum so Play Store stops showing Gboard updates without Int.MAX_VALUE overflow.",
        required = true,
    ) { parseValidSpoofVersionCode(it) != null }
    finalize {
        val code = requireNotNull(parseValidSpoofVersionCode(versionCode.value)) {
            "Invalid spoof versionCode: '${versionCode.value}'"
        }
        document("AndroidManifest.xml").use { applySpoofVersionCode(it, code) }
    }
}
