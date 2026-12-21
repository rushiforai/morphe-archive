package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.all.misc.hex.Replacement
import java.io.File
import java.io.RandomAccessFile

/**
 * Native Dart AOT snapshots do not contain a checksum over string literals.
 * Both replacements keep the original byte length, so object-pool offsets and
 * the snapshot layout remain unchanged.
 */
internal val ABI_PATHS = listOf("lib/arm64-v8a/libapp.so", "lib/armeabi-v7a/libapp.so",
    "lib/x86/libapp.so", "lib/x86_64/libapp.so")

// Plain text (21 bytes each): "/advertiser/v21.0/ads" -> "/advertiser/v21.0/zzz".
internal const val PRODUCT_AD_ENDPOINT = "/advertiser/v21.0/ads"
internal const val BLOCKED_PRODUCT_AD_ENDPOINT = "/advertiser/v21.0/zzz"

// Plain text (21 bytes each): "sentry.vtvdigital.org" -> "empty.invalid.invalid" (RFC 2606 .invalid).
internal const val SENTRY_HOST = "sentry.vtvdigital.org"
internal const val INVALID_SENTRY_HOST = "empty.invalid.invalid"

internal fun patchLibappHexFiles(abiPaths: List<String>, pattern: String, replacement: String,
    label: String, resolveFile: (String) -> File): Int {
    val patternBytes = pattern.toByteArray(Charsets.US_ASCII)
    val replacementBytes = replacement.toByteArray(Charsets.US_ASCII)
    require(patternBytes.size == replacementBytes.size) {
        "Pattern and replacement lengths must match for $label (${patternBytes.size} vs ${replacementBytes.size})."
    }

    var patchedCount = 0
    for (path in abiPaths) {
        val file = resolveFile(path)
        if (!file.exists()) continue
        RandomAccessFile(file, "rw").use { raf ->
            Replacement(patternBytes, replacementBytes, path).replacePattern(raf)
        }
        patchedCount++
    }
    if (patchedCount == 0) {
        throw PatchException(
            "Could not patch $label: none of ${abiPaths.joinToString()} were found in the APK.",
        )
    }
    return patchedCount
}

private fun vtvgoLibappHexPatch(pattern: String, replacement: String, label: String) = rawResourcePatch {
    val patternBytes = pattern.toByteArray(Charsets.US_ASCII)
    val replacementBytes = replacement.toByteArray(Charsets.US_ASCII)
    require(patternBytes.size == replacementBytes.size) {
        "Pattern and replacement lengths must match for $label (${patternBytes.size} vs ${replacementBytes.size})."
    }

    execute {
        patchLibappHexFiles(ABI_PATHS, pattern, replacement, label) { path ->
            get(path, copy = true)
        }
    }
}

/**
 * The product-ad repository requests /advertiser/v21.0/ads. Pointing it at a
 * non-existent path makes the request fail and the UI skips the ad slots.
 * This is best effort: promotional content embedded in other API responses
 * cannot be removed without patching the Dart snapshot.
 */
internal val vtvgoBlockProductAdsHexPatch = vtvgoLibappHexPatch(pattern = PRODUCT_AD_ENDPOINT,
    replacement = BLOCKED_PRODUCT_AD_ENDPOINT, label = "VTVGo product-ad endpoint")

/**
 * Sentry's DSN is a single string literal in the Dart snapshot. Replacing the
 * host with an unresolvable RFC 2606 .invalid domain stops both Dart and native
 * Sentry transports from uploading events while keeping the DSN syntactically valid.
 */
internal val vtvgoSentryDsnHexPatch = vtvgoLibappHexPatch(pattern = SENTRY_HOST,
    replacement = INVALID_SENTRY_HOST, label = "VTVGo Sentry DSN host")
